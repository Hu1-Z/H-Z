package dev.hz.undead;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="hzundead",value=Dist.CLIENT)
public final class RaidVisual {
    private RaidVisual(){}
    record Frame(RaidVisualNetwork.Pose packet,long received){
        float age(long now,float partial){return packet.elapsed()+Math.max(0,now-received)+partial;}
    }
    private static final Map<Integer,Frame> ACTORS=new HashMap<>();
    private static Object world;
    private static Method explosion;
    private static boolean checked;
    private static long now(){var level=Minecraft.getInstance().level;return level==null?0:level.getGameTime();}
    private static void ensureWorld(){
        var level=Minecraft.getInstance().level;
        if(world!=level){ACTORS.clear();world=level;}
    }
    static void receive(RaidVisualNetwork.Pose p){
        ensureWorld();var level=Minecraft.getInstance().level;if(level==null)return;
        if(p.tool()<0){
            ACTORS.remove(p.actor());
            if(p.tool()==RaidVisualNetwork.COMPLETE)detonate(Vec3.atLowerCornerOf(p.lock()).add(p.offset()));
        }else if(p.tool()<=5&&p.duration()>0&&p.elapsed()>=0&&p.elapsed()<p.duration()){
            ACTORS.put(p.actor(),new Frame(p,now()));
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        ensureWorld();var level=Minecraft.getInstance().level;if(level==null)return;
        long time=now();
        ACTORS.values().removeIf(f->(f.packet().tool()!=5&&time-f.received()>25)||f.age(time,0)>=f.packet().duration()
            ||!(level.getEntity(f.packet().actor()) instanceof Player p)||!p.isAlive());
    }
    static Frame mount(BlockPos pos){ensureWorld();for(Frame f:ACTORS.values()){
        if(f.packet().tool()==2&&f.packet().duration()>20&&f.packet().lock().equals(pos)&&f.age(now(),0)>=10&&f.age(now(),0)<f.packet().duration())return f;
    }return null;}
    static Frame actor(int id){ensureWorld();return ACTORS.get(id);}
    static float itemAge(ItemStack stack,int model){
        ensureWorld();var mc=Minecraft.getInstance();if(mc.level==null)return -1;
        for(Frame f:ACTORS.values())if(f.packet().tool()==model&&mc.level.getEntity(f.packet().actor()) instanceof Player p
            &&p.getMainHandItem()==stack){float age=f.age(now(),0);if(age<f.packet().duration())return age;}
        return -1;
    }
    public static CrowdVisual.Restore humanoid(LivingEntity e,HumanoidModel<?> h,float partial){
        if(!(e instanceof Player p))return null;
        ensureWorld();Frame f=ACTORS.get(e.getId());if(f==null)return null;
        float age=f.age(now(),partial);if(age>=f.packet().duration())return null;
        boolean right=p.getMainArm()==HumanoidArm.RIGHT;
        ModelPart main=right?h.rightArm:h.leftArm,off=right?h.leftArm:h.rightArm;
        ModelPart[] parts=h instanceof PlayerModel<?> m?new ModelPart[]{main,off,m.leftSleeve,m.rightSleeve}:new ModelPart[]{main,off};
        PartPose[] before=new PartPose[parts.length];for(int i=0;i<parts.length;i++)before[i]=parts[i].storePose();
        float w=RaidMesh.ease(age/6),wave=(float)Math.sin(age*.22);
        main.xRot=main.xRot*(1-w)+(-1.22f+.12f*wave)*w;
        main.yRot+=(right?-.18f:.18f)*w;main.zRot+=(right?.10f:-.10f)*w;
        if(p.getOffhandItem().isEmpty()){
            float support=f.packet().tool()==2&&age>=10?.12f:1f;
            off.xRot=off.xRot*(1-w*support)+(-1.05f+.06f*wave)*w*support;
            off.yRot+=(right?.28f:-.28f)*w*support;
        }
        if(h instanceof PlayerModel<?> m){m.leftSleeve.copyFrom(h.leftArm);m.rightSleeve.copyFrom(h.rightArm);}
        return new CrowdVisual.Restore(parts,before);
    }
    private static void detonate(Vec3 pos){detonate(pos,5f);}
    static void detonate(Vec3 pos,float size){
        var level=Minecraft.getInstance().level;if(level==null)return;
        if(!checked){
            checked=true;
            if(ModList.get().isLoaded("explosionoverhaul"))try{
                explosion=Class.forName("com.vinlanx.explosionoverhaul.client.ClientEffects")
                    .getMethod("triggerRealisticExplosion",Vec3.class,float.class);
            }catch(ReflectiveOperationException|LinkageError ignored){}
        }
        if(explosion!=null)try{explosion.invoke(null,pos,size);
            try{explosion.getDeclaringClass().getMethod("addFlashEffect",Vec3.class,float.class).invoke(null,pos,size);}catch(ReflectiveOperationException ignored){}
            return;}catch(ReflectiveOperationException|LinkageError ignored){explosion=null;}
        level.addParticle(ParticleTypes.EXPLOSION_EMITTER,pos.x,pos.y,pos.z,0,0,0);
        level.addParticle(ParticleTypes.FLASH,pos.x,pos.y,pos.z,0,0,0);
        for(int i=0;i<Math.min(50,(int)(size*10));i++){
            double x=(level.random.nextDouble()-.5)*size*.4,y=level.random.nextDouble()*size*.35,z=(level.random.nextDouble()-.5)*size*.4;
            level.addParticle(ParticleTypes.LARGE_SMOKE,pos.x+x,pos.y+y,pos.z+z,x*.08,.05,z*.08);
        }
    }
}

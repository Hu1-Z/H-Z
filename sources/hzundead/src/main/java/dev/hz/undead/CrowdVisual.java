package dev.hz.undead;

import java.util.WeakHashMap;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import static dev.hz.undead.CrowdRules.*;

/** Client-only layered original motion: approach/reach, animated grip, resistance and release.
 * Separate entity states allow any number of observers and normal animation when a packet expires. */
public final class CrowdVisual {
    private static final WeakHashMap<Entity,Motion> motion=new WeakHashMap<>();
    private static final class Motion {
        byte code;
        long start,refresh,release=-1,pulse=-100;
        Motion(byte code,long now){this.code=code;start=refresh=now;}
    }
    private CrowdVisual(){}
    public static boolean event(Entity entity,byte code){
        if(entity==null||code>STRUGGLE||code<RELEASE_VICTIM)return false;
        long now=entity.level().getGameTime();
        Motion m=motion.get(entity);
        if(code==STRUGGLE){if(m!=null)m.pulse=now;return true;}
        if(code==RELEASE_HOLDER||code==RELEASE_VICTIM){
            if(m!=null&&m.release<0)m.release=now;
            return true;
        }
        if(m==null||m.release>=0||now-m.refresh>POSE_TIMEOUT)motion.put(entity,new Motion(code,now));
        else{m.code=code;m.refresh=now;}
        return true;
    }
    static boolean captive(Entity e){
        Motion m=motion.get(e);
        return m!=null&&m.release<0&&m.code<=VICTIM_FRONT&&m.code>=VICTIM_GROUP
                &&e.level().getGameTime()-m.refresh<POSE_TIMEOUT;
    }
    private record Frame(byte code,float blend,float age,float struggle){}
    private static Frame frame(Entity e,float partial){
        if(e instanceof LivingEntity living&&living.isDeadOrDying()){motion.remove(e);return null;}
        Motion m=motion.get(e);if(m==null)return null;
        long now=e.level().getGameTime();
        if(now-m.refresh>=POSE_TIMEOUT&&m.release<0)m.release=m.refresh+POSE_TIMEOUT;
        float age=Math.max(0,now-m.start+partial);
        float w=ease(age/4);
        if(m.release>=0){
            float left=1-(now-m.release+partial)/5f;
            if(left<=0){motion.remove(e);return null;}
            w*=ease(left);
        }
        float pulse=now-m.pulse+partial;
        float effort=pulse>=0&&pulse<8?(float)Math.sin(pulse*Math.PI/8):0;
        return new Frame(m.code,w,age,effort);
    }
    private static void arm(ModelPart b,float w,float pitch,float yaw,float roll){
        b.xRot+=(pitch-b.xRot)*w;
        b.yRot+=(yaw-b.yRot)*w;
        b.zRot+=(roll-b.zRot)*w;
    }
    static boolean infected(Entity e,float age,ModelPart trunk,ModelPart head,ModelPart left,ModelPart right){
        Frame f=frame(e,Math.clamp(age-e.tickCount,0,1));
        if(f==null||f.code<LEGS||f.code>FRONT)return false;
        grip(f,trunk,head,left,right);
        return f.blend>0;
    }
    private static void grip(Frame f,ModelPart trunk,ModelPart head,ModelPart left,ModelPart right){
        float w=f.blend;
        float pull=(float)Math.sin(f.age*.46f);
        float breathe=(float)Math.sin(f.age*.22f);
        boolean low=f.code==LEGS;
        boolean back=f.code==BACK;
        // The crawler arms are already sculpted forwards, unlike vertical humanoid arms.
        float reach=low?-.28f:-1.45f;
        arm(left,w,reach-.11f*pull-(back?.12f:0),.30f+.06f*breathe,-.10f);
        arm(right,w,reach+.11f*pull+(back?.12f:0),-.30f-.06f*breathe,.10f);
        trunk.xRot+=(low?.10f:.18f+.06f*breathe)*w;
        trunk.yRot+=.055f*pull*w;
        head.xRot+=(low?.13f:-.09f)*w;
    }
    /** Runs after vanilla zombie arms/player animation, before model/layers render. */
    public record Restore(ModelPart[] parts,PartPose[] poses){
        public void apply(){for(int i=0;i<parts.length;i++)parts[i].loadPose(poses[i]);}
    }
    public static Restore humanoid(LivingEntity e,HumanoidModel<?> h,float partial){
        if(!(e instanceof Zombie)&&!(e instanceof Player))return null;
        Frame f=frame(e,partial);
        if(f==null||f.blend<=0)return null;
        // Restore shared models after the renderer and layers have consumed the new pose.
        ModelPart[] parts=h instanceof PlayerModel<?> p
                ?new ModelPart[]{h.body,h.head,h.hat,h.leftArm,h.rightArm,h.leftLeg,h.rightLeg,p.leftSleeve,p.rightSleeve,p.leftPants,p.rightPants,p.jacket}
                :new ModelPart[]{h.body,h.head,h.hat,h.leftArm,h.rightArm,h.leftLeg,h.rightLeg};
        PartPose[] before=new PartPose[parts.length];
        for(int i=0;i<parts.length;i++)before[i]=parts[i].storePose();
        if(e instanceof Zombie){
            if(f.code>=LEGS&&f.code<=FRONT)grip(f,h.body,h.head,h.leftArm,h.rightArm);
        }else if(f.code>=VICTIM_GROUP&&f.code<=VICTIM_FRONT){
            float w=f.blend,noise=(float)Math.sin(f.age*.63f)*.1f,effort=f.struggle;
            boolean legs=f.code==VICTIM_LEGS,back=f.code==VICTIM_BACK,group=f.code==VICTIM_GROUP;
            float pitch=legs?-.53f:back?-1.15f:-1.35f;
            arm(h.leftArm,w,pitch-.48f*effort+noise,.46f-.22f*effort,-.30f-.28f*effort);
            arm(h.rightArm,w,pitch-.48f*effort-noise,-.46f+.22f*effort,.30f+.28f*effort);
            h.body.xRot+=(legs?.30f:back?-.13f:.12f)*w;
            h.body.yRot+=(group?noise*1.6f:noise)*w;
            h.head.xRot+=(legs?.26f:.08f)*w;
            if(legs){h.leftLeg.xRot+=(.18f+noise)*w;h.rightLeg.xRot+=(.18f-noise)*w;}
        }
        h.hat.copyFrom(h.head);
        if(h instanceof PlayerModel<?> p){
            p.leftSleeve.copyFrom(h.leftArm);p.rightSleeve.copyFrom(h.rightArm);
            p.leftPants.copyFrom(h.leftLeg);p.rightPants.copyFrom(h.rightLeg);
            p.jacket.copyFrom(h.body);
        }
        return new Restore(parts,before);
    }
}

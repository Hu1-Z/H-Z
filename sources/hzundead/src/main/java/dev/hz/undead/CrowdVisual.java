package dev.hz.undead;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import static dev.hz.undead.CrowdRules.*;

/** Original paired motion. Grip and resistance follow the actual partner's interpolated
 * position; only client model parts are posed, never entity hitboxes or the camera. */
public final class CrowdVisual {
    private static final WeakHashMap<Entity,Motion> motion=new WeakHashMap<>();
    private static final WeakHashMap<Entity,Link> links=new WeakHashMap<>();
    private record Link(Entity victim,byte code,long refresh){}
    private static final class Motion {
        byte code;
        long start,refresh,release=-1,pulse=-100;
        Motion(byte code,long now){this.code=code;start=refresh=now;}
    }
    private CrowdVisual(){}
    static void link(CrowdNetwork.PoseLink packet){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        Entity holder=level.getEntity(packet.holder()),victim=level.getEntity(packet.victim());
        if(!(holder instanceof Mob)||!(victim instanceof Player))return;
        if(packet.code()==RELEASE_HOLDER){event(holder,RELEASE_HOLDER);return;}
        if(packet.code()<LEGS||packet.code()>FRONT)return;
        long now=level.getGameTime();
        links.put(holder,new Link(victim,packet.code(),now));
        event(holder,packet.code());
        Motion m=motion.get(holder);
        if(m!=null)m.start=Math.min(m.start,now-Math.clamp(packet.age(),0,80));
        // A newly tracking client may see the pair before its first victim event.
        Motion v=motion.get(victim);
        if(v==null||v.release>=0||now-v.refresh>=POSE_TIMEOUT)
            event(victim,packet.code()==LEGS?VICTIM_LEGS:packet.code()==BACK?VICTIM_BACK:VICTIM_FRONT);
    }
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
        if(e instanceof LivingEntity living&&living.isDeadOrDying()){motion.remove(e);links.remove(e);return null;}
        Motion m=motion.get(e);if(m==null)return null;
        long now=e.level().getGameTime();
        if(now-m.refresh>=POSE_TIMEOUT&&m.release<0)m.release=m.refresh+POSE_TIMEOUT;
        float age=Math.max(0,now-m.start+partial);
        float w=ease(age/5);
        if(m.release>=0){
            float left=1-(now-m.release+partial)/6f;
            if(left<=0){motion.remove(e);links.remove(e);return null;}
            w*=ease(left);
        }
        float pulse=now-m.pulse+partial;
        float effort=pulse>=0&&pulse<9?(float)Math.sin(pulse*Math.PI/9):0;
        return new Frame(m.code,w,age,effort);
    }
    private static Vec3 position(Entity e,float partial){
        return new Vec3(Mth.lerp(partial,e.xo,e.getX()),Mth.lerp(partial,e.yo,e.getY()),Mth.lerp(partial,e.zo,e.getZ()));
    }
    private static double bodyYaw(Entity e,float partial){
        return Math.toRadians(e instanceof LivingEntity l?Mth.rotLerp(partial,l.yBodyRotO,l.yBodyRot):e.getYRot());
    }
    private static Entity partner(Entity holder){
        Link link=links.get(holder);
        if(link==null)return null;
        Entity v=link.victim;
        if(v.isRemoved()||v.level()!=holder.level()||holder.level().getGameTime()-link.refresh>POSE_TIMEOUT+6||holder.distanceToSqr(v)>16){
            links.remove(holder);return null;
        }
        return v;
    }
    private static List<Entity> attackers(Entity victim){
        List<Entity> result=new ArrayList<>(MAX_HOLDS);
        for(var entry:links.entrySet()){
            Entity h=entry.getKey();
            if(h==null||h.isRemoved()||h.level()!=victim.level()||entry.getValue().victim!=victim
                    ||h.distanceToSqr(victim)>16||victim.level().getGameTime()-entry.getValue().refresh>POSE_TIMEOUT+6)continue;
            Motion m=motion.get(h);
            if(m!=null&&m.release<0)result.add(h);
        }
        result.sort(Comparator.<Entity>comparingDouble(victim::distanceToSqr).thenComparingInt(Entity::getId));
        return result;
    }
    private static void arm(ModelPart b,float w,float pitch,float yaw,float roll){
        b.xRot+=(pitch-b.xRot)*w;
        b.yRot+=(yaw-b.yRot)*w;
        b.zRot+=(roll-b.zRot)*w;
    }
    /** Two separate anatomical contact points on the side of the victim facing the holder. */
    private static Vec3 anchor(Entity owner,Entity target,float partial,boolean left,double height,double spread){
        Vec3 a=position(owner,partial),b=position(target,partial);
        Vec3 normal=a.subtract(b).multiply(1,0,1);
        if(normal.lengthSqr()<.0001)normal=Vec3.directionFromRotation(0,owner.getYRot()).scale(-1);
        else normal=normal.normalize();
        Vec3 sideways=new Vec3(-normal.z,0,normal.x);
        return b.add(normal.scale(target.getBbWidth()*.30))
                .add(sideways.scale((left?1:-1)*target.getBbWidth()*spread))
                .add(0,target.getBbHeight()*height,0);
    }
    private static void aim(Entity owner,ModelPart b,Vec3 target,float partial,float w,boolean rearAllowed,
                            boolean humanoid,boolean crawler,boolean left,float roll){
        Vec3 d=target.subtract(position(owner,partial));
        double yaw=bodyYaw(owner,partial);
        double x=CrowdPoseMath.localX(d.x,d.z,yaw)*16;
        double z=CrowdPoseMath.localZ(d.x,d.z,yaw)*16;
        double y;
        if(humanoid){
            // Standard humanoid render origin is 1.501 blocks above feet, +Y model-down.
            x-=b.x;z-=b.z;y=(1.501-d.y)*16-b.y;
        }else{
            // The mutant arms use their own pivots; approximate shoulder height from the actual
            // entity dimensions rather than assuming vanilla 32-pixel model geometry.
            x-=(left?1:-1)*owner.getBbWidth()*16*.34;
            y=(owner.getBbHeight()*(crawler?.62:.79)-d.y)*16;
        }
        var a=CrowdPoseMath.aim(x,y,z,rearAllowed,humanoid?11:12,humanoid?1.4:2.0);
        arm(b,w,a.pitch()+(crawler?(float)Math.PI/2:0),a.yaw(),roll);
        b.x+=a.dx()*w;b.y+=a.dy()*w;b.z+=a.dz()*w;
    }
    static boolean infected(Entity e,float age,ModelPart trunk,ModelPart head,ModelPart left,ModelPart right){
        float partial=Math.clamp(age-e.tickCount,0,1);
        Frame f=frame(e,partial);
        if(f==null||f.code<LEGS||f.code>FRONT)return false;
        grip(e,f,partial,trunk,head,left,right,false);
        return f.blend>0;
    }
    private static void grip(Entity e,Frame f,float partial,ModelPart trunk,ModelPart head,ModelPart left,ModelPart right,boolean humanoid){
        float w=f.blend;
        float pull=(float)Math.sin(f.age*.48f),breathe=(float)Math.sin(f.age*.20f);
        boolean low=f.code==LEGS,back=f.code==BACK;
        Entity v=partner(e);
        if(v!=null){
            Frame vf=frame(v,partial);
            float struggle=vf==null?0:vf.struggle;
            double height=low?.23:back?.76:.73;
            // Each hand follows a separate point, with a small pull-and-resist motion.
            aim(e,left,anchor(e,v,partial,true,height+.018*pull,.27),partial,w,false,humanoid,low,true,-.10f-.10f*struggle);
            aim(e,right,anchor(e,v,partial,false,height-.018*pull,.27),partial,w,false,humanoid,low,false,.10f+.10f*struggle);
            trunk.xRot+=(low?.12f:.14f+.05f*breathe-.09f*struggle)*w;
            trunk.yRot+=.055f*pull*w;
            head.xRot+=(low?.20f:-.10f+.12f*struggle)*w;
        }else{
            // If either tracked entity has not spawned on this client yet, keep a safe fallback.
            float reach=low?-.28f:-1.45f;
            arm(left,w,reach-.11f*pull,.30f,-.10f);
            arm(right,w,reach+.11f*pull,-.30f,.10f);
            trunk.xRot+=(low?.10f:.18f)*w;
        }
    }
    private static Entity choose(List<Entity> list,Entity victim,float partial,boolean left){
        if(list.isEmpty())return null;
        if(list.size()==1)return list.getFirst();
        Vec3 origin=position(victim,partial);double yaw=bodyYaw(victim,partial);
        Entity best=null;double score=Double.NEGATIVE_INFINITY;
        for(Entity e:list){
            Vec3 delta=position(e,partial).subtract(origin);
            double value=(left?1:-1)*CrowdPoseMath.localX(delta.x,delta.z,yaw);
            if(value>score){score=value;best=e;}
        }
        return best;
    }
    private static void victim(LivingEntity e,HumanoidModel<?> h,Frame f,float partial){
        float w=f.blend,noise=(float)Math.sin(f.age*.63f)*.1f,effort=f.struggle;
        boolean legs=f.code==VICTIM_LEGS,back=f.code==VICTIM_BACK,group=f.code==VICTIM_GROUP;
        List<Entity> list=attackers(e);
        Entity a=choose(list,e,partial,true),b=choose(list,e,partial,false);
        if(group&&a==b&&list.size()>1)b=list.stream().filter(m->m!=a).findFirst().orElse(b);
        if(a!=null&&b!=null){
            // Hands push the attackers' arms/upper body rather than playing a generic punch.
            // Alternate the push on every resistance pulse; keep small continuous struggling.
            double side=Math.sin(f.age*.43f),rise=.06*effort;
            double liftA=(legs?.76:.72)+rise*(1+side), liftB=(legs?.76:.72)+rise*(1-side);
            aim(e,h.leftArm,anchor(e,a,partial,true,liftA,.17),partial,w,true,true,false,true,-.24f-.20f*effort);
            aim(e,h.rightArm,anchor(e,b,partial,false,liftB,.17),partial,w,true,true,false,false,.24f+.20f*effort);
            h.leftArm.xRot+=w*(noise-.22f*effort*(1+(float)side));
            h.rightArm.xRot+=w*(-noise-.22f*effort*(1-(float)side));
        }else{
            float pitch=legs?-.53f:back?.85f:-1.35f;
            arm(h.leftArm,w,pitch-.48f*effort+noise,.46f-.22f*effort,-.30f-.28f*effort);
            arm(h.rightArm,w,pitch-.48f*effort-noise,-.46f+.22f*effort,.30f+.28f*effort);
        }
        h.body.xRot+=(legs?.30f:back?-.19f:.12f)*w;
        h.body.yRot+=(group?noise*1.6f:noise)*w+effort*.18f*w;
        h.body.zRot+=(noise*.5f+.08f*effort)*w;
        h.head.xRot+=(legs?.26f:.08f)*w;
        h.head.yRot-=effort*.20f*w;
        if(legs){h.leftLeg.xRot+=(.18f+noise+.32f*effort)*w;h.rightLeg.xRot+=(.18f-noise-.16f*effort)*w;}
        else{h.leftLeg.zRot+=.08f*w;h.rightLeg.zRot-=.08f*w;}
    }
    /** Runs after vanilla zombie arms/player animation, before model/layers render. */
    public record Restore(ModelPart[] parts,PartPose[] poses){
        public void apply(){for(int i=0;i<parts.length;i++)parts[i].loadPose(poses[i]);}
    }
    public static Restore humanoid(LivingEntity e,HumanoidModel<?> h,float partial){
        if(!(e instanceof Zombie)&&!(e instanceof Player))return null;
        Frame f=frame(e,partial);
        if(f==null||f.blend<=0)return null;
        ModelPart[] parts=h instanceof PlayerModel<?> p
                ?new ModelPart[]{h.body,h.head,h.hat,h.leftArm,h.rightArm,h.leftLeg,h.rightLeg,p.leftSleeve,p.rightSleeve,p.leftPants,p.rightPants,p.jacket}
                :new ModelPart[]{h.body,h.head,h.hat,h.leftArm,h.rightArm,h.leftLeg,h.rightLeg};
        PartPose[] before=new PartPose[parts.length];
        for(int i=0;i<parts.length;i++)before[i]=parts[i].storePose();
        if(e instanceof Zombie){
            if(f.code>=LEGS&&f.code<=FRONT)grip(e,f,partial,h.body,h.head,h.leftArm,h.rightArm,true);
        }else if(f.code>=VICTIM_GROUP&&f.code<=VICTIM_FRONT)victim(e,h,f,partial);
        h.hat.copyFrom(h.head);
        if(h instanceof PlayerModel<?> p){
            p.leftSleeve.copyFrom(h.leftArm);p.rightSleeve.copyFrom(h.rightArm);
            p.leftPants.copyFrom(h.leftLeg);p.rightPants.copyFrom(h.rightLeg);
            p.jacket.copyFrom(h.body);
        }
        return new Restore(parts,before);
    }
}

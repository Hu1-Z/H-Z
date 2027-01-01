package dev.hz.undead;

import java.util.WeakHashMap;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import static dev.hz.undead.CombatMath.*;

/** Client-only, event-driven overlays. Never defer gameplay while a clip plays. */
public final class AttackVisual {
    private record Motion(byte code,long tick) {}
    private static final WeakHashMap<Entity,Motion> playing=new WeakHashMap<>();
    private static final WeakHashMap<Entity,Long> hits=new WeakHashMap<>();
    private AttackVisual() {}

    public static void play(Entity entity, byte code) {
        if (!(entity instanceof Mob mob) || EliteCombat.role(mob)==null)return;
        long now=entity.level().getGameTime();
        if(code==HIT)hits.put(entity,now);
        else if(code>=LOB_SPIT && code<=LEFT)playing.put(entity,new Motion(code,now));
    }
    private static float recoil(Entity entity,float age) {
        Long tick=hits.get(entity);
        if(tick==null)return 0;
        float dt=entity.level().getGameTime()-tick+Math.clamp(age-entity.tickCount,0f,1f);
        if(dt>=5 || dt<0){hits.remove(entity);return 0;}
        return (float)pressure(dt/5f);
    }
    private static float collapse(Mob mob,float age) {
        return ease((mob.deathTime+Math.clamp(age-mob.tickCount,0f,1f))/16f);
    }
    private static float weight(Motion m,Entity entity,float age,float duration) {
        if (m==null) return 0;
        var dt=entity.level().getGameTime()-m.tick+Math.clamp(age-entity.tickCount,0f,1f);
        if (dt>=duration || dt<0) {
            playing.remove(entity);
            return 0;
        }
        // An immediate visible contact pose, followed by the follow-through.
        return (float)pressure(.025+.975*dt/duration);
    }
    private static void arm(ModelPart part) {
        float walk=part.xRot;
        part.resetPose();
        part.xRot=walk;
    }
    private static void head(ModelPart part) {
        float pitch=part.xRot, yaw=part.yRot;
        part.resetPose();
        part.xRot=pitch; part.yRot=yaw;
    }
    /** The imported ZombieBruteModel only updates its legs in setupAnim. Never reuse
     * the previous frame's rotations (the model is also shared between entities). */
    public static void bruteLook(ModelPart skull,float yaw,float pitch) {
        skull.resetPose();
        skull.yRot=headAngle(yaw,55);
        skull.xRot=headAngle(pitch,32);
    }
    private static void reach(ModelPart part,float w,float pitch,float yaw,float roll) {
        part.xRot+=(pitch-part.xRot)*w;
        part.yRot+=yaw*w;
        part.zRot+=roll*w;
    }

    public static void duck(Entity entity,float age,ModelPart trunk,ModelPart... upper){
        if(!(entity instanceof Mob mob)||mob.isDeadOrDying())return;
        float amount=DuckVisual.amount(mob,age-mob.tickCount);
        if(amount<=0)return;
        trunk.xRot+=.24f*amount;trunk.z-=1.1f*amount;
        for(int i=0;i<upper.length;i++){
            ModelPart part=upper[i];
            part.z-=1.6f*amount;
            part.xRot+=(i==0||upper.length==2?-.12f:-.25f)*amount;
        }
    }

    /** The split model has two independent jaws and no arm joints. */
    public static void jaws(Entity entity,float age,ModelPart trunk,ModelPart a,ModelPart b) {
        trunk.resetPose(); head(a); head(b);
        if(!(entity instanceof Mob mob))return;
        if(mob.isDeadOrDying()){
            float t=collapse(mob,age);
            a.zRot+=.8f*t;b.zRot-=.7f*t;
            a.xRot+=.7f*t;b.xRot+=.34f*t;trunk.xRot+=.23f*t;
            return;
        }
        float hit=recoil(entity,age);
        float swing=(float)Math.sin(age*.22)*.05f;
        a.yRot+=swing+.2f*hit;b.yRot-=swing+.19f*hit;
        a.xRot-=.13f*hit;b.zRot+=.17f*hit;
        trunk.xRot-=.095f*hit;
        var m=playing.get(entity);
        if (m==null) return;
        float w=weight(m,entity,age,m.code==DASH ? 9 : 8);
        boolean first=m.code!=RIGHT;
        float side=first ? 1 : -1;
        if (m.code==DASH) {
            trunk.xRot+=.26f*w;
            a.z-=2*w; b.z-=2*w;
            a.yRot+=.36f*w; b.yRot-=.36f*w;
        } else {
            ModelPart jaw=first?a:b, other=first?b:a;
            trunk.yRot+=side*.26f*w;
            jaw.z-=4.2f*w; jaw.y+=1.2f*w;
            jaw.xRot+=.47f*w; jaw.yRot-=side*.4f*w;
            other.xRot-=.23f*w; other.yRot+=side*.24f*w;
        }
    }

    public static void pose(Entity entity,float age,ModelPart trunk,ModelPart skull,ModelPart left,ModelPart right) {
        // setupAnim writes pitch but leaves roll, yaw and translations in the shared model.
        arm(left); arm(right); head(skull); trunk.resetPose();
        if (!(entity instanceof Mob mob)) return;
        var role=EliteCombat.role(mob);
        if (role==null) return;
        if(mob.isDeadOrDying()){
            float t=collapse(mob,age);
            float tilt=switch(role){
                case CRAWLER -> -.34f;
                case ROTTEN -> .58f;
                case BRUTE -> -.46f;
                case MUTANT_BRUTE -> .31f;
                case SPITTER -> -.62f;
                default -> .42f;
            };
            trunk.zRot+=tilt*t*.37f;
            trunk.xRot+=(role==EliteRules.Mutant.SPITTER?-.3f:.28f)*t;
            skull.zRot-=tilt*t;
            skull.xRot+=(role==EliteRules.Mutant.BLISTER?-.62f:.53f)*t;
            reach(left,t,tilt-.35f,.21f,.44f+tilt);
            reach(right,t,-tilt-.35f,-.21f,-.44f+tilt);
            return;
        }
        if(CrowdVisual.infected(entity,age,trunk,skull,left,right))return;
        float hit=recoil(entity,age);
        float pace=Math.min(1,(float)mob.getDeltaMovement().horizontalDistance()*5);
        float gait=(float)Math.sin(age*.51)*pace;
        float breath=(float)Math.sin(age*.16)*(1-pace);
        trunk.yRot+=.072f*gait;
        trunk.xRot+=.018f*breath-.13f*hit;
        skull.yRot-=.047f*gait;
        skull.xRot-=.025f*breath+.18f*hit;
        skull.zRot+=.11f*hit;
        left.y-=.24f*gait+.13f*breath+.62f*hit;
        right.y+=.24f*gait-.13f*breath-.46f*hit;
        left.z+=.34f*gait+.75f*hit;
        right.z-=.34f*gait-.75f*hit;
        if(role==EliteRules.Mutant.BRUTE){
            float lift=GripVisual.angle(entity,Math.clamp(age-entity.tickCount,0f,1f));
            if(Float.isFinite(lift)){
                float t=(-lift-.75f)/1.24f;
                left.xRot=right.xRot=lift;
                left.yRot=-.24f;right.yRot=.24f;
                left.y-=.6f*t;right.y-=.6f*t;
                trunk.xRot+=.11f-.2f*t;skull.xRot+=.16f-.36f*t;
                return;
            }
        }
        var m=playing.get(entity);
        if(m==null)return;
        float length=switch(m.code) {
            case VOMIT -> 30;
            case DIRECT_SPIT -> 12;
            case LOB_SPIT -> 19;
            case GUARD -> 16;
            case RAM -> 22;
            case SWEEP -> 11;
            default -> role==EliteRules.Mutant.ROTTEN ? 13 : 8;
        };
        float w=weight(m,entity,age,length);
        if(w<=0) return;
        float side=m.code==RIGHT ? -1 : 1;
        ModelPart lead=side>0 ? left : right, back=side>0 ? right : left;
        switch(role) {
            case CRAWLER -> {
                reach(lead,w,-1.62f,-.41f*side,-.2f*side);
                lead.z-=2*w; skull.xRot+=.27f*w;trunk.yRot+=side*.17f*w;
            }
            case BLISTER -> {
                reach(lead,w,-1.67f,-.35f*side,.23f*side);
                reach(back,w,-.97f,.18f*side,-.26f*side);
                skull.z-=2.2f*w; skull.xRot+=.32f*w; trunk.xRot+=.15f*w;
            }
            case ROTTEN -> {
                if(m.code==RIGHT){
                    reach(lead,w,-1.36f,.78f,-.42f);
                    reach(back,w,-.62f,-.26f,.3f);
                    trunk.yRot-=.31f*w;skull.yRot+=.17f*w;
                    break;
                }
                float smash=-.46f-1.6f*w;
                reach(left,w,smash,-.22f,.33f);
                reach(right,w,smash,.22f,-.33f);
                skull.xRot+=.34f*w; skull.y+=1.4f*w; trunk.xRot+=.12f*w;
            }
            case SPITTER -> {
                if (m.code==VOMIT) {
                    float heave=(float)Math.sin(age*2.0944);
                    float stream=Math.min(1,4*w);
                    skull.z-=stream*(2+.5f*heave);
                    skull.xRot+=stream*(.22f+.08f*heave);
                    trunk.xRot+=stream*(.12f+.03f*heave);
                    reach(left,stream,.27f,0,.58f);
                    reach(right,stream,.27f,0,-.58f);
                } else if(m.code==DIRECT_SPIT){
                    skull.z-=3.4f*w;skull.xRot+=.15f*w;trunk.xRot+=.21f*w;
                    reach(left,w,.4f,-.12f,.4f);reach(right,w,.4f,.12f,-.4f);
                } else if(m.code==LOB_SPIT){
                    skull.xRot-=.75f*w;skull.y-=.8f*w;trunk.xRot-=.23f*w;
                    reach(left,w,-.3f,-.15f,.62f);reach(right,w,-.3f,.15f,-.62f);
                } else reach(lead,w,-1.52f,-.25f*side,.26f*side);
            }
            case BRUTE -> {
                if (m.code==RAM) {
                    trunk.xRot+=.14f*w;
                    skull.z-=2*w;
                    reach(right,w,-1.18f,.31f,-.34f);
                    reach(left,w,-.67f,-.24f,.43f);
                } else {
                    reach(lead,w,-1.68f,-.25f*side,side*.22f); trunk.yRot+=side*.11f*w;
                }
            }
            case MUTANT_BRUTE -> {
                if (m.code==GUARD) {
                    reach(left,w,-1.49f,-.68f,.27f);
                    reach(right,w,-1.25f,.71f,-.27f);
                    skull.xRot+=.18f*w;
                } else {
                    float cross=(float)Math.sin((entity.level().getGameTime()-m.tick+Math.clamp(age-entity.tickCount,0f,1f))*.36-.98);
                    reach(right,w,-1.38f,cross*1.04f,-.77f);
                    reach(left,w,-1.0f,-.66f,.66f);
                    trunk.yRot+=w*.24f*cross;
                }
            }
            default -> {}
        }
    }
}

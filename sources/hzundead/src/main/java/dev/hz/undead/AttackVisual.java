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
    private AttackVisual() {}

    public static void play(Entity entity, byte code) {
        if (entity instanceof Mob mob && EliteCombat.role(mob)!=null && code>=GUARD && code<=LEFT)
            playing.put(entity,new Motion(code,entity.level().getGameTime()));
    }
    private static float weight(Motion m,Entity entity,float age,float duration) {
        if (m==null) return 0;
        var dt=entity.level().getGameTime()-m.tick+Math.clamp(age-entity.tickCount,0f,1f);
        if (dt>=duration || dt<0) {
            playing.remove(entity);
            return 0;
        }
        // An immediate visible contact pose, followed by the follow-through.
        return (float)pressure(.11+.89*dt/duration);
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
    private static void reach(ModelPart part,float w,float pitch,float yaw,float roll) {
        part.xRot+=(pitch-part.xRot)*w;
        part.yRot+=yaw*w;
        part.zRot+=roll*w;
    }

    /** The split model has two independent jaws and no arm joints. */
    public static void jaws(Entity entity,float age,ModelPart trunk,ModelPart a,ModelPart b) {
        trunk.resetPose(); head(a); head(b);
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
        var m=playing.get(entity);
        if (m==null || !(entity instanceof Mob mob)) return;
        var role=EliteCombat.role(mob);
        if (role==null) return;
        float length=switch(m.code) {
            case VOMIT -> 30;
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
                lead.z-=2*w; skull.xRot+=.27f*w;
            }
            case BLISTER -> {
                reach(lead,w,-1.67f,-.35f*side,.23f*side);
                reach(back,w,-.97f,.18f*side,-.26f*side);
                skull.z-=2.2f*w; skull.xRot+=.32f*w; trunk.xRot+=.15f*w;
            }
            case ROTTEN -> {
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
                } else reach(lead,w,-1.52f,-.25f*side,.26f*side);
            }
            case BRUTE -> {
                if (m.code==RAM) {
                    trunk.xRot+=.14f*w;
                    skull.z-=2*w;
                    reach(right,w,-1.18f,.31f,-.34f);
                    reach(left,w,-.67f,-.24f,.43f);
                } else {
                    lead.zRot+=side*.22f*w; trunk.yRot+=side*.11f*w;
                }
            }
            case MUTANT_BRUTE -> {
                if (m.code==GUARD) {
                    reach(left,w,-1.49f,-.68f,.27f);
                    reach(right,w,-1.25f,.71f,-.27f);
                    skull.xRot+=.18f*w;
                } else {
                    float cross=(float)Math.sin((entity.level().getGameTime()-m.tick)*.36-.98);
                    reach(right,w,-1.38f,cross*1.04f,-.77f);
                    reach(left,w,-1.0f,-.66f,.66f);
                    trunk.yRot+=w*.24f*cross;
                }
            }
            default -> {}
        }
    }
}

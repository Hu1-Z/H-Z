package dev.hz.undead;

import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;

/** Only accessed on the client thread. Lost end events time out with the motion. */
public final class GripVisual {
    private static final WeakHashMap<Entity,Integer> start = new WeakHashMap<>();
    private GripVisual() {}
    public static boolean event(Entity mob, byte code) {
        if (code == -97) start.put(mob,mob.tickCount);
        else if (code == -98) start.remove(mob);
        else return false;
        return true;
    }
    public static float angle(Entity mob, float partial) {
        Integer tick = start.get(mob);
        if (tick == null) return Float.NaN;
        float age = mob.tickCount - tick + partial;
        if (age >= CombatMath.LIFT_TICKS + 1) {
            start.remove(mob);
            return Float.NaN;
        }
        float t = Math.clamp(age/11f,0f,1f);
        return -.75f - 1.24f*t*t*(3-2*t);
    }
}

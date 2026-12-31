package dev.hz.undead;

import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;

/** Per-entity client interpolation, synchronized by vanilla Pose data. */
public final class DuckVisual {
    private static final WeakHashMap<LivingEntity,Blend> BLENDS=new WeakHashMap<>();
    private static final class Blend{float value,time;Blend(float t){time=t;}}
    private DuckVisual(){}
    public static float amount(LivingEntity e,float partial){
        if(!(e instanceof Mob m)||!MutantDuck.supported(m))return 0;
        float time=e.tickCount+Math.clamp(partial,0,1);
        Blend b=BLENDS.computeIfAbsent(e,k->new Blend(time-1));
        float dt=Math.clamp(time-b.time,0,4);
        b.time=time;
        float goal=e.getPose()==Pose.CROUCHING?1:0;
        if(goal>b.value)b.value=Math.min(goal,b.value+dt/4);
        else b.value=Math.max(goal,b.value-dt/4);
        return b.value*b.value*(3-2*b.value);
    }
    public static float scale(LivingEntity e,float partial){
        float amount=amount(e,partial);
        return 1-amount*(1-MutantDuck.HEIGHT/e.getType().getDimensions().height());
    }
}

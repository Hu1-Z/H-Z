package dev.hz.undead;

/** Bounded, deterministic day/night tuning for the Night Threat system. */
public final class NightThreatMath {
    private NightThreatMath(){}
    public static double nightFactor(long dayTime){
        double phase=(Math.floorMod(dayTime,24000L)-18000.0)*(Math.PI*2.0/24000.0);
        return Math.clamp((1.0+Math.cos(phase))*0.5,0.0,1.0);
    }
    public static double detectionRange(double nightFactor,boolean crouching,boolean sprinting,boolean invisible){
        double factor=Math.clamp(nightFactor,0.0,1.0);
        double range=16.0+20.0*factor;
        if(crouching)range*=0.75;
        if(sprinting)range*=1.15;
        if(invisible)range*=0.40;
        return range;
    }
    public static int alertRadius(double nightFactor){return 20+(int)Math.round(16.0*Math.clamp(nightFactor,0.0,1.0));}
    public static int memoryTicks(double nightFactor){return 120+(int)Math.round(180.0*Math.clamp(nightFactor,0.0,1.0));}
    public static double searchSpeed(double nightFactor){return 0.85+0.20*Math.clamp(nightFactor,0.0,1.0);}
}

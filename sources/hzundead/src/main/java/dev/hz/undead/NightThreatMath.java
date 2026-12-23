package dev.hz.undead;

/** Tuning independent of Minecraft world APIs. */
public final class NightThreatMath {
    private NightThreatMath(){}
    public static double nightFactor(long dayTime){
        double phase=(Math.floorMod(dayTime,24000L)-18000.0)*(Math.PI*2.0/24000.0);
        return Math.clamp((1.0+Math.cos(phase))*0.5,0.0,1.0);
    }
    public static double detectionRange(double night,boolean crouch,boolean sprint,boolean invisible){
        return detectionRange(night,crouch,sprint,invisible,false,false);
    }
    public static double detectionRange(double night,boolean crouch,boolean sprint,boolean invisible,boolean cover,boolean still){
        double range=16+20*Math.clamp(night,0.0,1.0);
        if(crouch)range*=0.50;
        if(sprint)range*=1.25;
        if(invisible)range*=0.40;
        if(cover)range*=0.50;
        if(still)range*=0.75;
        return Math.max(2.5,range);
    }
    public static int alertRadius(double n){return 20+(int)Math.round(16*Math.clamp(n,0.0,1.0));}
    public static int memoryTicks(double n){return 300+(int)Math.round(500*Math.clamp(n,0.0,1.0));}
    public static int searchRadius(double n){return 8+(int)Math.round(8*Math.clamp(n,0.0,1.0));}
    public static double speedBonus(double n){return Math.round(35*Math.clamp(n,0.0,1.0))/100.0;}
    public static double damageBonus(double n){return Math.round(15*Math.clamp(n,0.0,1.0))/100.0;}
    public static int explosionRange(float radius){
        if(!Float.isFinite(radius)||radius<=0)return 0;
        return radius<=3?112:radius<=6?128:144;
    }
}

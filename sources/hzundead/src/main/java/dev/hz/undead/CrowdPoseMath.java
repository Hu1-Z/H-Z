package dev.hz.undead;

/** Original target-aware grip geometry, independent of Minecraft rendering. */
final class CrowdPoseMath {
    private CrowdPoseMath(){}
    record Aim(float pitch,float yaw,float dx,float dy,float dz){}
    // Convert horizontal world displacement to model axes: +X is model left, -Z is forward.
    static double localX(double x,double z,double yaw){return x*Math.cos(yaw)+z*Math.sin(yaw);}
    static double localZ(double x,double z,double yaw){return x*Math.sin(yaw)-z*Math.cos(yaw);}
    static double spacing(double holderWidth,double victimWidth){
        return Math.clamp(.56+(holderWidth+victimWidth)*.25,.78,1.18);
    }
    static double approach(double distance,double spacing){
        return Math.clamp((distance-spacing)*.24,-.085,.11);
    }
    // A down-pointing arm rotates about its shoulder. Rear-reaching victims can bend backward.
    // Translation is a tiny visual reach correction, never a limb scale or entity teleport.
    static Aim aim(double x,double y,double z,boolean rearAllowed,double armLength,double maxExtension){
        double horizontal=Math.hypot(x,z),length=Math.hypot(horizontal,y);
        if(length<.0001)return new Aim(0,0,0,0,0);
        boolean behind=rearAllowed&&z>0;
        double pitch=Math.atan2(behind?horizontal:-horizontal,y);
        double yaw=Math.atan2(behind?x:-x,behind?z:-z);
        yaw=Math.clamp(yaw,-1.48,1.48);
        double extension=Math.clamp(length-armLength,0,maxExtension)/length;
        return new Aim((float)pitch,(float)yaw,(float)(x*extension),(float)(y*extension),(float)(z*extension));
    }
}

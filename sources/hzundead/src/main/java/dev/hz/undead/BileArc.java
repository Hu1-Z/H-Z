package dev.hz.undead;

/** Gameplay arc tuning, independent of world and client. */
final class BileArc {
    enum Attack{NONE,SPRAY,DIRECT,LOB}
    static Attack choose(double horizontal,double rise,boolean visible){
        if(!Double.isFinite(horizontal)||!Double.isFinite(rise)||horizontal<0)return Attack.NONE;
        double distance=Math.hypot(horizontal,rise);
        if(visible&&distance<=5)return Attack.SPRAY;
        if(visible&&distance<=18&&distance>5)return Attack.DIRECT;
        if(horizontal<=15&&distance<=20&&distance>=1.5)return Attack.LOB;
        return Attack.NONE;
    }
    static boolean lobAllowed(double horizontal,double rise){
        return horizontal<=15&&horizontal>=0&&Math.hypot(horizontal,rise)<=20&&Math.hypot(horizontal,rise)>=1.5;
    }
    static double lift(double progress,double height){return 4*height*progress*(1-progress);}
    static int steps(double distance,double height){return Math.clamp((int)Math.ceil(distance*1.5+height*2),6,48);}
    private BileArc(){}
}

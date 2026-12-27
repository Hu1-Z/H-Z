package dev.hz.undead;

/** Tuning for the seven mutant profiles and the Night Stalker. Ordinary zombies keep NightThreatMath. */
final class HunterRules {
    private HunterRules() {}
    static final int MUTANT_RANGE=48, STALKER_RANGE=56;
    static double sight(boolean stalker,double night,boolean crouch,boolean sprint,boolean invisible,
                        boolean cover,boolean still) {
        double n=Math.clamp(night,0,1);
        double range=stalker?36+16*n:28+14*n;
        if(crouch) range*=stalker?.78:.68;
        if(sprint) range*=1.17;
        if(invisible) range*=stalker?.48:.40;
        if(cover) range*=stalker?.72:.62;
        if(still) range*=stalker?.94:.88;
        return Math.clamp(range,stalker?4:3,stalker?STALKER_RANGE:MUTANT_RANGE);
    }
    static boolean inView(boolean stalker,double distance2,double dot) {
        return distance2<=(stalker?16:9) || dot>=(stalker?-.18:0);
    }
    static double hearing(boolean stalker,boolean sprint,boolean crouch,boolean wet,boolean blocked,long age) {
        if(age<0 || age>15 || (crouch && !wet))return 0;
        double radius=sprint?(stalker?28:20):(stalker?16:11);
        if(wet)radius=crouch?5:radius+3;
        return blocked?radius*.45:radius;
    }
    static double scent(boolean stalker,long age,boolean crouch,boolean invisible) {
        int ttl=stalker?280:160;
        if(age<10 || age>=ttl)return 0;
        double radius=(stalker?13:8)*(1-.70*age/ttl);
        return radius*(crouch?.55:1)*(invisible?.50:1);
    }
}

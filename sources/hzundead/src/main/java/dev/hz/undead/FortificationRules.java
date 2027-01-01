package dev.hz.undead;

/** Data-only balance; no dependency on the installed weapon mods. */
final class FortificationRules {
    static final int[] HEALTH={100,200,300,450,600};
    static final int RESOURCE_COUNT=3, UPGRADE=60, MACHINE_GUN=2, CHARGE=200, CAN_GRENADE=50, M67_GRENADE=80, RGN_GRENADE=70;
    static final float LR_LIVING_MULTIPLIER=2.75f;
    // The nearest two block centers along each axis produce exactly eight cells.
    static int lrFragDamage(String id){return "lrtactical:m67".equals(id)?M67_GRENADE:"lrtactical:rgn".equals(id)?RGN_GRENADE:0;}
    static boolean lrFragId(String id){return lrFragDamage(id)>0;}
    static int fragMin(double coordinate){return (int)Math.floor(coordinate-.5);}
    static boolean placeAdjacent(int tier,boolean ctrl){return tier<0||ctrl;}
    static boolean instantUpgrade(boolean creative,boolean building){return creative||building;}
    static int hp(int tier){return HEALTH[tier];}
    static int impact(int base,boolean building){return base*(building?10:1);}
    static int cracks(int hp,int tier){return Math.clamp((HEALTH[tier]-hp)*10/HEALTH[tier]+1,1,9);}
    static int blast(float radius,double distance){
        return blast(radius,distance,1);
    }
    static int blast(float radius,double distance,int multiplier){
        if(!Float.isFinite(radius)||radius<=0||!Double.isFinite(distance))return 0;
        double reach=Math.min(16,Math.max(1.0,radius*1.5*multiplier));
        return (int)Math.round(Math.min(300,radius*25)*multiplier*Math.max(0,1-distance/reach));
    }
}

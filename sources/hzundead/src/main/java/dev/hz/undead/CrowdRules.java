package dev.hz.undead;

/** Pure tuning: independent of spawning, damage, pathfinding and future stamina/balance. */
final class CrowdRules {
    static final int SAMPLE_TICKS=5, MAX_CONTACTS=16, MAX_HOLDS=3;
    static final int HOLD_TICKS=60, GROUP_TICKS=80, ESCAPE_GRACE=60, ATTEMPT_TICKS=30, REUSE_TICKS=100;
    static final double HOLD_TOLERANCE=.25;
    static final int PRESS_INTERVAL=5, POSE_REFRESH=10, POSE_TIMEOUT=24;
    static final byte FRONT=-80, BACK=-81, LEGS=-82, RELEASE_HOLDER=-83;
    static final byte VICTIM_FRONT=-84, VICTIM_BACK=-85, VICTIM_LEGS=-86, VICTIM_GROUP=-87, RELEASE_VICTIM=-88, STRUGGLE=-79;
    private CrowdRules(){}
    // Eight world-oriented sectors. Rotating the player's view never changes crowd pressure.
    static int sector(double x,double z) {
        return Math.floorMod((int)Math.floor((Math.atan2(z,x)+Math.PI/8)/(Math.PI/4)),8);
    }
    static int gap(int mask) {
        if(mask==0)return 8;
        int longest=0,run=0;
        for(int i=0;i<16;i++){
            if((mask&(1<<(i&7)))==0){run++;longest=Math.max(longest,run);}
            else run=0;
        }
        return Math.min(7,longest);
    }
    static boolean surrounded(int mask){return Integer.bitCount(mask)>=3&&gap(mask)<=3;}
    static double pressure(int contacts,double weight,int sectors){
        if(contacts<3)return 0;
        double full=weight>=12?.60:weight>=8?.50:weight>=5?.35:.15;
        // A lane of escape (all threats on approximately one side) is much less restrictive.
        return full*(surrounded(sectors)?1:gap(sectors)>=4?.35:.65);
    }
    static double slow(double pressure,int grips,boolean legs){
        return Math.min(.80,Math.max(0,pressure)+.18*Math.clamp(grips,0,MAX_HOLDS)+(legs?.12:0));
    }
    static double chance(int contacts,boolean surrounded,boolean moving,boolean rear,int grips,boolean crawler){
        if(grips>=MAX_HOLDS || contacts<1)return 0;
        if(contacts==1)return moving?.08:rear||crawler?.26:.18;
        return Math.min(.65,(contacts>=5?.42:contacts>=3?.32:.22)
                +(surrounded?.10:0)+(rear||crawler?.06:0)+(grips>0?.08:0)-(moving?.06:0));
    }
    // Only valid melee attempts count. A group cannot repeatedly miss forever;
    // solo attempts remain probabilistic and anti-chain cooldowns still apply.
    static boolean rollSucceeds(double roll,int contacts,boolean surrounded,boolean moving,boolean rear,int grips,boolean crawler,int misses){
        double odds=chance(contacts,surrounded,moving,rear,grips,crawler);
        return odds>0&&(roll<odds||contacts>=3&&misses>=2);
    }
    static int escapeRequired(int grips){return 3+Math.max(0,grips-1);}
    // 0=healthy, 1=yellow, 2=red, 3=disabled. A wounded player always retains a way out.
    static double effort(int worstArm,int worstLeg,boolean legs){
        return Math.max(.45,1-.10*Math.clamp(worstArm,0,3)-(legs?.12:.025)*Math.clamp(worstLeg,0,3));
    }
    static boolean canPress(long now,long last){return now-last>=PRESS_INTERVAL;}
    static boolean expired(long now,long start,long group){return now-start>=HOLD_TICKS||now-group>=GROUP_TICKS;}
    static float ease(float t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
}

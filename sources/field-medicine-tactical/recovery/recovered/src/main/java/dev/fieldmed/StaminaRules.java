package dev.fieldmed;

/** All rates are per second. Bursts use a single charge per accepted action. */
final class StaminaRules {
    double value=100, load;
    int delay;
    boolean exhausted;
    static double validEnergy(double value){return Double.isFinite(value)?Math.clamp(value,0,100):100;}
    static double stacks(int count,int max){return Math.max(0,count)/(double)Math.max(1,max);}
    static double load(int armor,double stacks){return load(armor,stacks,0);}
    static double load(int armor,double stacks,int weapons){
        return load(armor,stacks,weapons,0);
    }
    static double load(int armor,double bodyStacks,int weapons,double backpackStacks){
        // Count at most nine full-stack equivalents in the backpack, regardless
        // of slot order. Splitting or moving stacks cannot bypass their weight.
        return Math.min(35,armor)+Math.min(45,bodyStacks*1.3)+Math.max(0,weapons)
            +Math.min(9,backpackStacks)*.5;
    }
    static int overload(double load){long visible=Math.round(load*100);return visible>=10000?2:visible>8000?1:0;}
    static boolean overloadBlocks(double load){return Math.round(load*100)>9000;}
    static int weaponWeight(String type){
        return switch(type.toLowerCase(java.util.Locale.ROOT)){
            case "pistol" -> 3;
            case "smg" -> 7;
            case "shotgun" -> 9;
            case "sniper","sniper_rifle","dmr" -> 13;
            case "mg","machine_gun","lmg","hmg","launcher","rpg" -> 16;
            default -> 10;
        };
    }
    static float meleeMultiplier(double before){return before<=0?.75f:1f;}
    static int temperature(int degrees){
        if(degrees<3200)return -3;
        if(degrees<3350)return -2;
        if(degrees<3500)return -1;
        if(degrees<3800)return 0;
        if(degrees<3950)return 1;
        return degrees<4100?2:3;
    }
    static double cost(double load,int blood,int temp,boolean hurtLeg){
        double heat=switch(temp){
            case -3 -> 1.30; case -2 -> 1.15; case -1 -> 1.05;
            case 1 -> 1.10; case 2 -> 1.20; case 3 -> 1.35; default -> 1;
        };
        return Math.min(2.5,(1+load/100)*(blood<=1000?1.15:1)*heat*(hurtLeg?1.20:1));
    }
    static double recovery(double load,int blood,int temp){
        double thermal=switch(Math.abs(temp)){case 1->.9;case 2->.75;case 3->.5; default->1;};
        return Math.max(.25,(1-load/200)*(blood<=1000?.65:blood<=2000?.9:1)*thermal);
    }
    void drain(double amount){
        value=Math.max(0,value-amount);
        if(value<1e-8){value=0;exhausted=true;}
        delay=30;
    }
    void rest(boolean moving,double rate){
        if(delay>0){delay--;return;}
        value=Math.min(100,value+(moving?10:16)*rate/20);
        if(value>99.999999)value=100;
        if(value>=20-1e-8)exhausted=false;
    }
    double balance(){return Math.clamp(value/20,0,1);}
    double resistance(){return .65+.35*balance();}
}



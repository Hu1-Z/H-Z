package dev.hz.undead;

/** Pure rules shared by spatial lookup, temperature and diagnostics. */
public final class HearthMath {
    public static final int HORIZONTAL=32, VERTICAL=16, NORMAL=216000, STEP=600;
    private HearthMath(){}
    public static boolean covers(int dx,int dy,int dz){
        return Math.abs((long)dx)<=HORIZONTAL && Math.abs((long)dy)<=VERTICAL && Math.abs((long)dz)<=HORIZONTAL;
    }
    public static boolean overlaps(int dx,int dy,int dz){
        return Math.abs((long)dx)<=2*HORIZONTAL && Math.abs((long)dy)<=2*VERTICAL && Math.abs((long)dz)<=2*HORIZONTAL;
    }
    public static int normalize(int units){
        return units+Math.clamp(NORMAL-units,-STEP,STEP);
    }
    static double percent(int weight,int credits,int cap){
        return cap<=0?0:Math.clamp(100.0*(weight+credits/100.0)/cap,0.0,100.0);
    }
    static String infectionLabel(double percent){
        return percent<20?"практически зачищена":percent<40?"низкое":percent<70?"умеренное":percent<90?"высокое":percent<100?"почти полностью восстановлена":"полностью восстановлена";
    }
}

package dev.fieldmed;

/** Stable native slot indices, grouped visually from vest to pants. */
public final class ExternalPocketLayout {
    public static final int WIDTH=318, HEIGHT=198, LEFT_WIDTH=176, RIGHT_X=180;
    public static final int READY=16, RESTRICTED=8;
    private ExternalPocketLayout(){}
    public static boolean isPocketIndex(int index){return index>=9&&index<36;}
    public static int group(int index){return (index-9)/9;}
    public static int cell(int index){return (index-9)%9;}
    public static int visualGroup(int group){return 2-group;}
    public static int x(int index){return 190+(cell(index)%5)*23;}
    public static int y(int index){return 29+visualGroup(group(index))*57+(cell(index)/5)*20;}
    public static int headingY(int visualGroup){return 11+visualGroup*57;}
    public static boolean ready(int state){return (state&READY)!=0;}
    public static boolean restricted(int state){return (state&RESTRICTED)!=0;}
    public static boolean available(int state,int group){
        return ready(state)&&(!restricted(state)||(state&(1<<group))!=0);
    }
    public interface TacticalTable{}
}

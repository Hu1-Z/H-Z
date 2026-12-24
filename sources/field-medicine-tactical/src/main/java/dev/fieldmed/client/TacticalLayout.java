package dev.fieldmed.client;

/** All dimensions are Minecraft GUI units; normal inventory cells are exactly 18x18. */
public final class TacticalLayout {
    public static final int WIDTH=324, HEIGHT=246, EXPANDED_HEIGHT=284, CELL=18, TAB=22;
    private TacticalLayout() {}
    public static float scale(int width,int height,int panelHeight) {
        return Math.max(.01f, Math.min(1f,Math.min((width-8f)/WIDTH,(height-8f)/panelHeight)));
    }
    public static int left(int width,float scale) { return Math.round((width-WIDTH*scale)/2f); }
    public static int top(int height,int panelHeight,float scale) { return Math.round((height-panelHeight*scale)/2f); }
    public static int local(double point,int origin,float scale) { return (int)Math.floor((point-origin)/scale); }
    public static int tabAt(int x,int y) { return y>=0&&y<20&&x>=0&&x<5*TAB?x/TAB:-1; }
    public static int pocketIndex(int visualGroup,int cell) {
        if(visualGroup<0||visualGroup>2||cell<0||cell>=9) throw new IllegalArgumentException();
        return 9+(2-visualGroup)*9+cell;
    }
    public static int sector(double dx,double dy,int count,int radius) {
        double distance=dx*dx+dy*dy;
        if(count<1||distance<100||distance>radius*radius) return -1;
        double angle=Math.atan2(dy,dx)+Math.PI/2;
        if(angle<0)angle+=Math.PI*2;
        return Math.min(count-1,(int)(angle/(Math.PI*2/count)));
    }
    public static boolean moved(double x,double y,double sx,double sy) {
        double dx=x-sx,dy=y-sy;
        return dx*dx+dy*dy>=9;
    }
}

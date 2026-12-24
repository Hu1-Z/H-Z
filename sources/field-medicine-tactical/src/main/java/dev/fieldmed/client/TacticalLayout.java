package dev.fieldmed.client;

/** All dimensions are Minecraft GUI units; normal inventory cells are exactly 18x18. */
public final class TacticalLayout {
    public static final int WIDTH=324, HEIGHT=252, EXPANDED_HEIGHT=290, CELL=18, TAB=22, ACTIVE_TAB=116, HUD_SPACE=30, GEAR=36, LOOT=22;
    public static final int INVENTORY_WIDTH=400, INVENTORY_HEIGHT=282, GEAR_PANEL_WIDTH=208, STORAGE_X=212, PANEL_BOTTOM=276;
    public static final int RIFLE_X=7, RIFLE_WIDTH=140, RIFLE_HEIGHT=33, RIFLE_TOP=199, RIFLE_BOTTOM=237, PISTOL_X=155, PISTOL_Y=212, PISTOL_SIZE=46;
    private TacticalLayout() {}
    public static float scale(int width,int height,int panelHeight) {
        return scaleFor(width,height,WIDTH,panelHeight);
    }
    public static float scaleFor(int width,int height,int panelWidth,int panelHeight){
        return Math.max(.01f,Math.min(1f,Math.min((width-8f)/panelWidth,(height-8f)/(panelHeight+HUD_SPACE))));
    }
    public static int left(int width,float scale) { return leftFor(width,WIDTH,scale); }
    public static int leftFor(int width,int panelWidth,float scale){return Math.round((width-panelWidth*scale)/2f);}
    public static int top(int height,int panelHeight,float scale) { return Math.round((height-(panelHeight+HUD_SPACE)*scale)/2f); }
    public static int local(double point,int origin,float scale) { return (int)Math.floor((point-origin)/scale); }
    public static int tabWidth(int index,int selected){return index==selected?ACTIVE_TAB:20;}
    public static int tabX(int index,int selected){return index*TAB+(index>selected?ACTIVE_TAB-20:0);}
    public static int tabAt(int x,int y,int selected){
        if(y<0||y>=20)return -1;
        for(int i=0;i<5;i++){int tx=tabX(i,selected);if(x>=tx&&x<tx+tabWidth(i,selected))return i;}
        return -1;
    }
    public static int hudY(int screenHeight,int top,float scale){return (int)Math.floor((screenHeight-top)/scale)-22;}
    public static int pocketX(int cell){return 244+(cell%5)*26;}
    public static int pocketY(int group,int cell){return 44+group*78+(cell/5)*23;}
    public static boolean wheelSlot(int id){return id==5||id==6||id==181;}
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

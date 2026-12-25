package dev.fieldmed.client;

/** Stable positions independent of wound grade, bleed, health or held item. */
final class HudPlacement {
    private HudPlacement(){}
    static int x(int width){return Math.max(2,width-105);}
    static int y(int width,int height,boolean inventory){
        if(inventory&&x(width)>=width/2+96)return Math.max(2,height-23);
        // Keep clear of the 44px-high TaCZ ammo panel and the centered hotbar.
        return Math.max(2,height-(x(width)<width/2+100?96:68));
    }
}

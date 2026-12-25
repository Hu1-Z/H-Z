package dev.fieldmed.client;

/** Stable positions independent of wound grade, bleed, health or held item. */
final class HudPlacement {
    private HudPlacement(){}
    static int x(int width){return Math.max(2,width-105);}
    static int y(int width,int height){
        // Keep clear of the 44px-high TaCZ ammo panel and the centered hotbar.
        return Math.max(2,height-(x(width)<width/2+100?96:68));
    }
    static float inventoryScale(int width,float kitScale){
        // The kit hotbar is 184 GUI units times its actual adaptive scale.
        float free=width/2f-92*kitScale-8;
        return Math.clamp(free/105f,.15f,1f);
    }
}

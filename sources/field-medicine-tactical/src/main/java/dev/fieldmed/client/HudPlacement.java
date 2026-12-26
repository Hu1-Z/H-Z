package dev.fieldmed.client;

/** Stable positions independent of wound grade, bleed, health or held item. */
final class HudPlacement {
    // Includes the severity III text extending beyond the fifth icon.
    private static final float STRIP=110f;
    // TaCZ's leftmost HUD pixel is width-117 (GunHudOverlay); keep a gap.
    private static final int GUN_ZONE=122;
    private HudPlacement(){}
    record Position(float x,float y,float scale){}
    static Position world(int width,int height,boolean leftHanded){
        // Vanilla hotbar is 182 wide. Reserve the right offhand lane for left-handed players.
        float x=width/2+96+(leftHanded?30:0);
        float free=width-GUN_ZONE-x;
        if(free>=STRIP*.8f){
            float scale=Math.min(1f,free/STRIP);
            return new Position(x,Math.max(2,height-3-18*scale),scale);
        }
        // At narrower GUI sizes, move above the 44px-high weapon HUD instead
        // of shrinking the icons to unreadable sizes or overlapping the hotbar.
        float scale=Math.clamp((width-8f)/STRIP,.05f,1f);
        x=Math.max(2,Math.min(x,width-STRIP*scale-2));
        return new Position(x,Math.max(2,height-68),scale);
    }
    static Position inventory(int width,int height,float kitScale){
        float x=width/2f+92*kitScale+5;
        float scale=Math.clamp((width-x-3)/STRIP,.05f,1f);
        return new Position(x,Math.max(2,height-3*kitScale-18*scale),scale);
    }
}

package dev.fieldmed;
/** Pure display rule: zero durability must never hide an installed plate slot. */
final class PlateValues {
    private PlateValues(){}
    static float normalize(float value){
        if(!Float.isFinite(value))return 0f;
        return value<0f?-1f:Math.clamp(value,0f,1f);
    }
}

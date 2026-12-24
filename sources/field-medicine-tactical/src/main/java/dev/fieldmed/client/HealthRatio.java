package dev.fieldmed.client;

/** UI only; sum actual HP/max HP, clamped to [0,1]. */
final class HealthRatio {
    private HealthRatio(){}
    static float ratio(float total,float maximum,float fallback){
        if(!Float.isFinite(total)||!Float.isFinite(maximum)||maximum<=0)
            return Float.isFinite(fallback)?Math.clamp(fallback,0f,1f):0f;
        return Math.clamp(total/maximum,0f,1f);
    }
}

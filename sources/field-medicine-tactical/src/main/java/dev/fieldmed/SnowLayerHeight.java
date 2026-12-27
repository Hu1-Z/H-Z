package dev.fieldmed;
final class SnowLayerHeight {
    private SnowLayerHeight(){}
    static double of(int layers){return Math.clamp(layers,0,8)/8.0;}
}

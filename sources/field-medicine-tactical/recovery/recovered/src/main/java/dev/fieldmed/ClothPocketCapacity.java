package dev.fieldmed;

/** Fixed physical capacity per HZCloth item; other packs keep legacy nine-cell behavior. */
public final class ClothPocketCapacity {
    private ClothPocketCapacity() {}
    public static boolean hzcloth(String namespace) { return "hzcloth".equals(namespace); }
    public static int slots(String id) {
        return switch (id) {
            case "tshirt" -> 0;
            case "shirt" -> 2;
            case "hoodie" -> 2;
            case "sweater" -> 0;
            case "leather_jacket" -> 4;
            case "windbreaker" -> 4;
            case "puffer" -> 4;
            case "parka" -> 6;
            case "jeans" -> 2;
            case "cargo" -> 6;
            case "police_top" -> 4;
            case "police_pants" -> 4;
            case "tactical_top" -> 6;
            case "tactical_pants" -> 6;
            case "hunting_vest" -> 6;
            case "police_rig" -> 9;
            case "police_armor" -> 9;
            case "hunting_top" -> 6;
            case "hunting_pants" -> 6;
            default -> 0;
        };
    }
    public static int encode(int mask,int group,int count) {
        return (mask & ~(15 << (group*4))) | (Math.clamp(count,0,9) << (group*4));
    }
    public static int decode(int mask,int group) {
        return group>=0 && group<3 ? Math.min(9,(mask >>> (group*4))&15):0;
    }
}

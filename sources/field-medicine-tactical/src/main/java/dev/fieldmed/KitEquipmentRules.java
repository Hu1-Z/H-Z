package dev.fieldmed;

/** Category rules are dependency-free, for testing the same mapping used by the menu. */
final class KitEquipmentRules {
    static final int UNKNOWN=-1, UNREPRESENTED=-2;
    private KitEquipmentRules() {}
    static int targetForCategory(String category){
        return switch(category){
            case "HELMET","HEADGEAR" -> 5;
            case "CHESTPLATE","VEST" -> 6;
            case "LEGGINGS" -> 7;
            case "BOOTS" -> 8;
            case "MASK" -> 181;
            case "UNIFORM" -> 182;
            case "BACKPACK" -> 183;
            case "BELT" -> 184;
            case "SHOULDERPADS" -> 185;
            default -> UNREPRESENTED;
        };
    }
    static int targetForCurio(String id){
        return switch(id){
            case "mask" -> 181;
            case "uniform" -> 182;
            case "backpack","back" -> 183;
            case "belt" -> 184;
            case "shoulderpads" -> 185;
            case "dogtag","dog_tag" -> 186;
            default -> UNREPRESENTED;
        };
    }
    static boolean accepts(int slot,int target){return target==UNKNOWN||target==slot;}
    static boolean isEquipment(int slot){return slot>=5&&slot<=8||slot>=181&&slot<=186;}
}

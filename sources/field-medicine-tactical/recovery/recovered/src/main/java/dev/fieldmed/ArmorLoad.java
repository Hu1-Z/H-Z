package dev.fieldmed;

/** Use FP's raw definition id, not PackEngine's namespaced registry path. */
public record ArmorLoad(int tier,int percent) {
    public static ArmorLoad classify(String category,String id){
        boolean heavy=id.contains("machine_gunner")||id.startsWith("mashinegunner_ru")
            ||id.contains("shturmovik")||id.startsWith("killa_")||id.startsWith("tagilla_")||id.startsWith("rys_t_")
            ||id.startsWith("nato_mg_")||id.startsWith("insurgency_commander_");
        boolean light=id.startsWith("ghillie_")||id.startsWith("ratnik_crew_");
        return switch(category){
            case "SHOULDERPADS" -> new ArmorLoad(3,5);
            case "CHESTPLATE","VEST" -> heavy?new ArmorLoad(3,20):light?new ArmorLoad(1,3):new ArmorLoad(2,8);
            case "HELMET" -> heavy?new ArmorLoad(3,10):light?new ArmorLoad(1,1):new ArmorLoad(2,4);
            default -> null;
        };
    }
    /** Fraction of TACZ head damage remaining after the FP helmet protection. */
    public static float headDamageMultiplier(int tier){
        return switch(tier){case 1 -> .70f; case 2 -> .50f; case 3 -> .30f; default -> 1f;};
    }
    /** null means preserve the original definition, including heavy gear. */
    public static ArmorStats balanced(String category,String id){
        ArmorLoad load=classify(category,id);
        if(load==null||load.tier()==3)return null;
        return switch(category){
            case "CHESTPLATE","VEST" -> load.tier()==1?new ArmorStats(6,1):new ArmorStats(7,2);
            case "HELMET" -> load.tier()==1?new ArmorStats(2,1):new ArmorStats(2,2);
            default -> null;
        };
    }
    public record ArmorStats(int armor,float toughness){}
}


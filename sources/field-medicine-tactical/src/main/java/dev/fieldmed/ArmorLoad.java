package dev.fieldmed;

/** Use FP's raw definition id, not PackEngine's namespaced registry path. */
public record ArmorLoad(int tier,int percent) {
    static ArmorLoad classify(String category,String id){
        boolean heavy=id.contains("machine_gunner")||id.startsWith("mashinegunner_ru")
            ||id.contains("shturmovik")||id.startsWith("killa_")||id.startsWith("tagilla_")||id.startsWith("rys_t_")
            ||id.startsWith("nato_mg_");
        boolean light=id.startsWith("ghillie_")||id.startsWith("ratnik_crew_");
        return switch(category){
            case "SHOULDERPADS" -> new ArmorLoad(3,5);
            case "CHESTPLATE","VEST" -> heavy?new ArmorLoad(3,20):light?new ArmorLoad(1,3):new ArmorLoad(2,8);
            case "HELMET" -> heavy?new ArmorLoad(3,10):light?new ArmorLoad(1,1):new ArmorLoad(2,4);
            default -> null;
        };
    }
}

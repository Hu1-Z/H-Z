package dev.hz.undead;

/** One trophy at most, fixed chances approved by the operator. */
final class TrophyRules {
    record Trophy(String itemId,int chance) {
        boolean drops(int roll){return roll>=0 && roll<chance;}
    }
    static final Trophy INFECTED=new Trophy("infected_tissue",20);
    static final Trophy STALKER=new Trophy("stalker_claw",50);
    static Trophy mutant(EliteRules.Mutant role){
        if(role==null)return null;
        return switch(role){
            case CRAWLER->new Trophy("crawler_tendon",20);
            case BLISTER->new Trophy("blister_gland",30);
            case ROTTEN->new Trophy("rotten_growth",30);
            case SPLIT->new Trophy("split_bone_spur",40);
            case SPITTER->new Trophy("spitter_acid_sac",40);
            case BRUTE->new Trophy("brute_bone_plate",50);
            case MUTANT_BRUTE->new Trophy("mutant_muscle",50);
        };
    }
    private TrophyRules(){}
}

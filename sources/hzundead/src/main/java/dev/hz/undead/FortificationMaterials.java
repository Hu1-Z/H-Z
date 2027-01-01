package dev.hz.undead;

/** Persistent purchase provenance, separate from HP and appearance. */
final class FortificationMaterials {
    static final String[] IDS={"construction_planks","construction_stone","brick_pack","concrete_mix","rebar_section"};
    static int tiers(int tier){return tier<0?0:(1<<(Math.min(tier,4)+1))-1;}
    static int paid(int stored,int tier){return stored<0?tiers(tier):stored&tiers(tier);}
    static int modern(int mask,int paid){return mask&paid&31;}
    static int after(int mask,int priorTier,int nextTier,boolean add){
        return (mask&tiers(priorTier))|(add?1<<nextTier:0);
    }
    private FortificationMaterials(){}
}

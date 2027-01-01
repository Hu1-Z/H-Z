package dev.hz.items;

import java.util.List;

/** Stable registry identifiers; gameplay loot values are owned by the consuming mods. */
final class ItemCatalog {
    enum Category { BUILD, HOUSEHOLD, MECHANICAL, ELECTRONIC, VALUABLE, TROPHY, MONEY }
    record Entry(String id, Category category) {}
    static final List<Entry> ENTRIES=List.of(
        new Entry("construction_planks",Category.BUILD),
        new Entry("construction_stone",Category.BUILD),
        new Entry("brick_pack",Category.BUILD),
        new Entry("concrete_mix",Category.BUILD),
        new Entry("rebar_section",Category.BUILD),
        new Entry("cloth",Category.HOUSEHOLD),
        new Entry("electrical_tape",Category.HOUSEHOLD),
        new Entry("plastic_parts",Category.HOUSEHOLD),
        new Entry("empty_can",Category.HOUSEHOLD),
        new Entry("rubber_scrap",Category.HOUSEHOLD),
        new Entry("rope",Category.HOUSEHOLD),
        new Entry("scrap_metal",Category.MECHANICAL),
        new Entry("nuts_bolts",Category.MECHANICAL),
        new Entry("spare_parts",Category.MECHANICAL),
        new Entry("wires",Category.ELECTRONIC),
        new Entry("batteries",Category.ELECTRONIC),
        new Entry("circuit_board",Category.ELECTRONIC),
        new Entry("fuse",Category.ELECTRONIC),
        new Entry("processor",Category.ELECTRONIC),
        new Entry("wristwatch",Category.VALUABLE),
        new Entry("jewelry",Category.VALUABLE),
        new Entry("data_drive",Category.VALUABLE),
        new Entry("classified_documents",Category.VALUABLE),
        new Entry("infected_tissue",Category.TROPHY),
        new Entry("crawler_tendon",Category.TROPHY),
        new Entry("blister_gland",Category.TROPHY),
        new Entry("rotten_growth",Category.TROPHY),
        new Entry("split_bone_spur",Category.TROPHY),
        new Entry("spitter_acid_sac",Category.TROPHY),
        new Entry("brute_bone_plate",Category.TROPHY),
        new Entry("mutant_muscle",Category.TROPHY),
        new Entry("stalker_claw",Category.TROPHY),
        new Entry("money_1",Category.MONEY),
        new Entry("money_10",Category.MONEY),
        new Entry("money_100",Category.MONEY),
        new Entry("money_500",Category.MONEY),
        new Entry("money_1000",Category.MONEY),
        new Entry("money_hzb",Category.MONEY)
    );
    private ItemCatalog(){}
}

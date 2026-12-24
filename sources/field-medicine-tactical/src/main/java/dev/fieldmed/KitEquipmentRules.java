package dev.fieldmed;

/** Pure equipment category rules; no game classes required by unit tests. */
final class KitEquipmentRules {
    private KitEquipmentRules() {}
    static boolean acceptsChestGroup(int group) { return group != 3; }
}

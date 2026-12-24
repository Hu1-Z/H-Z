package dev.hz.undead;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

/** Real SavedData NBT round trip without loading a world. No registry-backed fields. */
public final class PopulationPersistenceTest {
    public static void main(String[] args) {
        var city = new PopulationData.Profile(new PopulationData.Key(-1, 2, "city"), Preset.CITY, 14);
        var ledger = new PopulationData();
        var stalker = new UUID(0, 5);
        if (!ledger.admit(stalker, city, 100, 5) || !ledger.admit(new UUID(0, 3), city, 200, 3))
            throw new AssertionError("eligible natural residents");
        ledger.adoptExternal(new UUID(0, 1), city, 300, 1, true);
        var restored = PopulationData.load(ledger.save(new CompoundTag(), null), null);
        var cell = restored.getCell(city, 400);
        if (cell.population != 9 || cell.credits != 600 || cell.externalSpawned != 1
                || cell.naturalSpawns != 2 || !restored.canSpawn(city, 400, 5))
            throw new AssertionError("mixed population after reload");
        if (!restored.admit(stalker, city, 400, 5) || cell.population != 9 || cell.credits != 500)
            throw new AssertionError("duplicate after reload or reserve clamp");
        if (!restored.admit(new UUID(1, 5), city, 400, 5) || cell.population != 14
                || restored.canSpawn(city, 600, 1)) throw new AssertionError("cap exceeded");
        System.out.println("Population NBT round-trip, idempotence and cap passed");
    }
}

package com.tacz.guns.init;

import com.mojang.serialization.MapCodec;
import com.tacz.guns.loot.LootTableInjectorModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

public class ModLootModifiers {
   public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS = DeferredRegister.create(
      Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "tacz"
   );
   public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<LootTableInjectorModifier>> LOOT_TABLE_INJECTOR = LOOT_MODIFIER_SERIALIZERS.register(
      "loot_table_injector", () -> LootTableInjectorModifier.CODEC
   );
}

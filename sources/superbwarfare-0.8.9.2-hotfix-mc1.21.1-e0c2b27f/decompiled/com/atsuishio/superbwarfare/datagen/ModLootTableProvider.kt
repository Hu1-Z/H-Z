package com.atsuishio.superbwarfare.datagen

import java.util.LinkedHashSet
import java.util.concurrent.CompletableFuture
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.data.PackOutput
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.data.loot.LootTableProvider.SubProviderEntry
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets

public object ModLootTableProvider {
   public fun create(output: PackOutput, registries: CompletableFuture<Provider>): LootTableProvider {
      return LootTableProvider(output, LinkedHashSet(), CollectionsKt.listOf(arrayOf(SubProviderEntry({ provider: Provider ->
         ModBlockLootProvider(provider) as LootTableSubProvider
      }, LootContextParamSets.BLOCK), SubProviderEntry({ var0: Provider ->
         ModCustomLootProvider() as LootTableSubProvider
      }, LootContextParamSets.CHEST), SubProviderEntry({ registries: Provider ->
         ModEntityLootProvider(registries) as LootTableSubProvider
      }, LootContextParamSets.ENTITY))), registries)
   }
}

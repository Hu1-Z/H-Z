package com.atsuishio.superbwarfare.datagen

import java.util.concurrent.CompletableFuture
import net.minecraft.data.DataGenerator
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.neoforged.neoforge.data.event.GatherDataEvent

@EventBusSubscriber(modid = "superbwarfare")
public object DataGenerators {
   @SubscribeEvent
   public fun gatherData(event: GatherDataEvent) {
      val generator: DataGenerator = event.getGenerator()
      val packOutput: PackOutput = generator.getPackOutput()
      val lookupProvider: CompletableFuture = event.getLookupProvider()
      val existingFileHelper: ExistingFileHelper = event.getExistingFileHelper()
      var var10001: Boolean = event.includeServer()
      val var10002: ModLootTableProvider = ModLootTableProvider.INSTANCE
      generator.addProvider(var10001, var10002.create(packOutput, lookupProvider) as DataProvider)
      generator.addProvider(event.includeServer(), ModRecipeProvider(packOutput, lookupProvider) as DataProvider)
      var10001 = event.includeClient()
      generator.addProvider(var10001, ModBlockStateProvider(packOutput, existingFileHelper) as DataProvider)
      generator.addProvider(event.includeClient(), ModItemModelProvider(packOutput, existingFileHelper) as DataProvider)
      val tagProvider: ModBlockTagProvider = generator.addProvider(
         event.includeServer(), ModBlockTagProvider(packOutput, lookupProvider, existingFileHelper) as DataProvider
      ) as ModBlockTagProvider
      var10001 = event.includeServer()
      val var10006: CompletableFuture = tagProvider.contentsGetter()
      generator.addProvider(var10001, ModItemTagProvider(packOutput, lookupProvider, var10006, existingFileHelper) as DataProvider)
      generator.addProvider(event.includeServer(), ModEntityTypeTagProvider(packOutput, lookupProvider, existingFileHelper) as DataProvider)
      generator.addProvider(event.includeServer(), ModDamageTypeTagProvider(packOutput, lookupProvider, existingFileHelper) as DataProvider)
      generator.addProvider(event.includeServer(), ModAdvancementProvider(packOutput, lookupProvider, existingFileHelper))
      generator.addProvider(event.includeServer(), ModPerkTagProvider(packOutput, lookupProvider, existingFileHelper) as DataProvider)
      generator.addProvider(event.includeServer(), ModWreckageLootProvider(packOutput, existingFileHelper))
   }
}

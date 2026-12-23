package com.yuushya.neoforge;

import com.yuushya.Yuushya;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack.Position;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@Mod("yuushya")
public class YuushyaNeoForge {
   public YuushyaNeoForge(IEventBus modBus) {
      Yuushya.init();
      modBus.addListener(this::packSetup);
   }

   public void packSetup(AddPackFindersEvent event) {
      event.addPackFinders(
         ResourceLocation.fromNamespaceAndPath("yuushya", "resourcepacks/fusion_combine"),
         PackType.CLIENT_RESOURCES,
         Component.translatable("pack.yuushya_fusion_combine.name"),
         PackSource.BUILT_IN,
         false,
         Position.TOP
      );
      event.addPackFinders(
         ResourceLocation.fromNamespaceAndPath("yuushya", "resourcepacks/mcpatcher_feature"),
         PackType.CLIENT_RESOURCES,
         Component.translatable("pack.yuushya_mcpatcher_feature.name"),
         PackSource.BUILT_IN,
         false,
         Position.TOP
      );
      event.addPackFinders(
         ResourceLocation.fromNamespaceAndPath("yuushya", "resourcepacks/ctm_support"),
         PackType.CLIENT_RESOURCES,
         Component.translatable("pack.yuushya_ctm_support.name"),
         PackSource.BUILT_IN,
         false,
         Position.TOP
      );
   }
}

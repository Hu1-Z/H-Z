package com.raiiiden.packengine.neoforge;

import com.raiiiden.packengine.PackEngine;
import com.raiiiden.packengine.common.init.PackEngineItems;
import com.raiiiden.packengine.network.MeleeAttackPayload;
import com.raiiiden.packengine.network.PackEnginePayload;
import com.raiiiden.packengine.platform.PackEngineEvents;
import com.raiiiden.packengine.platform.Platform;
import com.raiiiden.packengine.runtime.MeleeAttacks;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod("packengine")
public final class PackEngineNeoForge {
   public PackEngineNeoForge(IEventBus modBus, Dist dist) {
      Platform.install(new NeoForgePlatform());
      PackEngine.init();
      modBus.addListener(EventPriority.HIGHEST, event -> PackEngine.ensurePacksLoaded());
      modBus.addListener(PackEngineNeoForge::registerContent);
      modBus.addListener(event -> {
         if (event.getPackType() == PackType.SERVER_DATA) {
            event.addRepositorySource(consumer -> PackEngine.dataPacks().forEach(consumer));
         }
      });
      modBus.addListener(event -> PackEngineItems.armorForTab(event.getTabKey().location()).forEach(event::accept));
      modBus.addListener(PackEngineNeoForge::registerPayloads);
      IEventBus bus = NeoForge.EVENT_BUS;
      bus.addListener(event -> PackEngineEvents.playerLogout(event.getEntity().getUUID()));
      bus.addListener(event -> PackEngineEvents.playerClone(event.getEntity().getUUID(), event.getOriginal().getUUID()));
      bus.addListener(event -> PackEngineEvents.playerRespawn(event.getEntity().getUUID()));
      if (dist.isClient()) {
         PackEngineNeoForgeClient.init(modBus);
      }
   }

   private static void registerContent(RegisterEvent event) {
      event.register(Registries.ITEM, helper -> {
         PackEngine.ensurePacksLoaded();
         PackEngineItems.registerAll(helper::register);
      });
      event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(PackEngineItems.TAB_ID, PackEngineItems.buildTab(CreativeModeTab.builder())));
   }

   private static void registerPayloads(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("4");

      for (PackEnginePayload.Kind<?> kind : PackEnginePayload.KINDS) {
         register(registrar, kind);
      }

      registrar.playToServer(MeleeAttackPayload.TYPE, MeleeAttackPayload.CODEC, (payload, context) -> {
         if (context.player() instanceof ServerPlayer player) {
            MeleeAttacks.handle(player, payload.action());
         }
      });
   }

   private static <T> void register(PayloadRegistrar registrar, PackEnginePayload.Kind<T> kind) {
      registrar.playToClient(kind.type(), kind.codec(), (payload, context) -> kind.handle(payload));
   }
}

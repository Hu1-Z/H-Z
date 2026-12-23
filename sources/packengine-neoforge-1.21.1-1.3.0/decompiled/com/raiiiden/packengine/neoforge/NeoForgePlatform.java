package com.raiiiden.packengine.neoforge;

import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.network.MeleeAttackPayload;
import com.raiiiden.packengine.network.PackEnginePayload;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import com.raiiiden.packengine.platform.Platform;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforgespi.language.IModFileInfo;

public final class NeoForgePlatform implements Platform {
   @Override
   public boolean isModLoaded(String modId) {
      return ModList.get().isLoaded(modId);
   }

   @Override
   public boolean isClient() {
      return FMLEnvironment.dist.isClient();
   }

   @Override
   public Path gameDir() {
      return FMLPaths.GAMEDIR.get();
   }

   @Override
   public List<Path> modAssetRoots() {
      List<Path> roots = new ArrayList<>();

      for (IModFileInfo info : ModList.get().getModFiles()) {
         try {
            Path assets = info.getFile().findResource(new String[]{"assets"});
            if (Files.isDirectory(assets)) {
               roots.add(assets);
            }
         } catch (Exception e) {
            System.err.println("[PackEngine] Error scanning mod file " + info.getFile().getFileName() + ": " + e.getMessage());
         }
      }

      return roots;
   }

   @Override
   public PackEngineItem createItem(ItemDefinition definition) {
      return new PackEngineItem(definition);
   }

   @Override
   public PackEngineArmorItem createArmorItem(ArmorDefinition definition) {
      return new NeoForgePackEngineArmorItem(definition);
   }

   @Override
   public void sendToTrackingAndSelf(Entity entity, Object message) {
      PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, PackEnginePayload.wrap(message), new CustomPacketPayload[0]);
   }

   @Override
   public void sendToTracking(Entity entity, Object message) {
      PacketDistributor.sendToPlayersTrackingEntity(entity, PackEnginePayload.wrap(message), new CustomPacketPayload[0]);
   }

   @Override
   public void sendToPlayer(ServerPlayer player, Object message) {
      PacketDistributor.sendToPlayer(player, PackEnginePayload.wrap(message), new CustomPacketPayload[0]);
   }

   @Override
   public void sendMeleeAttack(int action) {
      PacketDistributor.sendToServer(new MeleeAttackPayload(action), new CustomPacketPayload[0]);
   }
}

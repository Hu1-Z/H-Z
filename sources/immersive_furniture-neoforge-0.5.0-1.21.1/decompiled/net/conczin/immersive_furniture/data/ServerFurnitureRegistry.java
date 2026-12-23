package net.conczin.immersive_furniture.data;

import java.util.HashMap;
import java.util.Map;
import net.conczin.immersive_furniture.config.Config;
import net.conczin.immersive_furniture.network.Network;
import net.conczin.immersive_furniture.network.s2c.FurnitureRegistryMessage;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public class ServerFurnitureRegistry {
   public static ServerFurnitureRegistry.FurnitureRegistrySavedData getData(ServerLevel level) {
      return (ServerFurnitureRegistry.FurnitureRegistrySavedData)level.getServer()
         .overworld()
         .getDataStorage()
         .computeIfAbsent(
            new Factory(ServerFurnitureRegistry.FurnitureRegistrySavedData::new, ServerFurnitureRegistry.FurnitureRegistrySavedData::new, null),
            "immersive_furniture"
         );
   }

   public static void increase(ServerLevel level, FurnitureData data) {
      String hash = data.getHash();
      ServerFurnitureRegistry.FurnitureRegistrySavedData registry = getData(level);
      registry.usageCount.put(hash, registry.usageCount.getOrDefault(hash, 0) + 1);
      registry.setDirty();
   }

   public static int registerIdentifier(ServerLevel level, FurnitureData data, int from, int to) {
      String hash = data.getHash();
      ServerFurnitureRegistry.FurnitureRegistrySavedData saveData = getData(level);
      if (saveData.registry.hashToIdentifier.containsKey(hash)) {
         int identifier = saveData.registry.hashToIdentifier.get(hash);
         return identifier >= from && identifier <= to ? identifier : -1;
      }

      int count = saveData.usageCount.getOrDefault(hash, 0);
      if (count < Config.getInstance().lowMemoryModeThreshold) {
         return -1;
      }

      for (int identifier = from; identifier <= to; identifier++) {
         if (!saveData.registry.identifierToHash.containsKey(identifier)) {
            saveData.registry.hashToIdentifier.put(hash, identifier);
            saveData.registry.identifierToHash.put(identifier, hash);
            saveData.setDirty();
            FurnitureRegistryMessage message = new FurnitureRegistryMessage(Map.of(identifier, hash));

            for (ServerPlayer player : level.players()) {
               Network.sendToPlayer(message, player);
            }

            return identifier;
         }
      }

      return -1;
   }

   public static void syncWithPlayer(ServerPlayer player) {
      int chunkSize = 128;
      ServerFurnitureRegistry.FurnitureRegistrySavedData savedData = getData(player.serverLevel());
      Map<Integer, String> subMap = new HashMap<>();

      for (String hash : savedData.registry.hashToIdentifier.keySet()) {
         int identifier = savedData.registry.hashToIdentifier.get(hash);
         subMap.put(identifier, hash);
         if (subMap.size() >= chunkSize) {
            FurnitureRegistryMessage message = new FurnitureRegistryMessage(subMap);
            Network.sendToPlayer(message, player);
            subMap = new HashMap<>();
         }
      }

      if (!subMap.isEmpty()) {
         FurnitureRegistryMessage message = new FurnitureRegistryMessage(subMap);
         Network.sendToPlayer(message, player);
      }
   }

   public static class FurnitureRegistrySavedData extends SavedData {
      final Map<String, Integer> usageCount = new HashMap<>();
      final FurnitureRegistry registry = FurnitureRegistry.INSTANCE;

      public FurnitureRegistrySavedData() {
      }

      public FurnitureRegistrySavedData(CompoundTag nbt, Provider provider) {
         CompoundTag usageCountTag = nbt.getCompound("usageCount");
         usageCountTag.getAllKeys().forEach(key -> this.usageCount.put(key, usageCountTag.getInt(key)));
         CompoundTag hashToIdentifierTag = nbt.getCompound("hashToIdentifier");
         hashToIdentifierTag.getAllKeys().forEach(key -> {
            this.registry.hashToIdentifier.put(key, hashToIdentifierTag.getInt(key));
            this.registry.identifierToHash.put(hashToIdentifierTag.getInt(key), key);
         });
      }

      public CompoundTag save(CompoundTag nbt, Provider provider) {
         CompoundTag usageCountTag = new CompoundTag();
         this.usageCount.forEach(usageCountTag::putInt);
         nbt.put("usageCount", usageCountTag);
         CompoundTag hashToIdentifierTag = new CompoundTag();
         this.registry.hashToIdentifier.forEach(hashToIdentifierTag::putInt);
         nbt.put("hashToIdentifier", hashToIdentifierTag);
         return nbt;
      }
   }
}

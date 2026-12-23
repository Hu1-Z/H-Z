package net.geforcemods.securitycraft.misc;

import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public class SaltData extends SavedData {
   private static final Object DUMMY = new Object();
   private static SaltData instance;
   private final Map<UUID, byte[]> saltMap = new ConcurrentHashMap<>();
   private final Map<UUID, Object> saltKeysInUse = new ConcurrentHashMap<>();

   private SaltData() {
   }

   public static void refreshLevel(ServerLevel level) {
      instance = (SaltData)level.getDataStorage().computeIfAbsent(new Factory(SaltData::new, SaltData::load), "securitycraft-salts");
   }

   public static void invalidate() {
      instance = null;
   }

   public static boolean containsKey(UUID saltKey) {
      return saltKey == null ? false : instance.saltMap.containsKey(saltKey);
   }

   public static void setKeyInUse(UUID saltKey) {
      if (saltKey != null) {
         instance.saltKeysInUse.put(saltKey, DUMMY);
      }
   }

   public static boolean isKeyInUse(UUID saltKey) {
      return saltKey == null ? false : instance.saltKeysInUse.containsKey(saltKey);
   }

   public static byte[] getSalt(UUID saltKey) {
      if (saltKey == null) {
         return null;
      }

      byte[] salt = instance.saltMap.get(saltKey);
      return salt != null && salt.length != 0 ? salt : null;
   }

   public static UUID putSalt(byte[] salt) {
      UUID saltKey = UUID.randomUUID();
      instance.saltMap.put(saltKey, salt);
      setKeyInUse(saltKey);
      instance.setDirty();
      return saltKey;
   }

   public static void removeSalt(UUID saltKey) {
      if (saltKey != null) {
         instance.saltMap.remove(saltKey);
         instance.saltKeysInUse.remove(saltKey);
         instance.setDirty();
      }
   }

   public static UUID copySaltToNewKey(UUID oldKey) {
      return oldKey != null ? putSalt(getSalt(oldKey)) : null;
   }

   public static SaltData load(CompoundTag tag, Provider lookupProvider) {
      SaltData saltData = new SaltData();
      ListTag listtag = tag.getList("Salts", 10);

      for (int i = 0; i < listtag.size(); i++) {
         CompoundTag saltTag = listtag.getCompound(i);
         UUID uuid;
         if (saltTag.contains("key", 8)) {
            uuid = UUID.fromString(saltTag.getString("key"));
         } else {
            uuid = saltTag.getUUID("key");
         }

         saltData.saltMap.put(uuid, saltTag.getByteArray("salt"));
      }

      return saltData;
   }

   public CompoundTag save(CompoundTag tag, Provider lookupProvider) {
      ListTag saltTable = new ListTag();

      for (Entry<UUID, byte[]> saltEntry : this.saltMap.entrySet()) {
         CompoundTag saltTag = new CompoundTag();
         saltTag.putUUID("key", saltEntry.getKey());
         saltTag.putByteArray("salt", saltEntry.getValue());
         saltTable.add(saltTag);
      }

      tag.put("Salts", saltTable);
      return tag;
   }
}

package bincnpc.gun.common.persistence;

import bincnpc.gun.CNPCGun;
import bincnpc.gun.common.combat.CombatService;
import bincnpc.gun.compat.cnpcplus.ExternalStoreBridge;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import noppes.npcs.entity.EntityNPCInterface;

public final class GunPersistence {
   public static final String KEY = "CNPCGunData";
   private static final String SOURCE_KEY = "CNPCGunSource";
   private static final ExternalStoreBridge STORE = new ExternalStoreBridge();

   private GunPersistence() {
   }

   public static void init() {
   }

   private static void requireData(EntityNPCInterface npc, CompoundTag tag) {
      if (npc == null || tag == null) {
         throw new IllegalArgumentException("NPC persistence requires an NPC and an NBT compound");
      }
   }

   public static void load(EntityNPCInterface npc, CompoundTag tag) {
      requireData(npc, tag);
      if (!npc.level().isClientSide) {
         STORE.load(npc, tag);
         if (tag.contains("CNPCGunData", 10)) {
            CombatService.data(npc).read(tag.getCompound("CNPCGunData"), npc.registryAccess());
         }
      }
   }

   public static void save(EntityNPCInterface npc, CompoundTag tag) {
      requireData(npc, tag);
      if (npc.level().isClientSide) {
         tag.putUUID("CNPCGunSource", npc.getUUID());
      } else {
         tag.put("CNPCGunData", CombatService.data(npc).write(npc.registryAccess()));
         STORE.save(npc, tag);
      }
   }

   public static void memoryWrite(EntityNPCInterface npc, CompoundTag tag) {
      if (tag != null) {
         requireData(npc, tag);
         tag.put("CNPCGunData", CombatService.data(npc).write(npc.registryAccess()));
         STORE.retainFailure(npc, tag);
      }
   }

   public static void memoryRead(EntityNPCInterface npc, CompoundTag tag) {
      if (tag != null) {
         load(npc, tag);
      }
   }

   public static boolean portable(CompoundTag tag) {
      if (tag == null) {
         return false;
      }

      if (tag.hasUUID("CNPCGunSource")) {
         MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
         boolean restored = false;
         if (server != null && server.isSameThread()) {
            for (ServerLevel level : server.getAllLevels()) {
               if (level.getEntity(tag.getUUID("CNPCGunSource")) instanceof EntityNPCInterface npc && !npc.isRemoved()) {
                  memoryWrite(npc, tag);
                  restored = true;
                  break;
               }
            }
         }

         if (!restored) {
            CNPCGun.LOGGER.warn("CNPC Gun clone source {} is unavailable; source reference retained", tag.getUUID("CNPCGunSource"));
            return false;
         }
      }

      if (!STORE.portable(tag)) {
         return false;
      }

      tag.remove("CNPCGunSource");
      return true;
   }
}

package top.cnpcplus.api;

import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcplus.persist.NpcDataExternalStore;

public final class NbtSeparationApi {
   private final NpcDataExternalStore store;

   private NbtSeparationApi(NpcDataExternalStore store) {
      this.store = store;
   }

   public static NbtSeparationApi register(ResourceLocation id, String... keys) {
      return new NbtSeparationApi(NpcDataExternalStore.registerAddon(id, Set.of(keys)));
   }

   public boolean prepareLoad(EntityNPCInterface npc, CompoundTag tag) {
      return this.store.prepareEarlyLoad(npc, tag);
   }

   public void saveNpc(EntityNPCInterface npc, CompoundTag tag) {
      MinecraftServer server = npc == null ? null : npc.getServer();
      if (server != null && !server.isSameThread()) {
         throw new IllegalStateException("NBT separation save requires the logical server thread");
      }

      this.store.saveNpc(npc, tag);
   }

   public boolean makePortable(CompoundTag tag) {
      MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
      return server != null && server.isSameThread() && this.store.makePortable(tag);
   }
}

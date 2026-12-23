package bincnpc.gun.compat.cnpcplus;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.CustomNpcs;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcplus.api.NbtSeparationApi;

public final class ExternalStoreBridge {
   private final NbtSeparationApi store = NbtSeparationApi.register(ResourceLocation.fromNamespaceAndPath("cnpcgun", "combat"), new String[]{"CNPCGunData"});
   private final Map<EntityNPCInterface, CompoundTag> unresolved = Collections.synchronizedMap(new WeakHashMap<>());

   public void load(EntityNPCInterface npc, CompoundTag tag) {
      this.unresolved.remove(npc);
      boolean currentReference = tag.contains("CNPCPlusAddon:cnpcgun:combat:Id");
      if (currentReference) {
         this.store.prepareLoad(npc, tag);
      }

      boolean imported = LegacyGunStore.materialize(tag, CustomNpcs.getLevelSaveDirectory());
      if (imported && !currentReference) {
         this.store.prepareLoad(npc, tag);
      }

      if (!imported || tag.contains("CNPCPlusAddon:cnpcgun:combat:Id") && !tag.contains("CNPCGunData", 10)) {
         CompoundTag references = new CompoundTag();

         for (String key : List.of("CNPCGunStoreId", "CNPCGunStoreState", "CNPCPlusAddon:cnpcgun:combat:Id", "CNPCPlusAddon:cnpcgun:combat:State")) {
            if (tag.contains(key)) {
               references.put(key, tag.get(key).copy());
            }
         }

         this.unresolved.put(npc, references);
      }
   }

   public boolean retainFailure(EntityNPCInterface npc, CompoundTag tag) {
      CompoundTag references = this.unresolved.get(npc);
      if (references == null) {
         return false;
      }

      tag.remove("CNPCGunData");
      tag.merge(references);
      return true;
   }

   public void save(EntityNPCInterface npc, CompoundTag tag) {
      if (!this.retainFailure(npc, tag)) {
         this.store.saveNpc(npc, tag);
      }
   }

   public boolean portable(CompoundTag tag) {
      return this.store.makePortable(tag) && LegacyGunStore.materialize(tag, CustomNpcs.getLevelSaveDirectory());
   }
}

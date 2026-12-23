package com.mrcrayfish.framework.entity.sync;

import com.mrcrayfish.framework.api.sync.SyncedClassKey;
import com.mrcrayfish.framework.api.sync.SyncedDataKey;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public class DataHolder {
   Map<SyncedDataKey<?, ?>, DataEntry<?, ?>> dataMap = new HashMap<>();
   private Entity entity;
   private boolean pendingSync;

   public DataHolder setup(Entity entity) {
      if (this.entity == null) {
         this.entity = entity;
      }

      return this;
   }

   <E extends Entity, T> boolean set(SyncedDataKey<?, ?> key, T value) {
      DataEntry<E, T> entry = (DataEntry<E, T>)this.dataMap.computeIfAbsent(key, key2 -> new DataEntry<>(this, (SyncedDataKey<?, ?>)key2));
      if (!entry.getValue().equals(value)) {
         entry.setValue(value);
         return true;
      } else {
         return false;
      }
   }

   @Nullable
   <E extends Entity, T> T get(SyncedDataKey<E, T> key) {
      return (T)this.dataMap.computeIfAbsent(key, key2 -> new DataEntry<>(this, (SyncedDataKey<?, ?>)key2)).getValue();
   }

   boolean markForSync() {
      if (SyncedEntityData.instance().markForSync(this.entity)) {
         this.pendingSync = true;
         return true;
      } else {
         return false;
      }
   }

   boolean isPendingSync() {
      return this.pendingSync;
   }

   void clearSync() {
      this.pendingSync = false;
      this.dataMap.forEach((key, entry) -> entry.clearSync());
   }

   List<DataEntry<?, ?>> gatherPendingSyncDataEntries() {
      return this.dataMap.values().stream().filter(DataEntry::isPendingSync).filter(entry -> entry.getKey().syncMode().willSync()).collect(Collectors.toList());
   }

   List<DataEntry<?, ?>> gatherAllTrackingDataEntries() {
      return this.dataMap.values().stream().filter(entry -> entry.getKey().syncMode().willSync()).collect(Collectors.toList());
   }

   public ListTag serialize(Provider provider) {
      ListTag list = new ListTag();
      this.dataMap.forEach((key, entry) -> {
         if (key.save()) {
            CompoundTag keyTag = new CompoundTag();
            keyTag.putString("ClassKey", key.classKey().id().toString());
            keyTag.putString("DataKey", key.id().toString());
            Optional.ofNullable(entry.writeValue(provider)).ifPresent(tag -> keyTag.put("Value", tag));
            list.add(keyTag);
         }
      });
      return list;
   }

   public void deserialize(ListTag listTag, Provider provider) {
      this.dataMap.clear();
      listTag.forEach(entryTag -> {
         CompoundTag keyTag = (CompoundTag)entryTag;
         ResourceLocation classKey = ResourceLocation.tryParse(keyTag.getString("ClassKey"));
         ResourceLocation dataKey = ResourceLocation.tryParse(keyTag.getString("DataKey"));
         Tag value = keyTag.get("Value");
         SyncedClassKey<?> syncedClassKey = SyncedEntityData.instance().getClassKey(classKey);
         if (syncedClassKey != null) {
            Map<ResourceLocation, SyncedDataKey<?, ?>> keys = SyncedEntityData.instance().getDataKeys(syncedClassKey);
            if (keys != null) {
               SyncedDataKey<?, ?> syncedDataKey = keys.get(dataKey);
               if (syncedDataKey != null && syncedDataKey.save()) {
                  DataEntry<?, ?> entry = new DataEntry<>(this, syncedDataKey);
                  entry.readValue(value, provider);
                  this.dataMap.put(syncedDataKey, entry);
               }
            }
         }
      });
   }
}

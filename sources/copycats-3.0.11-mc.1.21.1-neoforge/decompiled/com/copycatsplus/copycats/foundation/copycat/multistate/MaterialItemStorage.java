package com.copycatsplus.copycats.foundation.copycat.multistate;

import com.copycatsplus.copycats.utility.ItemUtils;
import com.simibubi.create.AllBlocks;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MaterialItemStorage {
   private Map<String, MaterialItemStorage.MaterialItem> storage;

   private MaterialItemStorage(Set<String> properties) {
      this.storage = new ConcurrentHashMap<>(properties.size());

      for (String property : properties) {
         this.storage.put(property, new MaterialItemStorage.MaterialItem(AllBlocks.COPYCAT_BASE.getDefaultState(), ItemStack.EMPTY));
      }
   }

   public static MaterialItemStorage create(Set<String> properties) {
      return new MaterialItemStorage(properties);
   }

   public void storeMaterialItem(String property, MaterialItemStorage.MaterialItem materialItem) {
      this.storage.put(property, materialItem);
   }

   public MaterialItemStorage.MaterialItem getMaterialItem(String property) {
      return this.storage.computeIfAbsent(property, key -> new MaterialItemStorage.MaterialItem(AllBlocks.COPYCAT_BASE.getDefaultState(), ItemStack.EMPTY));
   }

   public Set<String> getAllProperties() {
      return this.storage.keySet();
   }

   public Set<BlockState> getAllMaterials() {
      return this.storage.values().stream().map(MaterialItemStorage.MaterialItem::material).collect(Collectors.toSet());
   }

   public Set<MaterialItemStorage.MaterialItem> getAllMaterialItems() {
      return new HashSet<>(this.storage.values());
   }

   public List<ItemStack> getAllConsumedItems() {
      return this.storage.values().stream().map(MaterialItemStorage.MaterialItem::consumedItem).filter(stack -> !stack.isEmpty()).collect(Collectors.toList());
   }

   public Map<String, BlockState> getMaterialMap() {
      return this.storage.entrySet().stream().collect(Collectors.toMap(Entry::getKey, s -> s.getValue().material));
   }

   public boolean hasCustomMaterial(String property) {
      return this.getMaterialItem(property).hasCustomMaterial();
   }

   public void remapStorage(Function<String, String> keyMapper) {
      Map<String, MaterialItemStorage.MaterialItem> newStorage = new ConcurrentHashMap<>();
      this.storage.forEach((key, materialItem) -> newStorage.put(keyMapper.apply(key), materialItem));
      this.storage = newStorage;
   }

   public CompoundTag serialize(Provider registries) {
      CompoundTag root = new CompoundTag();
      this.storage.forEach((key, materialItem) -> root.put(key, materialItem.serialize(registries)));
      return root;
   }

   public CompoundTag serializeSafe(Provider registries) {
      CompoundTag root = new CompoundTag();
      this.storage.forEach((key, materialItem) -> root.put(key, materialItem.serializeSafe(registries)));
      return root;
   }

   public boolean deserialize(CompoundTag tag, Provider registries) {
      AtomicBoolean anyUpdated = new AtomicBoolean(false);
      tag.getAllKeys().forEach(key -> {
         MaterialItemStorage.MaterialItem newVersion = MaterialItemStorage.MaterialItem.deserialize(tag.getCompound(key), registries);
         MaterialItemStorage.MaterialItem oldVersion = this.storage.put(key, newVersion);
         if (oldVersion != null && (newVersion.material() != oldVersion.material() || newVersion.enableCT() != oldVersion.enableCT()) && !anyUpdated.get()) {
            anyUpdated.set(true);
         }
      });
      return anyUpdated.get();
   }

   public void clear() {
      this.storage.clear();
   }

   public static class MaterialItem {
      private BlockState material;
      private ItemStack consumedItem;
      private boolean enableCT;

      public MaterialItem(BlockState material, ItemStack consumedItem) {
         this(material, consumedItem, true);
      }

      public MaterialItem(BlockState material, ItemStack consumedItem, boolean enableCT) {
         this.material = material;
         this.consumedItem = consumedItem;
         this.enableCT = enableCT;
      }

      public CompoundTag serialize(Provider registries) {
         CompoundTag root = new CompoundTag();
         root.put("material", NbtUtils.writeBlockState(this.material));
         root.put("consumedItem", ItemUtils.serializeNBT(this.consumedItem, registries));
         root.putBoolean("enableCT", this.enableCT);
         return root;
      }

      public CompoundTag serializeSafe(Provider registries) {
         CompoundTag root = new CompoundTag();
         root.put("material", NbtUtils.writeBlockState(this.material));
         ItemStack stackWithoutComponents = new ItemStack(this.consumedItem.getItemHolder(), this.consumedItem.getCount(), DataComponentPatch.EMPTY);
         root.put("consumedItem", ItemUtils.serializeNBT(stackWithoutComponents, registries));
         root.putBoolean("enableCT", this.enableCT);
         return root;
      }

      public static MaterialItemStorage.MaterialItem deserialize(CompoundTag tag, Provider registries) {
         return new MaterialItemStorage.MaterialItem(
            NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("material")),
            ItemStack.parseOptional(registries, tag.getCompound("consumedItem")),
            !tag.contains("enableCT") || tag.getBoolean("enableCT")
         );
      }

      public BlockState material() {
         return this.material;
      }

      public ItemStack consumedItem() {
         return this.consumedItem;
      }

      public boolean enableCT() {
         return this.enableCT;
      }

      public void setMaterial(BlockState material) {
         this.material = material;
      }

      public void setConsumedItem(ItemStack stack) {
         this.consumedItem = ItemUtils.copyStackWithSize(stack, 1);
      }

      public void setEnableCT(boolean enableCT) {
         this.enableCT = enableCT;
      }

      public boolean hasCustomMaterial() {
         return !this.material.is((Block)AllBlocks.COPYCAT_BASE.get());
      }
   }
}

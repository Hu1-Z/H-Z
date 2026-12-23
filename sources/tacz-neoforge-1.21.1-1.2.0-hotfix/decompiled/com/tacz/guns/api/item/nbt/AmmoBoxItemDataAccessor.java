package com.tacz.guns.api.item.nbt;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.api.item.IGun;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public interface AmmoBoxItemDataAccessor extends IAmmoBox {
   String AMMO_ID_TAG = "AmmoId";
   String AMMO_COUNT_TAG = "AmmoCount";
   String CREATIVE_TAG = "Creative";
   String ALL_TYPE_CREATIVE_TAG = "AllTypeCreative";
   String LEVEL_TAG = "Level";

   @Override
   default ResourceLocation getAmmoId(ItemStack ammoBox) {
      CompoundTag tag = ((CustomData)ammoBox.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return tag.contains("AmmoId", 8) ? ResourceLocation.parse(tag.getString("AmmoId")) : DefaultAssets.EMPTY_AMMO_ID;
   }

   @Override
   default void setAmmoId(ItemStack ammoBox, ResourceLocation ammoId) {
      ammoBox.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putString("AmmoId", ammoId.toString())));
   }

   @Override
   default int getAmmoCount(ItemStack ammoBox) {
      CompoundTag tag = ((CustomData)ammoBox.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      if (this.isAllTypeCreative(ammoBox) || this.isCreative(ammoBox)) {
         return Integer.MAX_VALUE;
      } else {
         return tag.contains("AmmoCount", 3) ? tag.getInt("AmmoCount") : 0;
      }
   }

   @Override
   default void setAmmoCount(ItemStack ammoBox, int count) {
      ammoBox.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
         if (this.isCreative(ammoBox)) {
            tag.putInt("AmmoCount", Integer.MAX_VALUE);
         } else {
            tag.putInt("AmmoCount", count);
         }
      }));
   }

   @Override
   default boolean isAmmoBoxOfGun(ItemStack gun, ItemStack ammoBox) {
      if (!(gun.getItem() instanceof IGun iGun && ammoBox.getItem() instanceof IAmmoBox iAmmoBox)) {
         return false;
      } else {
         if (this.isAllTypeCreative(ammoBox)) {
            return true;
         }

         ResourceLocation ammoId = iAmmoBox.getAmmoId(ammoBox);
         if (ammoId.equals(DefaultAssets.EMPTY_AMMO_ID)) {
            return false;
         }

         ResourceLocation gunId = iGun.getGunId(gun);
         return TimelessAPI.getCommonGunIndex(gunId).map(gunIndex -> gunIndex.getGunData().getAmmoId().equals(ammoId)).orElse(false);
      }
   }

   @Override
   default ItemStack setAmmoLevel(ItemStack ammoBox, int level) {
      ammoBox.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putInt("Level", Math.max(level, 0))));
      return ammoBox;
   }

   @Override
   default int getAmmoLevel(ItemStack ammoBox) {
      CompoundTag tag = ((CustomData)ammoBox.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return tag.contains("Level", 3) ? tag.getInt("Level") : 0;
   }

   @Override
   default boolean isCreative(ItemStack ammoBox) {
      CompoundTag tag = ((CustomData)ammoBox.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return tag.contains("Creative", 1) ? tag.getBoolean("Creative") : false;
   }

   @Override
   default boolean isAllTypeCreative(ItemStack ammoBox) {
      CompoundTag tag = ((CustomData)ammoBox.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return tag.contains("AllTypeCreative", 1) ? tag.getBoolean("AllTypeCreative") : false;
   }

   @Override
   default ItemStack setCreative(ItemStack ammoBox, boolean isAllType) {
      ammoBox.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
         if (isAllType) {
            if (tag.contains("Creative", 1)) {
               tag.remove("Creative");
            }

            tag.putBoolean("AllTypeCreative", true);
         } else {
            if (tag.contains("AllTypeCreative", 1)) {
               tag.remove("AllTypeCreative");
            }

            tag.putBoolean("Creative", true);
         }
      }));
      return ammoBox;
   }
}

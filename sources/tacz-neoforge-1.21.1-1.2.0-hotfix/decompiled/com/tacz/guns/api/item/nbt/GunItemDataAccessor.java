package com.tacz.guns.api.item.nbt;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.client.resource.index.ClientAttachmentVariantIndex;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.BuiltInAttachment;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.NotNull;

public interface GunItemDataAccessor extends IGun {
   String GUN_ID_TAG = "GunId";
   String GUN_FIRE_MODE_TAG = "GunFireMode";
   String GUN_HAS_BULLET_IN_BARREL = "HasBulletInBarrel";
   String GUN_CURRENT_AMMO_COUNT_TAG = "GunCurrentAmmoCount";
   String GUN_ATTACHMENT_BASE = "Attachment";
   String GUN_EXP_TAG = "GunLevelExp";
   String GUN_DUMMY_AMMO = "DummyAmmo";
   String GUN_MAX_DUMMY_AMMO = "MaxDummyAmmo";
   String GUN_ATTACHMENT_LOCK = "AttachmentLock";
   String GUN_DISPLAY_ID_TAG = "GunDisplayId";
   String LASER_COLOR_TAG = "LaserColor";
   String GUN_OVERHEAT_TAG = "HeatAmount";
   String GUN_OVERHEAT_LOCK_TAG = "OverHeated";

   @Override
   default boolean useDummyAmmo(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("DummyAmmo", 3);
   }

   @Override
   default int getDummyAmmoAmount(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return Math.max(0, nbt.getInt("DummyAmmo"));
   }

   @Override
   default void setDummyAmmoAmount(ItemStack gun, int amount) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putInt("DummyAmmo", Math.max(amount, 0))));
   }

   @Override
   default void addDummyAmmoAmount(ItemStack gun, int amount) {
      if (this.useDummyAmmo(gun)) {
         int maxDummyAmmo = Integer.MAX_VALUE;
         if (this.hasMaxDummyAmmo(gun)) {
            maxDummyAmmo = this.getMaxDummyAmmoAmount(gun);
         }

         long updatedAmount = Math.min((long)this.getDummyAmmoAmount(gun) + amount, maxDummyAmmo);
         gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putInt("DummyAmmo", (int)Math.max(updatedAmount, 0L))));
      }
   }

   @Override
   default boolean hasMaxDummyAmmo(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("MaxDummyAmmo", 3);
   }

   @Override
   default int getMaxDummyAmmoAmount(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return Math.max(0, nbt.getInt("MaxDummyAmmo"));
   }

   @Override
   default void setMaxDummyAmmoAmount(ItemStack gun, int amount) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putInt("MaxDummyAmmo", Math.max(amount, 0))));
   }

   @Override
   default boolean hasAttachmentLock(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("AttachmentLock", 1) ? nbt.getBoolean("AttachmentLock") : false;
   }

   @Override
   default void setAttachmentLock(ItemStack gun, boolean lock) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putBoolean("AttachmentLock", lock)));
   }

   @Nonnull
   @Override
   default ResourceLocation getGunId(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      if (nbt.contains("GunId", 8)) {
         ResourceLocation gunId = ResourceLocation.tryParse(nbt.getString("GunId"));
         return Objects.requireNonNullElse(gunId, DefaultAssets.EMPTY_GUN_ID);
      } else {
         return DefaultAssets.EMPTY_GUN_ID;
      }
   }

   @Override
   default void setGunId(ItemStack gun, @Nullable ResourceLocation gunId) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
         if (gunId != null) {
            tag.putString("GunId", gunId.toString());
         }
      }));
   }

   @NotNull
   @Override
   default ResourceLocation getGunDisplayId(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      if (nbt.contains("GunDisplayId", 8)) {
         ResourceLocation gunDisplayId = ResourceLocation.tryParse(nbt.getString("GunDisplayId"));
         return Objects.requireNonNullElse(gunDisplayId, DefaultAssets.DEFAULT_GUN_DISPLAY_ID);
      } else {
         return DefaultAssets.DEFAULT_GUN_DISPLAY_ID;
      }
   }

   @Override
   default void setGunDisplayId(ItemStack gun, ResourceLocation displayId) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
         if (displayId != null) {
            tag.putString("GunDisplayId", displayId.toString());
         }
      }));
   }

   @Override
   default int getLevel(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("GunLevelExp", 3) ? this.getLevel(nbt.getInt("GunLevelExp")) : 0;
   }

   @Override
   default int getExp(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("GunLevelExp", 3) ? nbt.getInt("GunLevelExp") : 0;
   }

   @Override
   default int getExpToNextLevel(ItemStack gun) {
      int exp = this.getExp(gun);
      int level = this.getLevel(exp);
      if (level >= this.getMaxLevel()) {
         return 0;
      }

      int nextLevelExp = this.getExp(level + 1);
      return nextLevelExp - exp;
   }

   @Override
   default int getExpCurrentLevel(ItemStack gun) {
      int exp = this.getExp(gun);
      int level = this.getLevel(exp);
      return level <= 0 ? exp : exp - this.getExp(level - 1);
   }

   @Override
   default FireMode getFireMode(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("GunFireMode", 8) ? FireMode.fromName(nbt.getString("GunFireMode")) : FireMode.UNKNOWN;
   }

   @Override
   default void setFireMode(ItemStack gun, @Nullable FireMode fireMode) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
         if (fireMode != null) {
            tag.putString("GunFireMode", fireMode.name());
         } else {
            tag.putString("GunFireMode", FireMode.UNKNOWN.name());
         }
      }));
   }

   @Override
   default int getCurrentAmmoCount(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("GunCurrentAmmoCount", 3) ? nbt.getInt("GunCurrentAmmoCount") : 0;
   }

   @Override
   default void setCurrentAmmoCount(ItemStack gun, int ammoCount) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putInt("GunCurrentAmmoCount", Math.max(ammoCount, 0))));
   }

   @Override
   default void reduceCurrentAmmoCount(ItemStack gun) {
      if (!this.useInventoryAmmo(gun)) {
         this.setCurrentAmmoCount(gun, this.getCurrentAmmoCount(gun) - 1);
      }
   }

   @Nullable
   @Override
   default CompoundTag getAttachmentTag(ItemStack gun, AttachmentType type) {
      if (!this.allowAttachmentType(gun, type)) {
         return null;
      }

      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      String key = "Attachment" + type.name();
      if (!nbt.contains(key, 10)) {
         return null;
      }

      CompoundTag stack = nbt.getCompound(key);
      if (!stack.contains("components", 10)) {
         return null;
      }

      CompoundTag components = stack.getCompound("components");
      return !components.contains(DataComponents.CUSTOM_DATA.toString()) ? null : components.getCompound(DataComponents.CUSTOM_DATA.toString()).copy();
   }

   @Override
   default void setAttachmentTag(ItemStack gun, AttachmentType type, CompoundTag attachmentTag) {
      if (this.allowAttachmentType(gun, type)) {
         gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
            String key = "Attachment" + type.name();
            if (tag.contains(key, 10)) {
               CompoundTag stack = tag.getCompound(key);
               if (stack.contains("components", 10)) {
                  CompoundTag components = stack.getCompound("components");
                  if (components.contains(DataComponents.CUSTOM_DATA.toString())) {
                     components.put(DataComponents.CUSTOM_DATA.toString(), attachmentTag);
                  }
               }
            }
         }));
      }
   }

   @NotNull
   @Override
   default ItemStack getBuiltinAttachment(ItemStack gun, AttachmentType type) {
      IGun iGun = IGun.getIGunOrNull(gun);
      if (iGun == null) {
         return ItemStack.EMPTY;
      }

      CommonGunIndex index = TimelessAPI.getCommonGunIndex(iGun.getGunId(gun)).orElse(null);
      if (index != null) {
         Map<AttachmentType, BuiltInAttachment> builtin = index.getGunData().getBuiltInAttachments();
         if (builtin.containsKey(type)) {
            ResourceLocation attachmentId = builtin.get(type).getDisplayAttachment();
            if (attachmentId != null) {
               return AttachmentItemBuilder.create().setId(attachmentId).build();
            }
         }
      }

      return ItemStack.EMPTY;
   }

   @Nonnull
   @Override
   default ItemStack getAttachment(Provider provider, ItemStack gun, AttachmentType type) {
      if (!this.allowAttachmentType(gun, type)) {
         return ItemStack.EMPTY;
      }

      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      String key = "Attachment" + type.name();
      return nbt.contains(key, 10)
         ? ItemStack.CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), nbt.getCompound(key)).result().orElse(ItemStack.EMPTY)
         : ItemStack.EMPTY;
   }

   @NotNull
   @Override
   default ResourceLocation getBuiltInAttachmentId(ItemStack gun, AttachmentType type) {
      IGun iGun = IGun.getIGunOrNull(gun);
      if (iGun == null) {
         return DefaultAssets.EMPTY_ATTACHMENT_ID;
      }

      CommonGunIndex index = TimelessAPI.getCommonGunIndex(iGun.getGunId(gun)).orElse(null);
      if (index != null) {
         Map<AttachmentType, BuiltInAttachment> builtin = index.getGunData().getBuiltInAttachments();
         if (builtin.containsKey(type)) {
            ResourceLocation attachmentId = builtin.get(type).getDisplayAttachment();
            if (attachmentId != null) {
               return attachmentId;
            }
         }
      }

      return DefaultAssets.EMPTY_ATTACHMENT_ID;
   }

   @Nonnull
   @Override
   default ResourceLocation getAttachmentId(ItemStack gun, AttachmentType type) {
      CompoundTag attachmentTag = this.getAttachmentTag(gun, type);
      return attachmentTag != null ? AttachmentItemDataAccessor.getAttachmentIdFromTag(attachmentTag) : DefaultAssets.EMPTY_ATTACHMENT_ID;
   }

   @Override
   default void installAttachment(Provider provider, @Nonnull ItemStack gun, @Nonnull ItemStack attachment) {
      if (this.allowAttachment(gun, attachment)) {
         IAttachment iAttachment = IAttachment.getIAttachmentOrNull(attachment);
         if (iAttachment != null) {
            gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
               String key = "Attachment" + iAttachment.getType(attachment).name();
               tag.put(key, attachment.saveOptional(provider));
            }));
         }
      }
   }

   @Override
   default void unloadAttachment(Provider provider, @Nonnull ItemStack gun, AttachmentType type) {
      if (this.allowAttachmentType(gun, type)) {
         gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
            String key = "Attachment" + type.name();
            tag.put(key, ItemStack.EMPTY.saveOptional(provider));
         }));
      }
   }

   @Override
   default float getAimingZoom(ItemStack gunItem) {
      float zoom = 1.0F;
      ResourceLocation scopeId = this.getAttachmentId(gunItem, AttachmentType.SCOPE);
      boolean builtin = false;
      if (scopeId.equals(DefaultAssets.EMPTY_ATTACHMENT_ID)) {
         scopeId = this.getBuiltInAttachmentId(gunItem, AttachmentType.SCOPE);
         builtin = true;
      }

      if (!DefaultAssets.isEmptyAttachmentId(scopeId)) {
         CompoundTag attachmentTag = this.getAttachmentTag(gunItem, AttachmentType.SCOPE);
         int zoomNumber = builtin ? 0 : AttachmentItemDataAccessor.getZoomNumberFromTag(attachmentTag);
         ResourceLocation resolvedScopeId = scopeId;
         ResourceLocation variantId = attachmentTag == null ? null : ResourceLocation.tryParse(attachmentTag.getString("Variant"));
         float[] zooms = Optional.ofNullable(variantId)
            .filter(id -> TimelessAPI.getCommonAttachmentVariantIndex(id).map(index -> index.appliesTo(resolvedScopeId)).orElse(false))
            .flatMap(TimelessAPI::getClientAttachmentVariantIndex)
            .map(ClientAttachmentVariantIndex::getZoom)
            .orElseGet(() -> TimelessAPI.getClientAttachmentIndex(resolvedScopeId).map(ClientAttachmentIndex::getZoom).orElse(null));
         if (zooms != null) {
            zoom = zooms[zoomNumber % zooms.length];
         }
      } else {
         zoom = TimelessAPI.getGunDisplay(gunItem).map(GunDisplayInstance::getIronZoom).orElse(1.0F);
      }

      return zoom;
   }

   @Override
   default boolean hasBulletInBarrel(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("HasBulletInBarrel", 1) ? nbt.getBoolean("HasBulletInBarrel") : false;
   }

   @Override
   default void setBulletInBarrel(ItemStack gun, boolean bulletInBarrel) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putBoolean("HasBulletInBarrel", bulletInBarrel)));
   }

   @Override
   default boolean hasCustomLaserColor(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("LaserColor", 3);
   }

   @Override
   default int getLaserColor(ItemStack gun) {
      CompoundTag nbt = ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return !this.hasCustomLaserColor(gun) ? 16711680 : nbt.getInt("LaserColor");
   }

   @Override
   default void setLaserColor(ItemStack gun, int color) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putInt("LaserColor", color)));
   }

   @Override
   default boolean hasHeatData(ItemStack gun) {
      return ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe().contains("HeatAmount", 5);
   }

   @Override
   default boolean isOverheatLocked(ItemStack gun) {
      return ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe().getBoolean("OverHeated");
   }

   @Override
   default void setOverheatLocked(ItemStack gun, boolean locked) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putBoolean("OverHeated", locked)));
   }

   @Override
   default float getHeatAmount(ItemStack gun) {
      return this.hasHeatData(gun) ? ((CustomData)gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe().getFloat("HeatAmount") : 0.0F;
   }

   @Override
   default void setHeatAmount(ItemStack gun, float amount) {
      gun.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putFloat("HeatAmount", amount >= 0.0F ? amount : 0.0F)));
   }

   @Override
   default float lerpRPM(ItemStack gun) {
      return TimelessAPI.getCommonGunIndex(this.getGunId(gun)).map(index -> index.getGunData().getHeatData()).map(heatData -> {
         float heatPercentage = this.getHeatAmount(gun) / heatData.getHeatMax();
         return Mth.lerp(heatPercentage, heatData.getMinRpmMod(), heatData.getMaxRpmMod());
      }).orElse(1.0F);
   }

   @Override
   default float lerpInaccuracy(ItemStack gun) {
      return TimelessAPI.getCommonGunIndex(this.getGunId(gun)).map(index -> index.getGunData().getHeatData()).map(heatData -> {
         float heatPercentage = this.getHeatAmount(gun) / heatData.getHeatMax();
         return Mth.lerp(heatPercentage, heatData.getMinInaccuracy(), heatData.getMaxInaccuracy());
      }).orElse(1.0F);
   }
}

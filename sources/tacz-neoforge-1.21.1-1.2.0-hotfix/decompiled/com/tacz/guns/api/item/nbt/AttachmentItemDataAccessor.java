package com.tacz.guns.api.item.nbt;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.IAttachment;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public interface AttachmentItemDataAccessor extends IAttachment {
   String ATTACHMENT_ID_TAG = "AttachmentId";
   String SKIN_ID_TAG = "Skin";
   String ZOOM_NUMBER_TAG = "ZoomNumber";
   String LASER_COLOR_TAG = "LaserColor";

   static boolean isAttachmentLike(CompoundTag tag) {
      return tag.contains("AttachmentId", 8);
   }

   @Nonnull
   static ResourceLocation getAttachmentIdFromTag(@Nullable CompoundTag nbt) {
      if (nbt == null) {
         return DefaultAssets.EMPTY_ATTACHMENT_ID;
      } else if (isAttachmentLike(nbt)) {
         ResourceLocation attachmentId = ResourceLocation.tryParse(nbt.getString("AttachmentId"));
         return Objects.requireNonNullElse(attachmentId, DefaultAssets.EMPTY_ATTACHMENT_ID);
      } else {
         return DefaultAssets.EMPTY_ATTACHMENT_ID;
      }
   }

   static int getZoomNumberFromTag(@Nullable CompoundTag nbt) {
      if (nbt == null) {
         return 0;
      } else {
         return nbt.contains("ZoomNumber", 3) ? nbt.getInt("ZoomNumber") : 0;
      }
   }

   static void setZoomNumberToTag(CompoundTag nbt, int zoomNumber) {
      nbt.putInt("ZoomNumber", zoomNumber);
   }

   static void setLaserColorToTag(CompoundTag nbt, int color) {
      nbt.putInt("LaserColor", color);
   }

   @Nonnull
   @Override
   default ResourceLocation getAttachmentId(ItemStack attachmentStack) {
      CompoundTag nbt = ((CustomData)attachmentStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return getAttachmentIdFromTag(nbt);
   }

   @Override
   default void setAttachmentId(ItemStack attachmentStack, @Nullable ResourceLocation attachmentId) {
      attachmentStack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
         if (attachmentId != null) {
            tag.putString("AttachmentId", attachmentId.toString());
         }
      }));
   }

   @Nullable
   @Override
   default ResourceLocation getSkinId(ItemStack attachmentStack) {
      CompoundTag nbt = ((CustomData)attachmentStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("Skin", 8) ? ResourceLocation.tryParse(nbt.getString("Skin")) : null;
   }

   @Override
   default void setSkinId(ItemStack attachmentStack, @Nullable ResourceLocation skinId) {
      attachmentStack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
         if (skinId != null) {
            tag.putString("Skin", skinId.toString());
         } else {
            tag.remove("Skin");
         }
      }));
   }

   @Override
   default int getZoomNumber(ItemStack attachmentStack) {
      CompoundTag nbt = ((CustomData)attachmentStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return getZoomNumberFromTag(nbt);
   }

   @Override
   default void setZoomNumber(ItemStack attachmentStack, int zoomNumber) {
      attachmentStack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> setZoomNumberToTag(tag, zoomNumber)));
   }

   @Override
   default boolean hasCustomLaserColor(ItemStack attachmentStack) {
      CompoundTag nbt = ((CustomData)attachmentStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return nbt.contains("LaserColor", 3);
   }

   @Override
   default int getLaserColor(ItemStack attachmentStack) {
      CompoundTag nbt = ((CustomData)attachmentStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
      return !this.hasCustomLaserColor(attachmentStack) ? 16711680 : nbt.getInt("LaserColor");
   }

   @Override
   default void setLaserColor(ItemStack attachmentStack, int color) {
      attachmentStack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> setLaserColorToTag(tag, color)));
   }
}

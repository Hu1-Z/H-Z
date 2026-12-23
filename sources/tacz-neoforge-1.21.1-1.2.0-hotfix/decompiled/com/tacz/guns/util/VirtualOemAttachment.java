package com.tacz.guns.util;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.resource.pojo.data.gun.BuiltInAttachment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class VirtualOemAttachment {
   private static final String VIRTUAL_OEM_TAG = "VirtualOemAttachment";

   private VirtualOemAttachment() {
   }

   public static boolean isAllowedVirtualOem(ResourceLocation gunId, ResourceLocation attachmentId, AttachmentType type) {
      return TimelessAPI.getCommonGunIndex(gunId).map(index -> {
         BuiltInAttachment builtInAttachment = index.getGunData().getBuiltInAttachments().get(type);
         return builtInAttachment != null && builtInAttachment.getAttachments().contains(attachmentId);
      }).orElse(false);
   }

   public static boolean shouldShowIcon(ResourceLocation gunId, ResourceLocation attachmentId, AttachmentType type) {
      return TimelessAPI.getCommonGunIndex(gunId)
         .map(
            index -> {
               BuiltInAttachment builtInAttachment = index.getGunData().getBuiltInAttachments().get(type);
               return builtInAttachment != null
                  && builtInAttachment.getAttachments().contains(attachmentId)
                  && builtInAttachment.isShowIcon()
                  && !attachmentId.equals(builtInAttachment.getDisplayAttachment());
            }
         )
         .orElse(false);
   }

   public static boolean isBuiltinAttachment(ResourceLocation attachmentId) {
      return TimelessAPI.getCommonAttachmentIndex(attachmentId).map(index -> index.getPojo().isBuiltinAttachment()).orElse(false);
   }

   public static void mark(ItemStack attachmentStack) {
      attachmentStack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> tag.putBoolean("VirtualOemAttachment", true)));
   }

   public static boolean isMarked(ItemStack attachmentStack) {
      CompoundTag tag = ((CustomData)attachmentStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
      return tag != null && tag.contains("VirtualOemAttachment", 1) && tag.getBoolean("VirtualOemAttachment");
   }
}

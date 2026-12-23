package com.tacz.guns.util;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.index.CommonSlotAdapterIndex;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

public final class SlotAdapterHelper {
   private static final String SLOT_ADAPTERS_TAG = "SlotAdapters";
   private static final String TAG_PREFIX = "#";
   private static final String ADAPTER_TAG_PATH_PREFIX = "adapter/";

   private SlotAdapterHelper() {
   }

   public static void setSlotAdapter(ItemStack holder, AttachmentType type, ResourceLocation adapterId) {
      if (!holder.isEmpty() && type != null && adapterId != null) {
         holder.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(root -> {
            CompoundTag adapters = root.getCompound("SlotAdapters");
            adapters.putString(slotKey(type), adapterId.toString());
            root.put("SlotAdapters", adapters);
         }));
      }
   }

   @Nullable
   public static ResourceLocation getSlotAdapter(ItemStack holder, AttachmentType type) {
      if (!holder.isEmpty() && type != null) {
         CompoundTag root = ((CustomData)holder.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).getUnsafe();
         if (!root.contains("SlotAdapters", 10)) {
            return null;
         }

         CompoundTag adapters = root.getCompound("SlotAdapters");
         String key = slotKey(type);
         return !adapters.contains(key, 8) ? null : ResourceLocation.tryParse(adapters.getString(key));
      } else {
         return null;
      }
   }

   public static void removeSlotAdapter(ItemStack holder, AttachmentType type) {
      if (!holder.isEmpty() && type != null) {
         CompoundTag root = ((CustomData)holder.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
         if (root != null && root.contains("SlotAdapters", 10)) {
            holder.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(current -> {
               CompoundTag adapters = current.getCompound("SlotAdapters");
               adapters.remove(slotKey(type));
               if (adapters.isEmpty()) {
                  current.remove("SlotAdapters");
               } else {
                  current.put("SlotAdapters", adapters);
               }
            }));
         }
      }
   }

   public static boolean allowsDirectAttachment(ItemStack gun, ResourceLocation attachmentId) {
      ResourceLocation hostGunId = getHostGunId(gun);
      return hostGunId != null && attachmentId != null && AllowAttachmentTagMatcher.match(hostGunId, attachmentId);
   }

   public static List<Entry<ResourceLocation, CommonSlotAdapterIndex>> getAvailableSlotAdapters(ItemStack gun, AttachmentType attachmentType) {
      ResourceLocation hostGunId = getHostGunId(gun);
      if (hostGunId != null && attachmentType != null && attachmentType != AttachmentType.NONE) {
         Set<String> allowList = CommonAssetsManager.get().getAllowAttachmentTags(hostGunId);
         if (allowList != null && !allowList.isEmpty()) {
            LinkedHashMap<ResourceLocation, CommonSlotAdapterIndex> candidates = new LinkedHashMap<>();
            Set<ResourceLocation> visitedTags = new HashSet<>();

            for (String value : allowList) {
               ResourceLocation tagId = parseTag(value);
               if (tagId != null && tagId.getPath().startsWith("adapter/")) {
                  expandAdapterTag(tagId, attachmentType, visitedTags, candidates);
               }
            }

            return candidates.entrySet().stream().map(entry -> Map.entry(entry.getKey(), entry.getValue())).toList();
         } else {
            return List.of();
         }
      } else {
         return List.of();
      }
   }

   public static boolean isSlotAdapterAvailable(ItemStack gun, AttachmentType attachmentType, ResourceLocation adapterId) {
      return adapterId == null ? false : getAvailableSlotAdapters(gun, attachmentType).stream().anyMatch(entry -> entry.getKey().equals(adapterId));
   }

   @Nullable
   public static ResourceLocation getSelectedAvailableSlotAdapter(ItemStack gun, AttachmentType attachmentType) {
      ResourceLocation selected = getSlotAdapter(gun, attachmentType);
      if (selected == null) {
         return null;
      } else {
         return isSlotAdapterAvailable(gun, attachmentType, selected) ? selected : null;
      }
   }

   public static boolean allowsAttachment(ItemStack gun, AttachmentType attachmentType, ResourceLocation attachmentId) {
      if (attachmentType != null && attachmentType != AttachmentType.NONE && attachmentId != null) {
         ResourceLocation selected = getSelectedAvailableSlotAdapter(gun, attachmentType);
         return selected == null
            ? allowsDirectAttachment(gun, attachmentId)
            : TimelessAPI.getCommonSlotAdapterIndex(selected).map(index -> index.allowsAttachment(attachmentId)).orElse(false);
      } else {
         return false;
      }
   }

   @Nullable
   public static ResourceLocation getEffectiveSlotAdapter(ItemStack gun, AttachmentType attachmentType, ResourceLocation attachmentId) {
      ResourceLocation selected = getSelectedAvailableSlotAdapter(gun, attachmentType);
      return selected != null && attachmentId != null
         ? TimelessAPI.getCommonSlotAdapterIndex(selected).filter(index -> index.allowsAttachment(attachmentId)).map(index -> selected).orElse(null)
         : null;
   }

   public static boolean allowsSlotAdapters(ItemStack holder) {
      return getHostGunId(holder) != null;
   }

   private static void expandAdapterTag(
      ResourceLocation tagId,
      AttachmentType attachmentType,
      Set<ResourceLocation> visitedTags,
      LinkedHashMap<ResourceLocation, CommonSlotAdapterIndex> candidates
   ) {
      if (visitedTags.add(tagId)) {
         Set<String> content = CommonAssetsManager.get().getAttachmentTags(tagId);
         if (content != null && !content.isEmpty()) {
            for (String value : content) {
               ResourceLocation nestedTag = parseTag(value);
               if (nestedTag != null) {
                  expandAdapterTag(nestedTag, attachmentType, visitedTags, candidates);
               } else {
                  ResourceLocation adapterId = ResourceLocation.tryParse(value);
                  if (adapterId != null && !candidates.containsKey(adapterId)) {
                     TimelessAPI.getCommonSlotAdapterIndex(adapterId)
                        .filter(index -> index.getSlot() == attachmentType)
                        .ifPresent(index -> candidates.put(adapterId, index));
                  }
               }
            }
         }
      }
   }

   @Nullable
   private static ResourceLocation parseTag(String value) {
      return value != null && value.startsWith("#") ? ResourceLocation.tryParse(value.substring("#".length())) : null;
   }

   private static String slotKey(AttachmentType type) {
      return type.name();
   }

   @Nullable
   private static ResourceLocation getHostGunId(ItemStack holder) {
      IGun gun = IGun.getIGunOrNull(holder);
      return gun == null ? null : gun.getGunId(holder);
   }
}

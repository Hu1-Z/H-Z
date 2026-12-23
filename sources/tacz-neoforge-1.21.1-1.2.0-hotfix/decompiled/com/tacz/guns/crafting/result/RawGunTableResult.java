package com.tacz.guns.crafting.result;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.resource.pojo.data.block.TabConfig;
import com.tacz.guns.resource.pojo.data.recipe.GunResult;
import com.tacz.guns.util.DefaultGunAttachments;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RawGunTableResult {
   private final String type;
   private final int count;
   private final ResourceLocation id;
   @Nullable
   private GunResult extraData;
   @Nullable
   private CompoundTag nbt;
   private DataComponentPatch components = DataComponentPatch.EMPTY;

   public RawGunTableResult(@NotNull String type, @NotNull ResourceLocation id, int count) {
      this.type = type;
      this.id = id;
      this.count = count;
   }

   public void setExtraData(@Nullable GunResult extraData) {
      this.extraData = extraData;
   }

   public void setNbt(@Nullable CompoundTag nbt) {
      this.nbt = nbt;
   }

   public void setComponents(DataComponentPatch components) {
      this.components = components;
   }

   public static void applyComponents(ItemStack stack, DataComponentPatch patch) {
      if (!stack.isEmpty() && !patch.isEmpty()) {
         Optional<? extends CustomData> customData = patch.get(DataComponents.CUSTOM_DATA);
         stack.applyComponents(patch.forget(type -> type == DataComponents.CUSTOM_DATA));
         if (customData != null) {
            if (customData.isEmpty()) {
               stack.remove(DataComponents.CUSTOM_DATA);
            } else {
               CompoundTag extra = customData.get().copyTag();
               stack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
                  for (String key : extra.getAllKeys()) {
                     tag.put(key, extra.get(key).copy());
                  }
               }));
            }
         }
      }
   }

   public static GunSmithTableResult init(Provider provider, RawGunTableResult raw) {
      GunSmithTableResult result = switch (raw.type) {
         case "gun" -> raw.getGunStack(provider);
         case "ammo" -> raw.getAmmoStack();
         case "attachment" -> raw.getAttachmentStack();
         default -> new GunSmithTableResult(ItemStack.EMPTY, TabConfig.TAB_EMPTY);
      };
      if (raw.nbt != null) {
         result.getResult().update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
            for (String key : raw.nbt.getAllKeys()) {
               Tag value = raw.nbt.get(key);
               if (value != null) {
                  tag.put(key, value);
               }
            }
         }));
      }

      applyComponents(result.getResult(), raw.components);
      return result;
   }

   private GunSmithTableResult getGunStack(Provider provider) {
      int ammoCount;
      EnumMap<AttachmentType, ResourceLocation> attachments;
      if (this.extraData != null) {
         ammoCount = Math.max(0, this.extraData.getAmmoCount());
         attachments = this.extraData.getAttachments();
      } else {
         ammoCount = 0;
         attachments = new EnumMap<>(AttachmentType.class);
      }

      return TimelessAPI.getCommonGunIndex(this.id)
         .map(
            gunIndex -> {
               ItemStack itemStack = GunItemBuilder.create()
                  .setCount(this.count)
                  .setId(this.id)
                  .setAmmoCount(ammoCount)
                  .setAmmoInBarrel(false)
                  .putAllVirtualAttachment(DefaultGunAttachments.defaults(this.id))
                  .putAllAttachment(attachments)
                  .setFireMode(gunIndex.getGunData().getFireModeSet().get(0))
                  .build(provider);
               String raw = gunIndex.getType();
               if (!raw.contains(":")) {
                  raw = "tacz:" + raw;
               }

               ResourceLocation group = ResourceLocation.tryParse(raw);
               return new GunSmithTableResult(itemStack, group);
            }
         )
         .orElse(new GunSmithTableResult(ItemStack.EMPTY, TabConfig.TAB_EMPTY));
   }

   private GunSmithTableResult getAmmoStack() {
      return new GunSmithTableResult(AmmoItemBuilder.create().setCount(this.count).setId(this.id).build(), TabConfig.TAB_AMMO);
   }

   private GunSmithTableResult getAttachmentStack() {
      return TimelessAPI.getCommonAttachmentIndex(this.id).map(attachmentIndex -> {
         ItemStack itemStack = AttachmentItemBuilder.create().setCount(this.count).setId(this.id).build();
         String raw = attachmentIndex.getType().name().toLowerCase(Locale.US);
         if (!raw.contains(":")) {
            raw = "tacz:" + raw;
         }

         ResourceLocation group = ResourceLocation.tryParse(raw);
         return new GunSmithTableResult(itemStack, group);
      }).orElse(new GunSmithTableResult(ItemStack.EMPTY, TabConfig.TAB_EMPTY));
   }
}

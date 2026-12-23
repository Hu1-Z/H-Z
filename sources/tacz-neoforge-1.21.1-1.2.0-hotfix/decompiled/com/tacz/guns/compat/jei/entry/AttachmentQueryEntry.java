package com.tacz.guns.compat.jei.entry;

import com.google.common.collect.Lists;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.GunTabType;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import java.util.List;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class AttachmentQueryEntry {
   public static final int MAX_GUN_SHOW_COUNT = 60;
   private final ItemStack attachmentStack;
   private List<ItemStack> allowGunStacks;
   private List<ItemStack> extraAllowGunStacks;

   public AttachmentQueryEntry(ResourceLocation attachmentId, GunTabType type) {
      this.attachmentStack = AttachmentItemBuilder.create().setId(attachmentId).build();
      this.allowGunStacks = Lists.newArrayList();
      this.extraAllowGunStacks = Lists.newArrayList();
      this.addAllAllowGuns(type);
      this.dividedGuns();
   }

   public static List<AttachmentQueryEntry> getAllAttachmentQueryEntries() {
      return AttachmentQueryData.load().attachmentQueries();
   }

   AttachmentQueryEntry(ItemStack attachmentStack, List<ItemStack> guns) {
      this.attachmentStack = attachmentStack;
      this.allowGunStacks = guns;
      this.extraAllowGunStacks = List.of();
      this.dividedGuns();
   }

   public ItemStack getAttachmentStack() {
      return this.attachmentStack;
   }

   public List<ItemStack> getAllowGunStacks() {
      return this.allowGunStacks;
   }

   public List<ItemStack> getExtraAllowGunStacks() {
      return this.extraAllowGunStacks;
   }

   private void addAllAllowGuns(GunTabType type) {
      TimelessAPI.getAllCommonGunIndex().forEach(entry -> {
         String tabType = type.name().toLowerCase(Locale.US);
         String gunType = entry.getValue().getType();
         if (tabType.equals(gunType)) {
            ItemStack gun = GunItemBuilder.create().setId(entry.getKey()).build(null);
            if (!(gun.getItem() instanceof IGun iGun)) {
               return;
            }

            if (iGun.allowAttachment(gun, this.attachmentStack)) {
               this.allowGunStacks.add(gun);
            }
         }
      });
   }

   private void dividedGuns() {
      int size = this.allowGunStacks.size();
      if (size >= 60) {
         this.extraAllowGunStacks = this.allowGunStacks.subList(60, size);
         this.allowGunStacks = this.allowGunStacks.subList(0, 60);
      }
   }
}

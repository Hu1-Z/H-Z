package com.tacz.guns.compat.jei.entry;

import com.tacz.guns.api.item.attachment.AttachmentType;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public class GunAttachmentQueryEntry {
   public static final int ATTACHMENTS_PER_PAGE = 54;
   private final ItemStack gunStack;
   private final AttachmentType attachmentType;
   private final List<ItemStack> attachmentStacks;
   private final int totalAttachmentCount;
   private final int pageNumber;
   private final int pageCount;

   GunAttachmentQueryEntry(
      ItemStack gunStack, AttachmentType attachmentType, List<ItemStack> attachmentStacks, int totalAttachmentCount, int pageNumber, int pageCount
   ) {
      this.gunStack = gunStack;
      this.attachmentType = attachmentType;
      this.attachmentStacks = List.copyOf(attachmentStacks);
      this.totalAttachmentCount = totalAttachmentCount;
      this.pageNumber = pageNumber;
      this.pageCount = pageCount;
   }

   public static List<GunAttachmentQueryEntry> getAllGunAttachmentQueryEntries() {
      return AttachmentQueryData.load().gunAttachmentQueries();
   }

   public ItemStack getGunStack() {
      return this.gunStack;
   }

   public AttachmentType getAttachmentType() {
      return this.attachmentType;
   }

   public List<ItemStack> getAttachmentStacks() {
      return this.attachmentStacks;
   }

   public int getTotalAttachmentCount() {
      return this.totalAttachmentCount;
   }

   public int getPageNumber() {
      return this.pageNumber;
   }

   public int getPageCount() {
      return this.pageCount;
   }
}

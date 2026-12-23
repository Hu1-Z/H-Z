package com.tacz.guns.api;

import com.tacz.guns.api.client.other.IThirdPersonAnimation;
import com.tacz.guns.api.client.other.ThirdPersonManager;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.resource.ClientIndexManager;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientAmmoIndex;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.client.resource.index.ClientAttachmentVariantIndex;
import com.tacz.guns.client.resource.index.ClientBlockIndex;
import com.tacz.guns.client.resource.index.ClientGunIndex;
import com.tacz.guns.client.resource.index.ClientSlotAdapterIndex;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.index.CommonAmmoIndex;
import com.tacz.guns.resource.index.CommonAttachmentIndex;
import com.tacz.guns.resource.index.CommonAttachmentVariantIndex;
import com.tacz.guns.resource.index.CommonBlockIndex;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.index.CommonSlotAdapterIndex;
import com.tacz.guns.util.VariantHelper;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public final class TimelessAPI {
   @OnlyIn(Dist.CLIENT)
   public static Optional<GunDisplayInstance> getGunDisplay(ItemStack stack) {
      if (stack.getItem() instanceof IGun iGun) {
         ResourceLocation gunId = iGun.getGunId(stack);
         if (getCommonGunIndex(gunId).isEmpty()) {
            return Optional.empty();
         }

         ResourceLocation displayId = iGun.getGunDisplayId(stack);
         return displayId.equals(DefaultAssets.DEFAULT_GUN_DISPLAY_ID)
            ? getClientGunIndex(gunId).map(ClientGunIndex::getDefaultDisplay)
            : getGunDisplay(displayId, gunId);
      } else {
         return Optional.empty();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static Optional<ClientGunIndex> getClientGunIndex(ResourceLocation gunId) {
      return Optional.ofNullable(ClientIndexManager.GUN_INDEX.get(gunId));
   }

   @OnlyIn(Dist.CLIENT)
   public static Optional<GunDisplayInstance> getGunDisplay(ResourceLocation displayId, ResourceLocation fallbackGunId) {
      if (displayId != null && !displayId.equals(DefaultAssets.DEFAULT_GUN_DISPLAY_ID)) {
         GunDisplayInstance instance = ClientIndexManager.getOrCreateGunDisplay(displayId);
         return instance == null ? getClientGunIndex(fallbackGunId).map(ClientGunIndex::getDefaultDisplay) : Optional.of(instance);
      } else {
         return getClientGunIndex(fallbackGunId).map(ClientGunIndex::getDefaultDisplay);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static Optional<ClientAttachmentIndex> getClientAttachmentIndex(ResourceLocation attachmentId) {
      return Optional.ofNullable(ClientIndexManager.ATTACHMENT_INDEX.get(attachmentId));
   }

   @OnlyIn(Dist.CLIENT)
   public static Optional<ClientAttachmentVariantIndex> getClientAttachmentVariantIndex(ItemStack attachment) {
      ResourceLocation variantId = VariantHelper.getVariant(attachment);
      if (variantId == null) {
         return Optional.empty();
      }

      IAttachment iAttachment = IAttachment.getIAttachmentOrNull(attachment);
      if (iAttachment == null) {
         return Optional.empty();
      }

      ResourceLocation attachmentId = iAttachment.getAttachmentId(attachment);
      boolean valid = getCommonAttachmentVariantIndex(variantId).map(index -> index.appliesTo(attachmentId)).orElse(false);
      return !valid ? Optional.empty() : Optional.ofNullable(ClientIndexManager.ATTACHMENT_VARIANT_INDEX.get(variantId));
   }

   @OnlyIn(Dist.CLIENT)
   public static Optional<ClientAttachmentVariantIndex> getClientAttachmentVariantIndex(ResourceLocation variantId) {
      return Optional.ofNullable(ClientIndexManager.ATTACHMENT_VARIANT_INDEX.get(variantId));
   }

   @OnlyIn(Dist.CLIENT)
   public static Optional<ClientSlotAdapterIndex> getClientSlotAdapterIndex(ResourceLocation adapterId) {
      return Optional.ofNullable(ClientIndexManager.SLOT_ADAPTER_INDEX.get(adapterId));
   }

   @OnlyIn(Dist.CLIENT)
   public static Optional<ClientAmmoIndex> getClientAmmoIndex(ResourceLocation ammoId) {
      return Optional.ofNullable(ClientIndexManager.AMMO_INDEX.get(ammoId));
   }

   @OnlyIn(Dist.CLIENT)
   public static Optional<ClientBlockIndex> getClientBlockIndex(ResourceLocation blockId) {
      return Optional.ofNullable(ClientIndexManager.BLOCK_INDEX.get(blockId));
   }

   @OnlyIn(Dist.CLIENT)
   public static Set<Entry<ResourceLocation, ClientGunIndex>> getAllClientGunIndex() {
      return ClientIndexManager.getAllGuns();
   }

   @OnlyIn(Dist.CLIENT)
   public static Set<Entry<ResourceLocation, ClientAmmoIndex>> getAllClientAmmoIndex() {
      return ClientIndexManager.getAllAmmo();
   }

   @OnlyIn(Dist.CLIENT)
   public static Set<Entry<ResourceLocation, ClientAttachmentIndex>> getAllClientAttachmentIndex() {
      return ClientIndexManager.getAllAttachments();
   }

   @OnlyIn(Dist.CLIENT)
   public static Set<Entry<ResourceLocation, ClientAttachmentVariantIndex>> getAllClientAttachmentVariantIndex() {
      return ClientIndexManager.getAllAttachmentVariants();
   }

   @OnlyIn(Dist.CLIENT)
   public static Set<Entry<ResourceLocation, ClientSlotAdapterIndex>> getAllClientSlotAdapterIndex() {
      return ClientIndexManager.getAllSlotAdapters();
   }

   public static Optional<CommonBlockIndex> getCommonBlockIndex(ResourceLocation blockId) {
      return Optional.ofNullable(CommonAssetsManager.get().getBlockIndex(blockId));
   }

   public static Optional<CommonGunIndex> getCommonGunIndex(ResourceLocation gunId) {
      return Optional.ofNullable(CommonAssetsManager.get().getGunIndex(gunId));
   }

   public static Optional<CommonAttachmentIndex> getCommonAttachmentIndex(ResourceLocation attachmentId) {
      return Optional.ofNullable(CommonAssetsManager.get().getAttachmentIndex(attachmentId));
   }

   public static Optional<CommonAttachmentVariantIndex> getCommonAttachmentVariantIndex(ResourceLocation variantId) {
      return Optional.ofNullable(CommonAssetsManager.get().getAttachmentVariantIndex(variantId));
   }

   public static Optional<CommonSlotAdapterIndex> getCommonSlotAdapterIndex(ResourceLocation adapterId) {
      return Optional.ofNullable(CommonAssetsManager.get().getSlotAdapterIndex(adapterId));
   }

   public static Optional<CommonAmmoIndex> getCommonAmmoIndex(ResourceLocation ammoId) {
      return Optional.ofNullable(CommonAssetsManager.get().getAmmoIndex(ammoId));
   }

   @Deprecated
   public static Optional<GunSmithTableRecipe> getRecipe(ResourceLocation recipeId) {
      return Optional.empty();
   }

   public static Set<Entry<ResourceLocation, CommonBlockIndex>> getAllCommonBlockIndex() {
      return CommonAssetsManager.get().getAllBlocks();
   }

   public static Set<Entry<ResourceLocation, CommonGunIndex>> getAllCommonGunIndex() {
      return CommonAssetsManager.get().getAllGuns();
   }

   public static Set<Entry<ResourceLocation, CommonAmmoIndex>> getAllCommonAmmoIndex() {
      return CommonAssetsManager.get().getAllAmmos();
   }

   public static Set<Entry<ResourceLocation, CommonAttachmentIndex>> getAllCommonAttachmentIndex() {
      return CommonAssetsManager.get().getAllAttachments();
   }

   public static Set<Entry<ResourceLocation, CommonAttachmentVariantIndex>> getAllCommonAttachmentVariantIndex() {
      return CommonAssetsManager.get().getAllAttachmentVariants();
   }

   public static Set<Entry<ResourceLocation, CommonSlotAdapterIndex>> getAllCommonSlotAdapterIndex() {
      return CommonAssetsManager.get().getAllSlotAdapters();
   }

   @Deprecated
   public static Map<ResourceLocation, GunSmithTableRecipe> getAllRecipes() {
      return Map.of();
   }

   public static void registerThirdPersonAnimation(String name, IThirdPersonAnimation animation) {
      ThirdPersonManager.register(name, animation);
   }
}

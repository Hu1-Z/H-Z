package com.tacz.guns.resource;

import com.tacz.guns.resource.filter.RecipeFilter;
import com.tacz.guns.resource.index.CommonAmmoIndex;
import com.tacz.guns.resource.index.CommonAttachmentIndex;
import com.tacz.guns.resource.index.CommonAttachmentVariantIndex;
import com.tacz.guns.resource.index.CommonBlockIndex;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.index.CommonSlotAdapterIndex;
import com.tacz.guns.resource.pojo.data.attachment.AttachmentData;
import com.tacz.guns.resource.pojo.data.attachment.SlotAdapterData;
import com.tacz.guns.resource.pojo.data.attachment.VariantData;
import com.tacz.guns.resource.pojo.data.block.BlockData;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaTable;

public interface ICommonResourceProvider {
   @Nullable
   GunData getGunData(ResourceLocation var1);

   @Nullable
   AttachmentData getAttachmentData(ResourceLocation var1);

   @Nullable
   VariantData getAttachmentVariantData(ResourceLocation var1);

   @Nullable
   SlotAdapterData getSlotAdapterData(ResourceLocation var1);

   @Nullable
   BlockData getBlockData(ResourceLocation var1);

   @Nullable
   RecipeFilter getRecipeFilter(ResourceLocation var1);

   @Nullable
   CommonGunIndex getGunIndex(ResourceLocation var1);

   @Nullable
   CommonAmmoIndex getAmmoIndex(ResourceLocation var1);

   @Nullable
   CommonAttachmentIndex getAttachmentIndex(ResourceLocation var1);

   @Nullable
   CommonAttachmentVariantIndex getAttachmentVariantIndex(ResourceLocation var1);

   @Nullable
   CommonSlotAdapterIndex getSlotAdapterIndex(ResourceLocation var1);

   @Nullable
   CommonBlockIndex getBlockIndex(ResourceLocation var1);

   @Nullable
   LuaTable getScript(ResourceLocation var1);

   Set<Entry<ResourceLocation, CommonGunIndex>> getAllGuns();

   Set<Entry<ResourceLocation, CommonAmmoIndex>> getAllAmmos();

   Set<Entry<ResourceLocation, CommonAttachmentIndex>> getAllAttachments();

   Set<Entry<ResourceLocation, CommonAttachmentVariantIndex>> getAllAttachmentVariants();

   Set<Entry<ResourceLocation, CommonSlotAdapterIndex>> getAllSlotAdapters();

   Set<Entry<ResourceLocation, CommonBlockIndex>> getAllBlocks();

   Set<String> getAttachmentTags(ResourceLocation var1);

   Set<String> getAllowAttachmentTags(ResourceLocation var1);
}

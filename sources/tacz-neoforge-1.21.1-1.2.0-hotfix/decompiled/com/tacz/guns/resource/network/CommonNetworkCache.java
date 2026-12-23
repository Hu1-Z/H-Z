package com.tacz.guns.resource.network;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.tacz.guns.GunMod;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.ICommonResourceProvider;
import com.tacz.guns.resource.filter.RecipeFilter;
import com.tacz.guns.resource.index.CommonAmmoIndex;
import com.tacz.guns.resource.index.CommonAttachmentIndex;
import com.tacz.guns.resource.index.CommonAttachmentVariantIndex;
import com.tacz.guns.resource.index.CommonBlockIndex;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.index.CommonSlotAdapterIndex;
import com.tacz.guns.resource.manager.AttachmentDataManager;
import com.tacz.guns.resource.manager.GunDataManager;
import com.tacz.guns.resource.pojo.AttachmentVariantIndexPOJO;
import com.tacz.guns.resource.pojo.SlotAdapterIndexPOJO;
import com.tacz.guns.resource.pojo.data.attachment.AttachmentData;
import com.tacz.guns.resource.pojo.data.attachment.SlotAdapterData;
import com.tacz.guns.resource.pojo.data.attachment.VariantData;
import com.tacz.guns.resource.pojo.data.block.BlockData;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.util.AllowAttachmentTagMatcher;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaTable;

public enum CommonNetworkCache implements ICommonResourceProvider {
   INSTANCE;

   public Map<ResourceLocation, GunData> gunData = new HashMap<>();
   public Map<ResourceLocation, AttachmentData> attachmentData = new HashMap<>();
   public Map<ResourceLocation, VariantData> attachmentVariantData = new HashMap<>();
   public Map<ResourceLocation, SlotAdapterData> slotAdapterData = new HashMap<>();
   public Map<ResourceLocation, RecipeFilter> recipeFilter = new HashMap<>();
   public Map<ResourceLocation, BlockData> blockData = new HashMap<>();
   public Map<ResourceLocation, CommonGunIndex> gunIndex = new HashMap<>();
   public Map<ResourceLocation, CommonAmmoIndex> ammoIndex = new HashMap<>();
   public Map<ResourceLocation, CommonAttachmentIndex> attachmentIndex = new HashMap<>();
   public Map<ResourceLocation, CommonAttachmentVariantIndex> attachmentVariantIndex = new HashMap<>();
   public Map<ResourceLocation, CommonSlotAdapterIndex> slotAdapterIndex = new HashMap<>();
   public Map<ResourceLocation, CommonBlockIndex> blockIndex = new HashMap<>();
   public Map<ResourceLocation, Set<String>> attachmentTags = new HashMap<>();
   public Map<ResourceLocation, Set<String>> allowAttachmentTags = new HashMap<>();

   @Nullable
   @Override
   public GunData getGunData(ResourceLocation id) {
      return this.gunData.get(id);
   }

   @Nullable
   @Override
   public AttachmentData getAttachmentData(ResourceLocation attachmentId) {
      return this.attachmentData.get(attachmentId);
   }

   @Nullable
   @Override
   public VariantData getAttachmentVariantData(ResourceLocation variantDataId) {
      return this.attachmentVariantData.get(variantDataId);
   }

   @Nullable
   @Override
   public SlotAdapterData getSlotAdapterData(ResourceLocation adapterDataId) {
      return this.slotAdapterData.get(adapterDataId);
   }

   @Nullable
   @Override
   public BlockData getBlockData(ResourceLocation id) {
      return this.blockData.get(id);
   }

   @Nullable
   @Override
   public RecipeFilter getRecipeFilter(ResourceLocation id) {
      return this.recipeFilter.get(id);
   }

   @Nullable
   @Override
   public CommonGunIndex getGunIndex(ResourceLocation id) {
      return this.gunIndex.get(id);
   }

   @Nullable
   @Override
   public CommonAmmoIndex getAmmoIndex(ResourceLocation ammoId) {
      return this.ammoIndex.get(ammoId);
   }

   @Nullable
   @Override
   public CommonAttachmentIndex getAttachmentIndex(ResourceLocation attachmentId) {
      return this.attachmentIndex.get(attachmentId);
   }

   @Nullable
   @Override
   public CommonAttachmentVariantIndex getAttachmentVariantIndex(ResourceLocation variantId) {
      return this.attachmentVariantIndex.get(variantId);
   }

   @Nullable
   @Override
   public CommonSlotAdapterIndex getSlotAdapterIndex(ResourceLocation adapterId) {
      return this.slotAdapterIndex.get(adapterId);
   }

   @Nullable
   @Override
   public CommonBlockIndex getBlockIndex(ResourceLocation blockId) {
      return this.blockIndex.get(blockId);
   }

   @Nullable
   @Override
   public LuaTable getScript(ResourceLocation scriptId) {
      return null;
   }

   @Override
   public Set<Entry<ResourceLocation, CommonGunIndex>> getAllGuns() {
      return this.gunIndex.entrySet();
   }

   @Override
   public Set<Entry<ResourceLocation, CommonAmmoIndex>> getAllAmmos() {
      return this.ammoIndex.entrySet();
   }

   @Override
   public Set<Entry<ResourceLocation, CommonAttachmentIndex>> getAllAttachments() {
      return this.attachmentIndex.entrySet();
   }

   @Override
   public Set<Entry<ResourceLocation, CommonAttachmentVariantIndex>> getAllAttachmentVariants() {
      return this.attachmentVariantIndex.entrySet();
   }

   @Override
   public Set<Entry<ResourceLocation, CommonSlotAdapterIndex>> getAllSlotAdapters() {
      return this.slotAdapterIndex.entrySet();
   }

   @Override
   public Set<Entry<ResourceLocation, CommonBlockIndex>> getAllBlocks() {
      return this.blockIndex.entrySet();
   }

   @Override
   public Set<String> getAttachmentTags(ResourceLocation registryName) {
      return this.attachmentTags.get(registryName);
   }

   @Override
   public Set<String> getAllowAttachmentTags(ResourceLocation registryName) {
      return this.allowAttachmentTags.get(registryName);
   }

   public void clear() {
      this.gunData.clear();
      this.attachmentData.clear();
      this.attachmentVariantData.clear();
      this.slotAdapterData.clear();
      this.gunIndex.clear();
      this.ammoIndex.clear();
      this.attachmentIndex.clear();
      this.attachmentVariantIndex.clear();
      this.slotAdapterIndex.clear();
      this.blockIndex.clear();
      this.recipeFilter.clear();
      this.blockData.clear();
      this.attachmentTags.clear();
      this.allowAttachmentTags.clear();
      AllowAttachmentTagMatcher.resetCache();
   }

   public void fromNetwork(Map<DataType, Map<ResourceLocation, String>> cache) {
      this.clear();
      Map<DataType, Map<ResourceLocation, String>> delayed = new HashMap<>();

      for (Entry<DataType, Map<ResourceLocation, String>> entry : cache.entrySet()) {
         switch ((DataType)entry.getKey()) {
            case GUN_INDEX:
            case AMMO_INDEX:
            case ATTACHMENT_INDEX:
            case ATTACHMENT_VARIANT_INDEX:
            case SLOT_ADAPTER_INDEX:
            case BLOCK_INDEX:
               delayed.put(entry.getKey(), entry.getValue());
               break;
            default:
               this.fromNetwork(entry.getKey(), entry.getValue());
         }
      }

      for (Entry<DataType, Map<ResourceLocation, String>> entry : delayed.entrySet()) {
         this.fromNetwork(entry.getKey(), entry.getValue());
      }

      AllowAttachmentTagMatcher.resetCache();
   }

   private <T> T parse(String json, Class<T> dataClass) {
      return (T)CommonAssetsManager.GSON.fromJson(json, dataClass);
   }

   private AttachmentData parseAttachmentData(String json) {
      AttachmentData data = (AttachmentData)CommonAssetsManager.GSON.fromJson(json, AttachmentData.class);
      JsonElement element = (JsonElement)CommonAssetsManager.GSON.fromJson(json, JsonElement.class);
      if (data != null) {
         AttachmentDataManager.initModifiers(data, element, CommonAssetsManager.GSON);
      }

      return data;
   }

   private GunData parseGunData(String json) {
      GunData data = (GunData)CommonAssetsManager.GSON.fromJson(json, GunData.class);
      JsonElement element = (JsonElement)CommonAssetsManager.GSON.fromJson(json, JsonElement.class);
      GunDataManager.initExclusiveAttachmentModifiers(data, element);
      return data;
   }

   private void resolveAttachmentTags(Map<ResourceLocation, String> data) {
      for (Entry<ResourceLocation, String> entry : data.entrySet()) {
         List<String> parsed = (List<String>)CommonAssetsManager.GSON.fromJson(entry.getValue(), new TypeToken<List<String>>() {});
         Set<String> ordered = parsed == null ? Collections.emptySet() : Collections.unmodifiableSet(new LinkedHashSet<>(parsed));
         if (entry.getKey().getPath().startsWith("allow_attachments/") && entry.getKey().getPath().length() > 18) {
            ResourceLocation gunId = entry.getKey().withPath(entry.getKey().getPath().substring(18));
            this.allowAttachmentTags.put(gunId, ordered);
         } else {
            this.attachmentTags.put(entry.getKey(), ordered);
         }
      }
   }

   private void fromNetwork(DataType type, Map<ResourceLocation, String> data) {
      if (type == DataType.ATTACHMENT_TAGS) {
         this.resolveAttachmentTags(data);
      } else {
         for (Entry<ResourceLocation, String> entry : data.entrySet()) {
            try {
               switch (type) {
                  case GUN_INDEX:
                     this.gunIndex.put(entry.getKey(), this.parse(entry.getValue(), CommonGunIndex.class));
                     break;
                  case AMMO_INDEX:
                     this.ammoIndex.put(entry.getKey(), this.parse(entry.getValue(), CommonAmmoIndex.class));
                     break;
                  case ATTACHMENT_INDEX:
                     this.attachmentIndex.put(entry.getKey(), this.parse(entry.getValue(), CommonAttachmentIndex.class));
                     break;
                  case ATTACHMENT_VARIANT_INDEX:
                     this.attachmentVariantIndex
                        .put(entry.getKey(), CommonAttachmentVariantIndex.getInstance(this.parse(entry.getValue(), AttachmentVariantIndexPOJO.class)));
                     break;
                  case SLOT_ADAPTER_INDEX:
                     this.slotAdapterIndex.put(entry.getKey(), CommonSlotAdapterIndex.getInstance(this.parse(entry.getValue(), SlotAdapterIndexPOJO.class)));
                     break;
                  case BLOCK_INDEX:
                     this.blockIndex.put(entry.getKey(), this.parse(entry.getValue(), CommonBlockIndex.class));
                     break;
                  case GUN_DATA:
                     this.gunData.put(entry.getKey(), this.parseGunData(entry.getValue()));
                     break;
                  case ATTACHMENT_DATA:
                     this.attachmentData.put(entry.getKey(), this.parseAttachmentData(entry.getValue()));
                     break;
                  case ATTACHMENT_VARIANT_DATA:
                     this.attachmentVariantData.put(entry.getKey(), this.parse(entry.getValue(), VariantData.class));
                     break;
                  case SLOT_ADAPTER_DATA:
                     this.slotAdapterData.put(entry.getKey(), this.parse(entry.getValue(), SlotAdapterData.class));
                     break;
                  case RECIPE_FILTER:
                     this.recipeFilter.put(entry.getKey(), this.parse(entry.getValue(), RecipeFilter.class));
                     break;
                  case BLOCK_DATA:
                     this.blockData.put(entry.getKey(), this.parse(entry.getValue(), BlockData.class));
               }
            } catch (IllegalArgumentException | JsonParseException exception) {
               GunMod.LOGGER.warn("Failed to parse data from network for {} with id {}", type, entry.getKey(), exception);
            }
         }
      }
   }
}

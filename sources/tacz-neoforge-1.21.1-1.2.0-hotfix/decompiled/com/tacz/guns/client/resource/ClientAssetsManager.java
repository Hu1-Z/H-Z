package com.tacz.guns.client.resource;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.tacz.guns.api.client.animation.gltf.AnimationStructure;
import com.tacz.guns.api.vmlib.LuaAnimationConstant;
import com.tacz.guns.api.vmlib.LuaGunAnimationConstant;
import com.tacz.guns.api.vmlib.LuaLibrary;
import com.tacz.guns.client.resource.manager.DisplayManager;
import com.tacz.guns.client.resource.manager.GltfManager;
import com.tacz.guns.client.resource.manager.PackInfoManager;
import com.tacz.guns.client.resource.pojo.CommonTransformObject;
import com.tacz.guns.client.resource.pojo.PackInfo;
import com.tacz.guns.client.resource.pojo.animation.bedrock.AnimationKeyframes;
import com.tacz.guns.client.resource.pojo.animation.bedrock.BedrockAnimationFile;
import com.tacz.guns.client.resource.pojo.animation.bedrock.ParticleEffectKeyframes;
import com.tacz.guns.client.resource.pojo.animation.bedrock.SoundEffectKeyframes;
import com.tacz.guns.client.resource.pojo.display.SoundData;
import com.tacz.guns.client.resource.pojo.display.ammo.AmmoDisplay;
import com.tacz.guns.client.resource.pojo.display.attachment.AttachmentDisplay;
import com.tacz.guns.client.resource.pojo.display.block.BlockDisplay;
import com.tacz.guns.client.resource.pojo.display.gun.AdsPreset;
import com.tacz.guns.client.resource.pojo.display.gun.GunDisplay;
import com.tacz.guns.client.resource.pojo.model.BedrockModelPOJO;
import com.tacz.guns.client.resource.pojo.model.CubesItem;
import com.tacz.guns.client.resource.serialize.AnimationKeyframesSerializer;
import com.tacz.guns.client.resource.serialize.ItemStackSerializer;
import com.tacz.guns.client.resource.serialize.ParticleEffectKeyframesSerializer;
import com.tacz.guns.client.resource.serialize.SoundEffectKeyframesSerializer;
import com.tacz.guns.client.resource.serialize.Vector3fSerializer;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.manager.JsonDataManager;
import com.tacz.guns.resource.manager.LazyJsonDataManager;
import com.tacz.guns.resource.manager.ScriptManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.ItemTransforms.Deserializer;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceLocation.Serializer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.luaj.vm2.LuaTable;

@OnlyIn(Dist.CLIENT)
public enum ClientAssetsManager {
   INSTANCE;

   public static final Gson GSON = new GsonBuilder()
      .registerTypeAdapter(ResourceLocation.class, new Serializer())
      .registerTypeAdapter(CubesItem.class, new CubesItem.Deserializer())
      .registerTypeAdapter(Vector3f.class, new Vector3fSerializer())
      .registerTypeAdapter(CommonTransformObject.class, new CommonTransformObject.Serializer())
      .registerTypeAdapter(ItemStack.class, new ItemStackSerializer())
      .registerTypeAdapter(AnimationKeyframes.class, new AnimationKeyframesSerializer())
      .registerTypeAdapter(SoundEffectKeyframes.class, new SoundEffectKeyframesSerializer())
      .registerTypeAdapter(ParticleEffectKeyframes.class, new ParticleEffectKeyframesSerializer())
      .registerTypeAdapter(ItemTransforms.class, new Deserializer())
      .registerTypeAdapter(ItemTransform.class, new net.minecraft.client.renderer.block.model.ItemTransform.Deserializer())
      .registerTypeAdapter(SoundData.class, new SoundData.Deserializer())
      .create();
   private DisplayManager<GunDisplay> gunDisplay;
   private JsonDataManager<AdsPreset> adsPresets;
   private DisplayManager<AmmoDisplay> ammoDisplay;
   private DisplayManager<AttachmentDisplay> attachmentDisplay;
   private DisplayManager<AttachmentDisplay> attachmentVariantDisplay;
   private DisplayManager<AttachmentDisplay> slotAdapterDisplay;
   private DisplayManager<BlockDisplay> blockDisplay;
   private LazyJsonDataManager<BedrockModelPOJO> bedrockModel;
   private LazyJsonDataManager<BedrockAnimationFile> bedrockAnimation;
   private GltfManager gltfAnimation;
   private final List<LuaLibrary> libList = List.of(new LuaAnimationConstant(), new LuaGunAnimationConstant());
   private ScriptManager scriptManager;
   private PackInfoManager packInfo;
   private List<PreparableReloadListener> listeners;

   public void reloadAndRegister(Consumer<PreparableReloadListener> register) {
      if (this.listeners == null) {
         this.listeners = new ArrayList<>();
         this.gunDisplay = this.register(new DisplayManager<>(GunDisplay.class, GSON, "display/guns", "GunDisplayLoader"));
         this.adsPresets = this.register(new JsonDataManager<>(AdsPreset.class, GSON, "ads_presets", "AdsPresetLoader"));
         this.ammoDisplay = this.register(new DisplayManager<>(AmmoDisplay.class, GSON, "display/ammo", "AmmoDisplayLoader"));
         this.attachmentDisplay = this.register(new DisplayManager<>(AttachmentDisplay.class, GSON, "display/attachments", "AttachmentDisplayLoader"));
         this.attachmentVariantDisplay = this.register(
            new DisplayManager<>(AttachmentDisplay.class, GSON, "display/attachment_variants", "AttachmentVariantDisplayLoader")
         );
         this.slotAdapterDisplay = this.register(new DisplayManager<>(AttachmentDisplay.class, GSON, "display/slot_adapters", "SlotAdapterDisplayLoader"));
         this.blockDisplay = this.register(new DisplayManager<>(BlockDisplay.class, GSON, "display/blocks", "BlockDisplayLoader"));
         this.bedrockModel = this.register(
            new LazyJsonDataManager<>(BedrockModelPOJO.class, GSON, "geo_models", "BedrockModelLoader", id -> "tacz".equals(id.getNamespace()))
         );
         this.bedrockAnimation = this.register(
            new LazyJsonDataManager<>(
               BedrockAnimationFile.class,
               GSON,
               new FileToIdConverter("animations", ".animation.json"),
               "BedrockAnimationLoader",
               id -> "tacz".equals(id.getNamespace())
            )
         );
         this.gltfAnimation = this.register(new GltfManager());
         this.scriptManager = this.register(new ScriptManager(new FileToIdConverter("scripts", ".lua"), this.libList));
         this.packInfo = this.register(new PackInfoManager());
         this.register(
            (barrier, resourceManager, preparationProfiler, reloadProfiler, backgroundExecutor, gameExecutor) -> barrier.wait(void.class)
               .thenRunAsync(ClientIndexManager::reload, gameExecutor)
         );
      }

      this.listeners.forEach(register);
   }

   private <T extends PreparableReloadListener> T register(T listener) {
      this.listeners.add(listener);
      return listener;
   }

   @Nullable
   public GunDisplay getGunDisplay(ResourceLocation id) {
      return this.gunDisplay.getData(id);
   }

   @Nullable
   public AdsPreset getAdsPreset(ResourceLocation id) {
      return this.adsPresets.getData(id);
   }

   public Set<Entry<ResourceLocation, GunDisplay>> getGunDisplays() {
      return this.gunDisplay.getAllData().entrySet();
   }

   public Set<ResourceLocation> getGunDisplayIds() {
      return this.gunDisplay.getAllData().keySet();
   }

   @Nullable
   public AttachmentDisplay getAttachmentDisplay(ResourceLocation id) {
      return this.attachmentDisplay.getData(id);
   }

   @Nullable
   public AttachmentDisplay getAttachmentVariantDisplay(ResourceLocation id) {
      return this.attachmentVariantDisplay.getData(id);
   }

   @Nullable
   public AttachmentDisplay getSlotAdapterDisplay(ResourceLocation id) {
      return this.slotAdapterDisplay.getData(id);
   }

   @Nullable
   public AmmoDisplay getAmmoDisplay(ResourceLocation id) {
      return this.ammoDisplay.getData(id);
   }

   @Nullable
   public BlockDisplay getBlockDisplay(ResourceLocation id) {
      return this.blockDisplay.getData(id);
   }

   @Nullable
   public BedrockModelPOJO getBedrockModelPOJO(ResourceLocation id) {
      return this.bedrockModel.getData(id);
   }

   @Nullable
   public BedrockAnimationFile getBedrockAnimations(ResourceLocation id) {
      return this.bedrockAnimation.getData(id);
   }

   @Nullable
   public LuaTable getScript(ResourceLocation id) {
      return this.scriptManager.getScript(id);
   }

   @Nullable
   public AnimationStructure getGltfAnimation(ResourceLocation id) {
      return this.gltfAnimation.getGltfAnimation(id);
   }

   @Nullable
   public PackInfo getPackInfo(String namespace) {
      return this.packInfo.getData(namespace);
   }

   public long getPackInfoReloadVersion() {
      return this.packInfo == null ? 0L : this.packInfo.getReloadVersion();
   }

   @Nullable
   public PackInfo getPackInfo(@Nullable ResourceLocation namespace) {
      return namespace == null ? null : this.packInfo.getData(namespace.getNamespace());
   }

   @OnlyIn(Dist.CLIENT)
   public static void reloadAllPack() {
      try {
         Minecraft.getInstance().reloadResourcePacks().get();
         if (ServerLifecycleHooks.getCurrentServer() != null) {
            CommonAssetsManager.reloadAllPack();
         }
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }
}

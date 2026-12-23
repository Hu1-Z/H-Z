package com.tacz.guns.client.resource;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.tacz.guns.GunMod;
import com.tacz.guns.api.client.animation.AnimationController;
import com.tacz.guns.api.client.animation.Animations;
import com.tacz.guns.api.client.animation.ObjectAnimation;
import com.tacz.guns.api.client.animation.gltf.AnimationStructure;
import com.tacz.guns.api.client.animation.statemachine.LuaAnimationStateMachine;
import com.tacz.guns.api.client.animation.statemachine.LuaStateMachineFactory;
import com.tacz.guns.api.client.other.GunModelTypeManager;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.client.animation.statemachine.GunAnimationStateContext;
import com.tacz.guns.client.model.BedrockAmmoModel;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.model.DisplayGunModelInstance;
import com.tacz.guns.client.model.ExternalGunModel;
import com.tacz.guns.client.renderer.external.ExternalShellRenderer;
import com.tacz.guns.client.resource.pojo.animation.bedrock.BedrockAnimationFile;
import com.tacz.guns.client.resource.pojo.display.LaserConfig;
import com.tacz.guns.client.resource.pojo.display.SoundData;
import com.tacz.guns.client.resource.pojo.display.ammo.AmmoParticle;
import com.tacz.guns.client.resource.pojo.display.ammo.HitSurfaceParticle;
import com.tacz.guns.client.resource.pojo.display.gun.AdsFov;
import com.tacz.guns.client.resource.pojo.display.gun.AdsPath;
import com.tacz.guns.client.resource.pojo.display.gun.AdsPreset;
import com.tacz.guns.client.resource.pojo.display.gun.AmmoCountStyle;
import com.tacz.guns.client.resource.pojo.display.gun.ControllableData;
import com.tacz.guns.client.resource.pojo.display.gun.DamageStyle;
import com.tacz.guns.client.resource.pojo.display.gun.DefaultAnimationType;
import com.tacz.guns.client.resource.pojo.display.gun.GunAmmo;
import com.tacz.guns.client.resource.pojo.display.gun.GunDisplay;
import com.tacz.guns.client.resource.pojo.display.gun.GunLod;
import com.tacz.guns.client.resource.pojo.display.gun.GunTransform;
import com.tacz.guns.client.resource.pojo.display.gun.LayerGunShow;
import com.tacz.guns.client.resource.pojo.display.gun.MuzzleFlash;
import com.tacz.guns.client.resource.pojo.display.gun.ShellEjection;
import com.tacz.guns.client.resource.pojo.display.gun.TextShow;
import com.tacz.guns.client.resource.pojo.model.BedrockModelPOJO;
import com.tacz.guns.client.resource.pojo.model.BedrockVersion;
import com.tacz.guns.config.client.ResourceConfig;
import com.tacz.guns.sound.SoundManager;
import com.tacz.guns.util.ColorHex;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;

@OnlyIn(Dist.CLIENT)
public class GunDisplayInstance {
   private final ResourceLocation displayId;
   private final GunDisplay display;
   @Nullable
   private AdsPreset adsPreset;
   private final Object loadLock = new Object();
   private volatile boolean modelLoaded = false;
   private volatile boolean lodLoaded = false;
   private volatile boolean animationLoaded = false;
   private volatile boolean modelLoadFailed = false;
   private volatile boolean lodLoadFailed = false;
   private volatile boolean animationLoadFailed = false;
   private volatile CompletableFuture<Void> modelWarmUpTask = null;
   private volatile CompletableFuture<Void> lodWarmUpTask = null;
   private volatile CompletableFuture<Void> animationWarmUpTask = null;
   private String thirdPersonAnimation = "empty";
   private BedrockGunModel gunModel;
   @Nullable
   private Pair<BedrockGunModel, ResourceLocation> lodModel;
   private final ExternalModelAssets externalModels = new ExternalModelAssets();
   private final ClientAssetLoadTask<ExternalGunModel> externalGunModel = this.externalModels
      .add(
         this::externalModelResource,
         this::bakeExternalGunModel,
         failure -> GunMod.LOGGER.warn("Failed to bake SBM external gun model for {}", this.getDisplayId(), failure)
      );
   private final ClientAssetLoadTask<Pair<ExternalGunModel, ResourceLocation>> externalLodModel = this.externalModels
      .add(
         this::externalLodResource,
         this::bakeExternalLodModel,
         failure -> GunMod.LOGGER.warn("Failed to bake SBM external gun LOD for {}", this.getDisplayId(), failure)
      );
   private LuaAnimationStateMachine<GunAnimationStateContext> animationStateMachine;
   @Nullable
   private LuaTable stateMachineParam;
   @Nullable
   private ResourceLocation playerAnimator3rd = ResourceLocation.fromNamespaceAndPath("tacz", "rifle_default.player_animation");
   private boolean is3rdFixedHand = false;
   private Map<String, SoundData> sounds = Maps.newHashMap();
   private GunTransform transform = GunTransform.getDefault();
   private ResourceLocation modelTexture;
   private ResourceLocation slotTexture = MissingTextureAtlasSprite.getLocation();
   private ResourceLocation hudTexture = MissingTextureAtlasSprite.getLocation();
   @Nullable
   private ResourceLocation hudEmptyTexture;
   @Nullable
   private ShellEjection shellEjection;
   private final ExternalShellRenderer externalShellRenderer = new ExternalShellRenderer();
   @Nullable
   private BedrockAmmoModel shellModel;
   @Nullable
   private ResourceLocation shellTextureLocation;
   @Nullable
   private MuzzleFlash muzzleFlash;
   private LayerGunShow offhandShow = new LayerGunShow();
   @Nullable
   private Int2ObjectArrayMap<LayerGunShow> hotbarShow;
   private float ironZoom;
   private float modelFov;
   private float zoomModelFov;
   private boolean showCrosshair = false;
   @Nullable
   private AmmoParticle particle;
   @Nullable
   private List<HitSurfaceParticle> hitSurfaceParticles;
   @Nullable
   private Boolean bulletHoleEnabled;
   private float @Nullable [] tracerColor = null;
   private EnumMap<FireMode, ControllableData> controllableData = new EnumMap<>(FireMode.class);
   private AmmoCountStyle ammoCountStyle = AmmoCountStyle.NORMAL;
   private DamageStyle damageStyle = DamageStyle.PER_PROJECTILE;
   @Nullable
   private LaserConfig laserConfig;
   private boolean enableTransparency;

   GunDisplayInstance(ResourceLocation displayId, GunDisplay display) {
      this.displayId = displayId;
      this.display = Objects.requireNonNull(display, "display");
      this.initBase(display);
      if (!(Boolean)ResourceConfig.ENABLE_LAZY_CLIENT_ASSET_LOAD.get()) {
         this.ensureAnimationLoaded();
      }
   }

   public static GunDisplayInstance create(ResourceLocation displayId, GunDisplay display) throws IllegalArgumentException {
      return new GunDisplayInstance(displayId, display);
   }

   public ResourceLocation getDisplayId() {
      return this.displayId;
   }

   public void warmUpModel() {
      this.warmUpLegacyModel();
      this.externalGunModel.warmUp();
   }

   private void warmUpLegacyModel() {
      if (!(Boolean)ResourceConfig.ENABLE_LAZY_CLIENT_ASSET_LOAD.get()) {
         this.ensureModelLoaded();
      } else if (!this.modelLoaded && this.modelWarmUpTask == null) {
         synchronized (this.loadLock) {
            if (!this.modelLoaded && this.modelWarmUpTask == null) {
               this.scheduleModelWarmUpLocked();
            }
         }
      }
   }

   public void warmUpLod() {
      this.warmUpLegacyLod();
      this.externalLodModel.warmUp();
   }

   private void warmUpLegacyLod() {
      if (!(Boolean)ResourceConfig.ENABLE_LAZY_CLIENT_ASSET_LOAD.get()) {
         this.ensureLodLoaded();
      } else if (!this.lodLoaded && this.lodWarmUpTask == null) {
         synchronized (this.loadLock) {
            if (!this.lodLoaded && this.lodWarmUpTask == null) {
               this.lodWarmUpTask = CompletableFuture.runAsync(this::loadLodIfNecessary, ClientAssetLoadDispatcher.executor());
               this.lodWarmUpTask.whenComplete((unused, throwable) -> {
                  if (throwable != null) {
                     this.handleLodLoadFailure(throwable);
                  }
               });
            }
         }
      }
   }

   public void warmUpRuntime() {
      if (!(Boolean)ResourceConfig.ENABLE_LAZY_CLIENT_ASSET_LOAD.get()) {
         this.ensureAnimationLoaded();
      } else if (!this.animationLoaded && this.animationWarmUpTask == null) {
         synchronized (this.loadLock) {
            if (!this.animationLoaded && this.animationWarmUpTask == null) {
               this.scheduleAnimationWarmUpLocked();
            }
         }
      }
   }

   private void ensureModelLoaded() {
      if (!this.modelLoaded && !this.modelLoadFailed) {
         CompletableFuture<Void> task = this.modelWarmUpTask;
         if (task == null) {
            try {
               this.loadModelIfNecessary();
            } catch (Throwable throwable) {
               this.handleModelLoadFailure(throwable);
            }
         } else {
            try {
               task.join();
            } catch (CompletionException exception) {
               this.handleModelLoadFailure(exception.getCause() == null ? exception : exception.getCause());
            }
         }
      }
   }

   private void ensureLodLoaded() {
      if (!this.lodLoaded && !this.lodLoadFailed) {
         CompletableFuture<Void> task = this.lodWarmUpTask;
         if (task == null) {
            try {
               this.loadLodIfNecessary();
            } catch (Throwable throwable) {
               this.handleLodLoadFailure(throwable);
            }
         } else {
            try {
               task.join();
            } catch (CompletionException exception) {
               this.handleLodLoadFailure(exception.getCause() == null ? exception : exception.getCause());
            }
         }
      }
   }

   private void ensureAnimationLoaded() {
      if (!this.animationLoaded && !this.animationLoadFailed) {
         this.ensureModelLoaded();
         if (!this.modelLoaded) {
            this.animationLoadFailed = true;
         } else {
            CompletableFuture<Void> task = this.animationWarmUpTask;
            if (task == null) {
               try {
                  this.loadAnimationAfterModelReady();
               } catch (Throwable throwable) {
                  this.handleAnimationLoadFailure(throwable);
               }
            } else {
               try {
                  task.join();
               } catch (CompletionException exception) {
                  this.handleAnimationLoadFailure(exception.getCause() == null ? exception : exception.getCause());
               }
            }
         }
      }
   }

   private void loadModelIfNecessary() {
      if (!this.modelLoaded) {
         synchronized (this.loadLock) {
            if (!this.modelLoaded) {
               this.checkTextureAndModel(this.display);
               this.checkShellModel(this.display);
               this.checkTextShow(this.display);
               this.modelLoaded = true;
            }
         }
      }
   }

   private void loadLodIfNecessary() {
      if (!this.lodLoaded) {
         synchronized (this.loadLock) {
            if (!this.lodLoaded) {
               this.checkLod(this.display);
               this.lodLoaded = true;
            }
         }
      }
   }

   private CompletableFuture<Void> scheduleModelWarmUpLocked() {
      if (this.modelLoaded) {
         return CompletableFuture.completedFuture(null);
      }

      if (this.modelWarmUpTask == null) {
         this.modelWarmUpTask = CompletableFuture.runAsync(this::loadModelIfNecessary, ClientAssetLoadDispatcher.executor());
         this.modelWarmUpTask.whenComplete((unused, throwable) -> {
            if (throwable != null) {
               this.handleModelLoadFailure(throwable);
            }
         });
      }

      return this.modelWarmUpTask;
   }

   private CompletableFuture<Void> scheduleAnimationWarmUpLocked() {
      if (this.animationLoaded) {
         return CompletableFuture.completedFuture(null);
      }

      if (this.animationWarmUpTask == null) {
         CompletableFuture<Void> modelTask = this.scheduleModelWarmUpLocked();
         this.animationWarmUpTask = modelTask.thenRunAsync(this::loadAnimationAfterModelReady, ClientAssetLoadDispatcher.executor());
         this.animationWarmUpTask.whenComplete((unused, throwable) -> {
            if (throwable != null) {
               this.handleAnimationLoadFailure(throwable);
            }
         });
      }

      return this.animationWarmUpTask;
   }

   private void loadAnimationAfterModelReady() {
      if (!this.animationLoaded) {
         synchronized (this.loadLock) {
            if (!this.animationLoaded) {
               if (!this.modelLoaded) {
                  throw new IllegalStateException("Gun animation requires model to be loaded first");
               }

               this.checkAnimation(this.display);
               this.animationLoaded = true;
            }
         }
      }
   }

   private void handleModelLoadFailure(Throwable throwable) {
      boolean shouldLog = false;
      synchronized (this.loadLock) {
         if (!this.modelLoaded) {
            shouldLog = !this.modelLoadFailed;
            this.modelWarmUpTask = null;
            this.modelLoadFailed = true;
         }
      }

      if (shouldLog) {
         GunMod.LOGGER.warn("Failed to load gun model {}", this.displayId, throwable);
      }
   }

   private void handleLodLoadFailure(Throwable throwable) {
      boolean shouldLog = false;
      synchronized (this.loadLock) {
         if (!this.lodLoaded) {
            shouldLog = !this.lodLoadFailed;
            this.lodWarmUpTask = null;
            this.lodLoadFailed = true;
         }
      }

      if (shouldLog) {
         GunMod.LOGGER.warn("Failed to load gun lod {}", this.displayId, throwable);
      }
   }

   private void handleAnimationLoadFailure(Throwable throwable) {
      boolean shouldLog = false;
      synchronized (this.loadLock) {
         if (!this.animationLoaded) {
            shouldLog = !this.animationLoadFailed;
            this.animationWarmUpTask = null;
            this.animationLoadFailed = true;
         }
      }

      if (shouldLog) {
         GunMod.LOGGER.warn("Failed to load gun animation runtime {}", this.displayId, throwable);
      }
   }

   private void initBase(GunDisplay display) {
      ResourceLocation presetId = display.getAdsPreset();
      ResourceLocation legacyId = ResourceLocation.fromNamespaceAndPath("tacz", "legacy");
      this.adsPreset = ClientAssetsManager.INSTANCE.getAdsPreset(presetId == null ? legacyId : presetId);
      if (this.adsPreset == null && presetId != null) {
         GunMod.LOGGER.warn("Missing ADS preset {} referenced by gun display {}; falling back to {}", presetId, this.displayId, legacyId);
         this.adsPreset = ClientAssetsManager.INSTANCE.getAdsPreset(legacyId);
      }

      this.checkSlotTexture(display);
      this.checkHUDTexture(display);
      this.checkSounds(display);
      this.checkTransform(display);
      this.checkShellEjection(display);
      this.checkGunAmmo(display);
      this.checkMuzzleFlash(display);
      this.checkLayerGunShow(display);
      this.checkIronZoom(display);
      this.checkModelFov(display);
      this.checkZoomModelFov(display);
      this.thirdPersonAnimation = (String)StringUtils.defaultIfBlank(display.getThirdPersonAnimation(), "empty");
      if (display.getPlayerAnimator3rd() != null) {
         this.playerAnimator3rd = display.getPlayerAnimator3rd();
         this.is3rdFixedHand = display.is3rdFixedHand();
      }

      this.showCrosshair = display.isShowCrosshair();
      this.controllableData = display.getControllableData();
      this.ammoCountStyle = display.getAmmoCountStyle();
      this.damageStyle = display.getDamageStyle();
      this.laserConfig = display.getLaserConfig();
      this.enableTransparency = display.enablesTransparency();
   }

   private void checkIronZoom(GunDisplay display) {
      this.ironZoom = display.getIronZoom();
      if (this.ironZoom < 1.0F) {
         this.ironZoom = 1.0F;
      }
   }

   private void checkModelFov(GunDisplay display) {
      this.modelFov = display.getModelFov();
      if (this.modelFov <= 0.0F) {
         this.modelFov = 70.0F;
      }
   }

   private void checkZoomModelFov(GunDisplay display) {
      this.zoomModelFov = display.getZoomModelFov();
      if (this.zoomModelFov <= 0.0F) {
         this.zoomModelFov = 70.0F;
      }
   }

   private void checkTextShow(GunDisplay display) {
      Map<String, TextShow> textShowMap = Maps.newHashMap();
      display.getTextShows().forEach((key, value) -> {
         if (StringUtils.isNoneBlank(new CharSequence[]{key})) {
            int color = ColorHex.colorTextToRbgInt(value.getColorText());
            value.setColorInt(color);
            textShowMap.put(key, value);
         }
      });
      this.gunModel.setTextShowList(textShowMap);
   }

   private void checkTextureAndModel(GunDisplay display) {
      String modelType = display.getModelType();
      BiFunction<BedrockModelPOJO, BedrockVersion, ? extends BedrockGunModel> constructor = GunModelTypeManager.getModelInstanceConstructor(modelType);
      ResourceLocation modelLocation = display.getModelLocation();
      Preconditions.checkArgument(modelLocation != null, "display object missing model field");
      BedrockModelPOJO modelPOJO = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(modelLocation);
      Preconditions.checkArgument(modelPOJO != null, "there is no corresponding model file");
      ResourceLocation textureLocation = display.getModelTexture();
      Preconditions.checkArgument(textureLocation != null, "missing default texture");
      this.modelTexture = textureLocation;
      if (BedrockVersion.isLegacyVersion(modelPOJO) && modelPOJO.getGeometryModelLegacy() != null) {
         this.gunModel = constructor.apply(modelPOJO, BedrockVersion.LEGACY);
      }

      if (BedrockVersion.isNewVersion(modelPOJO) && modelPOJO.getGeometryModelNew() != null) {
         this.gunModel = constructor.apply(modelPOJO, BedrockVersion.NEW);
      }

      Preconditions.checkArgument(this.gunModel != null, "there is no model data in the model file");
   }

   private void checkLod(GunDisplay display) {
      GunLod gunLod = display.getGunLod();
      if (gunLod != null) {
         ResourceLocation texture = gunLod.getModelTexture();
         if (gunLod.getModelLocation() == null) {
            return;
         }

         if (texture == null) {
            return;
         }

         BedrockModelPOJO modelPOJO = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(gunLod.getModelLocation());
         if (modelPOJO == null) {
            return;
         }

         if (BedrockVersion.isLegacyVersion(modelPOJO) && modelPOJO.getGeometryModelLegacy() != null) {
            BedrockGunModel model = new BedrockGunModel(modelPOJO, BedrockVersion.LEGACY);
            this.lodModel = Pair.of(model, texture);
         }

         if (BedrockVersion.isNewVersion(modelPOJO) && modelPOJO.getGeometryModelNew() != null) {
            BedrockGunModel model = new BedrockGunModel(modelPOJO, BedrockVersion.NEW);
            this.lodModel = Pair.of(model, texture);
         }
      }
   }

   private void checkAnimation(GunDisplay display) {
      ResourceLocation location = display.getAnimationLocation();
      AnimationController controller;
      if (location == null) {
         controller = new AnimationController(Lists.newArrayList(), this.gunModel);
      } else {
         AnimationStructure gltfAnimations = ClientAssetsManager.INSTANCE.getGltfAnimation(location);
         BedrockAnimationFile bedrockAnimationFile = ClientAssetsManager.INSTANCE.getBedrockAnimations(location);
         if (bedrockAnimationFile != null) {
            controller = Animations.createControllerFromBedrock(bedrockAnimationFile, this.gunModel);
         } else {
            if (gltfAnimations == null) {
               throw new IllegalArgumentException("animation not found: " + location);
            }

            controller = Animations.createControllerFromGltf(gltfAnimations, this.gunModel);
         }

         ResourceLocation defaultAnimation = display.getDefaultAnimation();
         if (defaultAnimation != null) {
            BedrockAnimationFile animationFile = ClientAssetsManager.INSTANCE.getBedrockAnimations(defaultAnimation);
            if (animationFile == null) {
               throw new IllegalArgumentException("animation not found: " + defaultAnimation);
            }

            for (ObjectAnimation animation : Animations.createAnimationFromBedrock(animationFile)) {
               controller.providePrototypeIfAbsent(animation.name, () -> new ObjectAnimation(animation));
            }
         } else {
            DefaultAnimationType defaultAnimationType = display.getDefaultAnimationType();
            if (defaultAnimationType != null) {
               switch (defaultAnimationType) {
                  case RIFLE:
                     for (ObjectAnimation animation : InternalAssetLoader.getDefaultRifleAnimations()) {
                        controller.providePrototypeIfAbsent(animation.name, () -> new ObjectAnimation(animation));
                     }
                     break;
                  case PISTOL:
                     for (ObjectAnimation animation : InternalAssetLoader.getDefaultPistolAnimations()) {
                        controller.providePrototypeIfAbsent(animation.name, () -> new ObjectAnimation(animation));
                     }
               }
            }
         }
      }

      ResourceLocation stateMachineLocation = display.getStateMachineLocation();
      if (stateMachineLocation == null) {
         stateMachineLocation = ResourceLocation.fromNamespaceAndPath("tacz", "default_state_machine");
      }

      LuaTable script = ClientAssetsManager.INSTANCE.getScript(stateMachineLocation);
      if (script == null) {
         throw new IllegalArgumentException("statemachine not found: " + stateMachineLocation);
      }

      this.animationStateMachine = new LuaStateMachineFactory<GunAnimationStateContext>().setController(controller).setLuaScripts(script).build();
      Map<String, Object> params = display.getStateMachineParam();
      if (params != null) {
         this.stateMachineParam = new LuaTable();

         for (Entry<String, Object> entry : params.entrySet()) {
            this.stateMachineParam.set(entry.getKey(), CoerceJavaToLua.coerce(entry.getValue()));
         }
      }
   }

   private void checkSounds(GunDisplay display) {
      this.sounds = Maps.newHashMap();
      Map<String, SoundData> soundMaps = display.getSounds();
      if (soundMaps != null && !soundMaps.isEmpty()) {
         soundMaps.putIfAbsent(SoundManager.DRY_FIRE_SOUND, SoundData.of(ResourceLocation.fromNamespaceAndPath("tacz", SoundManager.DRY_FIRE_SOUND)));
         soundMaps.putIfAbsent(SoundManager.FIRE_SELECT, SoundData.of(ResourceLocation.fromNamespaceAndPath("tacz", SoundManager.FIRE_SELECT)));
         soundMaps.putIfAbsent(SoundManager.HEAD_HIT_SOUND, SoundData.of(ResourceLocation.fromNamespaceAndPath("tacz", SoundManager.HEAD_HIT_SOUND)));
         soundMaps.putIfAbsent(SoundManager.FLESH_HIT_SOUND, SoundData.of(ResourceLocation.fromNamespaceAndPath("tacz", SoundManager.FLESH_HIT_SOUND)));
         soundMaps.putIfAbsent(SoundManager.KILL_SOUND, SoundData.of(ResourceLocation.fromNamespaceAndPath("tacz", SoundManager.KILL_SOUND)));
         soundMaps.putIfAbsent(SoundManager.MELEE_BAYONET, SoundData.of(ResourceLocation.fromNamespaceAndPath("tacz", "melee_bayonet/melee_bayonet_01")));
         soundMaps.putIfAbsent(SoundManager.MELEE_STOCK, SoundData.of(ResourceLocation.fromNamespaceAndPath("tacz", "melee_stock/melee_stock_01")));
         soundMaps.putIfAbsent(SoundManager.MELEE_PUSH, SoundData.of(ResourceLocation.fromNamespaceAndPath("tacz", "melee_stock/melee_stock_02")));
         this.sounds.putAll(soundMaps);
      }
   }

   private void checkTransform(GunDisplay display) {
      GunTransform readTransform = display.getTransform();
      if (readTransform != null && readTransform.getScale() != null) {
         this.transform = display.getTransform();
      } else {
         this.transform = GunTransform.getDefault();
      }
   }

   private void checkSlotTexture(GunDisplay display) {
      this.slotTexture = Objects.requireNonNullElseGet(display.getSlotTextureLocation(), MissingTextureAtlasSprite::getLocation);
   }

   private void checkHUDTexture(GunDisplay display) {
      this.hudTexture = Objects.requireNonNullElseGet(display.getHudTextureLocation(), MissingTextureAtlasSprite::getLocation);
      this.hudEmptyTexture = display.getHudEmptyTextureLocation();
   }

   private void checkShellEjection(GunDisplay display) {
      this.shellEjection = display.getShellEjection();
   }

   private void checkShellModel(GunDisplay display) {
      ShellEjection shell = display.getShellEjection();
      if (shell != null && shell.getModelLocation() != null && shell.getModelTexture() != null) {
         this.shellTextureLocation = shell.getModelTexture();
         BedrockModelPOJO modelPOJO = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(shell.getModelLocation());
         if (modelPOJO != null) {
            if (BedrockVersion.isLegacyVersion(modelPOJO) && modelPOJO.getGeometryModelLegacy() != null) {
               this.shellModel = new BedrockAmmoModel(modelPOJO, BedrockVersion.LEGACY);
            }

            if (BedrockVersion.isNewVersion(modelPOJO) && modelPOJO.getGeometryModelNew() != null) {
               this.shellModel = new BedrockAmmoModel(modelPOJO, BedrockVersion.NEW);
            }
         }
      }
   }

   private void checkGunAmmo(GunDisplay display) {
      GunAmmo displayGunAmmo = display.getGunAmmo();
      if (displayGunAmmo != null) {
         String tracerColorText = displayGunAmmo.getTracerColor();
         if (StringUtils.isNoneBlank(new CharSequence[]{tracerColorText})) {
            this.tracerColor = ColorHex.colorTextToRbgFloatArray(tracerColorText);
         }

         AmmoParticle particle = displayGunAmmo.getParticle();
         if (particle != null) {
            try {
               String name = particle.getName();
               if (StringUtils.isNoneBlank(new CharSequence[0]) && Minecraft.getInstance().level instanceof Level level) {
                  particle.setParticleOptions(ParticleArgument.readParticle(new StringReader(name), level.registryAccess()));
                  Preconditions.checkArgument(particle.getCount() > 0, "particle count must be greater than 0");
                  Preconditions.checkArgument(particle.getLifeTime() > 0, "particle life time must be greater than 0");
                  this.particle = particle;
               }
            } catch (CommandSyntaxException e) {
               e.fillInStackTrace();
            }
         }

         this.hitSurfaceParticles = displayGunAmmo.getHitSurfaceParticles();
         this.bulletHoleEnabled = displayGunAmmo.getBulletHoleEnabled();
      }
   }

   private void checkMuzzleFlash(GunDisplay display) {
      this.muzzleFlash = display.getMuzzleFlash();
      if (this.muzzleFlash != null && !this.muzzleFlash.isRenew() && this.muzzleFlash.getTexture() == null) {
         this.muzzleFlash = null;
      }
   }

   private void checkLayerGunShow(GunDisplay display) {
      this.offhandShow = display.getOffhandShow();
      if (this.offhandShow == null) {
         this.offhandShow = new LayerGunShow();
      }

      Map<String, LayerGunShow> show = display.getHotbarShow();
      if (show != null && !show.isEmpty()) {
         this.hotbarShow = new Int2ObjectArrayMap();

         for (String key : show.keySet()) {
            try {
               this.hotbarShow.put(Integer.parseInt(key), show.get(key));
            } catch (NumberFormatException e) {
               throw new IllegalArgumentException("index number is error: " + key);
            }
         }
      }
   }

   @Nullable
   public BedrockGunModel getGunModel() {
      this.ensureModelLoaded();
      return this.gunModel;
   }

   @Nullable
   public ExternalGunModel getExternalGunModel() {
      return this.externalGunModel.getIfReady();
   }

   @Nullable
   private ExternalGunModel bakeExternalGunModel() {
      if (this.modelLoadFailed) {
         return null;
      }

      try {
         this.loadModelIfNecessary();
      } catch (RuntimeException failure) {
         this.handleModelLoadFailure(failure);
         return null;
      }

      if (this.gunModel != null && this.gunModel.getClass() == BedrockGunModel.class) {
         BedrockModelPOJO pojo = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(this.display.getModelLocation());
         return pojo == null ? null : ExternalGunModel.bake(pojo, this.getExternalHiddenTextBones(), DisplayGunModelInstance.Kind.GUN);
      } else {
         return null;
      }
   }

   public Set<String> getExternalHiddenTextBones() {
      return this.display.getTextShows() == null ? Set.of() : Set.copyOf(this.display.getTextShows().keySet());
   }

   @Nullable
   public Pair<BedrockGunModel, ResourceLocation> getLodModel() {
      this.ensureLodLoaded();
      return this.lodModel;
   }

   @Nullable
   public Pair<ExternalGunModel, ResourceLocation> getExternalLodModel() {
      return this.externalLodModel.getIfReady();
   }

   @Nullable
   private Pair<ExternalGunModel, ResourceLocation> bakeExternalLodModel() {
      if (this.lodLoadFailed) {
         return null;
      }

      try {
         this.loadLodIfNecessary();
      } catch (RuntimeException failure) {
         this.handleLodLoadFailure(failure);
         return null;
      }

      if (this.lodModel == null) {
         return null;
      }

      GunLod lod = this.display.getGunLod();
      BedrockModelPOJO pojo = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(lod.getModelLocation());
      if (pojo == null) {
         return null;
      }

      ExternalGunModel model = ExternalGunModel.bake(pojo, this.getExternalHiddenTextBones(), DisplayGunModelInstance.Kind.GUN);
      return Pair.of(model, lod.getModelTexture());
   }

   public ExternalModelAssets getExternalModels() {
      return this.externalModels;
   }

   private ResourceLocation externalModelResource() {
      return this.display.getModelLocation();
   }

   private ResourceLocation externalLodResource() {
      GunLod lod = this.display.getGunLod();
      return lod != null && lod.getModelLocation() != null ? lod.getModelLocation() : this.display.getModelLocation();
   }

   @Nullable
   public LuaAnimationStateMachine<GunAnimationStateContext> getAnimationStateMachine() {
      this.ensureAnimationLoaded();
      return this.animationStateMachine;
   }

   @Nullable
   public LuaTable getStateMachineParam() {
      this.ensureAnimationLoaded();
      return this.stateMachineParam;
   }

   @Nullable
   public SoundData getSounds(String name) {
      return this.sounds.get(name);
   }

   public GunTransform getTransform() {
      return this.transform;
   }

   public ResourceLocation getSlotTexture() {
      return this.slotTexture;
   }

   public ResourceLocation getHUDTexture() {
      return this.hudTexture;
   }

   @Nullable
   public ResourceLocation getHudEmptyTexture() {
      return this.hudEmptyTexture;
   }

   public ResourceLocation getModelTexture() {
      this.ensureModelLoaded();
      return this.modelTexture != null ? this.modelTexture : MissingTextureAtlasSprite.getLocation();
   }

   public String getThirdPersonAnimation() {
      return this.thirdPersonAnimation;
   }

   @Nullable
   public ShellEjection getShellEjection() {
      return this.shellEjection;
   }

   public ExternalShellRenderer getExternalShellRenderer() {
      return this.externalShellRenderer;
   }

   @Nullable
   public BedrockAmmoModel getShellModel() {
      this.ensureModelLoaded();
      return this.shellModel;
   }

   @Nullable
   public ResourceLocation getShellTextureLocation() {
      this.ensureModelLoaded();
      return this.shellTextureLocation;
   }

   public float @Nullable [] getTracerColor() {
      return this.tracerColor;
   }

   @Nullable
   public AmmoParticle getParticle() {
      return this.particle;
   }

   @Nullable
   public List<HitSurfaceParticle> getHitSurfaceParticles() {
      return this.hitSurfaceParticles;
   }

   @Nullable
   public Boolean getBulletHoleEnabled() {
      return this.bulletHoleEnabled;
   }

   @Nullable
   public MuzzleFlash getMuzzleFlash() {
      return this.muzzleFlash;
   }

   public LayerGunShow getOffhandShow() {
      return this.offhandShow;
   }

   @Nullable
   public Int2ObjectArrayMap<LayerGunShow> getHotbarShow() {
      return this.hotbarShow;
   }

   public float getIronZoom() {
      return this.ironZoom;
   }

   public float getModelFov() {
      return this.modelFov;
   }

   public float getZoomModelFov() {
      return this.zoomModelFov;
   }

   @Nullable
   public AdsPath getAdsPath() {
      AdsPath path = this.display.getAdsPath();
      if (path == null && this.adsPreset != null) {
         path = this.adsPreset.getPath();
      }

      return path != null && path.isValid() ? path : null;
   }

   @Nullable
   public AdsFov getAdsFov() {
      AdsFov fov = this.display.getAdsFov();
      return fov != null ? fov : (this.adsPreset == null ? null : this.adsPreset.getFov());
   }

   public boolean isShowCrosshair() {
      return this.showCrosshair;
   }

   @Nullable
   public ResourceLocation getPlayerAnimator3rd() {
      return this.playerAnimator3rd;
   }

   public boolean is3rdFixedHand() {
      return this.is3rdFixedHand;
   }

   public EnumMap<FireMode, ControllableData> getControllableData() {
      return this.controllableData;
   }

   public AmmoCountStyle getAmmoCountStyle() {
      return this.ammoCountStyle;
   }

   public DamageStyle getDamageStyle() {
      return this.damageStyle;
   }

   @Nullable
   public LaserConfig getLaserConfig() {
      return this.laserConfig;
   }

   public boolean enablesTransparency() {
      return this.enableTransparency;
   }
}

package traben.entity_model_features.models.animation.state;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import traben.entity_model_features.EMF;
import traben.entity_model_features.EMFAnimationApi;
import traben.entity_model_features.EMFManager;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.mod_compat.IrisShadowPassDetection;
import traben.entity_model_features.models.EMFModelMappings;
import traben.entity_model_features.models.EMFModel_ID;
import traben.entity_model_features.models.parts.EMFModelPartRoot;
import traben.entity_model_features.utils.EMFEntity;
import traben.entity_model_features.utils.EMFUtils;
import traben.entity_texture_features.ETF;
import traben.entity_texture_features.config.ETFConfig;
import traben.entity_texture_features.config.ETFConfig.RenderLayerOverride;
import traben.entity_texture_features.features.state.ETFState;

public abstract class EMFState {
   public static final List<EMFAnimationApi.EMFAnimationHook> animationHooks = new ArrayList<>();
   public static float frameCounter = 0.0F;
   public static boolean isLayerPhase = false;
   public static boolean isMainPhase = false;
   public static boolean isInShoulderMethod = false;
   public static boolean isLeftShoulder = false;
   public static boolean isInGui = false;
   public static boolean isInGroundOverride = false;
   public static boolean isOnHead = false;
   public static boolean isInHand = false;
   @Nullable
   public static Boolean isInLeftHand = null;
   public static boolean isInHandItemLayerTransform = false;
   @Nullable
   public static Boolean hasDoneArmOverride = null;
   public static boolean isInItemFrame = false;
   public static boolean modelVariationIgnoresVisibility = false;
   private static final EMFState.EMFStateStaticSnapshot[] SNAPSHOTS = new EMFState.EMFStateStaticSnapshot[128];
   public static boolean announceModels = false;
   public static Set<UUID> entitiesToForceVanillaModel = new HashSet<>();
   public static List<Function<EMFEntity, Boolean>> forceVanillaModelListeners = new ArrayList<>();

   @Nullable
   public static EMFEntityRenderState state() {
      return (EMFEntityRenderState)ETFState.state();
   }

   @Deprecated
   public static EMFEntity emfEntity() {
      EMFEntityRenderState state = state();
      return state != null ? state.emfEntity() : null;
   }

   public static void clear() {
      frameCounter = 0.0F;
      ETFState.clear();
      clearFrameStatics();
   }

   public static void incFrameCount() {
      clearFrameStatics();
      if (!IrisShadowPassDetection.getInstance().inShadowPass()) {
         float inc = frameCounter + 1.0F;
         frameCounter = inc >= 27720.0F ? 0.0F : inc;
      }
   }

   public static float getFrameCounter() {
      return frameCounter;
   }

   public static void clearFrameStatics() {
      isLayerPhase = false;
      isMainPhase = false;
      isInShoulderMethod = false;
      isLeftShoulder = false;
      isInGui = false;
      modelVariationIgnoresVisibility = false;
      isInGroundOverride = false;
      isOnHead = false;
      isInHand = false;
      isInLeftHand = null;
      isInItemFrame = false;
      isInHandItemLayerTransform = false;
      hasDoneArmOverride = null;
   }

   public static EMFState.EMFStateStaticSnapshot captureStatics() {
      int key = (isInShoulderMethod ? 1 : 0)
         | (isLeftShoulder ? 2 : 0)
         | (isInGui ? 4 : 0)
         | (isInGroundOverride ? 8 : 0)
         | (isOnHead ? 16 : 0)
         | (isInHand ? 32 : 0)
         | (isInItemFrame ? 64 : 0);
      EMFState.EMFStateStaticSnapshot snapshot = SNAPSHOTS[key];
      if (snapshot == null) {
         snapshot = new EMFState.EMFStateStaticSnapshot(isInShoulderMethod, isLeftShoulder, isInGui, isInGroundOverride, isOnHead, isInHand, isInItemFrame);
         SNAPSHOTS[key] = snapshot;
      }

      return snapshot;
   }

   public static void anounceModels(EMFEntityRenderState assertEntity) {
      String type = assertEntity.typeString();
      Set<EMFModelPartRoot> debugRoots = EMFManager.getInstance().rootPartsPerEntityTypeForDebug.get(type);
      EMFUtils.chat("§e-----------EMF Debug Printout-------------§r");
      if (debugRoots == null) {
         EMFUtils.chat("\n§c§oThe EMF debug printout did not find any custom models registered to the following entity:\n §3§l§u" + type);
      } else {
         String message = "\n§2§oThe EMF debug printout found the following custom models for the entity:\n §3§l§u"
            + type
            + "§r\n§2§oThis first model is usually the primary model for the entity.";
         EMFUtils.chat(message);
         int count = 1;

         for (EMFModelPartRoot debugRoot : debugRoots) {
            StringBuilder model = new StringBuilder();
            model.append("§eModel #").append(count).append("§r").append(entryAndValue("name", debugRoot.modelName.getfileName() + ".jem"));
            if (debugRoot.modelName.hasFallbackModels()) {
               model.append("\n§eFallback Models:§r");
               debugRoot.modelName.forEachFallback(modelId -> model.append("\n§6 - §r").append(modelId.getfileName()));
            }

            if (debugRoot.directoryContext != null) {
               model.append(entryAndValue("directory", debugRoot.directoryContext.getRelativeDirectoryLocationNoValidation(debugRoot.modelName.getfileName())));
            }

            if (debugRoot.textureOverride != null) {
               model.append(entryAndValue("texture_override", debugRoot.textureOverride.toString()));
            }

            if (debugRoot.variantTester != null) {
               Set<Integer> set = new HashSet<>(debugRoot.allKnownStateVariants.keySet());
               set.remove(0);
               model.append(entryAndValue("model_variants", set.toString()))
                  .append(entryAndValue("current_variant", String.valueOf(debugRoot.currentModelVariant)));
            }

            EMFUtils.chat(model + "\n§6 - parts:§r printed in game log only.");
            EMFUtils.log("\n - parts: " + debugRoot.simplePrintChildren(0));
            count++;
         }
      }

      EMFUtils.chat("\n§e----------------------------------------§r");
      if (!EMFManager.getInstance().modelsAnnounced.isEmpty()) {
         String vanillaMessage = "\n§2§oThe EMF debug printout found the following non-custom models for the entity:\n §3§l§u"
            + type
            + "§r\n§2§oThis first model is usually the primary model for the entity.";
         EMFUtils.chat(vanillaMessage);
         int count = 1;

         for (EMFModel_ID data : EMFManager.getInstance().modelsAnnounced) {
            StringBuilder model = new StringBuilder();
            model.append("\n§eNon-Custom Model #").append(count).append("§r").append(entryAndValue("possible .jem name", data.getDisplayFileName()));
            if (data.hasFallbackModels()) {
               model.append("§eFallback Models:§r");
               data.forEachFallback(modelId -> model.append("\n§6 - §r").append(modelId.getfileName()));
            }

            Map<String, String> map = EMFModelMappings.getMapOf(data, null);
            if (!map.isEmpty()) {
               EMFUtils.chat(model + "\n§6 - part names:§r printed in game log only.");
               StringBuilder parts = new StringBuilder();
               parts.append("\n - part names: ");
               map.forEach((k, v) -> parts.append("\n   | - [").append(k).append(']'));
               EMFUtils.log(parts.toString());
            } else {
               EMFUtils.chat(model.toString());
               EMFUtils.log(" - part names: could not be found. use the 'printout unknown models' setting instead.");
            }
         }

         EMFUtils.chat("\n§e----------------------------------------§r");
         EMFManager.getInstance().modelsAnnounced.clear();
      }

      announceModels = false;
   }

   private static String entryAndValue(String entry, String value) {
      return "\n§6 - " + entry + ":§r " + value;
   }

   public static boolean isEntityForcedToVanillaModel(@NotNull EMFEntityRenderState state) {
      if (entitiesToForceVanillaModel.contains(state.uuid())) {
         return true;
      }

      try {
         EntityType<?> type = state.entityType();
         if (type != null && type.toString().contains("customnpc")) {
            CompoundTag nbtTags = state.nbt();
            if (((LivingEntity)state.entity()).getMaxHealth() == 777.0F
               || nbtTags.contains("PuppetStanding")
               || nbtTags.contains("PuppetMoving")
               || nbtTags.contains("PuppetAttacking")
               || nbtTags.contains("PuppetAnimate")) {
               return true;
            }
         }

         Iterator var6 = forceVanillaModelListeners.iterator();

         Function<EMFEntity, Boolean> check;
         do {
            if (!var6.hasNext()) {
               return ((EMFConfig)EMF.config().getConfig()).onlyClientPlayerModel && state.emfEntity() instanceof Player player && !player.isLocalPlayer();
            }

            check = (Function<EMFEntity, Boolean>)var6.next();
         } while (!check.apply(state.emfEntity()));

         return true;
      } catch (Exception var4) {
         return ((EMFConfig)EMF.config().getConfig()).onlyClientPlayerModel && state.emfEntity() instanceof Player player && !player.isLocalPlayer();
      }
   }

   public static RenderType getLayerFromRecentFactoryOrETFOverrideOrTranslucent(ResourceLocation identifier) {
      EMFEntityRenderState state = state();
      if (state != null && state.layerFactory() != null) {
         return state.layerFactory().apply(identifier);
      }

      RenderLayerOverride layer = ((ETFConfig)ETF.config().getConfig()).getRenderLayerOverride();
      if (layer == null) {
         return RenderType.entityTranslucent(identifier);
      }

      return switch (layer) {
         case TRANSLUCENT -> RenderType.entityTranslucent(identifier);
         case TRANSLUCENT_CULL -> RenderType.entityTranslucentCull(identifier);
         case END -> RenderType.endGateway();
         case OUTLINE -> RenderType.outline(identifier);
         default -> throw new MatchException(null, null);
      };
   }

   public record EMFStateStaticSnapshot(
      boolean isInShoulderMethod,
      boolean isLeftShoulder,
      boolean isInGui,
      boolean isInGroundOverride,
      boolean isOnHead,
      boolean isInHand,
      boolean isInItemFrame
   ) {
      public boolean isDefault() {
         return this == EMFState.SNAPSHOTS[0];
      }

      public void restoreStatics() {
         isInShoulderMethod = this.isInShoulderMethod;
         isLeftShoulder = this.isLeftShoulder;
         isInGui = this.isInGui;
         isInGroundOverride = this.isInGroundOverride;
         isOnHead = this.isOnHead;
         isInHand = this.isInHand;
         isInItemFrame = this.isInItemFrame;
      }
   }
}

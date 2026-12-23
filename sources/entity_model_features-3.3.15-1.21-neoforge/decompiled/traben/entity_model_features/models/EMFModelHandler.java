package traben.entity_model_features.models;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import it.unimi.dsi.fastutil.Pair;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import net.minecraft.ResourceLocationException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.MutableTriple;
import org.jetbrains.annotations.Nullable;
import traben.entity_model_features.EMF;
import traben.entity_model_features.EMFException;
import traben.entity_model_features.EMFManager;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.models.animation.AnimSetupContext;
import traben.entity_model_features.models.animation.EMFAnimationHandler;
import traben.entity_model_features.models.animation.math.asm.ASMParser;
import traben.entity_model_features.models.animation.math.expression_tree.MathComponent;
import traben.entity_model_features.models.animation.math.expression_tree.MathExpressionParser;
import traben.entity_model_features.models.animation.math.expression_tree.OldEMFAnimationHandler;
import traben.entity_model_features.models.animation.math.variables.EMFModelOrRenderVariable;
import traben.entity_model_features.models.jem_objects.EMFJemData;
import traben.entity_model_features.models.parts.EMFModelPart;
import traben.entity_model_features.models.parts.EMFModelPartRoot;
import traben.entity_model_features.models.parts.EMFModelPartVanilla;
import traben.entity_model_features.utils.EMFDirectoryHandler;
import traben.entity_model_features.utils.EMFResourceCaching;
import traben.entity_model_features.utils.EMFUtils;

public class EMFModelHandler {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Pattern BABY_NAME_PATTERN = Pattern.compile(".*_baby($|_\\w*)");
   private static final Pattern COLLAR_NAME_PATTERN = Pattern.compile(".*_collar($|_\\w*)");
   private static final Pattern INVALID_PATH_CHARS = Pattern.compile("[^a-z0-9/._-]");
   private final EMFManager manager;
   private final Map<ModelLayerLocation, Integer> amountOfLayerAttempts = new ConcurrentHashMap<>();
   private boolean traderLlamaHappened = false;
   @Nullable
   private String lastUndeadHorse = null;

   public EMFModelHandler(EMFManager manager) {
      this.manager = manager;
   }

   public static EMFModelHandler getInstance() {
      return EMFManager.getInstance().getModelHandler();
   }

   private boolean isLayerCreationSpammed(ModelLayerLocation layer) {
      int previousAttempts = this.amountOfLayerAttempts.merge(layer, 1, Integer::sum);
      if (previousAttempts <= 100) {
         return false;
      }

      if (previousAttempts == 101) {
         EMFUtils.logError(
            "model attempted creation more than 100 times {"
               + layer.toString()
               + "]. EMF is now ignoring this model. Please inform the mod maker that this is not how entity models are meant to be utilised. They should ALWAYS be stored and reused."
         );
      }

      return true;
   }

   public ModelPart injectIntoModelRootGetter(ModelLayerLocation layer, ModelPart root) {
      EMFConfig config = (EMFConfig)EMF.config().getConfig();
      EMFConfig.CustomEntityModelSupportMode allowedCEM = config.allowedCEM;
      if (!allowedCEM.isOn()) {
         return root;
      }

      if (!EMF.isLoadingPhase && this.isLayerCreationSpammed(layer)) {
         return root;
      }

      String currentSpecifiedModelLoading = this.manager.currentSpecifiedModelLoading.get();
      boolean hasSpecifiedModel = !currentSpecifiedModelLoading.isBlank() && !currentSpecifiedModelLoading.startsWith("emf$");
      ResourceLocation layerModel = layer.getModel();
      String layerName = layer.getLayer();
      boolean isMainLayer = "main".equals(layerName);
      String layerPath = layerModel.getPath();
      String originalLayerBase = layerPath.endsWith("_baby") ? layerPath.substring(0, layerPath.length() - "_baby".length()) : layerPath;
      String originalLayerName = isMainLayer ? layerPath : layerPath + "_" + layerName;
      EMFModel_ID mobNameForFileAndMap = new EMFModel_ID(hasSpecifiedModel ? currentSpecifiedModelLoading : layerPath);

      try {
         EMFManager.lastCreatedRootModelPart = null;
         boolean printing = config.logModelCreationData;
         if (!isMainLayer) {
            mobNameForFileAndMap.setBoth(mobNameForFileAndMap.getfileName() + "_" + layerName);
         }

         boolean modded = !"minecraft".equals(layerModel.getNamespace());
         if (modded) {
            if (!allowedCEM.allowsUnknowns()) {
               return root;
            }

            mobNameForFileAndMap.setBoth(INVALID_PATH_CHARS.matcher(originalLayerName.toLowerCase()).replaceAll("_"));
            mobNameForFileAndMap.namespace = layerModel.getNamespace();
         } else {
            if (!allowedCEM.allowsKnown()) {
               return root;
            }

            this.remapVanillaModelId(mobNameForFileAndMap, originalLayerName, isMainLayer, currentSpecifiedModelLoading, hasSpecifiedModel, root, printing);
         }

         if (config.automaticModelExporting && currentSpecifiedModelLoading.contains(":")) {
            EMFUtils.log("EMF modifiable modded block entity model identified during loading: " + mobNameForFileAndMap.getfileName() + ".jem");
         }

         if (!ResourceLocation.isValidPath(mobNameForFileAndMap.getfileName() + ".jem")) {
            String newValidPath = INVALID_PATH_CHARS.matcher(mobNameForFileAndMap.getfileName()).replaceAll("_");
            mobNameForFileAndMap.setFileName(newValidPath);
         }

         mobNameForFileAndMap.finishAndPrepAutomatedFallbacks();
         if (mobNameForFileAndMap.getfileName().isBlank()) {
            if (mobNameForFileAndMap.hasFallbackModels()) {
               mobNameForFileAndMap = Objects.requireNonNull(mobNameForFileAndMap.getNextFallbackModel(0));
            } else {
               if (originalLayerName.isBlank()) {
                  throw new EMFException("Model name is blank, for input layer: " + layer);
               }

               mobNameForFileAndMap.setFileName(originalLayerName);
            }
         }

         if (!allowedCEM.allowsAll()) {
            boolean known = EMFModelMappings.isKnownMapping(mobNameForFileAndMap);
            boolean allowed = known ? allowedCEM.allowsKnown() : allowedCEM.allowsUnknowns();
            if (!allowed) {
               return root;
            }
         }

         this.manager.cache_LayersByModelName.put(mobNameForFileAndMap.getCacheID(), Pair.of(mobNameForFileAndMap, layer));
         if (printing) {
            EMFUtils.log(" > checking if: [" + mobNameForFileAndMap + "], is allowed as a model name.");
         }

         if (config.isModelDisabled(mobNameForFileAndMap.getMapId())) {
            if (printing) {
               EMFUtils.logWarn(" > Vanilla model used for: [" + mobNameForFileAndMap + "], because it is disabled in EMF's settings or via the API.");
            }

            ((IEMFModelNameContainer)root).emf$insertKnownMappings(mobNameForFileAndMap);
            return root;
         } else {
            Map<String, String> optifinePartNameMap = EMFModelMappings.getMapOf(mobNameForFileAndMap, root);
            if (printing) {
               EMFUtils.log(" >> EMF trying to find model: " + mobNameForFileAndMap.getNamespace() + ":optifine/cem/" + mobNameForFileAndMap + ".jem");
            }

            MutableTriple<EMFJemData, ImmutablePair<EMFDirectoryHandler, EMFDirectoryHandler>, EMFModel_ID> best = getJemAndContext(
               printing, mobNameForFileAndMap, originalLayerBase
            );
            mobNameForFileAndMap.forEachFallback(
               fallbackModelId -> {
                  if (printing) {
                     EMFUtils.log(" >> EMF trying to find fallback model: " + fallbackModelId.getNamespace() + ":optifine/cem/" + fallbackModelId + ".jem");
                  }

                  MutableTriple<EMFJemData, ImmutablePair<EMFDirectoryHandler, EMFDirectoryHandler>, EMFModel_ID> fallback = getJemAndContext(
                     printing, fallbackModelId, originalLayerBase
                  );
                  EMFJemData bestJem = (EMFJemData)best.getLeft();
                  EMFJemData fallbackJem = (EMFJemData)fallback.getLeft();
                  boolean bestIsInvalid = bestJem == null && ((ImmutablePair)best.getMiddle()).getRight() == null;
                  boolean fallbackIsInHigherPack = bestJem != null
                     && fallbackJem != null
                     && fallbackJem.directoryContext.packIndex() > bestJem.directoryContext.packIndex();
                  if (bestIsInvalid || fallbackIsInHigherPack) {
                     best.setLeft(fallbackJem);
                     best.setMiddle((ImmutablePair)fallback.getMiddle());
                     best.setRight(fallbackModelId);
                  }
               }
            );
            EMFJemData jemData = (EMFJemData)best.getLeft();
            ImmutablePair<EMFDirectoryHandler, EMFDirectoryHandler> directoryContextBaseAndVariant = (ImmutablePair<EMFDirectoryHandler, EMFDirectoryHandler>)best.getMiddle();
            EMFModel_ID finalMapData = (EMFModel_ID)best.getRight();
            boolean hasVariants = directoryContextBaseAndVariant.getRight() != null;
            if (jemData != null || hasVariants) {
               if (jemData == null && config.enforceOptifineVariationRequiresDefaultModel_v2) {
                  EMFUtils.logWarn(
                     "The model ["
                        + finalMapData.getfileName()
                        + "] has variation but does not have a default 'base' model, this is not allowed in the OptiFine format.\nYou may disable this requirement in EMF in the 'model > options' settings. Though it is usually best to preserve OptiFine compatibility.\nYou can get a default model by exporting it in the EMF settings via 'models > allmodels > *model* > export'"
                  );
               } else {
                  EMFModelPartRoot emfRoot = this.createEmfRoot(
                     root, jemData, hasVariants, directoryContextBaseAndVariant, finalMapData, optifinePartNameMap, originalLayerBase, modded
                  );
                  if (emfRoot.containsCustomModel) {
                     EMFManager.lastCreatedRootModelPart = emfRoot;
                     this.manager.markEBEJemFoundIfRequired();
                     if ("armor_stand".equals(mobNameForFileAndMap.getMapId())) {
                        hideArmorStandHat(emfRoot);
                     }

                     if (printing) {
                        EMFUtils.logWarn(" > EMF model used for: " + mobNameForFileAndMap);
                     }

                     return emfRoot;
                  }
               }
            }

            if (printing) {
               EMFUtils.logWarn(" > Vanilla model used for: " + mobNameForFileAndMap);
            }

            ((IEMFModelNameContainer)root).emf$insertKnownMappings(mobNameForFileAndMap);
            return root;
         }
      } catch (Exception e) {
         EMFUtils.logWarn("default model returned for " + layer + " due to exception: " + e);
         e.printStackTrace();
         ((IEMFModelNameContainer)root).emf$insertKnownMappings(mobNameForFileAndMap);
         EMFException.recordException(e);
         return root;
      }
   }

   private EMFModelPartRoot createEmfRoot(
      ModelPart root,
      @Nullable EMFJemData jemData,
      boolean hasVariants,
      ImmutablePair<EMFDirectoryHandler, EMFDirectoryHandler> directoryContextBaseAndVariant,
      EMFModel_ID finalMapData,
      Map<String, String> optifinePartNameMap,
      String originalLayerBase,
      boolean modded
   ) throws Exception {
      Set<String> optifinePartNames = new HashSet<>();
      optifinePartNameMap.forEach((optifine, vanilla) -> {
         if (!optifine.equals("EMPTY")) {
            optifinePartNames.add(vanilla);
         }
      });
      EMFModelPartRoot emfRoot = new EMFModelPartRoot(
         finalMapData,
         Objects.requireNonNullElseGet((EMFDirectoryHandler)directoryContextBaseAndVariant.getLeft(), directoryContextBaseAndVariant::getRight),
         root,
         optifinePartNames,
         new HashMap<>()
      );
      if (jemData != null) {
         emfRoot.addAndSetVariantOfJem(jemData, 1);
         this.setupAnimationsFromJemToModel(jemData, emfRoot, 1);
         emfRoot.containsCustomModel = true;
         if (hasVariants) {
            emfRoot.discoverAndInitVariants(originalLayerBase);
         } else if (!modded && jemData.directoryContext.isSubFolder && ((EMFConfig)EMF.config().getConfig()).enforceOptifineSubFoldersVariantOnly) {
            EMFUtils.logError(
               "Error loading ["
                  + jemData.directoryContext.getFinalFileLocation()
                  + "] as it is in a subfolder but does not have any variants. This is not allowed in the OptiFine format. You may disable this requirement in EMF's settings at 'model > OptiFine settings'. Though it is usually best to preserve OptiFine compatibility."
            );
            throw new Exception("Subfolder without variants, OptiFine compat enabled");
         }
      } else {
         emfRoot.setVariant1ToVanilla0();
         emfRoot.discoverAndInitVariants(originalLayerBase);
      }

      emfRoot.setVariantStateTo(1);
      return emfRoot;
   }

   private static void hideArmorStandHat(EMFModelPartRoot emfRoot) {
      try {
         EMFModelPartVanilla toHide = (EMFModelPartVanilla)emfRoot.getChild("hat");
         toHide.allKnownStateVariants.entrySet().forEach(entry -> entry.setValue(entry.getValue().copy(false)));
         toHide.visible = false;
      } catch (Exception var2) {
      }
   }

   private void remapVanillaModelId(
      EMFModel_ID mobNameForFileAndMap,
      String originalLayerName,
      boolean isMainLayer,
      String currentSpecifiedModelLoading,
      boolean hasSpecifiedModel,
      ModelPart root,
      boolean printing
   ) throws EMFException {
      boolean isBaby = false;
      String filename = mobNameForFileAndMap.getfileName();
      if (COLLAR_NAME_PATTERN.matcher(filename).matches()) {
         String baseName = removeFirst(filename, "_collar");
         mobNameForFileAndMap.addFallbackModel(baseName);
         if (isBaby) {
            mobNameForFileAndMap.addFallbackModel(removeFirst(baseName, "_baby"));
         }
      }

      if (filename.startsWith("zombie_horse") || filename.startsWith("skeleton_horse")) {
         this.lastUndeadHorse = filename;
      }

      mobNameForFileAndMap.resetCacheID();
      switch (originalLayerName) {
         case "parrot_shoulder":
            mobNameForFileAndMap.setMapIdAndAddFallbackModel("parrot");
            break;
         case "evoker":
            mobNameForFileAndMap.addFallbackModel("evocation_illager");
            break;
         case "evoker_fangs":
            mobNameForFileAndMap.addFallbackModel("evocation_fangs");
            break;
         case "vindicator":
            mobNameForFileAndMap.addFallbackModel("vindication_illager");
            break;
         case "bed_foot":
            mobNameForFileAndMap.setBoth("bed_foot").addFallbackModel("bed").resetCacheID();
            break;
         case "bed_head":
            mobNameForFileAndMap.setBoth("bed_head").addFallbackModel("bed").resetCacheID();
            break;
         case "book":
            if (currentSpecifiedModelLoading.equals("enchanting_book")) {
               mobNameForFileAndMap.setBoth("enchanting_book", "book").addFallbackModel("book").resetCacheID();
            } else {
               mobNameForFileAndMap.setBoth("lectern_book", "book").addFallbackModel("book").resetCacheID();
            }
            break;
         case "salmon_small":
         case "salmon_large":
            mobNameForFileAndMap.addFallbackModel("salmon");
            break;
         case "breeze_wind_charge":
            mobNameForFileAndMap.setMapIdAndAddFallbackModel("wind_charge");
            break;
         case "creaking_transient":
            mobNameForFileAndMap.setMapIdAndAddFallbackModel("creaking");
            break;
         case "chest":
            mobNameForFileAndMap.setBoth(currentSpecifiedModelLoading.isBlank() ? "chest" : currentSpecifiedModelLoading, "chest");
            if (currentSpecifiedModelLoading.equals("copper_chest")) {
               mobNameForFileAndMap.setMapIdAndAddFallbackModel("chest");
            }

            mobNameForFileAndMap.resetCacheID();
            break;
         case "conduit_cage":
            mobNameForFileAndMap.setBoth("conduit_cage").addFallbackModel("conduit");
            break;
         case "conduit_eye":
            mobNameForFileAndMap.setBoth("conduit_eye").addFallbackModel("conduit");
            break;
         case "conduit_shell":
            mobNameForFileAndMap.setBoth("conduit_shell").addFallbackModel("conduit");
            break;
         case "conduit_wind":
            mobNameForFileAndMap.setBoth("conduit_wind").addFallbackModel("conduit");
            break;
         case "creeper_armor":
            mobNameForFileAndMap.setBoth("creeper_charge");
            break;
         case "creeper_head":
            mobNameForFileAndMap.setBoth("head_creeper");
            break;
         case "decorated_pot_base":
            mobNameForFileAndMap.setBoth("decorated_pot_base").addFallbackModel("decorated_pot");
            break;
         case "decorated_pot_sides":
            mobNameForFileAndMap.setBoth("decorated_pot_sides").addFallbackModel("decorated_pot");
            break;
         case "double_chest_left":
            getDoubleChest(root, mobNameForFileAndMap, currentSpecifiedModelLoading, false, printing);
            break;
         case "double_chest_right":
            getDoubleChest(root, mobNameForFileAndMap, currentSpecifiedModelLoading, true, printing);
            break;
         case "dragon_skull":
            mobNameForFileAndMap.setBoth("head_dragon");
            break;
         case "ender_dragon":
            mobNameForFileAndMap.setBoth("dragon");
            break;
         case "leash_knot":
            mobNameForFileAndMap.setBoth("lead_knot");
            break;
         case "llama":
         case "llama_baby":
            this.traderLlamaHappened = false;
            break;
         case "llama_decor":
            mobNameForFileAndMap.setBoth(this.traderLlamaHappened ? "trader_llama_decor" : "llama_decor").resetCacheID();
            break;
         case "llama_baby_decor":
            mobNameForFileAndMap.setBoth(this.traderLlamaHappened ? "trader_llama_baby_decor" : "llama_baby_decor").resetCacheID();
            break;
         case "chest_minecart":
         case "command_block_minecart":
         case "spawner_minecart":
         case "tnt_minecart":
         case "furnace_minecart":
         case "hopper_minecart":
            mobNameForFileAndMap.setMapIdAndAddFallbackModel("minecart");
            break;
         case "piglin_head":
            mobNameForFileAndMap.setBoth("head_piglin");
            break;
         case "player_head":
            mobNameForFileAndMap.setBoth("head_player");
            break;
         case "player_slim":
            mobNameForFileAndMap.addFallbackModel("player");
            break;
         case "arrow":
            if (currentSpecifiedModelLoading.equals("spectral_arrow")) {
               mobNameForFileAndMap.setBoth("spectral_arrow").resetCacheID().addFallbackModel("arrow");
            }
            break;
         case "boat_water_patch":
            if (currentSpecifiedModelLoading.startsWith("emf$boat$")) {
               String type = currentSpecifiedModelLoading.substring(9);
               mobNameForFileAndMap.setBoth(type + "_boat_patch", "boat_patch").addFallbackModel("boat_patch").resetCacheID();
               this.manager.currentSpecifiedModelLoading.set("");
            } else {
               mobNameForFileAndMap.setBoth("boat_patch");
            }
            break;
         case "pufferfish_big":
            mobNameForFileAndMap.setBoth("puffer_fish_big");
            break;
         case "pufferfish_medium":
            mobNameForFileAndMap.setBoth("puffer_fish_medium");
            break;
         case "pufferfish_small":
            mobNameForFileAndMap.setBoth("puffer_fish_small");
            break;
         case "shulker":
            if (currentSpecifiedModelLoading.equals("shulker_box")) {
               mobNameForFileAndMap.setBoth("shulker_box").resetCacheID();
            }
            break;
         case "skeleton_skull":
            mobNameForFileAndMap.setBoth("head_skeleton");
            break;
         case "sheep_fur":
            mobNameForFileAndMap.setBoth("sheep_wool");
            break;
         case "sheep_wool_undercoat":
         case "sheep_baby_wool_undercoat":
            mobNameForFileAndMap.addFallbackModel(originalLayerName.replace("_wool_undercoat", ""));
            if (originalLayerName.equals("sheep_baby_wool_undercoat")) {
               mobNameForFileAndMap.addFallbackModel("sheep_wool_undercoat");
               mobNameForFileAndMap.addFallbackModel("sheep");
            }
            break;
         case "trader_llama":
         case "trader_llama_baby":
            this.traderLlamaHappened = true;
            break;
         case "tropical_fish_large":
            mobNameForFileAndMap.setBoth("tropical_fish_b");
            break;
         case "tropical_fish_large_pattern":
            mobNameForFileAndMap.setBoth("tropical_fish_pattern_b");
            break;
         case "tropical_fish_small":
            mobNameForFileAndMap.setBoth("tropical_fish_a");
            break;
         case "tropical_fish_small_pattern":
            mobNameForFileAndMap.setBoth("tropical_fish_pattern_a");
            break;
         case "wither_skeleton_skull":
            mobNameForFileAndMap.setBoth("head_wither_skeleton");
            break;
         case "zombie_head":
            mobNameForFileAndMap.setBoth("head_zombie");
            break;
         case "undead_horse_armor":
            if (this.lastUndeadHorse != null) {
               mobNameForFileAndMap.pushNewMainModelAndMapIdAddingOldAsFallback(this.lastUndeadHorse.replace("_baby", "") + "_armor").resetCacheID();
            }
            break;
         case "undead_horse_baby_armor":
            if (this.lastUndeadHorse != null) {
               mobNameForFileAndMap.pushNewMainModelAndMapIdAddingOldAsFallback(this.lastUndeadHorse.replace("_baby", "") + "_baby_armor").resetCacheID();
            }
            break;
         default:
            if (hasSpecifiedModel) {
               handleSpecified(mobNameForFileAndMap, originalLayerName, currentSpecifiedModelLoading);
            } else if (isMainLayer && originalLayerName.contains("/")) {
               handleBoats(originalLayerName, mobNameForFileAndMap);
            }
      }
   }

   private static void handleSpecified(EMFModel_ID mobNameForFileAndMap, String originalLayerName, String currentSpecifiedModelLoading) throws EMFException {
      switch (currentSpecifiedModelLoading) {
         case "sign":
         case "hanging_sign":
            String sign = originalLayerName.replace("sign/standing/", "").replace("sign/wall/", "").replace("hanging_sign/", "");
            if (originalLayerName.startsWith("sign/standing/")) {
               sign = sign + "_sign";
               mobNameForFileAndMap.setFileName(sign).setMapIdAndAddFallbackModel("sign").resetCacheID();
            } else if (originalLayerName.startsWith("sign/wall/")) {
               sign = sign + "_wall_sign";
               mobNameForFileAndMap.setFileName(sign).setMapIdAndAddFallbackModel("wall_sign").setMapIdAndAddFallbackModel("sign").resetCacheID();
            } else {
               sign = sign + "_hanging_sign";
               mobNameForFileAndMap.setFileName(sign).setMapIdAndAddFallbackModel("hanging_sign").resetCacheID();
            }
            break;
         default:
            if (((EMFConfig)EMF.config().getConfig()).automaticModelExporting) {
               EMFUtils.log("EMF unknown modifiable block entity model identified during loading: " + currentSpecifiedModelLoading + ".jem");
            }

            mobNameForFileAndMap.setFileName(currentSpecifiedModelLoading)
               .setMapIdAndAddFallbackModel(currentSpecifiedModelLoading, originalLayerName)
               .resetCacheID();
      }
   }

   private static void handleBoats(String originalLayerName, EMFModel_ID mobNameForFileAndMap) throws EMFException {
      String jem;
      if (originalLayerName.startsWith("chest_boat/")) {
         jem = originalLayerName.startsWith("chest_boat/bamboo") ? "chest_raft" : "chest_boat";
      } else {
         if (!originalLayerName.startsWith("boat/")) {
            return;
         }

         jem = originalLayerName.startsWith("boat/bamboo") ? "raft" : "boat";
      }

      mobNameForFileAndMap.setMapIdAndAddFallbackModel(jem);
      String type = mobNameForFileAndMap.getfileName().split("/")[1];
      mobNameForFileAndMap.setFileName(type + "_" + jem).resetCacheID();
   }

   private static MutableTriple<EMFJemData, ImmutablePair<EMFDirectoryHandler, EMFDirectoryHandler>, EMFModel_ID> getJemAndContext(
      boolean printing, EMFModel_ID mobNameForFileAndMap, String possibleBasePropertiesName
   ) {
      EMFDirectoryHandler baseModelDir = EMFDirectoryHandler.getDirectoryManagerOrNull(
         printing, mobNameForFileAndMap.getNamespace(), mobNameForFileAndMap.getfileName(), ".jem"
      );
      EMFDirectoryHandler propertiesOrSecondDir = EMFDirectoryHandler.getDirectoryManagerOrNull(
         printing, mobNameForFileAndMap.getNamespace(), mobNameForFileAndMap.getfileName(), ".properties"
      );
      if (propertiesOrSecondDir == null) {
         propertiesOrSecondDir = EMFDirectoryHandler.getDirectoryManagerOrNull(
            printing, mobNameForFileAndMap.getNamespace(), mobNameForFileAndMap.getfileName(), "2.jem"
         );
      }

      if (baseModelDir != null && !baseModelDir.validForThisBase(propertiesOrSecondDir)) {
         propertiesOrSecondDir = null;
      }

      EMFJemData jemDataFirst = baseModelDir == null ? null : getJemDataWithDirectory(baseModelDir, mobNameForFileAndMap);
      return MutableTriple.of(jemDataFirst, ImmutablePair.of(baseModelDir, propertiesOrSecondDir), mobNameForFileAndMap);
   }

   private static void getDoubleChest(ModelPart root, EMFModel_ID mobNameForFileAndMap, String currentSpecifiedModelLoading, boolean isRight, boolean printing) throws EMFException {
      String thisSide = isRight ? "right" : "left";
      String otherSide = isRight ? "left" : "right";
      mobNameForFileAndMap.setBoth(currentSpecifiedModelLoading + "_large", "double_chest_" + thisSide);
      if (((EMFConfig)EMF.config().getConfig()).doubleChestAnimFix) {
         if (printing) {
            EMFUtils.log("injecting empty " + otherSide + " side parts into 'double chest' for animation purposes");
         }

         Map<String, ModelPart> newChildren = new HashMap<>(root.children);
         newChildren.putIfAbsent("lid_" + otherSide, new ModelPart(List.of(), Map.of()));
         newChildren.putIfAbsent("base_" + otherSide, new ModelPart(List.of(), Map.of()));
         newChildren.putIfAbsent("knob_" + otherSide, new ModelPart(List.of(), Map.of()));
         root.children = newChildren;
      }

      mobNameForFileAndMap.addFallbackModel(mobNameForFileAndMap.namespace, mobNameForFileAndMap.getfileName());
      if (currentSpecifiedModelLoading.equals("copper_chest")) {
         mobNameForFileAndMap.addFallbackModel("chest_" + thisSide);
         mobNameForFileAndMap.addFallbackModel("chest_large");
      }

      mobNameForFileAndMap.setFileName(currentSpecifiedModelLoading + "_" + thisSide).resetCacheID();
   }

   @Nullable
   public static EMFJemData getJemDataWithDirectory(EMFDirectoryHandler jemDirectory, EMFModel_ID mobModelIDInfo) {
      EMFManager manager = EMFManager.getInstance();
      String pathOfJem = jemDirectory.getFinalFileLocation();
      EMFJemData cached = manager.cache_JemDataByFileName.get(pathOfJem);
      if (cached != null) {
         return cached;
      }

      boolean print = ((EMFConfig)EMF.config().getConfig()).logModelCreationData;

      try {
         ResourceLocation jemLoc = EMFUtils.res(pathOfJem);
         ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
         if (!EMFResourceCaching.resourceExists(resourceManager, jemLoc)) {
            if (print) {
               EMFUtils.log(pathOfJem + ", .jem read failed " + pathOfJem + " does not exist", false);
            }

            return null;
         }

         if (print) {
            EMFUtils.log(pathOfJem + ", .jem read success " + pathOfJem + " exists", false);
         }

         Optional<Resource> res = resourceManager.getResource(jemLoc);
         if (res.isEmpty()) {
            return null;
         }

         BufferedReader reader = new BufferedReader(new InputStreamReader(res.get().open()));

         EMFJemData jem;
         try {
            jem = (EMFJemData)GSON.fromJson(reader, EMFJemData.class);
         } catch (Throwable var14) {
            try {
               reader.close();
            } catch (Throwable var13) {
               var14.addSuppressed(var13);
            }

            throw var14;
         }

         reader.close();
         jem.prepare(jemDirectory, mobModelIDInfo);
         manager.anyJemLoaded = true;
         if (mobModelIDInfo.areBothSame()) {
            manager.cache_JemDataByFileName.put(pathOfJem, jem);
         }

         return jem;
      } catch (ResourceLocationException | FileNotFoundException e) {
         if (print) {
            EMFUtils.log(pathOfJem + ", .jem failed to load: " + e, false);
         }
      } catch (Exception e) {
         EMFUtils.log(pathOfJem + ", .jem failed to load: " + e, false);
         e.printStackTrace();
         EMFException.recordException(e);
      }

      return null;
   }

   public void setupAnimationsFromJemToModel(EMFJemData jemData, EMFModelPartRoot emfRootPart, int variantNum) {
      boolean printing = ((EMFConfig)EMF.config().getConfig()).logModelCreationData;
      HashMap<String, EMFModelPart> allPartsBySingleAndFullHeirachicalId = new HashMap<>();
      allPartsBySingleAndFullHeirachicalId.put("root", emfRootPart);
      allPartsBySingleAndFullHeirachicalId.putAll(
         emfRootPart.getAllChildPartsAsAnimationMap("", variantNum, EMFModelMappings.getMapOf(emfRootPart.modelName, null))
      );
      OldEMFAnimationHandler oldAnimationHandler = new OldEMFAnimationHandler(jemData.directoryContext.getFileNameWithType());
      AnimSetupContext context = new AnimSetupContext(jemData.directoryContext.getFileNameWithType(), oldAnimationHandler, allPartsBySingleAndFullHeirachicalId);
      if (printing) {
         EMFUtils.log(" > finalAnimationsForModel =");

         for (List<LinkedHashMap<String, String>> animList : jemData.getAllTopLevelAnimationsByVanillaPartName().values()) {
            for (LinkedHashMap<String, String> animMap : animList) {
               for (Entry<String, String> entry : animMap.entrySet()) {
                  EMFUtils.log(" >> " + entry.getKey() + " = " + entry.getValue());
               }
            }
         }
      }

      for (List<LinkedHashMap<String, String>> animList : jemData.getAllTopLevelAnimationsByVanillaPartName().values()) {
         for (LinkedHashMap<String, String> animMap : animList) {
            for (Entry<String, String> animationLine : animMap.entrySet()) {
               String animKey = animationLine.getKey();
               if (printing) {
                  EMFUtils.log("parsing animation value: [" + animKey + "]");
               }

               String[] animKeyParts = animKey.split("\\.");
               String modelId = animKeyParts[0];
               String modelVariable = animKeyParts[1];
               EMFModelOrRenderVariable thisVariable = EMFModelOrRenderVariable.get(modelVariable);
               if (thisVariable == null) {
                  thisVariable = EMFModelOrRenderVariable.getRenderVariable(animKey);
               }

               EMFModelPart thisPart = "render".equals(modelId) ? null : context.getModelFromHierarchicalId(modelId);
               oldAnimationHandler.addAnimLineData(new EMFAnimationHandler.AnimLineData(animKey, animationLine.getValue(), thisPart, thisVariable));
            }
         }
      }

      if (!oldAnimationHandler.lines().isEmpty()) {
         EMFAnimationHandler asmHandler = null;
         this.manager.isAnimationValidationPhase = true;

         try {
            for (EMFAnimationHandler.AnimLineData line : oldAnimationHandler.lines()) {
               context.animKey = line.animKey;
               MathComponent emfCalculator = MathExpressionParser.getOptimizedExpression(line.expression, false, context);
               context.animKey = null;
               if (emfCalculator == MathExpressionParser.NULL_EXPRESSION) {
                  EMFUtils.logError(
                     "animation was invalid: [" + line.animKey + "] = [" + line.expression + "] in model [" + oldAnimationHandler.modelName + "]"
                  );
                  return;
               }

               oldAnimationHandler.addParsedLine(line, emfCalculator);
            }

            if (((EMFConfig)EMF.config().getConfig()).asmMaths) {
               asmHandler = ASMParser.getOrNull(oldAnimationHandler, context);
               if (asmHandler == null) {
                  EMFUtils.logError("ASM animation was invalid: for model [" + oldAnimationHandler.modelName + "]");
                  return;
               }
            }
         } finally {
            this.manager.isAnimationValidationPhase = false;
         }

         EMFAnimationHandler handler = asmHandler == null ? oldAnimationHandler : asmHandler;
         if (handler.finishAndValidate()) {
            emfRootPart.receiveAnimationHandler(variantNum, handler);
         }
      }
   }

   private static String removeFirst(String value, String target) {
      int index = value.indexOf(target);
      return index < 0 ? value : value.substring(0, index) + value.substring(index + target.length());
   }
}

package traben.entity_model_features.models.animation.math.variables;

import com.demonwav.mcdev.annotations.Translatable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import traben.entity_model_features.EMF;
import traben.entity_model_features.EMFManager;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.models.animation.AnimSetupContext;
import traben.entity_model_features.models.animation.math.EMFMath;
import traben.entity_model_features.models.animation.math.expression_tree.MathComponent;
import traben.entity_model_features.models.animation.math.expression_tree.MathConstant;
import traben.entity_model_features.models.animation.math.expression_tree.MathValue;
import traben.entity_model_features.models.animation.math.expression_tree.MathVariable;
import traben.entity_model_features.models.animation.math.variables.factories.GlobalVariableFactory;
import traben.entity_model_features.models.animation.math.variables.factories.ModelPartVariableFactory;
import traben.entity_model_features.models.animation.math.variables.factories.ModelVariableFactory;
import traben.entity_model_features.models.animation.math.variables.factories.RenderVariableFactory;
import traben.entity_model_features.models.animation.math.variables.factories.UniqueVariableFactory;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_model_features.utils.EMFUtils;

public final class VariableRegistry {
   private static final VariableRegistry INSTANCE = new VariableRegistry();
   private final Map<String, MathComponent> singletonVariables = new HashMap<>();
   private final Map<String, String> singletonVariableExplanationTranslationKeys = new HashMap<>();
   private final List<UniqueVariableFactory> uniqueVariableFactories = new ArrayList<>();
   public final Map<String, BooleanSupplier> singletonASMVariablesBool = new HashMap<>();
   public final Map<String, MathValue.ResultSupplier> singletonASMVariablesFloat = new HashMap<>();

   public BooleanSupplier getASMVarBoolOrDefault(String varKey, AnimSetupContext context) {
      BooleanSupplier simple = this.singletonASMVariablesBool.get(varKey);
      if (simple == null) {
         for (UniqueVariableFactory uniqueVariableFactory : this.uniqueVariableFactories) {
            if (uniqueVariableFactory.createsThisVariable(varKey)) {
               BooleanSupplier supplier = uniqueVariableFactory.getASMBoolSupplierOrNull(varKey, context);
               if (supplier != null) {
                  return supplier;
               }
            }
         }

         return () -> false;
      } else {
         return simple;
      }
   }

   public MathValue.ResultSupplier getASMVarFloatOrDefault(String varKey, AnimSetupContext context) {
      MathValue.ResultSupplier simple = this.singletonASMVariablesFloat.get(varKey);
      if (simple == null) {
         for (UniqueVariableFactory uniqueVariableFactory : this.uniqueVariableFactories) {
            if (uniqueVariableFactory.createsThisVariable(varKey)) {
               MathValue.ResultSupplier supplier = uniqueVariableFactory.getASMFloatSupplierOrNull(varKey, context);
               if (supplier != null) {
                  return supplier;
               }
            }
         }

         return () -> 0.0F;
      } else {
         return simple;
      }
   }

   private VariableRegistry() {
      this.singletonVariables.put("pi", new MathConstant((float) Math.PI));
      this.singletonVariables.put("-pi", new MathConstant((float) -Math.PI));
      this.singletonVariableExplanationTranslationKeys.put("pi", emfTranslationKey("pi"));
      this.singletonVariables.put("e", new MathConstant((float) Math.E));
      this.singletonVariables.put("-e", new MathConstant((float) -Math.E));
      this.singletonVariableExplanationTranslationKeys.put("e", emfTranslationKey("e"));
      this.singletonVariables.put("true", new MathConstant(Float.POSITIVE_INFINITY));
      this.singletonVariables.put("!true", new MathConstant(Float.NEGATIVE_INFINITY));
      this.singletonVariableExplanationTranslationKeys.put("true", emfTranslationKey("true"));
      this.singletonVariables.put("false", new MathConstant(Float.NEGATIVE_INFINITY));
      this.singletonVariables.put("!false", new MathConstant(Float.POSITIVE_INFINITY));
      this.singletonVariableExplanationTranslationKeys.put("false", emfTranslationKey("false"));
      this.registerSimpleFloatVariable("limb_swing", EMFMath::getLimbAngle);
      this.registerSimpleFloatVariable("frame_time", EMFMath::getFrameTime);
      this.registerSimpleFloatVariable("limb_speed", EMFMath::getLimbDistance);
      this.registerSimpleFloatVariable("age", EMFMath::getAge);
      this.registerSimpleFloatVariable("head_pitch", EMFMath::getHeadPitch);
      this.registerSimpleFloatVariable("head_yaw", EMFMath::getHeadYaw);
      this.registerSimpleFloatVariable("swing_progress", EMFMath::getSwingProgress);
      this.registerSimpleFloatVariable("hurt_time", EMFMath::getHurtTime);
      this.registerSimpleFloatVariable("dimension", EMFMath::getDimension);
      this.registerSimpleFloatVariable("time", () -> EMFMath.getTime(EMFState.state()));
      this.registerSimpleFloatVariable("player_pos_x", emfTranslationKey("player_pos"), EMFMath::getPlayerX);
      this.registerSimpleFloatVariable("player_pos_y", emfTranslationKey("player_pos"), EMFMath::getPlayerY);
      this.registerSimpleFloatVariable("player_pos_z", emfTranslationKey("player_pos"), EMFMath::getPlayerZ);
      this.registerSimpleFloatVariable("pos_x", emfTranslationKey("pos"), EMFMath::getEntityX);
      this.registerSimpleFloatVariable("pos_y", emfTranslationKey("pos"), EMFMath::getEntityY);
      this.registerSimpleFloatVariable("pos_z", emfTranslationKey("pos"), EMFMath::getEntityZ);
      this.registerSimpleFloatVariable("player_rot_x", emfTranslationKey("player_rot"), EMFMath::getPlayerRX);
      this.registerSimpleFloatVariable("player_rot_y", emfTranslationKey("player_rot"), EMFMath::getPlayerRY);
      this.registerSimpleFloatVariable("rot_x", emfTranslationKey("rot"), EMFMath::getEntityRX);
      this.registerSimpleFloatVariable("rot_y", emfTranslationKey("rot"), EMFMath::getEntityRY);
      this.registerSimpleFloatVariable("health", EMFMath::getHealth);
      this.registerSimpleFloatVariable("death_time", EMFMath::getDeathTime);
      this.registerSimpleFloatVariable("anger_time", EMFMath::getAngerTime);
      this.registerSimpleFloatVariable("max_health", EMFMath::getMaxHealth);
      this.registerSimpleFloatVariable("id", EMFMath::getId);
      this.registerSimpleFloatVariable("day_time", EMFMath::getDayTime);
      this.registerSimpleFloatVariable("day_count", EMFMath::getDayCount);
      this.registerSimpleFloatVariable("rule_index", EMFMath::getRuleIndex);
      this.registerSimpleFloatVariable("anger_time_start", EMFMath::getAngerTimeStart);
      this.registerSimpleFloatVariable("move_forward", EMFMath::getMoveForward);
      this.registerSimpleFloatVariable("move_strafing", EMFMath::getMoveStrafe);
      this.registerSimpleFloatVariable("height_above_ground", EMFMath::getHeightAboveGround);
      this.registerSimpleFloatVariable("fluid_depth", EMFMath::getFluidDepth);
      this.registerSimpleFloatVariable("fluid_depth_down", EMFMath::getFluidDepthDown);
      this.registerSimpleFloatVariable("fluid_depth_up", EMFMath::getFluidDepthUp);
      this.registerSimpleFloatVariable("nan", () -> EMFManager.getInstance().isAnimationValidationPhase ? 0.0F : Float.NaN);
      this.registerSimpleFloatVariable(
         "distance", () -> EMFState.emfEntity() == null ? 0.0F : EMFState.emfEntity().etf$distanceTo(Minecraft.getInstance().player)
      );
      this.registerSimpleFloatVariable("frame_counter", EMFState::getFrameCounter);
      this.registerSimpleBoolVariable("is_hovered", EMFMath::isClientHovered);
      this.registerSimpleBoolVariable("is_paused", () -> Minecraft.getInstance().isPaused());
      this.registerSimpleBoolVariable("is_first_person_hand", () -> {
         EMFEntityRenderState state = EMFState.state();
         return state != null && state.isFirstPersonHand();
      });
      this.registerSimpleBoolVariable(
         "is_right_handed",
         () -> EMFState.emfEntity() == null ? false : EMFState.emfEntity() instanceof LivingEntity entity && entity.getMainArm() == HumanoidArm.RIGHT
      );
      this.registerSimpleBoolVariable("is_swinging_right_arm", () -> EMFMath.isSwingingArm(true));
      this.registerSimpleBoolVariable("is_swinging_left_arm", () -> EMFMath.isSwingingArm(false));
      this.registerSimpleBoolVariable("is_holding_item_right", () -> EMFMath.isHoldingItem(true));
      this.registerSimpleBoolVariable("is_holding_item_left", () -> EMFMath.isHoldingItem(false));
      this.registerSimpleBoolVariable("is_using_item", EMFMath::isUsingItem);
      this.registerSimpleBoolVariable(
         "is_swimming", () -> EMFState.emfEntity() == null ? false : EMFState.emfEntity() instanceof Entity entity && entity.isSwimming()
      );
      this.registerSimpleBoolVariable(
         "is_gliding", () -> EMFState.emfEntity() == null ? false : EMFState.emfEntity() instanceof LivingEntity entity && entity.isFallFlying()
      );
      this.registerSimpleBoolVariable(
         "is_blocking", () -> EMFState.emfEntity() == null ? false : EMFState.emfEntity() instanceof LivingEntity livingEntity && livingEntity.isBlocking()
      );
      this.registerSimpleBoolVariable(
         "is_crawling", () -> EMFState.emfEntity() == null ? false : EMFState.emfEntity() instanceof Entity entity && entity.isVisuallyCrawling()
      );
      this.registerSimpleBoolVariable("is_climbing", EMFMath::isClimbing);
      this.registerSimpleBoolVariable("is_child", EMFMath::isChild);
      this.registerSimpleBoolVariable("is_in_water", EMFMath::isInWater);
      this.registerSimpleBoolVariable("is_riding", EMFMath::isRiding);
      this.registerSimpleBoolVariable("is_on_ground", EMFMath::isOnGround);
      this.registerSimpleBoolVariable("is_burning", EMFMath::isBurning);
      this.registerSimpleBoolVariable("is_alive", EMFMath::isAlive);
      this.registerSimpleBoolVariable("is_glowing", EMFMath::isGlowing);
      this.registerSimpleBoolVariable("is_aggressive", EMFMath::isAggressive);
      this.registerSimpleBoolVariable("is_hurt", EMFMath::isHurt);
      this.registerSimpleBoolVariable("is_in_hand", EMFMath::isInHand);
      this.registerSimpleBoolVariable("is_in_item_frame", EMFMath::isInItemFrame);
      this.registerSimpleBoolVariable("is_in_ground", EMFMath::isInGround);
      this.registerSimpleBoolVariable("is_in_gui", EMFMath::isInGui);
      this.registerSimpleBoolVariable("is_in_lava", EMFMath::isInLava);
      this.registerSimpleBoolVariable("is_invisible", EMFMath::isInvisible);
      this.registerSimpleBoolVariable("is_on_head", EMFMath::isOnHead);
      this.registerSimpleBoolVariable("is_on_shoulder", EMFMath::isOnShoulder);
      this.registerSimpleBoolVariable("is_ridden", EMFMath::isRidden);
      this.registerSimpleBoolVariable("is_sitting", EMFMath::isSitting);
      this.registerSimpleBoolVariable("is_sneaking", EMFMath::isSneaking);
      this.registerSimpleBoolVariable("is_sprinting", EMFMath::isSprinting);
      this.registerSimpleBoolVariable("is_tamed", EMFMath::isTamed);
      this.registerSimpleBoolVariable("is_wet", EMFMath::isWet);
      this.registerSimpleBoolVariable("is_jumping", EMFMath::isJumping);
      this.registerSimpleBoolVariable("is_player_first_person", () -> Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON);
      this.registerSimpleBoolVariable("is_player_third_person", () -> Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK);
      this.registerSimpleBoolVariable("is_player_third_person_reversed", () -> Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_FRONT);
      this.registerContextVariable(new ModelPartVariableFactory());
      this.registerContextVariable(new ModelVariableFactory());
      this.registerContextVariable(new RenderVariableFactory());
      this.registerContextVariable(new GlobalVariableFactory());
      this.registerSimpleSpellingErrorWarning(
         new String[]{
            "is_agressive",
            "is_aggressive",
            "is_aggresive",
            "is_aggressive",
            "is_agresive",
            "is_aggressive",
            "is_riden",
            "is_ridden",
            "frame_count",
            "frame_counter"
         }
      );
   }

   private static String emfTranslationKey(String key) {
      return "entity_model_features.config.variable_explanation." + key;
   }

   public static VariableRegistry getInstance() {
      return INSTANCE;
   }

   public Map<String, String> getSingletonVariableExplanationTranslationKeys() {
      return this.singletonVariableExplanationTranslationKeys;
   }

   public List<UniqueVariableFactory> getUniqueVariableFactories() {
      return this.uniqueVariableFactories;
   }

   public void registerContextVariable(UniqueVariableFactory factory) {
      if (factory == null) {
         EMFUtils.logWarn("Tried to register a null context variable factory");
      } else if (this.uniqueVariableFactories.contains(factory)) {
         EMFUtils.logWarn("Tried to register a duplicate context variable factory: " + factory.getClass().getName());
      } else {
         this.uniqueVariableFactories.add(factory);
      }
   }

   private void registerSimpleFloatVariable(String variableName, MathValue.ResultSupplier supplier) {
      this.registerSimpleFloatVariable(variableName, emfTranslationKey(variableName), supplier);
   }

   public void registerSimpleFloatVariable(String variableName, @Translatable String explanationTranslationKey, MathValue.ResultSupplier supplier) {
      if (this.singletonVariables.containsKey(variableName)) {
         EMFUtils.log("Duplicate variable: " + variableName + ". ignoring duplicate");
      } else {
         this.singletonVariables.put(variableName, new MathVariable(variableName, false, supplier));
         this.singletonVariables.put("-" + variableName, new MathVariable("-" + variableName, true, supplier));
         this.singletonVariableExplanationTranslationKeys.put(variableName, explanationTranslationKey);
         this.singletonASMVariablesFloat.put(variableName, supplier);
      }
   }

   private void registerSimpleSpellingErrorWarning(String[] warns) {
      if (warns.length % 2 != 0) {
         throw new IllegalArgumentException("registerSimpleSpellingErrorWarning must have an even number of elements");
      }

      for (int i = 0; i < warns.length; i += 2) {
         String variableName = warns[i];
         String correction = warns[i + 1];
         this.singletonVariables.put(variableName, new MathVariable(variableName, false, () -> {
            if (this.printing()) {
               EMFUtils.logError("Math spelling error: [" + variableName + "]. You probably meant: [" + correction + "].");
            }

            return Float.NaN;
         }));
      }
   }

   private void registerSimpleBoolVariable(String variableName, BooleanSupplier boolGetter) {
      this.registerSimpleBoolVariable(variableName, emfTranslationKey(variableName), boolGetter);
   }

   public void registerSimpleBoolVariable(String variableName, @Translatable String explanationTranslationKey, BooleanSupplier boolGetter) {
      if (this.singletonVariables.containsKey(variableName)) {
         if (this.printing()) {
            EMFUtils.log("Duplicate variable: " + variableName + ". ignoring duplicate");
         }
      } else {
         this.singletonVariables.put(variableName, new MathVariable(variableName, () -> MathValue.fromBoolean(boolGetter)));
         this.singletonVariables.put("!" + variableName, new MathVariable("!" + variableName, () -> MathValue.invertBoolean(boolGetter)));
         this.singletonVariableExplanationTranslationKeys.put(variableName, explanationTranslationKey);
         this.singletonASMVariablesBool.put(variableName, boolGetter);
      }
   }

   public MathComponent getVariable(String variableName, boolean isNegative, AnimSetupContext context) {
      try {
         String variableWithNegative = isNegative ? "-" + variableName : variableName;
         if (this.singletonVariables.containsKey(variableWithNegative)) {
            return this.singletonVariables.get(variableWithNegative);
         }

         boolean invertBooleans = variableName.startsWith("!");
         String variableNameWithoutBooleanInvert = invertBooleans ? variableName.substring(1) : variableName;

         for (UniqueVariableFactory uniqueVariableFactory : this.uniqueVariableFactories) {
            if (uniqueVariableFactory.createsThisVariable(variableNameWithoutBooleanInvert)) {
               MathValue.ResultSupplier supplier = uniqueVariableFactory.getSupplierOrNull(variableNameWithoutBooleanInvert, context);
               if (supplier != null) {
                  return new MathVariable(variableName, isNegative, invertBooleans ? () -> MathValue.invertBoolean(supplier) : supplier);
               }
            }
         }

         if (this.printing()) {
            EMFUtils.logError(
               "Variable ["
                  + variableName
                  + "] not found in animation ["
                  + context.animKey
                  + "] of model ["
                  + context.modelName
                  + "]. EMF will treat the variable as zero."
            );
         }
      } catch (Exception e) {
         if (this.printing()) {
            EMFUtils.logError(
               "Error finding variable: ["
                  + variableName
                  + "] in animation ["
                  + context.animKey
                  + "] of model ["
                  + context.modelName
                  + "]. EMF will treat the variable as zero."
            );
         }
      }

      return new MathVariable(
         variableName, isNegative, variableName.startsWith("is_") ? MathConstant.FALSE_CONST.getResultSupplier() : MathConstant.ZERO_CONST.getResultSupplier()
      );
   }

   private boolean printing() {
      return ((EMFConfig)EMF.config().getConfig()).logModelCreationData;
   }
}

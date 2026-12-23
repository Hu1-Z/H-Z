package traben.entity_model_features.models.animation.state;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import traben.entity_model_features.EMF;
import traben.entity_model_features.EMFManager;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.models.parts.EMFModelPartRoot;
import traben.entity_model_features.utils.EMFEntity;
import traben.entity_model_features.utils.EMFLODHandler;
import traben.entity_texture_features.features.state.ETFEntityRenderState;
import traben.entity_texture_features.utils.ETFEntity;
import traben.entity_texture_features.utils.UScreen;

public interface EMFEntityRenderState extends ETFEntityRenderState {
   @Deprecated
   EMFEntity emfEntity();

   boolean isManualPlayerState();

   void setManualPlayerState(boolean var1);

   @Nullable
   static EMFEntityRenderState manualPlayerState() {
      if (Minecraft.getInstance().player == null) {
         return null;
      }

      EMFEntityRenderState state = (EMFEntityRenderState)ETFEntityRenderState.forEntity((ETFEntity)Minecraft.getInstance().player);
      state.setManualPlayerState(true);
      return state;
   }

   double prevX();

   double x();

   double prevY();

   double y();

   double prevZ();

   double z();

   float prevPitch();

   float pitch();

   boolean isTouchingWater();

   boolean isOnFire();

   boolean hasVehicle();

   boolean isOnGround();

   boolean isAlive();

   boolean isGlowing();

   boolean isInLava();

   boolean isInvisible();

   boolean hasPassengers();

   boolean isSneaking();

   boolean isSprinting();

   boolean isWet();

   float age();

   float yaw();

   Vec3 emfVelocity();

   String typeString();

   Map<String, Float> variableMap();

   Function<ResourceLocation, RenderType> layerFactory();

   void setLayerFactory(Function<ResourceLocation, RenderType> var1);

   void setBipedPose(EMFBipedPose var1);

   @Nullable
   EMFBipedPose getBipedPose();

   boolean isFirstPersonHand();

   void setIsFirstPersonHand(boolean var1);

   float shadowSize();

   void setShadowSize(float var1);

   float shadowOpacity();

   void setShadowOpacity(float var1);

   float shadowX();

   void setShadowX(float var1);

   float shadowZ();

   void setShadowZ(float var1);

   float limbAngle();

   void setLimbAngle(float var1);

   float limbDistance();

   void setLimbDistance(float var1);

   float headYaw();

   void setHeadYaw(float var1);

   float headPitch();

   void setHeadPitch(float var1);

   default boolean needsToModifyShadow() {
      return !Float.isNaN(this.shadowSize()) || !Float.isNaN(this.shadowOpacity()) || !Float.isNaN(this.shadowX()) || !Float.isNaN(this.shadowZ());
   }

   float fireX();

   void setFireX(float var1);

   float fireY();

   void setFireY(float var1);

   float fireZ();

   void setFireZ(float var1);

   float fireHeight();

   void setFireHeight(float var1);

   float fireScale();

   void setFireScale(float var1);

   default boolean needsToModifyFire() {
      return !Float.isNaN(this.fireScale())
         || !Float.isNaN(this.fireHeight())
         || !Float.isNaN(this.fireX())
         || !Float.isNaN(this.fireY())
         || !Float.isNaN(this.fireZ());
   }

   boolean skipModelVariate();

   void setSkipModelVariate(boolean var1);

   default boolean isLevellessBlockEntity() {
      return this.isBlockEntity()
         && this.emfEntity() instanceof BlockEntity blockEntity
         && !blockEntity.hasLevel()
         && !EMFState.isInItemFrame
         && !EMFState.isInHand
         && !EMFState.isOnHead;
   }

   boolean isSubmit();

   void setSubmit(boolean var1);

   EMFState.EMFStateStaticSnapshot getEMFStateSnapshot();

   void setEMFStateSnapshot(EMFState.EMFStateStaticSnapshot var1);

   default void activate(boolean inMount) {
      super.activate(inMount);
      if (!this.isSubmit()) {
         if (inMount) {
            this.setEMFStateSnapshot(EMFState.captureStatics());
         } else if (this.getEMFStateSnapshot() != null) {
            this.getEMFStateSnapshot().restoreStatics();
         }
      }

      EMFManager.getInstance().entityRenderCount++;
      if (inMount && (!EMFState.isLayerPhase || EMFState.isInShoulderMethod)) {
         if (EMFState.isInGui && UScreen.currentScreen() != null) {
            this.setLimbAngle(0.0F);
            this.setLimbDistance(0.0F);
         } else {
            this.setLimbAngle(Float.NaN);
            this.setLimbDistance(Float.NaN);
         }

         this.setHeadYaw(Float.NaN);
         this.setHeadPitch(Float.NaN);
         if (this.entity() instanceof Arrow) {
            this.setLayerFactory(RenderType::entityCutout);
         } else if (this.isBlockEntity()) {
            this.setLayerFactory(RenderType::entitySolid);
         }

         boolean playerNeedsReset = this.emfEntity() instanceof Player
            && ((EMFConfig)EMF.config().getConfig()).resetPlayerModelEachRender_v2
            && !this.isFirstPersonHand();
         if (!this.skipModelVariate() || playerNeedsReset) {
            Set<EMFModelPartRoot> roots = EMFManager.getInstance().rootPartsPerEntityTypeForVariation.get(this.typeString());
            if (roots != null) {
               if (this.isLevellessBlockEntity()) {
                  roots.forEach(root -> root.setVariantStateTo(1));
               } else {
                  if (!this.skipModelVariate()) {
                     if (EMFState.isEntityForcedToVanillaModel(this)) {
                        roots.forEach(root -> root.setVariantStateTo(0));
                     } else {
                        roots.forEach(root -> root.doVariantCheck(this));
                     }
                  }

                  if (playerNeedsReset) {
                     roots.forEach(EMFModelPartRoot::resetVanillaPartsToDefaults);
                  }
               }
            }
         }

         if (((EMFConfig)EMF.config().getConfig()).debugOnRightClick && this.uuid().equals(EMFManager.getInstance().entityForDebugPrint)) {
            EMFState.announceModels = true;
            EMFManager.getInstance().entityForDebugPrint = null;
         }
      }

      EMFLODHandler.setNullLodFrameSkipping();
   }

   default void deactivate(boolean inMount) {
      super.deactivate(inMount);
      EMFState.modelVariationIgnoresVisibility = false;
      if (!inMount) {
         this.setSkipModelVariate(false);
      }

      if (this.isSubmit()) {
         this.setSubmit(false);
         EMFState.clearFrameStatics();
      } else if (!inMount) {
         EMFState.EMFStateStaticSnapshot snapshot = this.getEMFStateSnapshot();
         if (snapshot != null) {
            snapshot.restoreStatics();
         }

         this.setEMFStateSnapshot(null);
      }
   }
}

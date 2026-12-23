package traben.entity_model_features.models.animation.state;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;
import traben.entity_model_features.utils.EMFEntity;
import traben.entity_texture_features.features.state.ETFEntityRenderStateViaReference;

public class EMFEntityRenderStateViaReference extends ETFEntityRenderStateViaReference implements EMFEntityRenderState {
   private final EMFEntity emfEntity;
   private final String typeString;
   boolean isManualPlayerState = false;
   private Function<ResourceLocation, RenderType> layerFactory = null;
   EMFBipedPose bipedPose = null;
   boolean isFirstPersonHand = false;
   boolean skipModelVariate = false;
   boolean isSubmit = false;
   EMFState.EMFStateStaticSnapshot snapshot = null;
   float shadowSize = Float.NaN;
   float shadowOpacity = Float.NaN;
   float shadowX = Float.NaN;
   float shadowZ = Float.NaN;
   float limbAngle = Float.NaN;
   float limbDistance = Float.NaN;
   float headYaw = Float.NaN;
   float headPitch = Float.NaN;
   float fireX = Float.NaN;
   float fireY = Float.NaN;
   float fireZ = Float.NaN;
   float fireWidth = Float.NaN;
   float fireHeight = Float.NaN;

   public EMFEntityRenderStateViaReference(EMFEntity emfEntity) {
      super(emfEntity);
      this.emfEntity = emfEntity;
      this.typeString = emfEntity.emf$getTypeString();
   }

   @Deprecated
   @Override
   public EMFEntity emfEntity() {
      return this.emfEntity;
   }

   @Override
   public boolean isManualPlayerState() {
      return this.isManualPlayerState;
   }

   @Override
   public void setManualPlayerState(boolean manualPlayerState) {
      this.isManualPlayerState = manualPlayerState;
   }

   @Override
   public double prevX() {
      return this.emfEntity.emf$prevX();
   }

   @Override
   public double x() {
      return this.emfEntity.emf$getX();
   }

   @Override
   public double prevY() {
      return this.emfEntity.emf$prevY();
   }

   @Override
   public double y() {
      return this.emfEntity.emf$getY();
   }

   @Override
   public double prevZ() {
      return this.emfEntity.emf$prevZ();
   }

   @Override
   public double z() {
      return this.emfEntity.emf$getZ();
   }

   @Override
   public float prevPitch() {
      return this.emfEntity.emf$prevPitch();
   }

   @Override
   public float pitch() {
      return this.emfEntity.emf$getPitch();
   }

   @Override
   public boolean isTouchingWater() {
      return this.emfEntity.emf$isTouchingWater();
   }

   @Override
   public boolean isOnFire() {
      return this.emfEntity.emf$isOnFire();
   }

   @Override
   public boolean hasVehicle() {
      return this.emfEntity.emf$hasVehicle();
   }

   @Override
   public boolean isOnGround() {
      return this.emfEntity.emf$isOnGround();
   }

   @Override
   public boolean isAlive() {
      return this.emfEntity.emf$isAlive();
   }

   @Override
   public boolean isGlowing() {
      return this.emfEntity.emf$isGlowing();
   }

   @Override
   public boolean isInLava() {
      return this.emfEntity.emf$isInLava();
   }

   @Override
   public boolean isInvisible() {
      return this.emfEntity.emf$isInvisible();
   }

   @Override
   public boolean hasPassengers() {
      return this.emfEntity.emf$hasPassengers();
   }

   @Override
   public boolean isSneaking() {
      return this.emfEntity.emf$isSneaking();
   }

   @Override
   public boolean isSprinting() {
      return this.emfEntity.emf$isSprinting();
   }

   @Override
   public boolean isWet() {
      return this.emfEntity.emf$isWet();
   }

   @Override
   public float age() {
      return this.emfEntity.emf$age();
   }

   @Override
   public float yaw() {
      return this.emfEntity.emf$getYaw();
   }

   @Override
   public Vec3 emfVelocity() {
      return this.emfEntity.emf$getVelocity();
   }

   @Override
   public String typeString() {
      return this.typeString;
   }

   @Override
   public Map<String, Float> variableMap() {
      return this.emfEntity.emf$getVariableMap();
   }

   @Override
   public Function<ResourceLocation, RenderType> layerFactory() {
      return this.layerFactory;
   }

   @Override
   public void setLayerFactory(Function<ResourceLocation, RenderType> layerFactory) {
      if (!(this.emfEntity instanceof Arrow)) {
         this.layerFactory = layerFactory;
      }
   }

   @Override
   public void setBipedPose(EMFBipedPose pose) {
      this.bipedPose = pose;
   }

   @Override
   public EMFBipedPose getBipedPose() {
      return this.bipedPose;
   }

   @Override
   public boolean isFirstPersonHand() {
      return this.isFirstPersonHand;
   }

   @Override
   public void setIsFirstPersonHand(boolean isFirst) {
      this.isFirstPersonHand = isFirst;
   }

   @Override
   public boolean skipModelVariate() {
      return this.skipModelVariate;
   }

   @Override
   public void setSkipModelVariate(boolean value) {
      this.skipModelVariate = value;
   }

   @Override
   public boolean isSubmit() {
      return this.isSubmit;
   }

   @Override
   public void setSubmit(boolean set) {
      this.isSubmit = set;
   }

   @Override
   public EMFState.EMFStateStaticSnapshot getEMFStateSnapshot() {
      return this.snapshot;
   }

   @Override
   public void setEMFStateSnapshot(EMFState.EMFStateStaticSnapshot snapshot) {
      this.snapshot = snapshot;
   }

   @Override
   public float shadowSize() {
      return this.shadowSize;
   }

   @Override
   public void setShadowSize(float shadowSize) {
      this.shadowSize = shadowSize;
   }

   @Override
   public float shadowOpacity() {
      return this.shadowOpacity;
   }

   @Override
   public void setShadowOpacity(float shadowOpacity) {
      this.shadowOpacity = shadowOpacity;
   }

   @Override
   public float shadowX() {
      return this.shadowX;
   }

   @Override
   public void setShadowX(float shadowX) {
      this.shadowX = shadowX;
   }

   @Override
   public float shadowZ() {
      return this.shadowZ;
   }

   @Override
   public void setShadowZ(float shadowZ) {
      this.shadowZ = shadowZ;
   }

   @Override
   public float limbAngle() {
      return this.limbAngle;
   }

   @Override
   public void setLimbAngle(float limbAngle) {
      this.limbAngle = limbAngle;
   }

   @Override
   public float limbDistance() {
      return this.limbDistance;
   }

   @Override
   public void setLimbDistance(float limbDistance) {
      this.limbDistance = limbDistance;
   }

   @Override
   public float headYaw() {
      return this.headYaw;
   }

   @Override
   public void setHeadYaw(float headYaw) {
      this.headYaw = headYaw;
   }

   @Override
   public float headPitch() {
      return this.headPitch;
   }

   @Override
   public void setHeadPitch(float headPitch) {
      this.headPitch = headPitch;
   }

   @Override
   public float fireX() {
      return this.fireX;
   }

   @Override
   public void setFireX(float fireX) {
      this.fireX = fireX;
   }

   @Override
   public float fireY() {
      return this.fireY;
   }

   @Override
   public void setFireY(float fireY) {
      this.fireY = fireY;
   }

   @Override
   public float fireZ() {
      return this.fireZ;
   }

   @Override
   public void setFireZ(float fireZ) {
      this.fireZ = fireZ;
   }

   @Override
   public float fireScale() {
      return this.fireWidth;
   }

   @Override
   public void setFireScale(float fireWidth) {
      this.fireWidth = fireWidth;
   }

   @Override
   public float fireHeight() {
      return this.fireHeight;
   }

   @Override
   public void setFireHeight(float fireHeight) {
      this.fireHeight = fireHeight;
   }

   @Override
   public String toString() {
      return "EMFState-" + this.typeString();
   }
}

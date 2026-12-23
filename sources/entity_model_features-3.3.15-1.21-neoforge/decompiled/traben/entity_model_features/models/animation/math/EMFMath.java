package traben.entity_model_features.models.animation.math;

import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.Targeting;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import traben.entity_model_features.EMFManager;
import traben.entity_model_features.mixin.mixins.accessor.MinecraftClientAccessor;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_model_features.utils.EMFEntity;
import traben.entity_texture_features.utils.ETFEntity;
import traben.entity_texture_features.utils.UScreen;

public abstract class EMFMath {
   public static final int WRAP_CONST = 27720;
   private static final Map<UUID, Integer> knownHighestAngerTimeByUUID = new HashMap<UUID, Integer>() {
      public Integer get(Object key) {
         return super.getOrDefault(key, 0);
      }
   };

   private static float constrainedFloat(float value, int constraint) {
      return value >= constraint ? value % constraint : value;
   }

   private static float constrainedFloat(float value) {
      return constrainedFloat(value, 27720);
   }

   private static float constrainedFloat(long value, int constraint) {
      return (float)(value >= constraint ? value % constraint : value);
   }

   private static float constrainedFloat(long value) {
      return constrainedFloat(value, 27720);
   }

   private static float constrainedFloat(int value, int constraint) {
      return value >= constraint ? value % constraint : value;
   }

   private static float constrainedFloat(int value) {
      return constrainedFloat(value, 27720);
   }

   public static void setEntityVariable(String variable, float value) {
      EMFEntityRenderState state = emfState();
      if (state != null) {
         if (state.variableMap() instanceof Object2FloatMap<String> map) {
            map.put(variable, value);
         } else {
            state.variableMap().put(variable, value);
         }
      }
   }

   public static float getEntityVariable(String variable, float defaultValue) {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return defaultValue;
      } else {
         return state.variableMap() instanceof Object2FloatMap<String> map
            ? map.getOrDefault(variable, defaultValue)
            : state.variableMap().getOrDefault(variable, defaultValue);
      }
   }

   public static float getPlayerX() {
      return Minecraft.getInstance().player == null
         ? 0.0F
         : (float)Mth.lerp(getTickDelta(), Minecraft.getInstance().player.xo, Minecraft.getInstance().player.getX());
   }

   public static float getPlayerY() {
      return Minecraft.getInstance().player == null
         ? 0.0F
         : (float)Mth.lerp(getTickDelta(), Minecraft.getInstance().player.yo, Minecraft.getInstance().player.getY());
   }

   public static float getPlayerZ() {
      return Minecraft.getInstance().player == null
         ? 0.0F
         : (float)Mth.lerp(getTickDelta(), Minecraft.getInstance().player.zo, Minecraft.getInstance().player.getZ());
   }

   public static float getPlayerRX() {
      return Minecraft.getInstance().player == null
         ? 0.0F
         : (float)Math.toRadians(Mth.rotLerp(getTickDelta(), Minecraft.getInstance().player.xRotO, Minecraft.getInstance().player.getXRot()));
   }

   public static float getPlayerRY() {
      return Minecraft.getInstance().player == null
         ? 0.0F
         : (float)Math.toRadians(Mth.rotLerp(getTickDelta(), Minecraft.getInstance().player.yRotO, Minecraft.getInstance().player.getYRot()));
   }

   public static float getEntityX() {
      EMFEntityRenderState state = emfState();
      return state == null ? 0.0F : (float)Mth.lerp(getTickDelta(), state.prevX(), state.x());
   }

   public static float getEntityY() {
      EMFEntityRenderState state = emfState();
      return state == null ? 0.0F : (float)Mth.lerp(getTickDelta(), state.prevY(), state.y());
   }

   public static float getEntityZ() {
      EMFEntityRenderState state = emfState();
      return state == null ? 0.0F : (float)Mth.lerp(getTickDelta(), state.prevZ(), state.z());
   }

   public static float getEntityRX() {
      EMFEntityRenderState state = emfState();
      return state == null ? 0.0F : (float)Math.toRadians(Mth.rotLerp(getTickDelta(), state.prevPitch(), state.pitch()));
   }

   public static float getEntityRY() {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return 0.0F;
      } else {
         ETFEntity emfEntity = state.entity();
         if (isInGui()) {
            return emfEntity instanceof LivingEntity alive
               ? (float)Math.toRadians(alive.yBodyRot)
               : (emfEntity instanceof Entity entity ? (float)Math.toRadians(entity.getYRot()) : 0.0F);
         } else {
            return emfEntity instanceof LivingEntity alive
               ? (float)Math.toRadians(Mth.rotLerp(getTickDelta(), alive.yBodyRotO, alive.yBodyRot))
               : (emfEntity instanceof Entity entity ? (float)Math.toRadians(Mth.rotLerp(getTickDelta(), entity.yRotO, entity.yRot)) : 0.0F);
         }
      }
   }

   public static float getMoveForward() {
      EMFEntityRenderState state = emfState();
      if (state != null && !isInGuiAndScreen()) {
         double lookDir = Math.toRadians(90.0F - state.yaw());
         Vec3 velocity = state.emfVelocity();
         double x = velocity.x;
         double y = velocity.z;
         double newX = x * Math.cos(lookDir) - y * Math.sin(lookDir);
         return processMove(newX, x, y);
      } else {
         return 0.0F;
      }
   }

   public static float getMoveStrafe() {
      EMFEntityRenderState state = emfState();
      if (state != null && !isInGuiAndScreen()) {
         double lookDir = Math.toRadians(90.0F - state.yaw());
         Vec3 velocity = state.emfVelocity();
         double x = velocity.x;
         double y = velocity.z;
         double newY = x * Math.sin(lookDir) + y * Math.cos(lookDir);
         return processMove(newY, x, y);
      } else {
         return 0.0F;
      }
   }

   private static float processMove(double value, double x, double y) {
      double totalMovementVector = Math.sqrt(x * x + y * y);
      return totalMovementVector == 0.0 ? 0.0F : (float)(-(value / totalMovementVector));
   }

   public static float getHeadYaw() {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return 0.0F;
      }

      if (Float.isNaN(state.headYaw())) {
         if (isInGuiAndScreen()) {
            return 0.0F;
         }

         doHeadValues();
      }

      return state.headYaw();
   }

   public static float getHeadPitch() {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return 0.0F;
      }

      if (Float.isNaN(state.headPitch())) {
         if (isInGuiAndScreen()) {
            return 0.0F;
         }

         doHeadValues();
      }

      return state.headPitch();
   }

   private static void doHeadValues() {
      EMFEntityRenderState state = emfState();
      if (state.emfEntity() instanceof LivingEntity livingEntity) {
         float h = Mth.rotLerp(getTickDelta(), livingEntity.yBodyRotO, livingEntity.yBodyRot);
         float j = Mth.rotLerp(getTickDelta(), livingEntity.yHeadRotO, livingEntity.yHeadRot);
         float k = j - h;
         if (livingEntity.isPassenger() && livingEntity.getVehicle() instanceof LivingEntity livingEntity2) {
            h = Mth.rotLerp(getTickDelta(), livingEntity2.yBodyRotO, livingEntity2.yBodyRot);
            k = j - h;
            float l = Mth.wrapDegrees(k);
            if (l < -85.0F) {
               l = -85.0F;
            }

            if (l >= 85.0F) {
               l = 85.0F;
            }

            h = j - l;
            if (l * l > 2500.0F) {
               h += l * 0.2F;
            }

            k = j - h;
         }

         float m = Mth.lerp(getTickDelta(), livingEntity.xRotO, livingEntity.getXRot());
         if (LivingEntityRenderer.isEntityUpsideDown(livingEntity)) {
            m *= -1.0F;
            k *= -1.0F;
         }

         state.setHeadPitch(m);
         if (!(k >= 180.0F) && !(k < -180.0F)) {
            state.setHeadYaw(k);
         } else {
            state.setHeadYaw(Mth.wrapDegrees(k));
         }
      } else {
         state.setHeadPitch(0.0F);
         state.setHeadYaw(0.0F);
      }
   }

   public static float getLimbAngle() {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return 0.0F;
      }

      if (Float.isNaN(state.limbAngle())) {
         doLimbValues(state);
      }

      return state.limbAngle();
   }

   public static float getLimbDistance() {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return 0.0F;
      }

      if (Float.isNaN(state.limbDistance())) {
         doLimbValues(state);
      }

      return state.limbDistance() == Float.MIN_VALUE ? 0.0F : state.limbDistance();
   }

   private static void doLimbValues(@NotNull EMFEntityRenderState state) {
      float o = 0.0F;
      float n = 0.0F;
      EMFEntity entity = state.emfEntity();
      if (!state.hasVehicle() && entity instanceof LivingEntity alive) {
         o = alive.walkAnimation.position(getTickDelta());
         n = alive.walkAnimation.speed(getTickDelta());
         if (alive.isBaby()) {
            o *= 3.0F;
         }

         if (n > 1.0F) {
            n = 1.0F;
         }
      } else if (entity instanceof AbstractMinecart) {
         n = 1.0F;
         o = -(getEntityX() + getEntityZ());
      } else if (entity instanceof Boat boat) {
         n = 1.0F;
         o = Math.max(boat.getRowingTime(1, getTickDelta()), boat.getRowingTime(0, getTickDelta()));
      }

      state.setLimbDistance(n);
      state.setLimbAngle(o);
   }

   public static boolean isJumping() {
      return emfEntity() instanceof LivingEntity alive && alive.jumping;
   }

   public static boolean isInWater() {
      EMFEntityRenderState state = emfState();
      return state != null && state.isTouchingWater();
   }

   public static boolean isBurning() {
      EMFEntityRenderState state = emfState();
      return state != null && state.isOnFire();
   }

   public static boolean isRiding() {
      EMFEntityRenderState state = emfState();
      return state != null && state.hasVehicle();
   }

   public static boolean isChild() {
      return emfEntity() instanceof LivingEntity alive && alive.isBaby();
   }

   public static boolean isOnGround() {
      EMFEntityRenderState state = emfState();
      return state != null && state.isOnGround();
   }

   public static boolean isClimbing() {
      return emfEntity() instanceof LivingEntity alive && alive.onClimbable();
   }

   public static boolean isAlive() {
      EMFEntityRenderState state = emfState();
      return state != null && state.isAlive();
   }

   public static boolean isUsingItem() {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return false;
      } else {
         return state.emfEntity() instanceof LivingEntity entity ? entity.isUsingItem() : false;
      }
   }

   public static boolean isSwingingArm(boolean right) {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return false;
      } else if (getSwingProgress() == 0.0F && !isUsingItem()) {
         return false;
      } else if (state.emfEntity() instanceof LivingEntity entity) {
         boolean isRightHanded = entity.getMainArm() == HumanoidArm.RIGHT;
         boolean usingMainHand = entity.getUsedItemHand() == InteractionHand.MAIN_HAND;
         return right ? isRightHanded == usingMainHand : isRightHanded != usingMainHand;
      } else {
         return false;
      }
   }

   public static boolean isHoldingItem(boolean right) {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return false;
      }

      if (state.emfEntity() instanceof LivingEntity entity) {
         boolean isRightHanded = entity.getMainArm() == HumanoidArm.RIGHT;
         InteractionHand arm;
         if (right) {
            arm = isRightHanded ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         } else {
            arm = isRightHanded ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
         }

         return !entity.getItemInHand(arm).isEmpty();
      } else {
         return false;
      }
   }

   public static boolean isAggressive() {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return false;
      } else {
         EMFEntity emfEntity = state.emfEntity();
         if (emfEntity instanceof EnderMan enderman) {
            return enderman.isCreepy();
         } else if (emfEntity instanceof Blaze blaze) {
            return blaze.isOnFire();
         } else if (emfEntity instanceof Guardian guardian) {
            return guardian.getActiveAttackTarget() != null;
         } else if (emfEntity instanceof Vindicator vindicator) {
            return vindicator.isAggressive();
         } else if (emfEntity instanceof SpellcasterIllager caster) {
            return caster.isCastingSpell();
         } else if (emfEntity instanceof Vex vex) {
            return vex.isCharging();
         } else if (emfEntity instanceof NeutralMob angry && angry.isAngry()) {
            return true;
         } else {
            return emfEntity instanceof Targeting targets && targets.getTarget() != null ? true : emfEntity instanceof Mob mob && mob.isAggressive();
         }
      }
   }

   public static boolean isGlowing() {
      EMFEntityRenderState state = emfState();
      return state != null && state.isGlowing();
   }

   public static boolean isHurt() {
      return emfEntity() instanceof LivingEntity alive && alive.hurtTime > 0;
   }

   public static boolean isInGround() {
      if (EMFState.isInGroundOverride) {
         return true;
      }

      EMFEntity entity = emfEntity();
      return entity instanceof Projectile proj && proj.isInWall() || entity instanceof AbstractArrow arrow && arrow.inGround;
   }

   public static boolean isClientHovered() {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return false;
      }

      Minecraft mc = Minecraft.getInstance();
      if (state.isBlockEntity()) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null && state.distanceTo(player) <= player.blockInteractionRange() + 1.0) {
            Entity entity = mc.getCameraEntity();
            if (entity != null) {
               HitResult block = entity.pick(20.0, 0.0F, false);
               if (block.getType() == Type.BLOCK) {
                  return ((BlockHitResult)block).getBlockPos().equals(state.blockPos());
               }
            }
         }

         return false;
      } else {
         return mc.crosshairPickEntity != null && mc.crosshairPickEntity.equals(state.emfEntity());
      }
   }

   public static boolean isInLava() {
      EMFEntityRenderState state = emfState();
      return state != null && state.isInLava();
   }

   public static boolean isInvisible() {
      EMFEntityRenderState state = emfState();
      return state != null && state.isInvisible();
   }

   public static boolean isRidden() {
      EMFEntityRenderState state = emfState();
      return state != null && state.hasPassengers();
   }

   public static boolean isSitting() {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return false;
      }

      EMFEntity entity = state.emfEntity();
      return entity instanceof TamableAnimal tame && tame.isInSittingPose()
         || entity instanceof Fox fox && fox.isSitting()
         || entity instanceof Parrot parrot && parrot.isInSittingPose()
         || entity instanceof Cat cat && cat.isInSittingPose()
         || entity instanceof Wolf wolf && wolf.isInSittingPose()
         || entity instanceof Camel camel && camel.isCamelSitting();
   }

   public static boolean isSneaking() {
      EMFEntityRenderState state = emfState();
      return state != null && state.isSneaking();
   }

   public static boolean isSprinting() {
      EMFEntityRenderState state = emfState();
      return state != null && state.isSprinting();
   }

   public static boolean isTamed() {
      return emfEntity() instanceof TamableAnimal tame && tame.isTame();
   }

   public static boolean isWet() {
      EMFEntityRenderState state = emfState();
      return state != null && state.isWet();
   }

   public static float getRuleIndex() {
      EMFEntityRenderState state = emfState();
      return state == null ? 0.0F : ((Integer)EMFManager.getInstance().lastModelRuleOfEntity.get(state.uuid())).intValue();
   }

   public static float getDimension() {
      EMFEntityRenderState state = emfState();
      if (state != null && state.world() != null) {
         Optional<ResourceKey<DimensionType>> optional = state.world().dimensionTypeRegistration().unwrapKey();
         if (optional.isEmpty()) {
            return 0.0F;
         } else {
            ResourceLocation id = optional.get().location();
            if (id.equals(BuiltinDimensionTypes.NETHER_EFFECTS)) {
               return -1.0F;
            } else {
               return id.equals(BuiltinDimensionTypes.END_EFFECTS) ? 1.0F : 0.0F;
            }
         }
      } else {
         return 0.0F;
      }
   }

   public static float getTickDelta() {
      return ((MinecraftClientAccessor)Minecraft.getInstance()).getTimer().getGameTimeDeltaPartialTick(true);
   }

   public static float getTime(EMFEntityRenderState state) {
      if (state != null && state.world() != null) {
         long upTimeInTicks = state.world().getGameTime();
         return constrainedFloat(upTimeInTicks, 27720) + getTickDelta();
      } else {
         return 0.0F + getTickDelta();
      }
   }

   public static float getDayTime() {
      EMFEntityRenderState state = emfState();
      return state != null && state.world() != null ? constrainedFloat(state.world().getDayTime(), 24000) + getTickDelta() : 0.0F + getTickDelta();
   }

   public static float getDayCount() {
      EMFEntityRenderState state = emfState();
      return state != null && state.world() != null ? (float)(state.world().getDayTime() / 24000L) : 0.0F;
   }

   public static float getHealth() {
      EMFEntityRenderState state = emfState();
      if (state == null) {
         return 0.0F;
      } else {
         return state.emfEntity() instanceof LivingEntity alive ? alive.getHealth() : 1.0F;
      }
   }

   public static float getDeathTime() {
      return emfEntity() instanceof LivingEntity alive ? (alive.deathTime > 0 ? alive.deathTime + getTickDelta() : 0.0F) : 0.0F;
   }

   public static float getAngerTime() {
      EMFEntityRenderState state = emfState();
      if (state != null && state.emfEntity() instanceof NeutralMob) {
         float currentKnownHighest = knownHighestAngerTimeByUUID.getOrDefault(state.uuid(), 0).intValue();
         int angerTime = ((NeutralMob)state.emfEntity()).getRemainingPersistentAngerTime();
         if (angerTime <= 0) {
            knownHighestAngerTimeByUUID.remove(state.uuid());
            return 0.0F;
         }

         if (angerTime > currentKnownHighest) {
            knownHighestAngerTimeByUUID.put(state.uuid(), angerTime);
         }

         return angerTime - getTickDelta();
      } else {
         return 0.0F;
      }
   }

   public static float getAngerTimeStart() {
      EMFEntityRenderState state = emfState();
      return state != null && state.emfEntity() instanceof NeutralMob ? knownHighestAngerTimeByUUID.getOrDefault(state.uuid(), 0).intValue() : 0.0F;
   }

   public static float getMaxHealth() {
      return emfEntity() instanceof LivingEntity alive ? alive.getMaxHealth() : 1.0F;
   }

   public static float getId() {
      EMFEntityRenderState state = emfState();
      return state == null ? 0.0F : (isOnShoulder() ? (EMFState.isLeftShoulder ? 0 : 1) : Math.abs(state.optifineId()) % 27720);
   }

   public static float getHurtTime() {
      return emfEntity() instanceof LivingEntity alive ? (alive.hurtTime > 0 ? alive.hurtTime - getTickDelta() : 0.0F) : 0.0F;
   }

   public static float getHeightAboveGround() {
      EMFEntityRenderState state = emfState();
      if (state != null && state.emfEntity() instanceof Entity) {
         float y = getEntityY();
         MutableBlockPos pos = state.blockPos().mutable();
         int worldBottom = state.world().getMinBuildHeight();
         if (state.isBlockEntity()) {
            pos.move(Direction.DOWN);
         }

         while (!state.world().getBlockState(pos).entityCanStandOn(state.world(), pos, (Entity)state.emfEntity()) && pos.getY() > worldBottom) {
            pos.move(Direction.DOWN);
         }

         return y - pos.getY();
      } else {
         return 0.0F;
      }
   }

   public static float getFluidDepthDown() {
      EMFEntityRenderState state = emfState();
      if (state != null && !state.world().getFluidState(state.blockPos()).isEmpty()) {
         BlockPos pos = state.blockPos();
         int worldBottom = state.world().getMinBuildHeight();

         while (!state.world().getFluidState(pos).isEmpty() && pos.getY() > worldBottom) {
            pos = pos.below();
         }

         return state.blockPos().getY() - pos.getY();
      } else {
         return 0.0F;
      }
   }

   public static float getFluidDepthUp() {
      EMFEntityRenderState state = emfState();
      if (state != null && !state.world().getFluidState(state.blockPos()).isEmpty()) {
         BlockPos pos = state.blockPos();
         int worldTop = state.world().getMaxBuildHeight();

         while (!state.world().getFluidState(pos).isEmpty() && pos.getY() < worldTop) {
            pos = pos.above();
         }

         return pos.getY() - state.blockPos().getY();
      } else {
         return 0.0F;
      }
   }

   public static float getFluidDepth() {
      EMFEntityRenderState state = emfState();
      return state != null && !state.world().getFluidState(state.blockPos()).isEmpty() ? getFluidDepthDown() + getFluidDepthUp() - 1.0F : 0.0F;
   }

   public static float getSwingProgress() {
      if (isInGuiAndScreen()) {
         return 0.0F;
      } else {
         return emfEntity() instanceof LivingEntity alive ? alive.getAttackAnim(getTickDelta()) : 0.0F;
      }
   }

   public static float getAge() {
      EMFEntityRenderState state = emfState();
      return state == null ? 0.0F + getTickDelta() : constrainedFloat(state.age(), 27720) + getTickDelta();
   }

   public static float getFrameTime() {
      if (Minecraft.getInstance().isPaused()) {
         return 1.0E-9F;
      }

      if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.tickRateManager().isFrozen()) {
         EMFEntityRenderState emf = emfState();
         if (emf == null || emf.isBlockEntity() || !(emf.emfEntity() instanceof Entity entity)) {
            return 1.0E-9F;
         }

         if (Minecraft.getInstance().level.tickRateManager().isEntityFrozen(entity)) {
            return 1.0E-9F;
         }
      }

      return ((MinecraftClientAccessor)Minecraft.getInstance()).getTimer().getGameTimeDeltaTicks() / 20.0F;
   }

   public static boolean isOnShoulder() {
      return EMFState.isInShoulderMethod;
   }

   public static boolean isInGui() {
      return EMFState.isInGui;
   }

   public static boolean isInGuiAndScreen() {
      return EMFState.isInGui && UScreen.currentScreen() != null;
   }

   public static boolean isInHand() {
      return EMFState.isInHand;
   }

   public static boolean isInItemFrame() {
      return EMFState.isInItemFrame;
   }

   public static boolean isOnHead() {
      return EMFState.isOnHead;
   }

   @Nullable
   private static EMFEntityRenderState emfState() {
      return EMFState.state();
   }

   @Nullable
   private static EMFEntity emfEntity() {
      EMFEntityRenderState state = emfState();
      return state == null ? null : state.emfEntity();
   }
}

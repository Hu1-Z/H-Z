package org.cnpccombat.mixin.client;

import dev.kosmx.playerAnim.api.IPlayable;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.AnimationStack;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.api.layered.modifier.AdjustmentModifier;
import dev.kosmx.playerAnim.api.layered.modifier.AdjustmentModifier.PartModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation.AnimationBuilder;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.impl.IAnimatedPlayer;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.api.fx.ParticlePlacement;
import net.bettercombat.api.fx.TrailAppearance;
import net.bettercombat.client.animation.AttackAnimationSubStack;
import net.bettercombat.client.animation.CustomAnimationPlayer;
import net.bettercombat.client.animation.PoseSubStack;
import net.bettercombat.client.animation.StateCollectionHelper;
import net.bettercombat.client.animation.modifier.TransmissionSpeedModifier.Gear;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import noppes.npcs.entity.EntityNPCInterface;
import org.cnpccombat.CnpcCombat;
import org.cnpccombat.api.NpcAnimGroupMirror;
import org.cnpccombat.api.NpcAnimationAccess;
import org.cnpccombat.client.NpcTrailParticles;
import org.cnpccombat.logic.NpcAttackSelector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityNPCInterface.class)
public abstract class ClientNpcAnimationMixin extends LivingEntity implements NpcAnimationAccess, IAnimatedPlayer {
   @Unique
   private static final Set<ResourceLocation> CNPC$MISSING = new HashSet<>();
   @Unique
   private final Map<ResourceLocation, IAnimation> cnpc$associated = new HashMap<>();
   @Unique
   private final AnimationStack cnpc$stack = new AnimationStack();
   @Unique
   private final AnimationApplier cnpc$applier = new AnimationApplier(this.cnpc$stack);
   @Unique
   private final PoseSubStack cnpc$mainHandItemPose = new PoseSubStack(null, false, true);
   @Unique
   private final PoseSubStack cnpc$mainHandBodyPose = new PoseSubStack(null, true, true);
   @Unique
   private final PoseSubStack cnpc$offHandItemPose = new PoseSubStack(null, false, true);
   @Unique
   private final PoseSubStack cnpc$offHandBodyPose = new PoseSubStack(null, true, false);
   @Unique
   private final AttackAnimationSubStack cnpc$attackAnimation = new AttackAnimationSubStack(new AdjustmentModifier(this::cnpc$attackAdjustment));
   @Unique
   private float cnpc$renderPartialTick;
   @Unique
   private int cnpc$attackVisualTicks;
   @Unique
   private boolean cnpc$twoHandedAttack;
   @Unique
   private boolean cnpc$weaponBodyPoseActive;
   @Unique
   private int cnpc$pendingParticleDelay = -1;
   @Unique
   private boolean cnpc$pendingParticleOffhand;
   @Unique
   private float cnpc$pendingParticleRange;
   @Unique
   private List<ParticlePlacement> cnpc$pendingParticles;
   @Unique
   private TrailAppearance cnpc$pendingAppearance;
   @Unique
   private static final float CNPC$MAX_PITCH_DEGREES = 30.0F;

   protected ClientNpcAnimationMixin(EntityType<? extends LivingEntity> type, Level level) {
      super(type, level);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void cnpc$initStack(EntityType<?> type, Level level, CallbackInfo ci) {
      if (level.isClientSide) {
         this.cnpc$stack.addAnimLayer(1, this.cnpc$offHandItemPose.base);
         this.cnpc$stack.addAnimLayer(2, this.cnpc$offHandBodyPose.base);
         this.cnpc$stack.addAnimLayer(3, this.cnpc$mainHandItemPose.base);
         this.cnpc$stack.addAnimLayer(4, this.cnpc$mainHandBodyPose.base);
         this.cnpc$stack.addAnimLayer(2000, this.cnpc$attackAnimation.base);
         this.cnpc$mainHandBodyPose.configure = this::cnpc$configurePoseByActivity;
         this.cnpc$offHandBodyPose.configure = this::cnpc$configurePoseByActivity;
      }
   }

   @Unique
   private void cnpc$configurePoseByActivity(AnimationBuilder animation) {
      if (this.isPassenger() || this.getPose() == Pose.SWIMMING) {
         StateCollectionHelper.configure(animation.rightLeg, false, false);
         StateCollectionHelper.configure(animation.leftLeg, false, false);
      }
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void cnpc$tickStack(CallbackInfo ci) {
      if (this.level().isClientSide) {
         this.cnpc$stack.tick();
         if (this.cnpc$attackVisualTicks > 0) {
            this.cnpc$attackVisualTicks--;
            if (this.cnpc$attackVisualTicks == 0) {
               this.cnpc$twoHandedAttack = false;
            }
         }

         if (this.cnpc$pendingParticleDelay >= 0) {
            if (this.cnpc$pendingParticleDelay == 0) {
               NpcTrailParticles.spawn(
                  (Mob)this, this.cnpc$pendingParticleOffhand, this.cnpc$pendingParticleRange, this.cnpc$pendingParticles, this.cnpc$pendingAppearance
               );
               this.cnpc$pendingParticles = null;
               this.cnpc$pendingAppearance = null;
               this.cnpc$pendingParticleDelay = -1;
            } else {
               this.cnpc$pendingParticleDelay--;
            }
         }
      }
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void cnpc$refreshPoses(CallbackInfo ci) {
      if (this.level().isClientSide) {
         if (this instanceof EntityNPCInterface npc && npc.display instanceof NpcAnimGroupMirror mirror && !mirror.cnpc$areAttackAnimationsEnabled()) {
            this.cnpc$attackAnimation.base.setAnimation(null);

            while (this.cnpc$attackAnimation.base.size() > 3) {
               this.cnpc$attackAnimation.base.removeModifier(this.cnpc$attackAnimation.base.size() - 1);
            }

            this.cnpc$attackVisualTicks = 0;
            this.cnpc$pendingParticleDelay = -1;
            this.cnpc$pendingParticles = null;
            this.cnpc$pendingAppearance = null;
         }

         this.cnpc$updateWeaponPoses();
      }
   }

   @Override
   public AnimationStack cnpc$getAnimationStack() {
      return this.cnpc$stack;
   }

   public AnimationStack getAnimationStack() {
      return this.cnpc$stack;
   }

   public AnimationApplier playerAnimator_getAnimation() {
      return this.cnpc$applier;
   }

   @Nullable
   public IAnimation playerAnimator_getAnimation(@NotNull ResourceLocation id) {
      return this.cnpc$associated.get(id);
   }

   @Nullable
   public IAnimation playerAnimator_setAnimation(@NotNull ResourceLocation id, @Nullable IAnimation animation) {
      return animation == null ? this.cnpc$associated.remove(id) : this.cnpc$associated.put(id, animation);
   }

   @Override
   public float cnpc$getRenderPartialTick() {
      return this.cnpc$renderPartialTick;
   }

   @Override
   public void cnpc$setRenderPartialTick(float partialTick) {
      this.cnpc$renderPartialTick = partialTick;
   }

   @Override
   public boolean cnpc$isAttackAnimationActive() {
      return this.cnpc$attackVisualTicks > 0 && this.cnpc$attackAnimation.base.getAnimation() != null;
   }

   @Override
   public boolean cnpc$isArmAnimationActive() {
      return this.cnpc$isAttackAnimationActive() || this.cnpc$weaponBodyPoseActive;
   }

   @Override
   public void cnpc$playAttackAnimation(String animationId, boolean offHand, boolean twoHanded, float length, float animationUpswing, float damageUpswing) {
      if (this.level().isClientSide) {
         if (!(this instanceof EntityNPCInterface npc && npc.display instanceof NpcAnimGroupMirror mirror && !mirror.cnpc$areAttackAnimationsEnabled())) {
            ResourceLocation id = ResourceLocation.tryParse(animationId);
            if (id != null) {
               KeyframeAnimation animation = this.cnpc$getKeyframe(id);
               if (animation != null) {
                  try {
                     this.cnpc$clearWeaponPoses(((Mob)this).isLeftHanded());
                     this.cnpc$twoHandedAttack = twoHanded;
                     AnimationBuilder copy = animation.mutableCopy();
                     copy.torso.fullyEnablePart(true);
                     copy.head.pitch.setEnabled(false);
                     float safeLength = Math.max(1.0F, length);
                     this.cnpc$attackVisualTicks = Math.max(1, Math.round(safeLength));
                     float upswing = Mth.clamp(animationUpswing, 0.01F, 0.99F);
                     float speed = Math.max(0.01F, animation.endTick / safeLength);
                     float upswingMultiplier = cnpc$readUpswingMultiplier();
                     float trueUpswingRatio = upswing / Math.max(0.2F, upswingMultiplier);
                     float upswingSpeed = Math.max(0.01F, speed / Math.max(0.01F, trueUpswingRatio));
                     float downwindSpeed = speed
                        * Mth.lerp((float)(Math.max(upswingMultiplier - 0.5, 0.0) / 0.5), 1.0F - upswing, upswing / Math.max(0.01F, 1.0F - upswing));
                     downwindSpeed = Math.max(0.01F, downwindSpeed);
                     this.cnpc$attackAnimation.speed.set(upswingSpeed, List.of(new Gear(safeLength * upswing, downwindSpeed), new Gear(safeLength, speed)));
                     boolean mirror = !twoHanded && offHand ^ ((Mob)this).isLeftHanded();
                     this.cnpc$attackAnimation.mirror.setEnabled(mirror);
                     CustomAnimationPlayer player = new CustomAnimationPlayer(copy.build(), 0);
                     player.setFirstPersonMode(FirstPersonMode.NONE);
                     int fadeIn = Math.max(0, copy.beginTick);
                     this.cnpc$attackAnimation.base.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(fadeIn, Ease.INOUTSINE), player);
                  } catch (RuntimeException e) {
                     CnpcCombat.LOGGER.error("Failed to play NPC attack animation '{}'", id, e);
                  }
               }
            }
         }
      }
   }

   @Override
   public void cnpc$playAttackParticles(boolean isOffhand, float weaponRange, int delay, List<ParticlePlacement> particles, TrailAppearance appearance) {
      if (this.level().isClientSide && particles != null && !particles.isEmpty() && appearance != null) {
         this.cnpc$pendingParticleOffhand = isOffhand;
         this.cnpc$pendingParticleRange = weaponRange;
         this.cnpc$pendingParticles = particles;
         this.cnpc$pendingAppearance = appearance;
         this.cnpc$pendingParticleDelay = Math.max(0, delay);
      }
   }

   @Unique
   private static float cnpc$readUpswingMultiplier() {
      try {
         Object config = Class.forName("net.bettercombat.BetterCombatMod").getMethod("getConfig").invoke(null);
         if (config != null && config.getClass().getMethod("getUpswingMultiplier").invoke(config) instanceof Number number) {
            return Mth.clamp(number.floatValue(), 0.2F, 1.0F);
         }
      } catch (Throwable var3) {
      }

      return 0.5F;
   }

   @Unique
   private void cnpc$updateWeaponPoses() {
      Mob mob = (Mob)this;
      boolean leftHanded = mob.isLeftHanded();
      ItemStack mainHand = this.getMainHandItem();
      ItemStack offHand = this.getOffhandItem();
      if (!this.cnpc$isAttackAnimationActive()
         && !this.swinging
         && !this.isSwimming()
         && !this.isUsingItem()
         && !this.isFallFlying()
         && !CrossbowItem.isCharged(mainHand)
         && !CrossbowItem.isCharged(offHand)
         && (!(mainHand.getItem() instanceof ProjectileWeaponItem) && !(offHand.getItem() instanceof ProjectileWeaponItem) || !mob.isAggressive())) {
         boolean twoHanded = NpcAttackSelector.isTwoHandedPose(this, mainHand);
         boolean dual = NpcAttackSelector.isDualWielding(this);
         KeyframeAnimation mainPose = this.cnpc$getPose(NpcAttackSelector.poseFor(this, mainHand));
         KeyframeAnimation offPose = null;
         if (!twoHanded && dual) {
            WeaponAttributes offAttributes = WeaponRegistry.getAttributes(offHand);
            offPose = this.cnpc$getPose(offAttributes == null ? null : offAttributes.offHandPose());
         }

         boolean mirrorMain = !twoHanded && leftHanded;
         this.cnpc$mainHandItemPose.setPose(mainPose, mirrorMain);
         this.cnpc$offHandItemPose.setPose(offPose, leftHanded);
         KeyframeAnimation mainBody = mainPose;
         KeyframeAnimation offBody = offPose;
         boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 9.0E-4;
         if (!twoHanded && (moving || this.isShiftKeyDown())) {
            mainBody = null;
            offBody = null;
         }

         this.cnpc$mainHandBodyPose.setPose(mainBody, mirrorMain);
         this.cnpc$offHandBodyPose.setPose(offBody, leftHanded);
         this.cnpc$weaponBodyPoseActive = mainBody != null || offBody != null;
      } else {
         this.cnpc$clearWeaponPoses(leftHanded);
      }
   }

   @Unique
   private void cnpc$clearWeaponPoses(boolean leftHanded) {
      this.cnpc$weaponBodyPoseActive = false;
      this.cnpc$mainHandItemPose.setPose(null, leftHanded);
      this.cnpc$mainHandBodyPose.setPose(null, leftHanded);
      this.cnpc$offHandItemPose.setPose(null, leftHanded);
      this.cnpc$offHandBodyPose.setPose(null, leftHanded);
   }

   @Unique
   private KeyframeAnimation cnpc$getPose(String animationId) {
      if (animationId != null && !animationId.isBlank()) {
         ResourceLocation id = ResourceLocation.tryParse(animationId);
         return id == null ? null : this.cnpc$getKeyframe(id);
      } else {
         return null;
      }
   }

   @Unique
   private KeyframeAnimation cnpc$getKeyframe(ResourceLocation id) {
      IPlayable playable = PlayerAnimationRegistry.getAnimation(id);
      if (playable == null) {
         if (CNPC$MISSING.add(id)) {
            CnpcCombat.LOGGER.warn("Missing Better Combat animation '{}'", id);
         }

         return null;
      } else if (playable instanceof KeyframeAnimation animation) {
         return animation;
      } else {
         if (CNPC$MISSING.add(id)) {
            CnpcCombat.LOGGER.warn("Unsupported animation type for '{}'", id);
         }

         return null;
      }
   }

   @Unique
   private Optional<PartModifier> cnpc$attackAdjustment(String partName) {
      float degrees = Mth.clamp(this.getXRot(), -30.0F, 30.0F);
      float pitch = (float)Math.toRadians(degrees);

      return switch (partName) {
         case "body" -> Optional.of(new PartModifier(new Vec3f(-pitch * 0.75F, 0.0F, 0.0F), Vec3f.ZERO));
         case "rightArm", "leftArm" -> Optional.of(new PartModifier(new Vec3f(pitch * 0.25F, 0.0F, 0.0F), Vec3f.ZERO));
         case "rightLeg", "leftLeg" -> Optional.of(new PartModifier(new Vec3f(-pitch * 0.75F, 0.0F, 0.0F), Vec3f.ZERO));
         default -> Optional.empty();
      };
   }
}

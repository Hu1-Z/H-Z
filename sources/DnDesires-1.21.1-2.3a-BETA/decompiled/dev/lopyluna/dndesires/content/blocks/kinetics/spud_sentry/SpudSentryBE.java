package dev.lopyluna.dndesires.content.blocks.kinetics.spud_sentry;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonItem.Ammo;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter.ScrollOptionSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.mixin.accessor.ItemStackHandlerAccessor;
import com.simibubi.create.foundation.particle.AirParticleData;
import com.simibubi.create.infrastructure.config.AllConfigs;
import dev.lopyluna.dndesires.mixins.PotatoProjectileEntityAccessor;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import dev.lopyluna.dndesires.register.DesiresLangPartial;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.createmod.catnip.lang.Lang;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import org.jetbrains.annotations.Nullable;

public class SpudSentryBE extends KineticBlockEntity implements Clearable {
   public static final BiFunction<Player, Integer, TargetingConditions> SELECTOR = (owner, radius) -> TargetingConditions.forCombat()
      .range(radius.intValue())
      .selector(
         living -> !living.is(owner)
            && living.isAttackable()
            && living.hurtTime <= 0
            && living.isAlive()
            && !living.isInvulnerable()
            && !(living instanceof Breeze)
            && !(living instanceof ArmorStand)
      );
   public SentryItemHandler inputInv;
   public UUID ownerUUID;
   public Player owner;
   public LivingEntity target;
   public int timer;
   public float yRot;
   public float xRot;
   public int radius;
   private long lastAimSyncTick = Long.MIN_VALUE;
   private static final float MIN_AIM_STEP = 3.0F;
   private static final float MAX_AIM_STEP = 18.0F;
   private static final float AIM_SPEED_MULTIPLIER = 0.25F;
   private static final float FIRE_ALIGNMENT_THRESHOLD = 4.0F;
   public final LerpedFloat lerpX = LerpedFloat.angular();
   public final LerpedFloat lerpY = LerpedFloat.angular();
   public Vec3 centerPos;
   public TargetingConditions selector;
   public Player selOwner;
   public int selRadius;
   public AABB aabbRadius;
   public int abRadius;
   protected ScrollOptionBehaviour<SpudSentryBE.TargetMode> targetMode;
   protected ScrollOptionBehaviour<SpudSentryBE.FilterMode> filterMode;

   public SpudSentryBE(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
      super(typeIn, pos, state);
      this.inputInv = new SentryItemHandler(this);
      this.radius = 25;
      this.centerPos = pos.above().getCenter();
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(ItemHandler.BLOCK, (BlockEntityType)DesiresBETypes.SPUD_SENTRY.get(), (be, dir) -> be.inputInv);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      super.addBehaviours(behaviours);
      SpudSentryBE.ScrollOptionBehaviourDouble<SpudSentryBE.TargetMode> targetMode = new SpudSentryBE.ScrollOptionBehaviourDouble<>(
         SpudSentryBE.TargetMode.class, false, DesiresLangPartial.translateDirect("spud_sentry.target_mode"), this, new SpudSentryBE.TargetModeValueBox()
      );
      targetMode.withCallback($ -> this.target = null);
      behaviours.add(this.targetMode = targetMode);
      SpudSentryBE.ScrollOptionBehaviourDouble<SpudSentryBE.FilterMode> filterMode = new SpudSentryBE.ScrollOptionBehaviourDouble<>(
         SpudSentryBE.FilterMode.class, true, DesiresLangPartial.translateDirect("spud_sentry.filter_mode"), this, new SpudSentryBE.FilterModeValueBox()
      );
      filterMode.withCallback($ -> this.target = null);
      behaviours.add(this.filterMode = filterMode);
   }

   public void tick() {
      super.tick();
      if (this.level instanceof ServerLevel server && this.inputInv.level == null) {
         this.inputInv.level = server;
      }

      if (this.level != null) {
         if (this.level.isClientSide) {
            float speed = Math.abs(this.getSpeed()) / ((Integer)AllConfigs.server().kinetics.maxRotationSpeed.get()).intValue() * 0.85F + 0.35F;
            this.lerpX.chase(this.xRot, speed, Chaser.EXP);
            this.lerpY.chase(this.yRot, speed, Chaser.EXP);
            float xRotV = this.lerpX.getValue();
            float yRotV = this.lerpY.getValue();
            int scalar = 11520;
            if (xRotV >= 360 + scalar) {
               xRotV -= 360 + scalar;
            }

            if (xRotV < -scalar) {
               xRotV += 360 + scalar;
            }

            if (yRotV >= 360 + scalar) {
               yRotV -= 360 + scalar;
            }

            if (yRotV < -scalar) {
               yRotV += 360 + scalar;
            }

            if (this.lerpX.getValue() != xRotV) {
               this.lerpX.setValue(xRotV);
            }

            if (this.lerpY.getValue() != yRotV) {
               this.lerpY.setValue(yRotV);
            }

            this.lerpX.tickChaser();
            this.lerpY.tickChaser();
         } else if (this.getSpeed() != 0.0F) {
            if (this.target != null && this.owner != null) {
               Vec3 origin = this.centerPos;
               ItemStack input = this.getInput();
               boolean hasAmmo = !input.isEmpty();
               if (this.target != null && !this.isValidTarget(this.target, origin)) {
                  this.target = null;
               }

               if (this.target != null && hasAmmo) {
                  float prevXRot = this.xRot;
                  float prevYRot = this.yRot;
                  this.aim();
                  this.syncAimIfChanged(prevXRot, prevYRot);
                  if (this.timer > 0) {
                     this.timer = this.timer - this.getProcessingSpeed();
                  }

                  if (this.timer <= 0 && this.isAimedAtTarget()) {
                     this.attack(this.level, input);
                  }
               }
            }

            if (this.level.getGameTime() % 2L == 0L) {
               if (this.owner == null && this.ownerUUID != null) {
                  this.owner = this.level.getPlayerByUUID(this.ownerUUID);
               }

               this.updateSelector();
               this.updateRadius();
               if (this.owner == null || this.selector == null || this.aabbRadius == null) {
                  return;
               }

               if (this.getInput().isEmpty()) {
                  return;
               }

               Vec3 origin = this.centerPos;
               double minDistSqr = 2.5;
               minDistSqr *= minDistSqr;
               double slope = 1.0;
               SpudSentryBE.TargetMode mode = this.getTargetMode();
               if (mode == SpudSentryBE.TargetMode.RANDOM && this.target != null && this.isValidTarget(this.target, origin)) {
                  return;
               }

               LivingEntity best = null;
               double bestDist = 0.0;
               float bestHealth = 0.0F;
               int candidates = 0;

               for (LivingEntity entity : this.level.getNearbyEntities(LivingEntity.class, this.selector, this.owner, this.aabbRadius)) {
                  Vec3 targetPos = this.getTargetPos(entity);
                  double dx = targetPos.x - origin.x;
                  double dy = targetPos.y - origin.y;
                  double dz = targetPos.z - origin.z;
                  double horizontalDist = Math.sqrt(dx * dx + dz * dz);
                  double distSqr = dx * dx + dy * dy + dz * dz;
                  if (!(minDistSqr > distSqr)
                     && !(Math.abs(dy) > horizontalDist * slope)
                     && this.hasLineOfSight(origin, targetPos, entity)
                     && this.matchesFilterMode(entity)) {
                     switch (mode) {
                        case CLOSEST:
                           if (best == null || distSqr < bestDist) {
                              best = entity;
                              bestDist = distSqr;
                           }
                           break;
                        case FARTHEST:
                           if (best == null || distSqr > bestDist) {
                              best = entity;
                              bestDist = distSqr;
                           }
                           break;
                        case LEAST_HEALTH:
                           float healthx = entity.getHealth();
                           if (best == null || healthx < bestHealth || healthx == bestHealth && distSqr < bestDist) {
                              best = entity;
                              bestDist = distSqr;
                              bestHealth = healthx;
                           }
                           break;
                        case MOST_HEALTH:
                           float health = entity.getHealth();
                           if (best == null || health > bestHealth || health == bestHealth && distSqr < bestDist) {
                              best = entity;
                              bestDist = distSqr;
                              bestHealth = health;
                           }
                           break;
                        case RANDOM:
                           if (this.level.random.nextInt(++candidates) == 0) {
                              best = entity;
                           }
                     }
                  }
               }

               this.target = best;
               if (this.target != null) {
                  float prevXRot = this.xRot;
                  float prevYRot = this.yRot;
                  this.aim();
                  this.syncAimIfChanged(prevXRot, prevYRot);
               }
            }
         }
      }
   }

   public void syncAimIfChanged(float prevXRot, float prevYRot) {
      if (this.level != null && !this.level.isClientSide) {
         if (!(Mth.degreesDifferenceAbs(prevXRot, this.xRot) < 0.5F) || !(Mth.degreesDifferenceAbs(prevYRot, this.yRot) < 0.5F)) {
            if (this.lastAimSyncTick != this.level.getGameTime()) {
               this.lastAimSyncTick = this.level.getGameTime();
               this.sendData();
            }
         }
      }
   }

   public boolean isValidTarget(LivingEntity entity, Vec3 origin) {
      if (this.owner == null) {
         return false;
      }

      if (!this.matchesFilterMode(entity)) {
         return false;
      }

      Vec3 targetPos = this.getTargetPos(entity);
      double dx = targetPos.x - origin.x;
      double dy = targetPos.y - origin.y;
      double dz = targetPos.z - origin.z;
      double horizontalDist = Math.sqrt(dx * dx + dz * dz);
      double distSqr = dx * dx + dy * dy + dz * dz;
      double minDistSqr = 6.25;
      return distSqr >= minDistSqr && Math.abs(dy) <= horizontalDist && this.hasLineOfSight(origin, targetPos, entity);
   }

   public boolean matchesFilterMode(LivingEntity entity) {
      if (this.owner == null) {
         return false;
      }

      if (!entity.is(this.owner)
         && entity.isAttackable()
         && entity.hurtTime <= 0
         && entity.isAlive()
         && !entity.isInvulnerable()
         && !(entity instanceof Breeze)
         && !(entity instanceof ArmorStand)
         && !this.isOwnersTeammate(entity)) {
         return switch (this.getFilterMode()) {
            case FOES -> entity instanceof Enemy;
            case PASSIVE -> entity instanceof Mob && !(entity instanceof Enemy);
            case NEUTRAL -> entity instanceof Mob;
            case PLAYERS -> entity instanceof Player;
            case ANYTHING -> true;
         };
      } else {
         return false;
      }
   }

   public boolean isOwnersTeammate(LivingEntity entity) {
      return entity.isAlliedTo(this.owner) || this.owner.isAlliedTo(entity);
   }

   public SpudSentryBE.TargetMode getTargetMode() {
      return this.targetMode == null ? SpudSentryBE.TargetMode.CLOSEST : (SpudSentryBE.TargetMode)this.targetMode.get();
   }

   public SpudSentryBE.FilterMode getFilterMode() {
      return this.filterMode == null ? SpudSentryBE.FilterMode.FOES : (SpudSentryBE.FilterMode)this.filterMode.get();
   }

   public void aim() {
      if (this.target != null) {
         float desiredXRot = this.getDesiredXRot(this.target);
         float desiredYRot = this.getDesiredYRot(this.target);
         float aimStep = this.getAimStep();
         this.xRot = Mth.clamp(this.approachAngle(this.xRot, desiredXRot, aimStep), -45.0F, 45.0F);
         this.yRot = Mth.wrapDegrees(this.approachAngle(this.yRot, desiredYRot, aimStep * 1.25F));
      }
   }

   public boolean isAimedAtTarget() {
      return this.target == null
         ? false
         : Mth.degreesDifferenceAbs(this.xRot, this.getDesiredXRot(this.target)) <= 4.0F
            && Mth.degreesDifferenceAbs(this.yRot, this.getDesiredYRot(this.target)) <= 4.0F;
   }

   public float getDesiredXRot(LivingEntity entity) {
      Vec3 pos = this.centerPos;
      Vec3 target = this.getAimingTargetPos(entity, pos);
      double d0 = target.x - pos.x;
      double d1 = target.y - pos.y;
      double d2 = target.z - pos.z;
      double d3 = Math.sqrt(d0 * d0 + d2 * d2);
      return Mth.clamp(Mth.wrapDegrees((float)(-(Mth.atan2(d1, d3) * 180.0 / (float) Math.PI))), -45.0F, 45.0F);
   }

   public float getDesiredYRot(LivingEntity entity) {
      Vec3 pos = this.centerPos;
      Vec3 target = this.getAimingTargetPos(entity, pos);
      double d0 = target.x - pos.x;
      double d2 = target.z - pos.z;
      return Mth.wrapDegrees((float)(Mth.atan2(d2, d0) * 180.0 / (float) Math.PI) - 90.0F);
   }

   public Vec3 getAimingTargetPos(LivingEntity entity, Vec3 origin) {
      Vec3 target = this.getTargetPos(entity);
      return target.add(0.0, Math.sqrt(target.distanceToSqr(origin)) * 0.1, 0.0);
   }

   public float getAimStep() {
      return Mth.clamp(this.getProcessingSpeed() * 2.0F, 3.0F, 18.0F) * 0.25F;
   }

   public float approachAngle(float current, float target, float maxStep) {
      return current + Mth.clamp(Mth.wrapDegrees(target - current), -maxStep, maxStep);
   }

   public void attack(Level pLevel, ItemStack pInput) {
      ItemStack input = this.getProjectile(pInput);
      if (!input.isEmpty()) {
         Ammo ammo = this.getAmmo(pLevel, input);
         if (ammo != null) {
            ItemStack ammoStack = ammo.stack();
            if (!ammoStack.isEmpty()) {
               PotatoCannonProjectileType projectileType = ammo.type();
               this.timer = projectileType.reloadTicks() * 8;
               Vec3 lookVec = this.getLookAngle();
               Vec3 origin = this.centerPos;
               Vec3 barrelPos = origin.add(lookVec.normalize().scale(1.5)).subtract(0.0, 0.125, 0.0);
               Vec3 correction = barrelPos.subtract(origin);
               Vec3 motion = lookVec.add(correction).normalize().scale(2.0).scale(projectileType.velocityMultiplier());
               float soundPitch = projectileType.soundPitch() + (pLevel.getRandom().nextFloat() - 0.5F) / 4.0F;
               Vec3 motionC = lookVec.normalize();
               Vec3 m = VecHelper.offsetRandomly(motionC.scale(0.1F), pLevel.random, 0.025F);
               pLevel.addParticle(new ItemParticleOption(ParticleTypes.ITEM, ammoStack), barrelPos.x, barrelPos.y, barrelPos.z, m.x, m.y, m.z);
               Vec3 m2 = VecHelper.offsetRandomly(motionC.scale(2.0), pLevel.random, 0.5F);
               pLevel.addParticle(new AirParticleData(1.0F, 0.25F), barrelPos.x, barrelPos.y, barrelPos.z, m2.x, m2.y, m2.z);
               AllSoundEvents.FWOOMP.playAt(pLevel, barrelPos, 1.0F, soundPitch, true);
               if (pLevel.isClientSide) {
                  this.lerpX.chase(this.xRot - 11.25, 1.0, Chaser.EXP);
                  this.lerpX.tickChaser();
               } else {
                  boolean spray = projectileType.split() > 1;
                  Vec3 sprayBase = VecHelper.rotate(new Vec3(0.0, 0.1, 0.0), 360.0F * pLevel.getRandom().nextFloat(), Axis.Z);
                  float sprayChange = 360.0F / projectileType.split();
                  ItemStack ammoStackCopy = ammoStack.copy();

                  for (int i = 0; i < projectileType.split(); i++) {
                     PotatoProjectileEntity projectile = (PotatoProjectileEntity)AllEntityTypes.POTATO_PROJECTILE.create(pLevel);
                     if (projectile != null) {
                        projectile.setItem(ammoStackCopy);
                        Vec3 splitMotion = motion;
                        if (spray) {
                           float imperfection = 40.0F * (pLevel.getRandom().nextFloat() - 0.5F);
                           Vec3 sprayOffset = VecHelper.rotate(sprayBase, i * sprayChange + imperfection, Axis.Z);
                           splitMotion = splitMotion.add(VecHelper.lookAt(sprayOffset, motion));
                        }

                        if (i != 0) {
                           ((PotatoProjectileEntityAccessor)projectile).recoveryChance(0.0F);
                        }

                        projectile.setPos(barrelPos.x, barrelPos.y, barrelPos.z);
                        projectile.setDeltaMovement(splitMotion);
                        projectile.setOwner(this.owner);
                        pLevel.addFreshEntity(projectile);
                     }
                  }

                  this.inputInv.extractItem(0, 1, false);
               }
            }
         }
      }
   }

   public void updateSelector() {
      if (this.owner != null) {
         if (this.selRadius != this.radius || this.selOwner == null || !this.selOwner.getUUID().equals(this.owner.getUUID())) {
            this.selector = SELECTOR.apply(this.owner, this.radius);
            this.selOwner = this.owner;
            this.selRadius = this.radius;
         }
      }
   }

   public void updateRadius() {
      if (this.abRadius != this.radius) {
         this.aabbRadius = AABB.ofSize(this.centerPos, this.radius * 2, this.radius * 2, this.radius * 2);
         this.abRadius = this.radius;
      }
   }

   public Vec3 getLookAngle() {
      return this.calculateViewVector(this.xRot, this.yRot);
   }

   public Vec3 getTargetPos(LivingEntity entity) {
      return entity.getBoundingBox().getCenter().add(entity.getEyePosition()).scale(0.5);
   }

   public boolean hasLineOfSight(Vec3 origin, Vec3 targetPos, LivingEntity entity) {
      if (this.level == null) {
         return false;
      }

      BlockHitResult hitResult = this.level.clip(new ClipContext(origin, targetPos, Block.COLLIDER, Fluid.NONE, entity));
      return hitResult.getType() == Type.MISS;
   }

   public boolean canInsert(Level level, ItemStack toInsert) {
      return this.getAmmo(level, toInsert) != null;
   }

   @Nullable
   public Ammo getAmmo(Level level, ItemStack ammoStack) {
      return ammoStack.isEmpty()
         ? null
         : PotatoCannonProjectileType.getTypeForItem(level.registryAccess(), ammoStack.getItem())
            .map(r -> new Ammo(ammoStack, (PotatoCannonProjectileType)r.value()))
            .orElse(null);
   }

   public ItemStack getProjectile(ItemStack input) {
      ItemStack shootable = AllItems.POTATO_CANNON.asStack();
      return ((ProjectileWeaponItem)shootable.getItem()).getSupportedHeldProjectiles(shootable).test(input) ? input : ItemStack.EMPTY;
   }

   public ItemStack getInput() {
      return this.inputInv.getStackInSlot(0);
   }

   public void clearContent() {
      ((ItemStackHandlerAccessor)this.inputInv).create$getStacks().clear();
   }

   public void destroy() {
      super.destroy();
      ItemHelper.dropContents(this.level, this.worldPosition, this.inputInv);
   }

   protected void write(CompoundTag compound, Provider registries, boolean clientPacket) {
      if (this.ownerUUID != null) {
         compound.putUUID("OwnerUUID", this.ownerUUID);
      }

      compound.putInt("Timer", this.timer);
      compound.putInt("Radius", this.radius);
      compound.putFloat("xRot", this.xRot);
      compound.putFloat("yRot", this.yRot);
      compound.put("InputInventory", this.inputInv.serializeNBT(registries));
      super.write(compound, registries, clientPacket);
   }

   protected void read(CompoundTag compound, Provider registries, boolean clientPacket) {
      if (compound.contains("OwnerUUID")) {
         this.ownerUUID = compound.getUUID("OwnerUUID");
      }

      this.timer = compound.getInt("Timer");
      this.radius = compound.getInt("Radius");
      this.xRot = compound.getFloat("xRot");
      this.yRot = compound.getFloat("yRot");
      this.inputInv.deserializeNBT(registries, compound.getCompound("InputInventory"));
      super.read(compound, registries, clientPacket);
   }

   public int getProcessingSpeed() {
      return Mth.clamp((int)Math.abs(this.getSpeed() / 16.0F), 1, 512);
   }

   public final Vec3 calculateViewVector(float xRot, float yRot) {
      float f = xRot * (float) (Math.PI / 180.0);
      float f1 = -yRot * (float) (Math.PI / 180.0);
      float f2 = Mth.cos(f1);
      float f3 = Mth.sin(f1);
      float f4 = Mth.cos(f);
      float f5 = Mth.sin(f);
      return new Vec3(f3 * f4, -f5, f2 * f4);
   }

   public enum FilterMode implements INamedIconOptions {
      FOES(AllIcons.I_IGNORE_NBT),
      PASSIVE(AllIcons.I_PASSIVE),
      NEUTRAL(AllIcons.I_FX_FIELD_ON),
      PLAYERS(AllIcons.I_FX_SURFACE_ON),
      ANYTHING(AllIcons.I_ACTIVE);

      private final String translationKey;
      private final AllIcons icon;

      FilterMode(AllIcons icon) {
         this.icon = icon;
         this.translationKey = "dndesires.spud_sentry.filter_mode." + Lang.asId(this.name());
      }

      public AllIcons getIcon() {
         return this.icon;
      }

      public String getTranslationKey() {
         return this.translationKey;
      }
   }

   private static class FilterModeValueBox extends CenteredSideValueBoxTransform {
      public FilterModeValueBox() {
         super((blockState, direction) -> !direction.getAxis().isVertical());
      }

      public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
         return VecHelper.rotateCentered(VecHelper.voxelSpace(5.0, 3.0, 15.5), AngleHelper.horizontalAngle(this.getSide()), Axis.Y);
      }
   }

   public static class ScrollOptionBehaviourDouble<E extends Enum<E> & INamedIconOptions> extends ScrollOptionBehaviour<E> {
      public static final BehaviourType<SpudSentryBE.ScrollOptionBehaviourDouble<? extends Enum<?>>> TYPE = new BehaviourType();
      public static final BehaviourType<SpudSentryBE.ScrollOptionBehaviourDouble<? extends Enum<?>>> ALT_TYPE = new BehaviourType();
      private final boolean alt;
      private final E[] options;

      public ScrollOptionBehaviourDouble(Class<E> enum_, boolean alt, Component label, SmartBlockEntity be, ValueBoxTransform slot) {
         super(enum_, label, be, slot);
         this.alt = alt;
         this.options = enum_.getEnumConstants();
         this.between(0, this.options.length - 1);
      }

      public E get() {
         return this.options[this.value];
      }

      public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
         return new ValueSettingsBoard(
            this.label, this.max, 1, ImmutableList.of(Component.literal(this.alt ? "SelectAlt" : "Select")), new ScrollOptionSettingsFormatter(this.options)
         );
      }

      public String getClipboardKey() {
         return this.options[0].getClass().getSimpleName();
      }

      public int netId() {
         return this.alt ? 1 : 2;
      }

      public void write(CompoundTag nbt, Provider registries, boolean clientPacket) {
         if (!this.alt) {
            super.write(nbt, registries, clientPacket);
         } else {
            nbt.putInt("ScrollValueAlt", this.value);
         }
      }

      public void read(CompoundTag nbt, Provider registries, boolean clientPacket) {
         if (!this.alt) {
            super.read(nbt, registries, clientPacket);
         } else {
            this.value = nbt.getInt("ScrollValueAlt");
         }
      }

      public BehaviourType<?> getType() {
         return this.alt ? ALT_TYPE : TYPE;
      }
   }

   public enum TargetMode implements INamedIconOptions {
      CLOSEST(AllIcons.I_PRIORITY_LOW),
      FARTHEST(AllIcons.I_PRIORITY_HIGH),
      LEAST_HEALTH(AllIcons.I_PRIORITY_VERY_LOW),
      MOST_HEALTH(AllIcons.I_PRIORITY_VERY_HIGH),
      RANDOM(AllIcons.I_PATTERN_CHANCE_25);

      private final String translationKey;
      private final AllIcons icon;

      TargetMode(AllIcons icon) {
         this.icon = icon;
         this.translationKey = "dndesires.spud_sentry.target_mode." + Lang.asId(this.name());
      }

      public AllIcons getIcon() {
         return this.icon;
      }

      public String getTranslationKey() {
         return this.translationKey;
      }
   }

   private static class TargetModeValueBox extends CenteredSideValueBoxTransform {
      public TargetModeValueBox() {
         super((blockState, direction) -> !direction.getAxis().isVertical());
      }

      public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
         return VecHelper.rotateCentered(VecHelper.voxelSpace(11.0, 3.0, 15.5), AngleHelper.horizontalAngle(this.getSide()), Axis.Y);
      }
   }
}

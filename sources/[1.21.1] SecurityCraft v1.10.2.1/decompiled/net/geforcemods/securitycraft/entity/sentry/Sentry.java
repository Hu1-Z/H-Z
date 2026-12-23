package net.geforcemods.securitycraft.entity.sentry;

import java.util.List;
import java.util.Optional;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IEMPAffected;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blockentities.DisguisableBlockEntity;
import net.geforcemods.securitycraft.blocks.DisguisableBlock;
import net.geforcemods.securitycraft.blocks.SometimesVisibleBlock;
import net.geforcemods.securitycraft.components.ListModuleData;
import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.items.UniversalOwnerChangerItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.TargetingMode;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;

public class Sentry extends PathfinderMob implements RangedAttackMob, IEMPAffected, IOwnable {
   private static final EntityDataAccessor<Owner> OWNER = SynchedEntityData.defineId(Sentry.class, Owner.getSerializer());
   private static final EntityDataAccessor<ItemStack> ALLOWLIST = SynchedEntityData.defineId(Sentry.class, EntityDataSerializers.ITEM_STACK);
   private static final EntityDataAccessor<Boolean> HAS_SPEED_MODULE = SynchedEntityData.defineId(Sentry.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(Sentry.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> HAS_TARGET = SynchedEntityData.defineId(Sentry.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> SHUT_DOWN = SynchedEntityData.defineId(Sentry.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Float> HEAD_ROTATION = SynchedEntityData.defineId(Sentry.class, EntityDataSerializers.FLOAT);
   public static final float MAX_TARGET_DISTANCE = 20.0F;
   private static final float ANIMATION_STEP_SIZE = 0.025F;
   private static final float UPWARDS_ANIMATION_LIMIT = 0.025F;
   private static final float DOWNWARDS_ANIMATION_LIMIT = 0.9F;
   private float headYTranslation = 0.9F;
   private float oHeadYTranslation = 0.9F;
   private boolean animateUpwards = false;
   private boolean animate = false;
   private float headRotation;
   private float oHeadRotation;
   private boolean hasReceivedEntityData = false;

   public Sentry(EntityType<Sentry> type, Level level) {
      super((EntityType)SCContent.SENTRY_ENTITY.get(), level);
   }

   public void setUpSentry(Player player) {
      this.entityData.set(OWNER, new Owner(player.getName().getString(), player.getGameProfile().getId().toString()));
      this.entityData.set(ALLOWLIST, ItemStack.EMPTY);
      this.entityData.set(HAS_SPEED_MODULE, false);
      this.entityData.set(MODE, Sentry.SentryMode.CAMOUFLAGE_HP.ordinal());
      this.entityData.set(HAS_TARGET, false);
      this.entityData.set(SHUT_DOWN, false);
      this.entityData.set(HEAD_ROTATION, (float)(Mth.atan2(player.getX() - this.getX(), -(player.getZ() - this.getZ())) * (180.0 / Math.PI)));
      this.getSentryDisguiseBlockEntity();
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(OWNER, new Owner());
      builder.define(ALLOWLIST, ItemStack.EMPTY);
      builder.define(HAS_SPEED_MODULE, false);
      builder.define(MODE, Sentry.SentryMode.CAMOUFLAGE_HP.ordinal());
      builder.define(HAS_TARGET, false);
      builder.define(SHUT_DOWN, false);
      builder.define(HEAD_ROTATION, 0.0F);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new AttackRangedIfEnabledGoal(this, this::getShootingSpeed, 10.0F));
      this.targetSelector.addGoal(1, new TargetNearestPlayerOrMobGoal(this));
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         BlockPos downPos = this.getBlockPosBelowThatAffectsMyMovement();
         if (this.level().getBlockState(downPos).isAir() || this.level().noCollision(new AABB(downPos))) {
            this.discard();
         }
      } else {
         this.oHeadRotation = this.getHeadRotation();
         this.headRotation = (Float)this.entityData.get(HEAD_ROTATION);
         this.oHeadYTranslation = this.headYTranslation;
         if (this.shouldHeadBeUp()) {
            if (this.headYTranslation > 0.025F) {
               this.setAnimateUpwards(true);
               this.setAnimate(true);
            }
         } else if (this.headYTranslation < 0.9F) {
            this.setAnimateUpwards(false);
            this.setAnimate(true);
         }

         if (this.isAnimating()) {
            if (this.animatesUpwards() && this.headYTranslation > 0.025F) {
               this.headYTranslation -= 0.025F;
               if (this.headYTranslation <= 0.025F) {
                  this.setAnimateUpwards(false);
                  this.setAnimate(false);
               }
            } else if (!this.animatesUpwards() && this.headYTranslation < 0.9F) {
               this.headYTranslation += 0.025F;
               if (this.headYTranslation >= 0.9F) {
                  this.setAnimateUpwards(true);
                  this.setAnimate(false);
               }
            }
         }
      }
   }

   public ItemStack getPickedResult(HitResult target) {
      return new ItemStack((ItemLike)SCContent.SENTRY.get());
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      BlockPos pos = this.blockPosition();
      if (this.isOwnedBy(player) && hand == InteractionHand.MAIN_HAND) {
         Item item = player.getMainHandItem().getItem();
         player.closeContainer();
         if (player.isCrouching()) {
            this.kill();
         } else if (item == Items.REDSTONE && this.isShutDown()) {
            this.reactivate();
            if (!player.isCreative()) {
               player.getMainHandItem().shrink(1);
            }
         } else if (item == SCContent.UNIVERSAL_BLOCK_REMOVER.get() && !(Boolean)ConfigHandler.SERVER.vanillaToolBlockBreaking.get()) {
            this.kill();
            if (!player.isCreative()) {
               player.getMainHandItem().hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
         } else if (item == SCContent.DISGUISE_MODULE.get()) {
            ItemStack module = this.getDisguiseModule();
            if (!module.isEmpty()) {
               Block.popResource(this.level(), pos, module);
            }

            this.addDisguiseModule(player.getMainHandItem());
            if (!player.isCreative()) {
               player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
         } else if (item == SCContent.ALLOWLIST_MODULE.get()) {
            ItemStack module = this.getAllowlistModule();
            if (!module.isEmpty()) {
               Block.popResource(this.level(), pos, module);
            }

            this.setAllowlistModule(player.getMainHandItem());
            if (!player.isCreative()) {
               player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
         } else if (item == SCContent.SPEED_MODULE.get()) {
            if (!this.hasSpeedModule()) {
               this.setHasSpeedModule(true);
               if (!player.isCreative()) {
                  player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
               }
            }
         } else if (item == SCContent.UNIVERSAL_BLOCK_MODIFIER.get()) {
            Block.popResource(this.level(), pos, this.getDisguiseModule());
            Block.popResource(this.level(), pos, this.getAllowlistModule());
            if (this.hasSpeedModule()) {
               Block.popResource(this.level(), pos, new ItemStack((ItemLike)SCContent.SPEED_MODULE.get()));
            }

            this.getSentryDisguiseBlockEntity().ifPresent(be -> be.removeModule(ModuleType.DISGUISE, false));
            this.level()
               .setBlockAndUpdate(
                  this.blockPosition(), (BlockState)this.level().getBlockState(this.blockPosition()).setValue(SometimesVisibleBlock.INVISIBLE, true)
               );
            this.entityData.set(ALLOWLIST, ItemStack.EMPTY);
            this.entityData.set(HAS_SPEED_MODULE, false);
         } else if (item == SCContent.SENTRY_REMOTE_ACCESS_TOOL.get()) {
            item.useOn(new UseOnContext(player, hand, new BlockHitResult(new Vec3(0.0, 0.0, 0.0), Direction.NORTH, pos, false)));
         } else if (item == SCContent.UNIVERSAL_OWNER_CHANGER.get()) {
            String newOwner = player.getMainHandItem().getHoverName().getString();
            this.entityData
               .set(
                  OWNER,
                  new Owner(newOwner, PlayerUtils.isPlayerOnline(newOwner) ? PlayerUtils.<Player>getPlayerFromName(newOwner).getUUID().toString() : "ownerUUID")
               );
            PlayerUtils.sendMessageToPlayer(
               player,
               Utils.localize(((UniversalOwnerChangerItem)SCContent.UNIVERSAL_OWNER_CHANGER.get()).getDescriptionId()),
               Utils.localize("messages.securitycraft:universalOwnerChanger.changed", newOwner),
               ChatFormatting.GREEN
            );
         } else {
            this.toggleMode(player);
         }

         player.swing(InteractionHand.MAIN_HAND);
         return InteractionResult.SUCCESS;
      } else {
         if (!this.isOwnedBy(player)
            && hand == InteractionHand.MAIN_HAND
            && player.isCreative()
            && (player.isCrouching() || player.getMainHandItem().getItem() == SCContent.UNIVERSAL_BLOCK_REMOVER.get())) {
            this.kill();
         }

         return super.mobInteract(player, hand);
      }
   }

   public void remove(RemovalReason reason) {
      BlockPos pos = this.blockPosition();
      ItemStack sentryStack = new ItemStack((ItemLike)SCContent.SENTRY.get());
      super.remove(reason);
      sentryStack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
      Block.popResource(this.level(), pos, sentryStack);
      Block.popResource(this.level(), pos, this.getDisguiseModule());
      Block.popResource(this.level(), pos, this.getAllowlistModule());
      this.level().setBlockAndUpdate(pos, this.level().getFluidState(pos).createLegacyBlock());
      if (this.hasSpeedModule()) {
         Block.popResource(this.level(), pos, new ItemStack((ItemLike)SCContent.SPEED_MODULE.get()));
      }
   }

   public void kill() {
      this.remove(RemovalReason.KILLED);
      this.gameEvent(GameEvent.ENTITY_DIE);
   }

   public void toggleMode(Player player) {
      this.toggleMode(player, (Integer)this.entityData.get(MODE) + 1, true);
   }

   public void toggleMode(Player player, int mode, boolean sendMessage) {
      if (mode < 0 || mode >= Sentry.SentryMode.values().length) {
         mode = 0;
      }

      this.entityData.set(MODE, mode);
      if (sendMessage) {
         player.displayClientMessage(
            Utils.localize(Sentry.SentryMode.values()[mode].getModeKey()).append(Utils.localize(Sentry.SentryMode.values()[mode].getDescriptionKey())), true
         );
      }
   }

   public void setTarget(LivingEntity target) {
      if (this.isShutDown()) {
         super.setTarget(null);
      } else {
         this.entityData.set(HAS_TARGET, target != null);
         super.setTarget(target);
      }
   }

   public boolean hasTarget() {
      return (Boolean)this.entityData.get(HAS_TARGET);
   }

   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      if (!(target instanceof Player player && (player.isSpectator() || player.isCreative()))) {
         if (!(this.distanceToSqr(target) > 400.0)) {
            if (!this.isShutDown()) {
               Level level = this.level();
               BlockEntity blockEntity = level.getBlockEntity(this.blockPosition().below());
               Projectile throwableEntity = null;
               SoundEvent shootSound = SoundEvents.ARROW_SHOOT;
               ProjectileDispenseBehavior pdb = null;
               IItemHandler handler = null;
               double baseY = target.getY() + target.getEyeHeight() - 1.1F;
               double x = target.getX() - this.getX();
               double projectileY = this.getEyeHeight() - 0.1F;
               double y = baseY - (this.getY() + projectileY);
               double z = target.getZ() - this.getZ();
               float yOffset = Mth.sqrt((float)(x * x + z * z)) * 0.2F;
               if (blockEntity instanceof ISentryBulletContainer be) {
                  handler = be.getHandlerForSentry(this);
               } else if (blockEntity != null) {
                  handler = (IItemHandler)level.getCapability(
                     ItemHandler.BLOCK, blockEntity.getBlockPos(), blockEntity.getBlockState(), blockEntity, Direction.UP
                  );
               }

               if (handler != null) {
                  for (int i = 0; i < handler.getSlots(); i++) {
                     ItemStack stack = handler.getStackInSlot(i);
                     if (!stack.isEmpty()
                        && ((DispenserBlock)Blocks.DISPENSER).getDispenseMethod(level, stack) instanceof ProjectileDispenseBehavior projectileDispenseBehavior) {
                        ItemStack extracted = handler.extractItem(i, 1, false);
                        pdb = projectileDispenseBehavior;
                        throwableEntity = pdb.projectileItem
                           .asProjectile(level, this.position().add(0.0, projectileY, 0.0), extracted, Direction.getNearest(x, y, z));
                        throwableEntity.setOwner(this);
                        shootSound = null;
                        break;
                     }
                  }
               }

               if (throwableEntity == null) {
                  throwableEntity = new Bullet(level, this);
               }

               this.entityData.set(HEAD_ROTATION, (float)(Mth.atan2(x, -z) * (180.0 / Math.PI)));
               throwableEntity.shoot(x, y + yOffset, z, 1.6F, 0.0F);
               if (shootSound == null) {
                  if (!level.isClientSide && pdb != null) {
                     pdb.playSound(new BlockSource((ServerLevel)level, this.blockPosition(), null, null));
                  }
               } else {
                  this.playSound(shootSound, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
               }

               level.addFreshEntity(throwableEntity);
            }
         }
      }
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      ItemStack allowlistModule = this.getAllowlistModule();
      tag.put("TileEntityData", this.getOwnerTag());
      if (!allowlistModule.isEmpty()) {
         tag.put("InstalledWhitelist", allowlistModule.saveOptional(this.level().registryAccess()));
      }

      tag.putBoolean("HasSpeedModule", this.hasSpeedModule());
      tag.putInt("SentryMode", (Integer)this.entityData.get(MODE));
      tag.putBoolean("HasTarget", this.hasTarget());
      tag.putFloat("HeadRotation", (Float)this.entityData.get(HEAD_ROTATION));
      tag.putBoolean("ShutDown", this.isShutDown());
      super.addAdditionalSaveData(tag);
   }

   private CompoundTag getOwnerTag() {
      CompoundTag tag = new CompoundTag();
      Owner owner = (Owner)this.entityData.get(OWNER);
      owner.save(tag, this.needsValidation());
      return tag;
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      CompoundTag teTag = tag.getCompound("TileEntityData");
      Owner owner = Owner.fromCompound(teTag);
      float savedHeadRotation = tag.getFloat("HeadRotation");
      this.entityData.set(OWNER, owner);
      this.getSentryDisguiseBlockEntity()
         .ifPresent(
            be -> {
               if (tag.contains("InstalledModule")) {
                  ItemStack module = Utils.parseOptional(this.level().registryAccess(), tag.getCompound("InstalledModule"));
                  if (!module.isEmpty() && module.getItem() instanceof ModuleItem && ModuleItem.getBlockAddon(module) != null) {
                     be.insertModule(module, false);
                     this.level()
                        .setBlockAndUpdate(
                           this.blockPosition(), (BlockState)this.level().getBlockState(this.blockPosition()).setValue(SometimesVisibleBlock.INVISIBLE, false)
                        );
                  }
               }
            }
         );
      this.entityData.set(ALLOWLIST, Utils.parseOptional(this.level().registryAccess(), tag.getCompound("InstalledWhitelist")));
      this.entityData.set(HAS_SPEED_MODULE, tag.getBoolean("HasSpeedModule"));
      this.entityData.set(MODE, tag.getInt("SentryMode"));
      this.entityData.set(HAS_TARGET, tag.getBoolean("HasTarget"));
      this.entityData.set(SHUT_DOWN, tag.getBoolean("ShutDown"));
      this.entityData.set(HEAD_ROTATION, savedHeadRotation);
      this.oHeadRotation = savedHeadRotation;
      this.headRotation = savedHeadRotation;
      super.readAdditionalSaveData(tag);
   }

   public void onSyncedDataUpdated(List<DataValue<?>> dataList) {
      super.onSyncedDataUpdated(dataList);
      if (this.level().isClientSide && !this.hasReceivedEntityData) {
         if (this.shouldHeadBeUp()) {
            this.headYTranslation = 0.025F;
         }

         this.hasReceivedEntityData = true;
      }
   }

   private boolean shouldHeadBeUp() {
      return !this.isShutDown() && (this.getMode().isAggressive() || this.getMode().isCamouflage() && this.hasTarget());
   }

   @Override
   public void setOwner(String uuid, String name) {
      this.entityData.set(OWNER, new Owner(name, uuid));
   }

   @Override
   public Owner getOwner() {
      return (Owner)this.entityData.get(OWNER);
   }

   @Override
   public void onOwnerChanged(BlockState state, Level level, BlockPos pos, Player player, Owner oldOwner, Owner newOwner) {
   }

   public void addDisguiseModule(ItemStack module) {
      if (ModuleItem.getBlockAddon(module) != null) {
         this.getSentryDisguiseBlockEntity()
            .ifPresent(
               be -> {
                  be.removeModule(ModuleType.DISGUISE, false);
                  be.insertModule(module, false);
                  this.level()
                     .setBlockAndUpdate(
                        this.blockPosition(), (BlockState)this.level().getBlockState(this.blockPosition()).setValue(SometimesVisibleBlock.INVISIBLE, false)
                     );
               }
            );
      }
   }

   public void setAllowlistModule(ItemStack module) {
      this.entityData.set(ALLOWLIST, module);
   }

   public void setHasSpeedModule(boolean hasSpeedModule) {
      this.entityData.set(HAS_SPEED_MODULE, hasSpeedModule);
   }

   public ItemStack getDisguiseModule() {
      Optional<DisguisableBlockEntity> be = this.getSentryDisguiseBlockEntity();
      return be.isPresent() ? be.get().getModule(ModuleType.DISGUISE) : ItemStack.EMPTY;
   }

   public ItemStack getAllowlistModule() {
      return (ItemStack)this.entityData.get(ALLOWLIST);
   }

   public boolean hasSpeedModule() {
      return (Boolean)this.entityData.get(HAS_SPEED_MODULE);
   }

   public Sentry.SentryMode getMode() {
      int mode = (Integer)this.entityData.get(MODE);
      return mode >= 0 && mode < Sentry.SentryMode.values().length ? Sentry.SentryMode.values()[mode] : Sentry.SentryMode.CAMOUFLAGE_HP;
   }

   public float getHeadYTranslation(float partialTicks) {
      return Mth.lerp(partialTicks, this.oHeadYTranslation, this.headYTranslation);
   }

   public Optional<DisguisableBlockEntity> getSentryDisguiseBlockEntity() {
      Block blockAtSentryPos = this.level().getBlockState(this.blockPosition()).getBlock();
      BlockEntity be;
      if (blockAtSentryPos != SCContent.SENTRY_DISGUISE.get()) {
         this.level()
            .setBlockAndUpdate(
               this.blockPosition(),
               (BlockState)((SometimesVisibleBlock)SCContent.SENTRY_DISGUISE.get())
                  .defaultBlockState()
                  .setValue(DisguisableBlock.WATERLOGGED, blockAtSentryPos == Blocks.WATER)
            );
         be = this.level().getBlockEntity(this.blockPosition());
         if (be instanceof IOwnable ownable) {
            Owner owner = this.getOwner();
            ownable.setOwner(owner.getUUID(), owner.getName());
         }
      } else {
         be = this.level().getBlockEntity(this.blockPosition());
      }

      return be instanceof DisguisableBlockEntity dbe ? Optional.of(dbe) : Optional.empty();
   }

   public boolean isTargetingAllowedPlayer(LivingEntity potentialTarget) {
      if (potentialTarget == null) {
         return false;
      }

      ListModuleData listModuleData = (ListModuleData)this.getAllowlistModule().get(SCContent.LIST_MODULE_DATA);
      String targetName = potentialTarget.getName().getString();
      return listModuleData != null
         && (listModuleData.affectEveryone() || listModuleData.isPlayerOnList(targetName) || listModuleData.isTeamOfPlayerOnList(this.level(), targetName));
   }

   public int getShootingSpeed() {
      return this.hasSpeedModule() ? 5 : 10;
   }

   @Override
   public void shutDown() {
      IEMPAffected.super.shutDown();
      this.setTarget(null);
   }

   @Override
   public boolean isShutDown() {
      return (Boolean)this.entityData.get(SHUT_DOWN);
   }

   @Override
   public void setShutDown(boolean shutDown) {
      this.entityData.set(SHUT_DOWN, shutDown);
   }

   public boolean doHurtTarget(Entity entity) {
      return false;
   }

   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   public boolean isAttackable() {
      return false;
   }

   public boolean attackable() {
      return false;
   }

   public boolean checkSpawnRules(LevelAccessor level, MobSpawnType reason) {
      return false;
   }

   public void jumpFromGround() {
   }

   public boolean isPathFinding() {
      return false;
   }

   public void checkDespawn() {
   }

   public boolean removeWhenFarAway(double distanceClosestToPlayer) {
      return false;
   }

   public void playerTouch(Player entity) {
   }

   public void move(MoverType type, Vec3 vec) {
   }

   protected void doPush(Entity entity) {
   }

   protected void pushEntities() {
   }

   public boolean ignoreExplosion(Explosion explosion) {
      return true;
   }

   public boolean isPickable() {
      return true;
   }

   public boolean isPushable() {
      return false;
   }

   public PushReaction getPistonPushReaction() {
      return PushReaction.IGNORE;
   }

   public boolean canBeLeashed() {
      return false;
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return new ClientboundAddEntityPacket(this, serverEntity);
   }

   public void setAnimateUpwards(boolean animateUpwards) {
      this.animateUpwards = animateUpwards;
   }

   public boolean animatesUpwards() {
      return this.animateUpwards;
   }

   public void setAnimate(boolean animate) {
      this.animate = animate;
   }

   public boolean isAnimating() {
      return this.animate;
   }

   public float getOriginalHeadRotation() {
      return this.oHeadRotation;
   }

   public float getHeadRotation() {
      return this.headRotation;
   }

   public enum SentryMode {
      CAMOUFLAGE_HP(1, TargetingMode.PLAYERS_AND_MOBS, 1),
      CAMOUFLAGE_H(1, TargetingMode.MOBS, 3),
      CAMOUFLAGE_P(1, TargetingMode.PLAYERS, 5),
      AGGRESSIVE_HP(0, TargetingMode.PLAYERS_AND_MOBS, 0),
      AGGRESSIVE_H(0, TargetingMode.MOBS, 2),
      AGGRESSIVE_P(0, TargetingMode.PLAYERS, 4),
      IDLE(-1, null, 6);

      private final int type;
      private final TargetingMode targetingMode;
      private final int descriptionKeyIndex;

      SentryMode(int type, TargetingMode targetingMode, int descriptionKeyIndex) {
         this.type = type;
         this.targetingMode = targetingMode;
         this.descriptionKeyIndex = descriptionKeyIndex;
      }

      public boolean isAggressive() {
         return this.type == 0;
      }

      public boolean isCamouflage() {
         return this.type == 1;
      }

      public boolean attacksHostile() {
         return this.targetingMode != null && this.targetingMode.allowsMobs();
      }

      public boolean attacksPlayers() {
         return this.targetingMode != null && this.targetingMode.allowsPlayers();
      }

      public String getModeKey() {
         String key = "messages.securitycraft:sentry.mode";
         return this.isAggressive() ? key + "0" : (this.isCamouflage() ? key + "1" : key + "2");
      }

      public String getTargetKey() {
         String key = "gui.securitycraft:srat.targets";

         return switch (this.targetingMode) {
            case PLAYERS_AND_MOBS -> key + "1";
            case MOBS -> key + "2";
            case PLAYERS -> key + "3";
            default -> "";
         };
      }

      public String getDescriptionKey() {
         return "messages.securitycraft:sentry.descriptionMode" + this.descriptionKeyIndex;
      }
   }
}

package net.mehvahdjukaar.supplementaries.common.entities;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PignataAnchorBlock;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.Leashable.LeashData;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class PignataEntity extends Entity implements Leashable, ContainerEntity {
   private static final EntityDataAccessor<Optional<BlockPos>> DATA_HOOK_POS = SynchedEntityData.defineId(
      PignataEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS
   );
   private static final EntityDataAccessor<Float> DATA_LEASH_LENGTH = SynchedEntityData.defineId(PignataEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Vector3f> DATA_HIT_IMPULSE = SynchedEntityData.defineId(PignataEntity.class, EntityDataSerializers.VECTOR3);
   private static final EntityDataAccessor<Integer> DATA_HIT_COUNTER = SynchedEntityData.defineId(PignataEntity.class, EntityDataSerializers.INT);
   private static final byte BURST_EVENT = 60;
   private static final byte POP_EVENT = 61;
   private static final float DAMAGE_TO_BURST = 10.0F;
   private static final int MAX_DROP_ITEM_ENTITIES = 32;
   private static final double YANK_OFF_HOOK_SLACK = 1.0;
   private static final double SNAPPING_LEASH_SLACK = 6.0;
   private static final double BLOWN_OFF_HOOK_SPEED = 0.6;
   private final NonNullList<ItemStack> contents = NonNullList.withSize(9, ItemStack.EMPTY);
   @Nullable
   private ResourceKey<LootTable> lootTable;
   private long lootTableSeed;
   private float damage;
   @Nullable
   private LeashData leashData;
   private float swingX;
   private float swingZ;
   private float swingXO;
   private float swingZO;
   private float swingSpeedX;
   private float swingSpeedZ;
   private float swingPivotY;
   private float swingPivotYO;
   private int restingTicks;
   private Vec3 lastClientMovement = Vec3.ZERO;
   private int lerpSteps;
   private double lerpX;
   private double lerpY;
   private double lerpZ;
   private float lerpYRot;

   public PignataEntity(EntityType<? extends PignataEntity> type, Level level) {
      super(type, level);
      this.blocksBuilding = true;
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(DATA_HOOK_POS, Optional.empty());
      builder.define(DATA_LEASH_LENGTH, 3.0F);
      builder.define(DATA_HIT_IMPULSE, new Vector3f());
      builder.define(DATA_HIT_COUNTER, 0);
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.setHookPos((BlockPos)NbtUtils.readBlockPos(tag, "Hook").orElse(null));
      if (tag.contains("LeashLength")) {
         this.entityData.set(DATA_LEASH_LENGTH, tag.getFloat("LeashLength"));
      }

      this.damage = tag.getFloat("Damage");
      this.readChestVehicleSaveData(tag, this.registryAccess());
      this.leashData = this.readLeashData(tag);
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      BlockPos hookPos = this.getHookPos();
      if (hookPos != null) {
         tag.put("Hook", NbtUtils.writeBlockPos(hookPos));
      }

      tag.putFloat("LeashLength", this.getLeashLength());
      tag.putFloat("Damage", this.damage);
      this.addChestVehicleSaveData(tag, this.registryAccess());
      this.writeLeashData(tag, this.leashData);
   }

   public void recreateFromPacket(ClientboundAddEntityPacket packet) {
      super.recreateFromPacket(packet);
      this.yRotO = this.getYRot();
   }

   @Nullable
   public BlockPos getHookPos() {
      return (BlockPos)((Optional)this.entityData.get(DATA_HOOK_POS)).orElse(null);
   }

   private void setHookPos(@Nullable BlockPos pos) {
      this.entityData.set(DATA_HOOK_POS, Optional.ofNullable(pos));
   }

   public boolean isHooked() {
      return this.getHookPos() != null;
   }

   public float getLeashLength() {
      return (Float)this.entityData.get(DATA_LEASH_LENGTH);
   }

   private Vec3 getHookPoint() {
      return this.position().add(this.getLeashOffset(1.0F));
   }

   public void hookTo(BlockPos pos) {
      FluidState fluid = this.level().getFluidState(pos);
      BlockState anchor = (BlockState)ModRegistry.PIGNATA_ANCHOR
         .get()
         .defaultBlockState()
         .setValue(PignataAnchorBlock.WATERLOGGED, fluid.is(Fluids.WATER) && fluid.isSource());
      this.level().setBlock(pos, anchor, 3);
      this.setHookPos(pos);
      this.snapToHook(pos);
   }

   private void snapToHook(BlockPos pos) {
      this.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
      this.setDeltaMovement(Vec3.ZERO);
   }

   private void unhook() {
      BlockPos hookPos = this.getHookPos();
      if (hookPos != null) {
         this.setHookPos(null);
         BlockState state = this.level().getBlockState(hookPos);
         if (state.is(ModRegistry.PIGNATA_ANCHOR.get())) {
            this.level().setBlock(hookPos, state.getFluidState().createLegacyBlock(), 3);
         }
      }
   }

   @Nullable
   public static PignataEntity findHookedTo(Level level, BlockPos pos) {
      for (PignataEntity pignata : level.getEntitiesOfClass(PignataEntity.class, new AABB(pos).inflate(1.0))) {
         if (pos.equals(pignata.getHookPos())) {
            return pignata;
         }
      }

      return null;
   }

   public static void onAnchorMoved(Level level, BlockPos from, BlockPos to) {
      PignataEntity pignata = findHookedTo(level, from);
      if (pignata != null) {
         pignata.setHookPos(to);
         pignata.snapToHook(to);
      }
   }

   @Nullable
   private PistonMovingBlockEntity findMovingAnchor(BlockPos hookPos) {
      Level l = this.level();
      if (l.getBlockEntity(hookPos) instanceof PistonMovingBlockEntity moving && carriesAnchor(moving)) {
         return moving;
      } else {
         for (Direction dir : Direction.values()) {
            if (l.getBlockEntity(hookPos.relative(dir)) instanceof PistonMovingBlockEntity moving
               && moving.getMovementDirection() == dir
               && carriesAnchor(moving)) {
               return moving;
            }
         }

         return null;
      }
   }

   private static boolean carriesAnchor(PistonMovingBlockEntity moving) {
      return moving.getMovedState().is(ModRegistry.PIGNATA_ANCHOR.get());
   }

   private static Vec3 getMovingAnchorPos(PistonMovingBlockEntity moving, float partialTicks) {
      BlockPos pos = moving.getBlockPos();
      return new Vec3(
         pos.getX() + 0.5 + moving.getXOff(partialTicks), pos.getY() + moving.getYOff(partialTicks), pos.getZ() + 0.5 + moving.getZOff(partialTicks)
      );
   }

   @Nullable
   public Vec3 getMovingAnchorRenderOffset(float partialTicks) {
      BlockPos hookPos = this.getHookPos();
      if (hookPos == null) {
         return null;
      }

      PistonMovingBlockEntity moving = this.findMovingAnchor(hookPos);
      return moving == null ? null : getMovingAnchorPos(moving, partialTicks).subtract(this.getPosition(partialTicks));
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         this.tickLerp();
         this.tickSwing();
      } else {
         this.breakLeashIfKnotFell();
         if (this.damage > 0.0F && this.tickCount % CommonConfigs.Building.PIGNATA_HEAL_INTERVAL.get() == 0) {
            this.damage = Math.max(0.0F, this.damage - 2.0F);
         }
      }

      if (!this.isRemoved()) {
         BlockPos hookPos = this.getHookPos();
         if (hookPos != null) {
            this.tickHooked(hookPos);
         } else if (!this.level().isClientSide) {
            this.tickFree();
         }
      }
   }

   private void tickHooked(BlockPos hookPos) {
      if (this.level().getBlockState(hookPos).is(ModRegistry.PIGNATA_ANCHOR.get())) {
         boolean blownOff = this.getDeltaMovement().lengthSqr() > 0.36;
         if (this.level().isClientSide || !blownOff && !this.isYankedByLeash()) {
            this.snapToHook(hookPos);
         } else {
            this.unhook();
         }
      } else {
         PistonMovingBlockEntity moving = this.findMovingAnchor(hookPos);
         if (moving != null) {
            BlockPos destination = moving.getBlockPos();
            if (!this.level().isClientSide && !destination.equals(hookPos)) {
               this.setHookPos(destination);
            }

            Vec3 pos = getMovingAnchorPos(moving, 1.0F);
            this.setPos(pos.x, pos.y, pos.z);
            this.setDeltaMovement(Vec3.ZERO);
         } else if (!this.level().isClientSide) {
            this.unhook();
         }
      }
   }

   private void tickFree() {
      Entity holder = this.getLeashHolder();
      Vec3 movement = this.getDeltaMovement();
      movement = movement.add(0.0, -this.getGravity(), 0.0);
      if (holder != null) {
         movement = movement.add(this.getLeashConstraintPull(holder, movement));
      }

      this.setDeltaMovement(movement);
      this.move(MoverType.SELF, movement);
      Vec3 after = this.getDeltaMovement().scale(this.isInWater() ? 0.8 : 0.98);
      if (this.onGround()) {
         float friction = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * 0.98F;
         after = after.multiply(friction, 1.0, friction);
      }

      this.setDeltaMovement(after);
      if (this.isPushable()) {
         this.pushTouchingEntities();
      }
   }

   private void pushTouchingEntities() {
      AABB touching = this.getBoundingBox().inflate(0.2, -0.01, 0.2);

      for (Entity entity : this.level().getEntities(this, touching, EntitySelector.pushableBy(this))) {
         this.push(entity);
      }
   }

   protected double getDefaultGravity() {
      return 0.04;
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      int fallDamage = Mth.ceil((fallDistance - 3.0F) * multiplier);
      return fallDamage > 0 && this.hurt(source, fallDamage);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.isRemoved() || this.isInvulnerableTo(source)) {
         return false;
      }

      if (this.level().isClientSide) {
         return true;
      }

      Vec3 direction = this.getHitDirection(source);
      float strength = Mth.clamp(0.08F + amount * 0.04F, 0.08F, 0.5F);
      this.wobble(direction.scale(strength), true);
      if (!this.isHooked() && !source.is(DamageTypeTags.NO_KNOCKBACK)) {
         this.setDeltaMovement(this.getDeltaMovement().add(direction.scale(strength)));
         this.hasImpulse = true;
      }

      this.damage += amount;
      this.gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());
      if (this.damage >= 10.0F) {
         this.burst(source.getEntity());
      } else {
         this.playSound(ModSounds.PIGNATA_HIT.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
      }

      return true;
   }

   private Vec3 getHitDirection(DamageSource source) {
      Vec3 direction;
      if (source.getDirectEntity() instanceof Projectile projectile) {
         direction = projectile.getDeltaMovement();
      } else {
         if (source.getSourcePosition() == null) {
            return Vec3.ZERO;
         }

         direction = this.position().subtract(source.getSourcePosition());
      }

      Vec3 horizontal = new Vec3(direction.x, 0.0, direction.z);
      return horizontal.lengthSqr() < 1.0E-6 ? Vec3.ZERO : horizontal.normalize();
   }

   private void wobble(Vec3 push, boolean wasHit) {
      this.entityData.set(DATA_HIT_IMPULSE, new Vector3f((float)push.x, wasHit ? 1.0F : 0.0F, (float)push.z));
      this.entityData.set(DATA_HIT_COUNTER, (Integer)this.entityData.get(DATA_HIT_COUNTER) + 1);
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (key == DATA_HIT_COUNTER && this.level().isClientSide && !this.firstTick) {
         Vector3f push = (Vector3f)this.entityData.get(DATA_HIT_IMPULSE);
         this.swingSpeedX = this.swingSpeedX + push.x * this.getSwingDirection();
         this.swingSpeedZ = this.swingSpeedZ + push.z * this.getSwingDirection();
         if (push.y > 0.0F) {
            this.spawnHitParticles(push);
         }
      }
   }

   public void burst(@Nullable Entity cause) {
      if (this.level() instanceof ServerLevel serverLevel) {
         this.level().broadcastEntityEvent(this, (byte)60);
         if (serverLevel.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            this.spillEverything(serverLevel, cause);
         }

         this.gameEvent(GameEvent.ENTITY_DIE, cause);
         this.destroy();
      }
   }

   private void spillEverything(ServerLevel serverLevel, @Nullable Entity cause) {
      Vec3 center = this.position().add(0.0, this.getBbHeight() / 2.0F, 0.0);
      List<ItemStack> loot = new ArrayList<>(this.contents);
      if (this.lootTable != null) {
         LootTable table = serverLevel.getServer().reloadableRegistries().getLootTable(this.lootTable);
         net.minecraft.world.level.storage.loot.LootParams.Builder params = new net.minecraft.world.level.storage.loot.LootParams.Builder(serverLevel)
            .withParameter(LootContextParams.ORIGIN, center)
            .withOptionalParameter(LootContextParams.THIS_ENTITY, cause);
         if (cause instanceof ServerPlayer player) {
            params.withLuck(player.getLuck());
            CriteriaTriggers.GENERATE_LOOT.trigger(player, this.lootTable);
         }

         table.getRandomItems(params.create(LootContextParamSets.CHEST), this.lootTableSeed, loot::add);
      }

      int singleItems = 0;
      Iterator var9 = loot.iterator();

      while (var9.hasNext()) {
         ItemStack stack;
         for (stack = (ItemStack)var9.next(); !stack.isEmpty() && singleItems < 32; singleItems++) {
            this.spillItem(stack.split(1), center);
         }

         if (!stack.isEmpty()) {
            this.spillItem(stack, center);
         }
      }
   }

   private void spillItem(ItemStack stack, Vec3 center) {
      Vec3 speed = new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian())
         .normalize()
         .scale(0.35 + this.random.nextFloat() * 0.15);
      ItemEntity item = new ItemEntity(this.level(), center.x, center.y, center.z, stack, speed.x, speed.y, speed.z);
      item.setDefaultPickUpDelay();
      this.level().addFreshEntity(item);
   }

   private void destroy() {
      this.dropLeash(true, true);
      this.discard();
   }

   public void remove(RemovalReason reason) {
      if (!this.level().isClientSide && reason.shouldDestroy()) {
         this.unhook();
      }

      super.remove(reason);
   }

   public InteractionResult interact(Player player, InteractionHand hand) {
      InteractionResult leashResult = super.interact(player, hand);
      if (leashResult != InteractionResult.PASS) {
         return leashResult;
      }

      ItemStack held = player.getItemInHand(hand);
      if (!held.getItem().canFitInsideContainerItems()) {
         return InteractionResult.PASS;
      }

      if (!this.level().isClientSide) {
         this.unpackChestVehicleLootTable(player);
         ItemStack toStuff = player.hasInfiniteMaterials() ? held.copy() : held;
         if (!this.stuffItemInside(toStuff)) {
            player.displayClientMessage(Component.translatable("message.supplementaries.pignata.full"), true);
            return InteractionResult.FAIL;
         }

         this.playSound(SoundEvents.BUNDLE_INSERT, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
         this.wobble(new Vec3(this.random.nextGaussian() * 0.05, 0.0, this.random.nextGaussian() * 0.05), false);
      }

      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }

   private boolean stuffItemInside(ItemStack stack) {
      int countBefore = stack.getCount();

      for (int i = 0; i < this.contents.size() && !stack.isEmpty(); i++) {
         ItemStack slot = (ItemStack)this.contents.get(i);
         if (slot.isEmpty()) {
            this.contents.set(i, stack.copyAndClear());
         } else if (ItemStack.isSameItemSameComponents(slot, stack)) {
            int moved = Math.min(stack.getCount(), slot.getMaxStackSize() - slot.getCount());
            slot.grow(moved);
            stack.shrink(moved);
         }
      }

      return stack.getCount() != countBefore;
   }

   public NonNullList<ItemStack> getItemStacks() {
      return this.contents;
   }

   public void clearItemStacks() {
      this.contents.clear();
   }

   @Nullable
   public ResourceKey<LootTable> getLootTable() {
      return this.lootTable;
   }

   public void setLootTable(@Nullable ResourceKey<LootTable> lootTable) {
      this.lootTable = lootTable;
   }

   public long getLootTableSeed() {
      return this.lootTableSeed;
   }

   public void setLootTableSeed(long lootTableSeed) {
      this.lootTableSeed = lootTableSeed;
   }

   public int getContainerSize() {
      return this.contents.size();
   }

   public ItemStack getItem(int slot) {
      return this.getChestVehicleItem(slot);
   }

   public ItemStack removeItem(int slot, int amount) {
      return this.removeChestVehicleItem(slot, amount);
   }

   public ItemStack removeItemNoUpdate(int slot) {
      return this.removeChestVehicleItemNoUpdate(slot);
   }

   public void setItem(int slot, ItemStack stack) {
      this.setChestVehicleItem(slot, stack);
   }

   public SlotAccess getSlot(int slot) {
      return this.getChestVehicleSlot(slot);
   }

   public boolean canTakeItem(Container target, int slot, ItemStack stack) {
      return false;
   }

   public void setChanged() {
   }

   public boolean stillValid(Player player) {
      return this.isChestVehicleStillValid(player);
   }

   public void clearContent() {
      this.clearChestVehicleContent();
   }

   @Nullable
   public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
      return null;
   }

   public ItemStack getPickResult() {
      return new ItemStack((ItemLike)ModRegistry.PIGNATA.get());
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean isPushable() {
      return this.isLeashed() && !this.isHooked();
   }

   public PushReaction getPistonPushReaction() {
      return this.isHooked() ? PushReaction.IGNORE : PushReaction.NORMAL;
   }

   public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
      this.lerpX = x;
      this.lerpY = y;
      this.lerpZ = z;
      this.lerpYRot = yRot;
      this.lerpSteps = steps;
   }

   public double lerpTargetX() {
      return this.lerpSteps > 0 ? this.lerpX : this.getX();
   }

   public double lerpTargetY() {
      return this.lerpSteps > 0 ? this.lerpY : this.getY();
   }

   public double lerpTargetZ() {
      return this.lerpSteps > 0 ? this.lerpZ : this.getZ();
   }

   public float lerpTargetYRot() {
      return this.lerpSteps > 0 ? this.lerpYRot : this.getYRot();
   }

   private void tickLerp() {
      if (this.lerpSteps > 0) {
         this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.getXRot());
         this.lerpSteps--;
      }
   }

   private boolean isSwingingFromFeet() {
      return !this.isHooked() && this.onGround();
   }

   private float getSwingDirection() {
      return this.isSwingingFromFeet() ? -1.0F : 1.0F;
   }

   private void tickSwing() {
      this.swingXO = this.swingX;
      this.swingZO = this.swingZ;
      this.swingPivotYO = this.swingPivotY;
      Vec3 movement = this.position().subtract(this.xo, this.yo, this.zo);
      Vec3 acceleration = movement.subtract(this.lastClientMovement);
      this.lastClientMovement = movement;
      boolean fromFeet = this.isSwingingFromFeet();
      this.swingPivotY = this.swingPivotY + ((fromFeet ? 0.0F : this.getBbHeight()) - this.swingPivotY) * 0.3F;
      float stiffness = fromFeet ? 0.3F : 0.1F;
      float damping = fromFeet ? 0.25F : 0.06F;
      float lag = this.getSwingDirection() * 1.5F;
      this.restingTicks = movement.lengthSqr() < 1.0E-4 ? this.restingTicks + 1 : 0;
      Vec2 target = this.getRopeTilt().scale(1.0F - Math.min(this.restingTicks / 20.0F, 1.0F));
      this.swingSpeedX = this.swingSpeedX + ((target.x - this.swingX) * stiffness - this.swingSpeedX * damping - (float)acceleration.x * lag);
      this.swingSpeedZ = this.swingSpeedZ + ((target.y - this.swingZ) * stiffness - this.swingSpeedZ * damping - (float)acceleration.z * lag);
      this.swingX = Mth.clamp(this.swingX + this.swingSpeedX, -1.3F, 1.3F);
      this.swingZ = Mth.clamp(this.swingZ + this.swingSpeedZ, -1.3F, 1.3F);
   }

   private Vec2 getRopeTilt() {
      Entity holder = this.getLeashHolder();
      if (holder != null && !this.isHooked() && !this.onGround() && this.isLeashTaut()) {
         Vec3 rope = holder.getRopeHoldPosition(1.0F).subtract(this.getHookPoint());
         double horizontal = rope.horizontalDistance();
         if (horizontal < 1.0E-4) {
            return Vec2.ZERO;
         }

         float tilt = (float)Math.min(Mth.atan2(horizontal, rope.y), 1.2);
         return new Vec2((float)(-rope.x / horizontal * tilt), (float)(-rope.z / horizontal * tilt));
      } else {
         return Vec2.ZERO;
      }
   }

   public float getSwingPivotY(float partialTicks) {
      return Mth.lerp(partialTicks, this.swingPivotYO, this.swingPivotY);
   }

   public float getSwingX(float partialTicks) {
      return Mth.lerp(partialTicks, this.swingXO, this.swingX);
   }

   public float getSwingZ(float partialTicks) {
      return Mth.lerp(partialTicks, this.swingZO, this.swingZ);
   }

   public void handleEntityEvent(byte id) {
      if (id == 60) {
         this.spawnBurstParticles();
      } else if (id == 61) {
         for (int i = 0; i < 10; i++) {
            this.level()
               .addParticle(
                  ParticleTypes.POOF,
                  this.getRandomX(0.6),
                  this.getRandomY(),
                  this.getRandomZ(0.6),
                  this.random.nextGaussian() * 0.02,
                  this.random.nextGaussian() * 0.02,
                  this.random.nextGaussian() * 0.02
               );
         }
      } else {
         super.handleEntityEvent(id);
      }
   }

   private ParticleOptions randomConfetti() {
      return this.random.nextInt(6) == 0 ? (ParticleOptions)ModParticles.STREAMER_PARTICLE.get() : (ParticleOptions)ModParticles.CONFETTI_PARTICLE.get();
   }

   private void spawnBurstParticles() {
      Vec3 center = this.position().add(0.0, this.getBbHeight() / 2.0F, 0.0);

      for (int i = 0; i < 80; i++) {
         Vec3 speed = new Vec3(this.random.nextGaussian(), this.random.nextGaussian() + 0.4, this.random.nextGaussian())
            .normalize()
            .scale(0.15 + this.random.nextFloat() * 0.25);
         this.level().addParticle(this.randomConfetti(), center.x, center.y, center.z, speed.x, speed.y, speed.z);
      }

      this.spawnBreakParticles(50, Vec3.ZERO, 0.15);
      this.level()
         .playLocalSound(
            this.getX(), this.getY(), this.getZ(), ModSounds.PIGNATA_BURST.get(), SoundSource.NEUTRAL, 1.0F, 0.9F + this.random.nextFloat() * 0.2F, false
         );
   }

   private void spawnHitParticles(Vector3f push) {
      Vec3 center = this.position().add(0.0, this.getBbHeight() / 2.0F, 0.0);

      for (int i = 0; i < 6; i++) {
         this.level()
            .addParticle(
               (ParticleOptions)ModParticles.CONFETTI_PARTICLE.get(),
               center.x + this.random.nextGaussian() * 0.2,
               center.y + this.random.nextGaussian() * 0.2,
               center.z + this.random.nextGaussian() * 0.2,
               push.x * 0.5 + this.random.nextGaussian() * 0.05,
               0.05 + this.random.nextFloat() * 0.1,
               push.z * 0.5 + this.random.nextGaussian() * 0.05
            );
      }

      this.spawnBreakParticles(12, new Vec3(push.x * 0.3, 0.1, push.z * 0.3), 0.0);
   }

   private void spawnBreakParticles(int count, Vec3 dir, double speed) {
      BlockParticleOption crumbs = new BlockParticleOption(ParticleTypes.BLOCK, ModRegistry.PIGNATA_ANCHOR.get().defaultBlockState());

      for (int i = 0; i < count; i++) {
         this.level()
            .addParticle(
               crumbs,
               this.getRandomX(0.8),
               this.getRandomY(),
               this.getRandomZ(0.8),
               dir.x + this.random.nextGaussian() * speed,
               dir.y + this.random.nextGaussian() * speed,
               dir.z + this.random.nextGaussian() * speed
            );
      }
   }

   @Nullable
   public LeashData getLeashData() {
      return this.leashData;
   }

   public void setLeashData(@Nullable LeashData leashData) {
      this.leashData = leashData;
   }

   public void setLeashedTo(Entity leashHolder, boolean broadcastPacket) {
      boolean isNewLeash = this.leashData == null;
      super.setLeashedTo(leashHolder, broadcastPacket);
      if (isNewLeash && !this.level().isClientSide) {
         double distance = this.getHookPoint().distanceTo(leashHolder.getRopeHoldPosition(1.0F));
         this.entityData.set(DATA_LEASH_LENGTH, (float)Mth.clamp(distance, 1.5, 6.0));
      }
   }

   public boolean handleLeashAtDistance(Entity leashHolder, float distance) {
      return false;
   }

   public Vec3 getLeashOffset(float partialTick) {
      return new Vec3(0.0, this.getBbHeight(), 0.0);
   }

   private boolean isYankedByLeash() {
      Entity holder = this.getLeashHolder();
      return holder != null && this.getHookPoint().distanceTo(holder.getRopeHoldPosition(1.0F)) > this.getLeashLength() + 1.0;
   }

   private boolean isLeashTaut() {
      Entity holder = this.getLeashHolder();
      return holder != null && this.getHookPoint().distanceTo(holder.getRopeHoldPosition(1.0F)) > this.getLeashLength() - 0.3;
   }

   private Vec3 getLeashConstraintPull(Entity holder, Vec3 movement) {
      Vec3 fencePos = holder.getRopeHoldPosition(1.0F);
      Vec3 hookPos = this.getHookPoint();
      Vec3 movedHookPos = hookPos.add(movement);
      Vec3 fromHolder = movedHookPos.subtract(fencePos);
      double distance = fromHolder.length();
      double length = this.getLeashLength();
      if (distance > length + 6.0) {
         this.dropLeash(true, true);
         return Vec3.ZERO;
      }

      if (distance <= length) {
         return Vec3.ZERO;
      }

      this.resetFallDistance();
      Vec3 onRope = fencePos.add(fromHolder.scale(length / distance));
      return onRope.subtract(movedHookPos);
   }

   private void breakLeashIfKnotFell() {
      if (this.getLeashHolder() instanceof LeashFenceKnotEntity knot && knot.isAlive() && !knot.survives()) {
         knot.dropItem(null);
         knot.discard();
         this.dropLeash(true, true);
      }
   }
}

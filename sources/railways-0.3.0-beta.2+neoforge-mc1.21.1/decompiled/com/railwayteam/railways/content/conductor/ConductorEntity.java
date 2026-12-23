package com.railwayteam.railways.content.conductor;

import com.google.common.collect.ImmutableMap;
import com.mojang.authlib.GameProfile;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.conductor.toolbox.MountedToolbox;
import com.railwayteam.railways.content.conductor.vent.VentBlock;
import com.railwayteam.railways.content.switches.TrackSwitchBlock;
import com.railwayteam.railways.mixin.conductor_possession.ServerPlayerAccessor;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CREntities;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.registry.CRTags;
import com.railwayteam.railways.util.EntityUtils;
import com.railwayteam.railways.util.ItemUtils;
import com.railwayteam.railways.util.Utils;
import com.railwayteam.railways.util.packet.CameraMovePacket;
import com.railwayteam.railways.util.packet.SetCameraViewPacket;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlock;
import com.simibubi.create.content.redstone.link.IRedstoneLinkable;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerItem;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.schedule.ScheduleRuntime;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.data.WorldAttached;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

public class ConductorEntity extends AbstractGolem {
   public static final GameProfile FAKE_PLAYER_PROFILE = new GameProfile(UUID.fromString("B0FADEE5-4411-3475-ADD0-C4EA7E30D050"), "[Conductor]");
   private final ConductorEntity.FrequencyHolder frequencies = new ConductorEntity.FrequencyHolder();
   public static final WorldAttached<Set<ConductorEntity>> WITH_TOOLBOXES = new WorldAttached(w -> new HashSet());
   public static final EntityDataAccessor<Byte> COLOR = SynchedEntityData.defineId(ConductorEntity.class, EntityDataSerializers.BYTE);
   public static final EntityDataAccessor<BlockPos> BLOCK = SynchedEntityData.defineId(ConductorEntity.class, EntityDataSerializers.BLOCK_POS);
   public static final EntityDataAccessor<Integer> JOB = SynchedEntityData.defineId(ConductorEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> HOLDING_SCHEDULES = SynchedEntityData.defineId(ConductorEntity.class, EntityDataSerializers.BOOLEAN);
   public static final Map<String, Couple<EntityDataAccessor<ItemStack>>> FREQUENCY_DATA = new HashMap<>();
   private static final Vec3i REACH;
   private ServerPlayer fakePlayer = null;
   MountedToolbox toolbox = null;
   private List<ItemStack> heldSchedules;
   public double firstGoodX;
   public double firstGoodY;
   public double firstGoodZ;
   public double lastGoodX;
   public double lastGoodY;
   public double lastGoodZ;
   public int receivedMovePacketCount;
   public int knownMovePacketCount;
   public double xLast;
   public double yLast;
   public double zLast;
   public double xRotLast;
   public double yRotLast;
   public int ventCooldown = 0;
   public static final List<Player> RECENTLY_DISMOUNTED_PLAYERS;
   @NotNull
   private WeakReference<ServerPlayer> currentlyViewing = new WeakReference<>(null);
   private int initialChunkLoadingDistance = 0;
   private boolean hasSentChunks = false;
   public SectionPos oldSectionPos = null;
   public float oBob;
   public float bob;
   @OnlyIn(Dist.CLIENT)
   public PlayerModel<?> visualBaseModel;
   @OnlyIn(Dist.CLIENT)
   public Player visualBaseEntity;
   private boolean rotateAnyway = false;
   private Float flyingSpeedOverride = null;
   protected ConductorEntity.FrequencyListener forwardListener;
   protected ConductorEntity.FrequencyListener backwardListener;
   protected ConductorEntity.FrequencyListener leftListener;
   protected ConductorEntity.FrequencyListener rightListener;
   protected ConductorEntity.FrequencyListener jumpListener;
   protected ConductorEntity.FrequencyListener sneakListener;

   public static boolean isPlayerDisguised(Player player) {
      if (player.getInventory() == null) {
         return false;
      }

      ItemStack headStack = player.getItemBySlot(EquipmentSlot.HEAD);
      if (headStack.isEmpty()) {
         return false;
      }

      if (!CRTags.AllItemTags.CONDUCTOR_CAPS.matches(headStack)) {
         return false;
      }

      String hoverName = headStack.getHoverName().getString().strip();
      return hoverName.regionMatches(true, 0, "[sus]", 0, 5) || CRBlockPartials.normalizeCustomCapName(hoverName).equalsIgnoreCase("sus");
   }

   public static boolean canSpyInteract(BlockState blockState) {
      Block block = blockState.getBlock();
      return blockState.is(BlockTags.BUTTONS)
         || blockState.is(BlockTags.TRAPDOORS)
         || block instanceof LeverBlock
         || block instanceof VentBlock
         || CRTags.AllBlockTags.CONDUCTOR_SPY_USABLE.matches(blockState);
   }

   public ItemStack getSecondaryHeadStack() {
      return ItemStack.EMPTY;
   }

   private void resetPosition() {
      this.firstGoodX = this.lastGoodX = this.getX();
      this.firstGoodY = this.lastGoodY = this.getY();
      this.firstGoodZ = this.lastGoodZ = this.getZ();
      this.knownMovePacketCount = this.receivedMovePacketCount;
   }

   public void doCheckFallDamage(double y, boolean onGround) {
      if (!this.touchingUnloadedChunk()) {
         BlockPos blockPos = this.getOnPos();
         super.checkFallDamage(y, onGround, this.level().getBlockState(blockPos), blockPos);
      }
   }

   public void jumpFromGround() {
      super.jumpFromGround();
   }

   public void teleportToForce(double x, double y, double z) {
      this.absMoveTo(x, y, z, this.getYRot(), this.getXRot());
      this.getSelfAndPassengers().forEach(entity -> {
         for (Entity entity2 : entity.getPassengers()) {
            entity.positionRider(entity2);
         }
      });
      if (this.level() instanceof ServerLevel serverLevel) {
         serverLevel.getChunkSource().addRegionTicket(TicketType.POST_TELEPORT, new ChunkPos(this.blockPosition()), 5, this.getId());
      }

      this.firstGoodX = x;
      this.firstGoodY = y;
      this.firstGoodZ = z;
      this.lastGoodX = x;
      this.lastGoodY = y;
      this.lastGoodZ = z;
      ServerPlayer player;
      if (this.isPossessed() && (player = this.currentlyViewing.get()) != null) {
         CRPackets.PACKETS.sendTo(player, new CameraMovePacket(this, new PosRot(x, y, z, this.getYRot(), this.getXRot(), this.onGround())));
      }
   }

   public void setChunkLoadingDistance(int chunkLoadingDistance) {
      this.initialChunkLoadingDistance = chunkLoadingDistance;
   }

   public boolean hasSentChunks() {
      return this.hasSentChunks;
   }

   public void setHasSentChunks(boolean hasSentChunks) {
      this.hasSentChunks = hasSentChunks;
   }

   public static boolean hasRecentlyDismounted(Player player) {
      return RECENTLY_DISMOUNTED_PLAYERS.remove(player);
   }

   public boolean startViewing(ServerPlayer player) {
      ServerPlayer current = this.currentlyViewing.get();
      if (current != null && current.getCamera() == this && current.isAlive() && current != player) {
         return false;
      }

      ServerLevel serverLevel = player.serverLevel();
      if (serverLevel != this.getCommandSenderWorld()) {
         return false;
      }

      this.currentlyViewing = new WeakReference<>(player);
      this.oldSectionPos = null;
      SectionPos chunkPos = SectionPos.of(this.blockPosition());
      int viewDistance = player.server.getPlayerList().getViewDistance();
      if (player.getCamera() instanceof ConductorEntity conductor) {
         conductor.stopViewing(player);
      }

      this.setChunkLoadingDistance(viewDistance);
      ((ServerPlayerAccessor)player).setCamera(this);
      ((ServerPlayerPossessionAccess)player).railways$setPossessedConductor(this);
      CRPackets.PACKETS.sendTo(player, new SetCameraViewPacket(this));
      this.resetPosition();
      return true;
   }

   public void stopViewing(ServerPlayer player) {
      if (!this.level().isClientSide) {
         this.currentlyViewing.clear();
         ((ServerPlayerPossessionAccess)player).railways$setPossessedConductor(null);
         ((ServerPlayerAccessor)player).setCamera(player);
         CRPackets.PACKETS.sendTo(player, new SetCameraViewPacket(player));
         RECENTLY_DISMOUNTED_PLAYERS.add(player);
      }
   }

   public void onSpyInteract(BlockPos pos) {
      BlockState state = this.level().getBlockState(pos);
      if (this.canReach(pos) && canSpyInteract(state) && this.fakePlayer != null) {
         ClipContext context = new ClipContext(
            this.getEyePosition(),
            new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5),
            net.minecraft.world.level.ClipContext.Block.OUTLINE,
            Fluid.NONE,
            this.fakePlayer
         );
         BlockHitResult hitResult = this.level().clip(context);
         if (!pos.equals(hitResult.getBlockPos())) {
            return;
         }

         boolean canUse = state.getShape(this.level(), pos).isEmpty() || EntityUtils.handleUseEvent(this.fakePlayer, InteractionHand.MAIN_HAND, hitResult);
         if (canUse) {
            if (state.getBlock() instanceof VentBlock ventBlock) {
               ventBlock.teleportConductor(this.level(), pos, this, hitResult.getDirection().getOpposite());
            } else {
               state.useWithoutItem(this.level(), this.fakePlayer, hitResult);
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public float getViewXRot(float partialTicks) {
      return ClientHandler.isPossessed(this) ? this.getXRot() : super.getViewXRot(partialTicks);
   }

   public boolean isCrouching() {
      return this.level().isClientSide ? (this.visualBaseEntity != null ? this.visualBaseEntity.isCrouching() : super.isCrouching()) : super.isCrouching();
   }

   @OnlyIn(Dist.CLIENT)
   public void setSharedFlag(int flag, boolean set) {
      super.setSharedFlag(flag, set);
   }

   public boolean isPossessed() {
      return this.level().isClientSide ? ClientHandler.isPossessed(this) : this.currentlyViewing.get() != null;
   }

   public boolean isPossessedAndClient() {
      return this.level().isClientSide && this.isPossessed();
   }

   protected void customServerAiStep() {
      if (!this.isPossessed()) {
         super.customServerAiStep();
      }
   }

   public void travel(@NotNull Vec3 travelVector) {
      if (!this.level().isClientSide && this.isPossessed()) {
         this.setDeltaMovement(Vec3.ZERO);
      } else {
         super.travel(travelVector);
      }
   }

   public void turnView(double yRot, double xRot) {
      float f = (float)xRot * 0.15F;
      float g = (float)yRot * 0.15F;
      this.rotateAnyway = true;
      this.setXRot(this.getXRot() + f);
      this.setYRot(this.getYRot() + g);
      this.rotateAnyway = true;
      this.setXRot(Mth.clamp(this.getXRot(), -90.0F, 90.0F));
      this.xRotO += f;
      this.yRotO += g;
      this.xRotO = Mth.clamp(this.xRotO, -90.0F, 90.0F);
      if (this.getVehicle() != null) {
         this.getVehicle().onPassengerTurned(this);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public float getViewYRot(float partialTick) {
      return !this.isPassenger() && this.isPossessed() ? this.getYRot() : super.getViewYRot(partialTick);
   }

   private boolean consumeRotateAnyway() {
      if (this.rotateAnyway) {
         this.rotateAnyway = false;
         return true;
      } else {
         return false;
      }
   }

   public void setXRot(float xRot) {
      if (!this.isPossessedAndClient() || this.consumeRotateAnyway()) {
         super.setXRot(xRot);
      }
   }

   protected boolean isHorizontalCollisionMinor(@NotNull Vec3 deltaMovement) {
      if (!this.isPossessedAndClient()) {
         return super.isHorizontalCollisionMinor(deltaMovement);
      } else {
         float f = this.getYRot() * (float) (Math.PI / 180.0);
         double d0 = Mth.sin(f);
         double d1 = Mth.cos(f);
         double d2 = this.xxa * d1 - this.zza * d0;
         double d3 = this.zza * d1 + this.xxa * d0;
         double d4 = Mth.square(d2) + Mth.square(d3);
         double d5 = Mth.square(deltaMovement.x) + Mth.square(deltaMovement.z);
         if (!(d4 < 1.0E-5F) && !(d5 < 1.0E-5F)) {
            double d6 = d2 * deltaMovement.x + d3 * deltaMovement.z;
            double d7 = Math.acos(d6 / Math.sqrt(d4 * d5));
            return d7 < 0.13962634F;
         } else {
            return false;
         }
      }
   }

   public void updatePossessionInputs() {
      if (this.isPossessedAndClient()) {
         this._updatePossessionInputs();
      }
   }

   private static float calculateImpulse(boolean input, boolean otherInput) {
      if (input == otherInput) {
         return 0.0F;
      } else {
         return input ? 1.0F : -1.0F;
      }
   }

   @OnlyIn(Dist.CLIENT)
   private void _updatePossessionInputs() {
      this.setSpeed((float)this.getAttributeValue(Attributes.MOVEMENT_SPEED));
      if (this.isPassenger()) {
         this.zza = 0.0F;
         this.xxa = 0.0F;
         this.jumping = false;
      } else {
         this.zza = calculateImpulse(ConductorPossessionController.wasUpPressed(), ConductorPossessionController.wasDownPressed());
         this.xxa = calculateImpulse(ConductorPossessionController.wasLeftPressed(), ConductorPossessionController.wasRightPressed());
         if (!ConductorPossessionController.wasSprintPressed()) {
            this.zza *= 0.3F;
            this.xxa *= 0.3F;
         }

         this.jumping = ConductorPossessionController.wasJumpPressed();
         this.flyingSpeedOverride = 0.2F;
         if (ConductorPossessionController.wasSprintPressed()) {
            this.flyingSpeedOverride = this.flyingSpeedOverride + 0.006F;
         }
      }
   }

   protected float getFlyingSpeed() {
      return this.flyingSpeedOverride == null ? super.getFlyingSpeed() : this.flyingSpeedOverride;
   }

   public void push(@NotNull Entity entity) {
      if (ConductorPossessionController.getPossessingConductor(entity) != this) {
         super.push(entity);
      }
   }

   public boolean isPushable() {
      return super.isPushable() && !this.isPossessed();
   }

   public boolean isControlledByLocalInstance() {
      return super.isControlledByLocalInstance() || this.isPossessedAndClient();
   }

   private boolean suffocatesAt(BlockPos pos) {
      AABB aabb = this.getBoundingBox();
      AABB aabb1 = new AABB(pos.getX(), aabb.minY, pos.getZ(), pos.getX() + 1.0, aabb.maxY, pos.getZ() + 1.0).deflate(1.0E-7);
      return this.level().collidesWithSuffocatingBlock(this, aabb1);
   }

   private void moveTowardsClosestSpace(double x, double z) {
      BlockPos blockpos = BlockPos.containing(x, this.getY(), z);
      if (this.suffocatesAt(blockpos)) {
         double d0 = x - blockpos.getX();
         double d1 = z - blockpos.getZ();
         Direction direction = null;
         double d2 = Double.MAX_VALUE;

         for (Direction direction1 : new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH}) {
            double d3 = direction1.getAxis().choose(d0, 0.0, d1);
            double d4 = direction1.getAxisDirection() == AxisDirection.POSITIVE ? 1.0 - d3 : d3;
            if (d4 < d2 && !this.suffocatesAt(blockpos.relative(direction1))) {
               d2 = d4;
               direction = direction1;
            }
         }

         if (direction != null) {
            Vec3 vec3 = this.getDeltaMovement();
            if (direction.getAxis() == Axis.X) {
               this.setDeltaMovement(0.1 * direction.getStepX(), vec3.y, vec3.z);
            } else {
               this.setDeltaMovement(vec3.x, vec3.y, 0.1 * direction.getStepZ());
            }
         }
      }
   }

   public void aiStep() {
      if (this.isPossessedAndClient()) {
         this.oBob = this.bob;
         this.yHeadRot = this.getYRot();
         if (!this.noPhysics) {
            this.moveTowardsClosestSpace(this.getX() - this.getBbWidth() * 0.35, this.getZ() + this.getBbWidth() * 0.35);
            this.moveTowardsClosestSpace(this.getX() - this.getBbWidth() * 0.35, this.getZ() - this.getBbWidth() * 0.35);
            this.moveTowardsClosestSpace(this.getX() + this.getBbWidth() * 0.35, this.getZ() - this.getBbWidth() * 0.35);
            this.moveTowardsClosestSpace(this.getX() + this.getBbWidth() * 0.35, this.getZ() + this.getBbWidth() * 0.35);
         }
      }

      super.aiStep();
      if (this.isPossessedAndClient()) {
         float f = this.onGround() && !this.isDeadOrDying() && !this.isSwimming() ? Math.min(0.1F, (float)this.getDeltaMovement().horizontalDistance()) : 0.0F;
         this.bob = this.bob + (f - this.bob) * 0.4F;
      }
   }

   protected void updateFrequencyListeners() {
      this.forwardListener = new ConductorEntity.FrequencyListener("forward");
      this.backwardListener = new ConductorEntity.FrequencyListener("backward");
      this.leftListener = new ConductorEntity.FrequencyListener("left");
      this.rightListener = new ConductorEntity.FrequencyListener("right");
      this.jumpListener = new ConductorEntity.FrequencyListener("jump");
      this.sneakListener = new ConductorEntity.FrequencyListener("sneak");
   }

   public int getForwardSignalStrength() {
      return this.forwardListener == null ? 0 : this.forwardListener.receivedStrength;
   }

   private List<ItemStack> getHeldSchedules() {
      if (this.heldSchedules == null) {
         this.heldSchedules = new ArrayList<>();
      }

      return this.heldSchedules;
   }

   public ConductorEntity(EntityType<? extends AbstractGolem> type, Level level) {
      super(type, level);
   }

   public boolean isHoldingSchedules() {
      return !this.getHeldSchedules().isEmpty();
   }

   public boolean isHoldingSchedulesClient() {
      return (Boolean)this.entityData.get(HOLDING_SCHEDULES);
   }

   public void addSchedule(ItemStack stack) {
      if (!stack.isEmpty()) {
         this.getHeldSchedules().add(stack.copy());
         this.entityData.set(HOLDING_SCHEDULES, true);
      }
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(COLOR, idFrom(defaultColor()));
      builder.define(BLOCK, this.blockPosition());
      builder.define(JOB, ConductorEntity.Job.DEFAULT.ordinal());
      builder.define(HOLDING_SCHEDULES, this.isHoldingSchedules());

      for (Entry<String, Couple<EntityDataAccessor<ItemStack>>> entry : FREQUENCY_DATA.entrySet()) {
         for (boolean first : Iterate.trueAndFalse) {
            builder.define((EntityDataAccessor)entry.getValue().get(first), ItemStack.EMPTY);
         }
      }
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(2, new ConductorEntity.ConductorLookedAtGoal(this));
      this.goalSelector.addGoal(1, new ConductorEntity.ConductorPonderBlockGoal(this));
      this.goalSelector.addGoal(1, new ConductorEntity.FollowToolboxPlayerGoal(this, 1.25));
      this.goalSelector.addGoal(1, new ConductorEntity.RemoteControlGoal(this, 1.25));
      this.goalSelector.addGoal(0, new LookAtPlayerGoal(this, Player.class, 8.0F) {
         public boolean canUse() {
            return super.canUse() && !ConductorEntity.this.isPossessed();
         }

         public boolean canContinueToUse() {
            return super.canContinueToUse() && !ConductorEntity.this.isPossessed();
         }
      });
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
         .add(Attributes.ARMOR, 8.0)
         .add(Attributes.ARMOR_TOUGHNESS, 8.0);
   }

   public void remove(@NotNull RemovalReason reason) {
      if (!this.level().isClientSide) {
         ServerPlayer viewer = this.currentlyViewing.get();
         if (viewer != null) {
            this.stopViewing(viewer);
         }
      }

      super.remove(reason);
      ((Set)WITH_TOOLBOXES.get(this.level())).remove(this);
   }

   public void onClientRemoval() {
      ((Set)WITH_TOOLBOXES.get(this.level())).remove(this);
   }

   public boolean hurt(@NotNull DamageSource pSource, float pAmount) {
      if (this.getRootVehicle() instanceof CarriageContraptionEntity) {
         return false;
      }

      if (pSource.getEntity() instanceof LivingEntity living && living.getMainHandItem().is((Item)AllItems.WRENCH.get())) {
         pAmount = 10.0F;
      }

      return super.hurt(pSource, pAmount);
   }

   protected int decreaseAirSupply(int pAir) {
      return pAir;
   }

   protected float getStandingEyeHeight(@NotNull Pose pPose, @NotNull EntityDimensions pDimensions) {
      return pDimensions.height() * 0.76F;
   }

   public boolean canReach(Vec3i pos) {
      return pos.distToCenterSqr(this.position()) <= REACH.distSqr(Vec3i.ZERO);
   }

   public float maxUpStep() {
      return 0.5F;
   }

   protected boolean isToolbox(ItemStack stack) {
      return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ToolboxBlock;
   }

   public boolean isCarryingToolbox() {
      return this.toolbox != null;
   }

   public ItemStack getToolboxDisplayStack() {
      return this.isCarryingToolbox() ? this.toolbox.getDisplayStack() : ItemStack.EMPTY;
   }

   protected void setToolbox(@Nullable MountedToolbox toolbox) {
      this.toolbox = toolbox;
      if (toolbox != null) {
         ((Set)WITH_TOOLBOXES.get(this.level())).add(this);
      } else {
         ((Set)WITH_TOOLBOXES.get(this.level())).remove(this);
      }
   }

   @Nullable
   public MountedToolbox getToolbox() {
      return this.toolbox;
   }

   @NotNull
   public MountedToolbox getOrCreateToolboxHolder() {
      if (!this.isCarryingToolbox()) {
         this.setToolbox(new MountedToolbox(this, DyeColor.BROWN));
      }

      return this.toolbox;
   }

   public void equipToolbox(ItemStack stack) {
      if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ToolboxBlock toolbox) {
         this.setToolbox(new MountedToolbox(this, toolbox.getColor()));
         this.toolbox.readFromItem(stack);
         this.toolbox.sendData();
         this.setJob(ConductorEntity.Job.TOOLBOX_CARRIER);
      }
   }

   public void setJob(ConductorEntity.Job job) {
      this.getEntityData().set(JOB, job.ordinal());
   }

   public ConductorEntity.Job getJob() {
      return ConductorEntity.Job.values()[this.getEntityData().get(JOB)];
   }

   public void startSeenByPlayer(@NotNull ServerPlayer pServerPlayer) {
      super.startSeenByPlayer(pServerPlayer);
      if (this.toolbox != null) {
         this.toolbox.sendData();
      }
   }

   public ItemStack unequipToolbox() {
      this.setJob(ConductorEntity.Job.DEFAULT);
      if (!this.level().isClientSide && this.toolbox != null) {
         this.toolbox.unequipTracked();
         ItemStack itemStack = this.toolbox.getCloneItemStack();
         this.toolbox.setRemoved();
         this.setToolbox(null);
         return itemStack;
      }

      if (this.toolbox != null) {
         this.toolbox.setRemoved();
      }

      this.setToolbox(null);
      return ItemStack.EMPTY;
   }

   protected void openToolbox(Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         MountedToolbox.openMenu(serverPlayer, this.toolbox);
      }
   }

   @NotNull
   protected InteractionResult mobInteract(Player player, @NotNull InteractionHand hand) {
      if (player.getItemInHand(hand).getItem() instanceof DyeItem di) {
         this.setColor(di.getDyeColor());
         if (!player.isCreative()) {
            player.getItemInHand(hand).shrink(1);
         }

         return InteractionResult.SUCCESS;
      } else {
         if (player.getItemInHand(hand).getItem().equals(AllBlocks.ANDESITE_CASING.asStack().getItem())) {
            if (this.getHealth() < this.getMaxHealth()) {
               this.setHealth(this.getMaxHealth());
               if (!player.isCreative()) {
                  player.getItemInHand(hand).shrink(1);
               }

               return InteractionResult.SUCCESS;
            }
         } else {
            if (!this.isCarryingToolbox() && this.isToolbox(player.getItemInHand(hand)) && this.getJob() == ConductorEntity.Job.DEFAULT) {
               this.equipToolbox(player.getItemInHand(hand));
               player.getItemInHand(hand).shrink(1);
               return InteractionResult.SUCCESS;
            }

            if (this.isCarryingToolbox()) {
               if (player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()) {
                  player.setItemInHand(hand, this.unequipToolbox());
               } else if (!this.level().isClientSide) {
                  this.openToolbox(player);
               }

               return InteractionResult.SUCCESS;
            }

            if (player.getItemInHand(hand).isEmpty() && !this.getHeldSchedules().isEmpty()) {
               for (ItemStack item : this.heldSchedules) {
                  if (!player.addItem(item)) {
                     player.drop(item, false);
                  }
               }

               this.entityData.set(HOLDING_SCHEDULES, false);
               this.getHeldSchedules().clear();
            } else {
               if (this.getJob() == ConductorEntity.Job.DEFAULT && AllBlocks.REDSTONE_LINK.isIn(player.getItemInHand(hand))) {
                  this.setJob(ConductorEntity.Job.REMOTE_CONTROL);
                  player.getItemInHand(hand).shrink(1);
                  return InteractionResult.SUCCESS;
               }

               if (this.getJob() == ConductorEntity.Job.REMOTE_CONTROL) {
                  if (player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()) {
                     player.setItemInHand(hand, AllBlocks.REDSTONE_LINK.asStack());
                     this.setJob(ConductorEntity.Job.DEFAULT);
                  } else if (player.getItemInHand(hand).getItem() instanceof LinkedControllerItem) {
                     int i = 0;

                     for (Consumer<Optional<Couple<Frequency>>> freq : this.frequencies.settersInOrder()) {
                        freq.accept(Optional.of(LinkedControllerItem.toFrequency(player.getItemInHand(hand), i)));
                        i++;
                     }

                     this.updateFrequencyListeners();
                  }
               } else {
                  if (this.getJob() == ConductorEntity.Job.DEFAULT && AllItems.GOGGLES.isIn(player.getItemInHand(hand))) {
                     this.setJob(ConductorEntity.Job.SPY);
                     player.getItemInHand(hand).shrink(1);
                     return InteractionResult.SUCCESS;
                  }

                  if (this.getJob() == ConductorEntity.Job.SPY && player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()) {
                     player.setItemInHand(hand, AllItems.GOGGLES.asStack());
                     this.setJob(ConductorEntity.Job.DEFAULT);
                  }
               }
            }
         }

         return super.mobInteract(player, hand);
      }
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundEvents.NETHERITE_BLOCK_BREAK;
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return AllSoundEvents.CRUSHING_1.getMainEvent();
   }

   public void tick() {
      this.resetPosition();
      SectionPos sectionPos = SectionPos.of(this);
      if (!sectionPos.equals(this.oldSectionPos)) {
         this.setHasSentChunks(false);
      }

      if (this.level().isClientSide) {
         ConductorPossessionController.tryUpdatePossession(this);
         this.updatePossessionInputs();
      }

      super.tick();
      if (this.ventCooldown > 0) {
         this.ventCooldown--;
      }

      if (this.level() instanceof ServerLevel serverLevel) {
         if (this.fakePlayer == null) {
            this.fakePlayer = EntityUtils.createConductorFakePlayer(serverLevel, this);
         }

         if (this.currentlyViewing.get() instanceof ServerPlayer player) {
            SectionPos chunkPos = SectionPos.of(this.blockPosition());
            int viewDistance = player.server.getPlayerList().getViewDistance();

            for (int x = chunkPos.getX() - viewDistance; x <= chunkPos.getX() + viewDistance; x++) {
               for (int z = chunkPos.getZ() - viewDistance; z <= chunkPos.getZ() + viewDistance; z++) {
                  serverLevel.getChunkSource().addRegionTicket(TicketType.FORCED, new ChunkPos(x, z), 3, new ChunkPos(x, z));
               }
            }
         }
      }

      if (this.toolbox != null) {
         this.toolbox.tick();
      }
   }

   public static ConductorEntity spawn(Level level, BlockPos pos, ItemStack stack) {
      if (stack.getItem() instanceof ConductorCapItem cap) {
         ConductorEntity result = new ConductorEntity((EntityType<? extends AbstractGolem>)CREntities.CONDUCTOR.get(), level);
         result.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
         result.setColor(cap.color);
         result.equipItemIfPossible(stack);
         level.addFreshEntity(result);
         return result;
      } else {
         return null;
      }
   }

   public boolean isInMinecart() {
      return this.getVehicle() instanceof AbstractMinecart;
   }

   public static DyeColor defaultColor() {
      return DyeColor.BLUE;
   }

   public void setColor(DyeColor color) {
      this.getEntityData().set(COLOR, idFrom(color));
   }

   public DyeColor getColor() {
      return colorFrom((Byte)this.entityData.get(COLOR));
   }

   public boolean isCorrectEngineerCap(ItemStack hat) {
      return hat.isEmpty() ? true : hat.getItem() instanceof ConductorCapItem cap && cap.color == this.getColor();
   }

   boolean isLookingAtMe(Player player) {
      if (player.isSpectator()) {
         return false;
      }

      boolean looking = false;
      ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
      if (this.isCorrectEngineerCap(helmet) || !ItemUtils.blocksEndermanView(helmet, player, null)) {
         Vec3 playerView = player.getViewVector(1.0F).normalize();
         Vec3 headLine = this.getEyePosition().subtract(player.getEyePosition()).normalize();
         double angle = playerView.dot(headLine);
         looking = angle > 0.983 && player.hasLineOfSight(this);
      }

      return looking;
   }

   public static DyeColor colorFrom(byte b) {
      return b >= 16 ? null : DyeColor.byId(b);
   }

   public static byte idFrom(DyeColor color) {
      int c = color.getId();
      return c >= 16 ? 16 : (byte)c;
   }

   public boolean canUseBlock(BlockState state) {
      return state.is(BlockTags.BUTTONS) || state.is(Blocks.LEVER) || state.getBlock() instanceof TrackSwitchBlock;
   }

   public void die(@NotNull DamageSource pSource) {
      if (!this.level().isClientSide) {
         ServerPlayer viewer = this.currentlyViewing.get();
         if (viewer != null) {
            this.stopViewing(viewer);
         }
      }

      super.die(pSource);
      ConductorEntity.Job job = this.getJob();
      ItemStack holdingStack = this.unequipToolbox();
      if (!holdingStack.isEmpty()) {
         this.spawnAtLocation(holdingStack);
      }

      if (this.isHoldingSchedules()) {
         for (ItemStack scheduleStack : this.getHeldSchedules()) {
            this.spawnAtLocation(scheduleStack);
         }
      }

      if (job == ConductorEntity.Job.REMOTE_CONTROL) {
         this.spawnAtLocation(AllBlocks.REDSTONE_LINK.asStack());
      } else if (job == ConductorEntity.Job.SPY) {
         this.spawnAtLocation(AllItems.GOGGLES.asStack());
      }
   }

   public void addAdditionalSaveData(@NotNull CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.put("target", NbtUtils.writeBlockPos((BlockPos)this.getEntityData().get(BLOCK)));
      nbt.putByte("color", (Byte)this.getEntityData().get(COLOR));
      if (this.toolbox != null) {
         CompoundTag toolboxTag = new CompoundTag();
         this.toolbox.write(toolboxTag, this.level().registryAccess(), false);
         nbt.put("toolboxHolder", toolboxTag);
      }

      if (!this.getHeldSchedules().isEmpty()) {
         ListTag schedulesTag = new ListTag();
         boolean hasItem = false;

         for (ItemStack heldSchedule : this.heldSchedules) {
            if (!heldSchedule.isEmpty()) {
               schedulesTag.add(heldSchedule.save(this.level().registryAccess()));
               hasItem = true;
            }
         }

         if (hasItem) {
            nbt.put("heldSchedules", schedulesTag);
         }
      }

      nbt.putString("job", this.getJob().name());
      nbt.put("frequencies", this.frequencies.write(this.level().registryAccess()));
   }

   public void readAdditionalSaveData(@NotNull CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      if (nbt.contains("color", 1)) {
         this.getEntityData().set(COLOR, nbt.getByte("color"));
      }

      if (nbt.contains("target", 10)) {
         this.getEntityData().set(BLOCK, NbtUtils.readBlockPos(nbt.getCompound("target"), "").orElse(BlockPos.ZERO));
      }

      if (nbt.contains("toolboxHolder", 10)) {
         this.setToolbox(MountedToolbox.read(this, nbt.getCompound("toolboxHolder")));
      } else {
         this.setToolbox(null);
      }

      if (nbt.contains("job", 8)) {
         this.setJob(ConductorEntity.Job.valueOf(nbt.getString("job")));
      } else {
         this.setJob(ConductorEntity.Job.DEFAULT);
      }

      this.getHeldSchedules().clear();
      if (nbt.contains("heldSchedules", 9)) {
         ListTag schedulesTag = nbt.getList("heldSchedules", 10);

         for (int i = 0; i < schedulesTag.size(); i++) {
            ItemStack stack = ItemStack.parseOptional(this.level().registryAccess(), schedulesTag.getCompound(i));
            if (!stack.isEmpty()) {
               this.getHeldSchedules().add(stack);
            }
         }
      }

      if (!this.getCommandSenderWorld().isClientSide) {
         this.getEntityData().set(HOLDING_SCHEDULES, this.isHoldingSchedules());
         this.frequencies.read(nbt.getCompound("frequencies"), this.level().registryAccess());
         this.updateFrequencyListeners();
      }
   }

   static {
      for (String name : List.of("forward", "backward", "left", "right", "jump", "sneak")) {
         FREQUENCY_DATA.put(
            name,
            Couple.create(
               SynchedEntityData.defineId(ConductorEntity.class, EntityDataSerializers.ITEM_STACK),
               SynchedEntityData.defineId(ConductorEntity.class, EntityDataSerializers.ITEM_STACK)
            )
         );
      }

      REACH = new Vec3i(3, 2, 3);
      RECENTLY_DISMOUNTED_PLAYERS = new ArrayList<>();
   }

   static class ConductorLookedAtGoal extends ConductorEntity.JobBasedGoal {
      @Nullable
      private LivingEntity target;
      @Nullable
      private Player lookingPlayer;

      public ConductorLookedAtGoal(ConductorEntity conductor) {
         super(conductor, ConductorEntity.Job.REDSTONE_OPERATOR);
      }

      @Override
      public boolean canUse() {
         if (!super.canUse()) {
            return false;
         }

         for (Player player : this.conductor.level().players()) {
            if (player.hasLineOfSight(this.conductor)) {
               int distance = (Integer)CRConfigs.server().conductors.activationDistance.get();
               int distanceSq = distance * distance;
               if (this.conductor.distanceToSqr(player) < distanceSq && this.conductor.isLookingAtMe(player)) {
                  this.lookingPlayer = player;
                  return true;
               }
            }
         }

         return false;
      }

      public void start() {
         Level level = this.conductor.level();
         ServerPlayer fake = this.conductor.fakePlayer;
         if (fake != null) {
            for (int y = -ConductorEntity.REACH.getY(); y < ConductorEntity.REACH.getY(); y++) {
               for (int x = -ConductorEntity.REACH.getX(); x < ConductorEntity.REACH.getX(); x++) {
                  for (int z = -ConductorEntity.REACH.getZ(); z < ConductorEntity.REACH.getZ(); z++) {
                     BlockPos at = this.conductor.blockPosition().offset(x, y, z);
                     BlockState state = level.getBlockState(at);
                     if (this.conductor.canUseBlock(state) && this.conductor.canReach(at)) {
                        ClipContext context = new ClipContext(
                           this.conductor.getEyePosition(),
                           new Vec3(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5),
                           net.minecraft.world.level.ClipContext.Block.OUTLINE,
                           Fluid.NONE,
                           this.conductor
                        );
                        BlockHitResult hitResult = level.clip(context);
                        if (hitResult.getBlockPos().equals(at)) {
                           boolean canUse = state.getShape(level, at).isEmpty() || EntityUtils.handleUseEvent(fake, InteractionHand.MAIN_HAND, hitResult);
                           if (canUse) {
                              state.useWithoutItem(level, fake, hitResult);
                              this.target = this.lookingPlayer;
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      public void tick() {
         if (this.target != null) {
            this.conductor.lookControl.setLookAt(this.target);
         }
      }
   }

   static class ConductorPonderBlockGoal extends ConductorEntity.JobBasedGoal {
      private BlockPos target;

      public ConductorPonderBlockGoal(ConductorEntity conductor) {
         super(conductor, ConductorEntity.Job.REDSTONE_OPERATOR);
         this.target = (BlockPos)conductor.entityData.get(ConductorEntity.BLOCK);
      }

      @Override
      public boolean canUse() {
         if (!super.canUse()) {
            return false;
         }

         this.target = (BlockPos)this.conductor.entityData.get(ConductorEntity.BLOCK);
         if (this.conductor.canReach(this.target) && this.conductor.canUseBlock(this.conductor.level().getBlockState(this.target))) {
            return true;
         }

         for (int y = -ConductorEntity.REACH.getY(); y < ConductorEntity.REACH.getY(); y++) {
            for (int x = -ConductorEntity.REACH.getX(); x < ConductorEntity.REACH.getX(); x++) {
               for (int z = -ConductorEntity.REACH.getZ(); z < ConductorEntity.REACH.getZ(); z++) {
                  BlockPos at = this.conductor.blockPosition().offset(x, y, z);
                  BlockState state = this.conductor.level().getBlockState(at);
                  if (this.conductor.canUseBlock(state)) {
                     ClipContext context = new ClipContext(
                        this.conductor.getEyePosition(),
                        new Vec3(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5),
                        net.minecraft.world.level.ClipContext.Block.OUTLINE,
                        Fluid.NONE,
                        this.conductor
                     );
                     BlockHitResult hitResult = this.conductor.level().clip(context);
                     if (hitResult.getBlockPos().equals(at)) {
                        this.target = at;
                        this.conductor.entityData.set(ConductorEntity.BLOCK, this.target);
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      }

      public void tick() {
         this.conductor.lookControl.setLookAt(this.target.getX(), this.target.getY(), this.target.getZ());
      }
   }

   static class FollowToolboxPlayerGoal extends ConductorEntity.JobBasedGoal {
      protected final double speedModifier;
      @Nullable
      protected Player target;
      protected int timeToRecalcPath;

      public FollowToolboxPlayerGoal(ConductorEntity conductor, double speedModifier) {
         super(conductor, ConductorEntity.Job.TOOLBOX_CARRIER);
         this.speedModifier = speedModifier;
      }

      public void tick() {
         super.tick();
         if (--this.timeToRecalcPath <= 0) {
            this.timeToRecalcPath = this.adjustedTickDelay(10);
            if (this.conductor.distanceToSqr(this.target) > 16.0) {
               this.conductor.getNavigation().moveTo(this.target, this.speedModifier);
            } else {
               this.conductor.getNavigation().stop();
            }
         }
      }

      @Override
      public boolean canUse() {
         return super.canUse() && this.conductor.isCarryingToolbox() && !this.conductor.getToolbox().getConnectedPlayers().isEmpty();
      }

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse()
            && this.conductor.isCarryingToolbox()
            && this.conductor.getToolbox().getConnectedPlayers().contains(this.target)
            && this.target.isAlive()
            && !this.target.isSpectator();
      }

      public void start() {
         super.start();
         List<Player> players = this.conductor.getToolbox().getConnectedPlayers();
         this.target = players.get(this.conductor.random.nextInt(players.size()));
      }

      public void stop() {
         super.stop();
         this.target = null;
      }
   }

   public class FrequencyHolder implements Iterable<Optional<Couple<Frequency>>> {
      public FrequencyHolder() {
      }

      public FrequencyHolder(
         @Nullable Couple<@NotNull Frequency> forward,
         @Nullable Couple<@NotNull Frequency> backward,
         @Nullable Couple<@NotNull Frequency> left,
         @Nullable Couple<@NotNull Frequency> right,
         @Nullable Couple<@NotNull Frequency> jump,
         @Nullable Couple<@NotNull Frequency> sneak
      ) {
         this.setForward(forward);
         this.setBackward(backward);
         this.setLeft(left);
         this.setRight(right);
         this.setJump(jump);
         this.setSneak(sneak);
      }

      @NotNull
      @Override
      public Iterator<Optional<Couple<Frequency>>> iterator() {
         return List.of(
               Optional.ofNullable(this.getForward()),
               Optional.ofNullable(this.getBackward()),
               Optional.ofNullable(this.getLeft()),
               Optional.ofNullable(this.getRight()),
               Optional.ofNullable(this.getJump()),
               Optional.ofNullable(this.getSneak())
            )
            .iterator();
      }

      public Map<String, Optional<Couple<@NotNull Frequency>>> entries() {
         return Map.of(
            "forward",
            Optional.ofNullable(this.getForward()),
            "backward",
            Optional.ofNullable(this.getBackward()),
            "left",
            Optional.ofNullable(this.getLeft()),
            "right",
            Optional.ofNullable(this.getRight()),
            "jump",
            Optional.ofNullable(this.getJump()),
            "sneak",
            Optional.ofNullable(this.getSneak())
         );
      }

      public Map<String, Couple<ItemStack>> stacks() {
         Map<String, Couple<ItemStack>> stacks = new HashMap<>();

         for (Entry<String, Optional<Couple<Frequency>>> entry : this.entries().entrySet()) {
            if (entry.getValue().isEmpty()) {
               stacks.put(entry.getKey(), Couple.create(ItemStack.EMPTY, ItemStack.EMPTY));
            } else {
               Couple<Frequency> freqs = entry.getValue().get();
               stacks.put(entry.getKey(), Couple.create(((Frequency)freqs.getFirst()).getStack(), ((Frequency)freqs.getSecond()).getStack()));
            }
         }

         return ImmutableMap.copyOf(stacks);
      }

      public Map<String, Consumer<Optional<Couple<@NotNull Frequency>>>> setters() {
         return Map.of(
            "forward",
            freq -> this.setForward(freq.orElse(null)),
            "backward",
            freq -> this.setBackward(freq.orElse(null)),
            "left",
            freq -> this.setLeft(freq.orElse(null)),
            "right",
            freq -> this.setRight(freq.orElse(null)),
            "jump",
            freq -> this.setJump(freq.orElse(null)),
            "sneak",
            freq -> this.setSneak(freq.orElse(null))
         );
      }

      public List<Consumer<Optional<Couple<@NotNull Frequency>>>> settersInOrder() {
         return List.of(
            freq -> this.setForward(freq.orElse(null)),
            freq -> this.setBackward(freq.orElse(null)),
            freq -> this.setLeft(freq.orElse(null)),
            freq -> this.setRight(freq.orElse(null)),
            freq -> this.setJump(freq.orElse(null)),
            freq -> this.setSneak(freq.orElse(null))
         );
      }

      public CompoundTag write(Provider lookupProvider) {
         CompoundTag tag = new CompoundTag();

         for (Entry<String, Optional<Couple<Frequency>>> freq : this.entries().entrySet()) {
            if (freq.getValue().isPresent()) {
               ItemStack firstStack = ((Frequency)freq.getValue().get().getFirst()).getStack();
               ItemStack secondStack = ((Frequency)freq.getValue().get().getSecond()).getStack();
               if (!firstStack.isEmpty() || !secondStack.isEmpty()) {
                  CompoundTag subTag = new CompoundTag();
                  if (!firstStack.isEmpty()) {
                     subTag.put("first", firstStack.save(lookupProvider));
                  }

                  if (!secondStack.isEmpty()) {
                     subTag.put("second", secondStack.save(lookupProvider));
                  }

                  tag.put(freq.getKey(), subTag);
               }
            }
         }

         return tag;
      }

      public ConductorEntity.FrequencyHolder read(CompoundTag tag, Provider lookupProvider) {
         for (Entry<String, Consumer<Optional<Couple<Frequency>>>> freq : this.setters().entrySet()) {
            if (tag.contains(freq.getKey(), 10)) {
               CompoundTag freqTag = tag.getCompound(freq.getKey());
               ItemStack first = freqTag.contains("first", 10) ? ItemStack.parseOptional(lookupProvider, freqTag.getCompound("first")) : ItemStack.EMPTY;
               ItemStack second = freqTag.contains("second", 10) ? ItemStack.parseOptional(lookupProvider, freqTag.getCompound("second")) : ItemStack.EMPTY;
               freq.getValue().accept(Optional.of(Couple.create(Frequency.of(first), Frequency.of(second))));
            } else {
               freq.getValue().accept(Optional.empty());
            }
         }

         return this;
      }

      private static Couple<ItemStack> freqToStacks(@Nullable Couple<Frequency> freqs) {
         return freqs == null ? Couple.create(ItemStack.EMPTY, ItemStack.EMPTY) : freqs.map(Frequency::getStack);
      }

      private static Couple<Frequency> stacksToFreq(Couple<ItemStack> stacks) {
         return stacks.map(Frequency::of);
      }

      private void set(String name, @Nullable Couple<Frequency> value) {
         Couple<ItemStack> stacks = freqToStacks(value);
         Couple<EntityDataAccessor<ItemStack>> freqAccessors = ConductorEntity.FREQUENCY_DATA.get(name);

         for (boolean first : Iterate.trueAndFalse) {
            ConductorEntity.this.entityData.set((EntityDataAccessor)freqAccessors.get(first), (ItemStack)stacks.get(first));
         }
      }

      private Couple<Frequency> get(String name) {
         Couple<EntityDataAccessor<ItemStack>> freqAccessors = ConductorEntity.FREQUENCY_DATA.get(name);
         return stacksToFreq(freqAccessors.map(ConductorEntity.this.entityData::get));
      }

      @Nullable
      public Couple<Frequency> getForward() {
         return this.get("forward");
      }

      public void setForward(@Nullable Couple<Frequency> forward) {
         this.set("forward", forward);
      }

      @Nullable
      public Couple<Frequency> getBackward() {
         return this.get("backward");
      }

      public void setBackward(@Nullable Couple<Frequency> backward) {
         this.set("backward", backward);
      }

      @Nullable
      public Couple<Frequency> getLeft() {
         return this.get("left");
      }

      public void setLeft(@Nullable Couple<Frequency> left) {
         this.set("left", left);
      }

      @Nullable
      public Couple<Frequency> getRight() {
         return this.get("right");
      }

      public void setRight(@Nullable Couple<Frequency> right) {
         this.set("right", right);
      }

      @Nullable
      public Couple<Frequency> getJump() {
         return this.get("jump");
      }

      public void setJump(@Nullable Couple<Frequency> jump) {
         this.set("jump", jump);
      }

      @Nullable
      public Couple<Frequency> getSneak() {
         return this.get("sneak");
      }

      public void setSneak(@Nullable Couple<Frequency> sneak) {
         this.set("sneak", sneak);
      }
   }

   public class FrequencyListener implements IRedstoneLinkable {
      public final String key;
      @Nullable
      public final Couple<Frequency> frequency;
      public int receivedStrength = 0;

      public FrequencyListener(String key) {
         this.key = key;
         this.frequency = ConductorEntity.this.frequencies.entries().get(this.key).orElse(null);
         if (this.frequency != null) {
            Create.REDSTONE_LINK_NETWORK_HANDLER.addToNetwork(ConductorEntity.this.level(), this);
         }
      }

      public int getTransmittedStrength() {
         return 0;
      }

      public void setReceivedStrength(int power) {
         this.receivedStrength = power;
      }

      public boolean isListening() {
         return true;
      }

      public boolean isAlive() {
         return ConductorEntity.this.isAlive() && this.frequency != null;
      }

      public Couple<Frequency> getNetworkKey() {
         return this.frequency;
      }

      public BlockPos getLocation() {
         return ConductorEntity.this.blockPosition();
      }

      public boolean isPowered() {
         return this.receivedStrength > 0;
      }
   }

   public enum Job {
      REDSTONE_OPERATOR,
      TOOLBOX_CARRIER,
      REMOTE_CONTROL,
      SPY;

      public static final ConductorEntity.Job DEFAULT = REDSTONE_OPERATOR;
   }

   static class JobBasedGoal extends Goal {
      private final ConductorEntity.Job job;
      protected final ConductorEntity conductor;

      public JobBasedGoal(ConductorEntity conductor, ConductorEntity.Job job) {
         this.conductor = conductor;
         this.job = job;
      }

      public boolean canUse() {
         return this.conductor.getJob() == this.job && !this.conductor.isPossessed();
      }

      public boolean canContinueToUse() {
         return this.canUse();
      }
   }

   static class RemoteControlGoal extends ConductorEntity.JobBasedGoal {
      protected final double speedModifier;
      protected Vec3 targetDirection = Vec3.ZERO;
      protected double targetStrength = 15.0;
      private int honkPacketCooldown = 0;
      private boolean usedToHonk;

      public RemoteControlGoal(ConductorEntity conductor, double speedModifier) {
         super(conductor, ConductorEntity.Job.REMOTE_CONTROL);
         this.speedModifier = speedModifier;
      }

      protected double getGroundY(Vec3 vec) {
         BlockPos blockPos = BlockPos.containing(vec);
         return this.conductor.level().getBlockState(blockPos.below()).isAir() ? vec.y : WalkNodeEvaluator.getFloorLevel(this.conductor.level(), blockPos);
      }

      public void tick() {
         super.tick();
         Pair<Vec3, Double> pair = this.calculateTarget();
         this.targetDirection = (Vec3)pair.getFirst();
         this.targetStrength = (Double)pair.getSecond();
         Vec3 target = this.conductor.position().add(this.targetDirection.scale(2.0));
         if (this.conductor.getRootVehicle() instanceof CarriageContraptionEntity cce
            && cce.getControllingPlayer().isEmpty()
            && cce.getContraption() instanceof CarriageContraption cc
            && this.conductor.fakePlayer != null) {
            BlockPos seat = cc.getSeatOf(this.conductor.uuid);
            if (seat == null) {
               return;
            }

            Couple<Boolean> controlsPresent = (Couple<Boolean>)cc.conductorSeats.get(seat);
            if (controlsPresent == null) {
               return;
            }

            ScheduleRuntime runtime;
            if (cce.getCarriage() != null && (runtime = cce.getCarriage().train.runtime).getSchedule() != null && !runtime.completed && !runtime.paused) {
               return;
            }

            BlockPos controlsPos = null;
            BlockPos reverseControlsPos = null;
            if ((Boolean)controlsPresent.getFirst()) {
               controlsPos = seat.relative(cc.getAssemblyDirection().getOpposite());
            }

            if ((Boolean)controlsPresent.getSecond()) {
               if (controlsPos == null) {
                  controlsPos = seat.relative(cc.getAssemblyDirection());
               } else {
                  reverseControlsPos = seat.relative(cc.getAssemblyDirection());
               }
            }

            if (controlsPos == null) {
               return;
            }

            Set<Integer> controls = this.getControls();
            if (reverseControlsPos != null && controls.contains(1) && !controls.contains(0)) {
               controls.remove(1);
               controls.add(0);
               controlsPos = reverseControlsPos;
            }

            boolean isSprintKeyPressed = controls.remove(5);
            cce.control(controlsPos, controls, this.conductor.fakePlayer);
            Train train = cce.getCarriage().train;
            if (isSprintKeyPressed && this.honkPacketCooldown-- <= 0) {
               train.determineHonk(this.conductor.level());
               if (train.lowHonk != null) {
                  Utils.sendHonkPacket(train, true);
                  this.honkPacketCooldown = 5;
                  this.usedToHonk = true;
               }
            }

            if (!isSprintKeyPressed && this.usedToHonk) {
               Utils.sendHonkPacket(train, false);
               this.honkPacketCooldown = 0;
               this.usedToHonk = false;
            }
         } else if (this.targetDirection.lengthSqr() > 0.01) {
            this.conductor.getMoveControl().setWantedPosition(target.x, this.getGroundY(target), target.z, this.speedModifier * this.targetStrength / 15.0);
         }
      }

      private Set<Integer> getControls() {
         Set<Integer> controls = new HashSet<>();
         if (this.conductor.forwardListener != null && this.conductor.forwardListener.isPowered()) {
            controls.add(0);
         }

         if (this.conductor.backwardListener != null && this.conductor.backwardListener.isPowered()) {
            controls.add(1);
         }

         if (this.conductor.leftListener != null && this.conductor.leftListener.isPowered()) {
            controls.add(2);
         }

         if (this.conductor.rightListener != null && this.conductor.rightListener.isPowered()) {
            controls.add(3);
         }

         if (this.conductor.jumpListener != null && this.conductor.jumpListener.isPowered()) {
            controls.add(4);
         }

         if (this.conductor.sneakListener != null && this.conductor.sneakListener.isPowered()) {
            controls.add(5);
         }

         return controls;
      }

      private Pair<Vec3, Double> calculateTarget() {
         double x = 0.0;
         double y = 0.0;
         double z = 0.0;
         if (this.conductor.forwardListener != null && this.conductor.forwardListener.isPowered()) {
            z -= this.conductor.forwardListener.receivedStrength;
         }

         if (this.conductor.backwardListener != null && this.conductor.backwardListener.isPowered()) {
            z += this.conductor.backwardListener.receivedStrength;
         }

         if (this.conductor.leftListener != null && this.conductor.leftListener.isPowered()) {
            x -= this.conductor.leftListener.receivedStrength;
         }

         if (this.conductor.rightListener != null && this.conductor.rightListener.isPowered()) {
            x += this.conductor.rightListener.receivedStrength;
         }

         if (this.conductor.jumpListener != null && this.conductor.jumpListener.isPowered()) {
            y += this.conductor.jumpListener.receivedStrength;
         }

         if (this.conductor.sneakListener != null && this.conductor.sneakListener.isPowered()) {
            y -= this.conductor.sneakListener.receivedStrength;
         }

         double avgStrength = 0.0;
         int count = 0;
         if (x != 0.0) {
            avgStrength += Math.abs(x);
            count++;
         }

         if (y != 0.0) {
            avgStrength += Math.abs(y);
            count++;
         }

         if (z != 0.0) {
            avgStrength += Math.abs(z);
            count++;
         }

         return Pair.of(new Vec3(x, Math.max(0.0, y), z).scale(0.06666666666666667), count == 0 ? 0.0 : avgStrength / count);
      }

      public void start() {
         super.start();
         Pair<Vec3, Double> pair = this.calculateTarget();
         this.targetDirection = (Vec3)pair.getFirst();
         this.targetStrength = (Double)pair.getSecond();
      }

      public void stop() {
         super.stop();
         this.targetDirection = Vec3.ZERO;
         this.targetStrength = 15.0;
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }
   }
}

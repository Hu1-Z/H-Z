package net.mehvahdjukaar.supplementaries.common.block.tiles;

import com.mojang.math.Axis;
import java.util.Optional;
import java.util.UUID;
import net.mehvahdjukaar.moonlight.api.block.IOneUserInteractable;
import net.mehvahdjukaar.moonlight.api.block.OpenableContainerBlockTile;
import net.mehvahdjukaar.moonlight.api.misc.OrientationRig;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CannonBlock;
import net.mehvahdjukaar.supplementaries.common.block.cannon.BallisticTrajectory;
import net.mehvahdjukaar.supplementaries.common.block.cannon.BallisticTrajectory3D;
import net.mehvahdjukaar.supplementaries.common.block.cannon.ReferenceFrame;
import net.mehvahdjukaar.supplementaries.common.block.cannon.WorldReferenceFrame;
import net.mehvahdjukaar.supplementaries.common.block.cannon.YawPitchRestraint;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.BallisticData;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.FireBehaviorsManager;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.IBallisticBehavior;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.IFireItemBehavior;
import net.mehvahdjukaar.supplementaries.common.entities.CannonFlight;
import net.mehvahdjukaar.supplementaries.common.entities.ICannonRider;
import net.mehvahdjukaar.supplementaries.common.inventories.CannonContainerMenu;
import net.mehvahdjukaar.supplementaries.common.items.CannonBallItem;
import net.mehvahdjukaar.supplementaries.common.items.components.CannonballWhitelist;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundCannonAnimationPacket;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundLaunchCannonRiderPacket;
import net.mehvahdjukaar.supplementaries.common.network.ServerBoundRequestOpenCannonGuiMessage;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.SableCompat;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CannonBlockTile extends OpenableContainerBlockTile implements IOneUserInteractable {
   public static final int MAX_POWER_LEVEL = 4;
   public static final double BARREL_LENGTH = 0.4063125;
   private static final double BARREL_HEIGHT = 0.0625;
   private static final double SEAT_DISTASNCE_SLACK = 0.05;
   private static final int MAX_FLIGHT_TICKS = 300;
   private final OrientationRig orientation = new OrientationRig();
   @Nullable
   public Object ccPeripheral = null;
   @Nullable
   private CannonballWhitelist breakWhitelist = null;
   private int cooldownTimer = 0;
   private int fuseTimer = 0;
   private byte powerLevel = 1;
   private boolean lastSyncedLoaded = false;
   private BallisticData trajectoryData = BallisticData.LINE;
   private Item trajectoryFor = Items.AIR;
   @Nullable
   private UUID entityWhoIgnitedId = null;
   @Nullable
   private UUID riderId = null;
   @Nullable
   private UUID controllingEntity = null;
   private ReferenceFrame referenceFrame = new WorldReferenceFrame(this);
   private YawPitchRestraint restraint = YawPitchRestraint.UNBOUND;

   public CannonBlockTile(BlockPos pos, BlockState blockState) {
      super(ModRegistry.CANNON_TILE.get(), pos, blockState, 2);
      this.setRestraint(new YawPitchRestraint(-360.0F, 360.0F, -360.0F, 40.0F));
   }

   public void setRestraint(YawPitchRestraint restraint) {
   }

   @VisibleForDebug
   @Internal
   public ReferenceFrame getReferenceFrame() {
      return this.referenceFrame;
   }

   public void setReferenceFrame(ReferenceFrame mount) {
      this.referenceFrame = mount;
   }

   public BlockPos getBlockPos() {
      return this.isInWorld() ? super.getBlockPos() : BlockPos.containing(this.referenceFrame.position(1.0F));
   }

   public void tick() {
      this.orientation.tick();
      this.tickRider();
      if (this.cooldownTimer > 0) {
         this.cooldownTimer--;
      }

      if (this.fuseTimer > 0) {
         if (this.level != null && this.level.isClientSide) {
            this.spawnFuseSparks();
         }

         this.fuseTimer--;
         if (this.fuseTimer <= 0) {
            this.fire();
         }
      }
   }

   private void spawnFuseSparks() {
      if (this.fuseTimer % 3 == 0) {
         RandomSource rand = this.level.random;
         Quaternionf rot = this.getWorldOrientation(1.0F);
         Vec3 wick = this.getWickPosition(1.0F);

         for (int i = 0; i < 2; i++) {
            Vector3f dir = new Vector3f((rand.nextFloat() - 0.5F) * 1.6F, -0.15F - rand.nextFloat() * 0.85F, -0.15F - rand.nextFloat()).normalize();
            rot.transform(dir);
            float speed = (0.7F + rand.nextFloat() * 0.7F) / 20.0F;
            this.level
               .addParticle((ParticleOptions)ModParticles.EMBER_SPARK_PARTICLE.get(), wick.x, wick.y, wick.z, dir.x * speed, dir.y * speed, dir.z * speed);
         }
      }
   }

   public boolean stillValid(Player player) {
      return this.referenceFrame.isStillValid(player);
   }

   @NotNull
   private Vec3 getCannonRecoil() {
      float power = -this.getFirePower();
      return new Vec3(this.getGlobalFacing(1.0F)).multiply(power, 0.0, power);
   }

   private void fire() {
      if (this.hasRequiredFuelAndProjectiles()) {
         if (this.getLevel() instanceof ServerLevel sl) {
            Entity entityWhoIgnited = this.getEntityWhoIgnited();
            boolean shot = this.hasRider() ? this.launchRider() : this.shootProjectile(sl, entityWhoIgnited);
            if (shot) {
               this.referenceFrame.applyRecoil(this.getCannonRecoil());
               if (!(entityWhoIgnited instanceof Player pl && pl.isCreative())) {
                  ItemStack fuel = this.getFuel();
                  fuel.shrink(this.powerLevel);
                  this.setFuel(fuel);
                  ItemStack projectile = this.getProjectile();
                  projectile.shrink(1);
                  this.setProjectile(projectile);
                  this.setChanged();
                  this.syncToClients(false);
                  this.level.gameEvent(entityWhoIgnited, GameEvent.EXPLODE, this.getGlobalPosition(1.0F));
               }

               NetworkHelper.sendToAllClientPlayersInRange(
                  sl,
                  BlockPos.containing(this.getGlobalPosition(1.0F)),
                  128.0,
                  new ClientBoundCannonAnimationPacket(this.referenceFrame.makeNetworkTarget(), true)
               );
            }
         } else if (this.hasRider()) {
            Player rider = this.getRider();
            if (rider != null && rider.isLocalPlayer()) {
               this.setRider(null);
               launchPlayer(rider, this.getRiderLaunchVelocity(rider));
            }
         }

         this.cooldownTimer = CommonConfigs.Functional.CANNON_COOLDOWN.get();
      }
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("cooldown", this.cooldownTimer);
      tag.putInt("fuse_timer", this.fuseTimer);
      tag.putByte("fire_power", this.powerLevel);
      RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
      if (this.entityWhoIgnitedId != null) {
         tag.putUUID("ignited_by", this.entityWhoIgnitedId);
      }

      if (this.breakWhitelist != null) {
         tag.put("break_whitelist", (Tag)CannonballWhitelist.CODEC.encodeStart(ops, this.breakWhitelist).getOrThrow());
      }

      tag.put("orientation", (Tag)ExtraCodecs.QUATERNIONF.encodeStart(ops, this.orientation.getRotation(1.0F)).getOrThrow());
      tag.put("trajectory", (Tag)BallisticData.CODEC.encodeStart(ops, this.trajectoryData).getOrThrow());
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.lastSyncedLoaded = !this.getFuel().isEmpty();
      this.cooldownTimer = tag.getInt("cooldown");
      this.fuseTimer = Math.max(this.fuseTimer, tag.getInt("fuse_timer"));
      this.setFirePower(tag.getByte("fire_power"));
      RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
      if (tag.contains("ignited_by")) {
         this.entityWhoIgnitedId = tag.getUUID("ignited_by");
      }

      this.riderId = tag.hasUUID("rider") ? tag.getUUID("rider") : null;
      if (tag.contains("break_whitelist")) {
         this.breakWhitelist = CannonballWhitelist.CODEC
            .parse(NbtOps.INSTANCE, tag.get("break_whitelist"))
            .resultOrPartial(Supplementaries.LOGGER::error)
            .orElse(CannonballWhitelist.EMPTY);
      }

      Quaternionf quat;
      if (tag.contains("yaw")) {
         float yaw = 180.0F + tag.getFloat("yaw");
         float pitch = tag.getFloat("pitch");
         quat = EntityAngles.of(pitch, yaw).toQuaternion();
      } else {
         quat = ExtraCodecs.QUATERNIONF.parse(ops, tag.get("orientation")).resultOrPartial(Supplementaries.LOGGER::error).orElse(new Quaternionf());
      }

      this.orientation.orient(quat);
      this.snapToWantedRotationInstantly();
      if (tag.contains("trajectory")) {
         this.trajectoryData = BallisticData.CODEC
            .parse(NbtOps.INSTANCE, tag.get("trajectory"))
            .resultOrPartial(Supplementaries.LOGGER::error)
            .orElse(BallisticData.LINE);
      }
   }

   public void setChanged() {
      super.setChanged();
      this.maybeRefreshTrajectoryData();
      if (this.level instanceof ServerLevel sl) {
         boolean loaded = !this.getFuel().isEmpty();
         if (loaded != this.lastSyncedLoaded) {
            this.lastSyncedLoaded = loaded;
            BlockState s = this.getBlockState();
            sl.sendBlockUpdated(this.getBlockPos(), s, s, 3);
         }
      }
   }

   private void computeTrajectoryData() {
      ItemStack proj = this.getProjectile();
      if (FireBehaviorsManager.getCannonBehavior(this.getProjectile().getItem()) instanceof IBallisticBehavior b) {
         this.trajectoryData = b.calculateBallisticData(proj, this.level);
      } else {
         this.trajectoryData = BallisticData.LINE;
      }

      if (this.trajectoryData == null) {
         Supplementaries.error();
      }

      this.trajectoryFor = proj.getItem();
   }

   public boolean readyToFire() {
      return !this.isOnCooldown() && this.fuseTimer == 0 && this.hasRequiredFuelAndProjectiles();
   }

   public boolean hasRequiredFuelAndProjectiles() {
      return (this.hasRider() || !this.getProjectile().isEmpty()) && !this.getFuel().isEmpty() && this.getFuel().getCount() >= this.powerLevel;
   }

   public boolean hasSomeFuelAndProjectiles() {
      return !this.getProjectile().isEmpty() && !this.getFuel().isEmpty();
   }

   public boolean isFiring() {
      return this.fuseTimer > 0;
   }

   public float getFiringAnimation(float partialTicks) {
      return this.fuseTimer <= 0 ? 0.0F : (this.fuseTimer - partialTicks) / CommonConfigs.Functional.CANNON_FUSE_TIME.get().intValue();
   }

   public boolean isOnCooldown() {
      return this.cooldownTimer > 0;
   }

   public float getCooldownAnimation(float partialTicks) {
      return this.cooldownTimer <= 0 ? 0.0F : (this.cooldownTimer - partialTicks) / CommonConfigs.Functional.CANNON_COOLDOWN.get().intValue();
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag tag = this.saveWithoutMetadata(registries);
      if (this.riderId != null) {
         tag.putUUID("rider", this.riderId);
      }

      return tag;
   }

   public ItemStack getProjectile() {
      return this.getItem(1);
   }

   public void setProjectile(ItemStack stack) {
      this.setItem(1, stack);
   }

   public ItemStack getFuel() {
      return this.getItem(0);
   }

   public void setFuel(ItemStack stack) {
      this.setItem(0, stack);
   }

   public BallisticData getBallisticData() {
      return this.trajectoryData;
   }

   private void maybeRefreshTrajectoryData() {
      if (this.level != null && !this.level.isClientSide) {
         if (this.trajectoryFor != this.getProjectile().getItem()) {
            this.computeTrajectoryData();
         }
      }
   }

   public byte getPowerLevel() {
      return this.powerLevel;
   }

   public void setFirePower(byte powerLevel) {
      this.powerLevel = (byte)Math.clamp(powerLevel, 1, 4);
   }

   public float getFirePower() {
      return (float)Math.pow(this.powerLevel, CommonConfigs.Functional.CANNON_FIRE_POWER.get());
   }

   protected void updateBlockState(BlockState state, boolean b) {
   }

   protected void playOpenSound(BlockState state) {
   }

   protected void playCloseSound(BlockState state) {
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      if (index == 0) {
         return stack.is(Items.GUNPOWDER);
      } else {
         return this.hasRider() ? false : !stack.is(ModTags.CANNON_BLACKLIST);
      }
   }

   public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction) {
      return this.canPlaceItem(direction == Direction.DOWN ? 0 : 1, itemStack);
   }

   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
      return true;
   }

   public int[] getSlotsForFace(Direction side) {
      return new int[]{side == Direction.DOWN ? 0 : 1};
   }

   public void ignite(@Nullable Entity entityWhoIgnited) {
      if (this.fuseTimer <= 0) {
         if (this.level == null || this.level.isClientSide || this.hasRequiredFuelAndProjectiles()) {
            this.fuseTimer = CommonConfigs.Functional.CANNON_FUSE_TIME.get();
            this.entityWhoIgnitedId = entityWhoIgnited != null ? entityWhoIgnited.getUUID() : null;
            if (this.level instanceof ServerLevel serverLevel) {
               NetworkHelper.sendToAllClientPlayersInDefaultRange(
                  serverLevel,
                  BlockPos.containing(this.getGlobalPosition(1.0F)),
                  new ClientBoundCannonAnimationPacket(this.referenceFrame.makeNetworkTarget(), false)
               );
               this.setChanged();
               this.syncToClients(true);
            }
         }
      }
   }

   protected boolean shootProjectile(ServerLevel serverLevel, Entity entityWhoFired) {
      Vec3 facing = new Vec3(this.getGlobalFacing(1.0F));
      ItemStack projectile = this.getProjectile().copy();
      if (projectile.getItem() instanceof CannonBallItem && this.breakWhitelist != null) {
         projectile.set(ModComponents.CANNONBALL_WHITELIST.get(), this.breakWhitelist);
      }

      IFireItemBehavior behavior = FireBehaviorsManager.getCannonBehavior(this.getProjectile().getItem());
      float firePower = this.getFirePower();
      return behavior.fire(projectile.copy(), serverLevel, this.getGlobalPosition(1.0F), 0.5F, facing, firePower, 0, entityWhoFired);
   }

   private boolean launchRider() {
      Player rider = this.getRider();
      if (rider != null) {
         this.setRider(null);
         Vec3 velocity = this.getRiderLaunchVelocity(rider);
         launchPlayer(rider, velocity);
         if (rider instanceof ServerPlayer serverPlayer) {
            Utils.awardAdvancement(serverPlayer, Supplementaries.res("adventure/cannon"));
         }

         NetworkHelper.sendToAllClientPlayersTrackingEntityAndSelf(rider, new ClientBoundLaunchCannonRiderPacket(rider.getId(), velocity));
         return true;
      } else {
         return false;
      }
   }

   private Vec3 getRiderLaunchVelocity(Player rider) {
      Vec3 facing = SableCompat.subLevelsBetween(this, rider).directionToEntitySpace(new Vec3(this.getGlobalFacing(1.0F)));
      return facing.scale(this.getFirePower() * BallisticData.PLAYER.initialSpeed()).subtract(0.0, 0.5 * BallisticData.PLAYER.gravity(), 0.0);
   }

   public static void launchPlayer(Player player, Vec3 velocity) {
      CannonFlight flight = ((ICannonRider)player).supplementaries$getCannonFlight();
      if (!flight.isFlying()) {
         releaseRider(player);
         flight.start(velocity, 300);
      }
   }

   @Nullable
   protected Entity getEntityWhoIgnited() {
      UUID uuid = this.controllingEntity;
      if (uuid == null && this.entityWhoIgnitedId != null) {
         uuid = this.entityWhoIgnitedId;
      }

      if (uuid == null) {
         return null;
      } else {
         return (Entity)(this.level instanceof ServerLevel sl ? sl.getEntity(uuid) : this.level.getPlayerByUUID(uuid));
      }
   }

   @Nullable
   public UUID getCurrentUser() {
      return this.controllingEntity;
   }

   public void setCurrentUser(@Nullable UUID uuid) {
      this.controllingEntity = uuid;
   }

   public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
   }

   public AbstractContainerMenu createMenu(int id, Inventory inv) {
      return inv.player.isSpectator() ? null : new CannonContainerMenu(id, inv, this);
   }

   public void unpackLootTable(@Nullable Player player) {
      ResourceKey<LootTable> resourceKey = this.getLootTable();
      if (resourceKey != null) {
         super.unpackLootTable(player);
      }

      if (resourceKey != this.getLootTable()) {
         ItemStack currentAmmo = this.getProjectile();
         ItemStack currentFuel = this.getFuel();
         if (currentAmmo.is(currentFuel.getItem())) {
            currentFuel.setCount(currentFuel.getCount() + currentAmmo.getCount());
            currentAmmo = ItemStack.EMPTY;
         }

         if (!this.canPlaceItem(0, currentFuel) || !this.canPlaceItem(1, currentFuel)) {
            if (this.canPlaceItem(0, currentAmmo) && this.canPlaceItem(1, currentFuel)) {
               ItemStack temp = currentAmmo;
               currentAmmo = currentFuel;
               currentFuel = temp;
            } else {
               currentFuel = ItemStack.EMPTY;
               currentAmmo = ItemStack.EMPTY;
            }
         }

         this.setFuel(currentFuel);
         this.setProjectile(currentAmmo);
      }
   }

   private void tickRider() {
      if (this.riderId != null && this.level != null) {
         Player rider = this.level.getPlayerByUUID(this.riderId);
         if (rider != null && !rider.isRemoved() && !rider.isSpectator()) {
            ICannonRider cannonRider = (ICannonRider)rider;
            if (!cannonRider.supplementaries$getCannonFlight().isFlying()) {
               cannonRider.supplementaries$setCannonPos(this.getBlockPos());
            }
         } else if (!this.level.isClientSide) {
            this.dismount();
         }
      }
   }

   public boolean hasRider() {
      return this.riderId != null;
   }

   @Nullable
   public Player getRider() {
      return this.riderId != null && this.level != null ? this.level.getPlayerByUUID(this.riderId) : null;
   }

   public boolean isRider(Player player) {
      return player.getUUID().equals(this.riderId);
   }

   public boolean canMount(Player player) {
      return this.riderId == null && !player.isPassenger() && !this.isFiring() && this.getProjectile().isEmpty();
   }

   public void mount(Player player) {
      this.setRider(player.getUUID());
      ((ICannonRider)player).supplementaries$getCannonFlight().stop();
      ((ICannonRider)player).supplementaries$setCannonPos(this.getBlockPos());
      player.setDeltaMovement(Vec3.ZERO);
      player.fallDistance = 0.0F;
      this.keepRiderSeated(player);
      this.level.playSound(null, this.getBlockPos(), ModSounds.CANNON_ENTER.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
   }

   public void keepRiderSeated(Player player) {
      Vec3 seat = this.getSeatPosition(1.0F);
      if (player.distanceToSqr(seat) > 0.05) {
         positionRider(player, seat);
      }
   }

   private static void positionRider(Player player, Vec3 pos) {
      if (player instanceof ServerPlayer sp) {
         sp.connection.teleport(pos.x, pos.y, pos.z, sp.getYRot(), sp.getXRot());
      } else {
         player.setPos(pos);
      }
   }

   public void dismount() {
      if (this.riderId != null) {
         Player rider = this.getRider();
         this.setRider(null);
         if (rider != null) {
            releaseRider(rider);
            if (this.level != null && !this.level.isClientSide) {
               Vec3 spot = this.findDismountSpot(rider);
               if (spot != null) {
                  positionRider(rider, SableCompat.projectOutOfSubLevel(this.level, spot));
               }
            }
         }
      }
   }

   @Nullable
   private Vec3 findDismountSpot(Player rider) {
      BlockPos pos = this.getBlockPos();
      Vector3f facing = this.getGlobalFacing(1.0F);
      Direction dir = Direction.getNearest(facing.x, 0.0F, facing.z);

      for (int[] offset : DismountHelper.offsetsForDirection(dir)) {
         Vec3 spot = DismountHelper.findSafeDismountLocation(rider.getType(), this.level, pos.offset(offset[0], 0, offset[1]), false);
         if (spot != null) {
            return spot;
         }
      }

      return DismountHelper.findSafeDismountLocation(rider.getType(), this.level, pos.above(), false);
   }

   private void setRider(@Nullable UUID uuid) {
      this.riderId = uuid;
      this.setChanged();
      if (this.level instanceof ServerLevel sl) {
         BlockState s = this.getBlockState();
         sl.sendBlockUpdated(this.getBlockPos(), s, s, 3);
      }
   }

   public static void releaseRider(Player player) {
      ((ICannonRider)player).supplementaries$setCannonPos(null);
      player.fallDistance = 0.0F;
   }

   @Nullable
   public static CannonBlockTile riddenBy(Player player) {
      BlockPos pos = ((ICannonRider)player).supplementaries$getCannonPos();
      if (pos == null) {
         return null;
      } else if (player.level().getBlockEntity(pos) instanceof CannonBlockTile tile && player.getUUID().equals(tile.riderId)) {
         return tile;
      } else {
         releaseRider(player);
         return null;
      }
   }

   public Vec3 getSeatPosition(float partialTicks) {
      return SableCompat.projectOutOfSubLevel(this.level, this.getGlobalPosition(partialTicks).subtract(0.0, 0.3, 0.0));
   }

   private Vec3 getPointAlongBarrel(float partialTicks, double distanceFromCenter) {
      Vector3f offset = this.getWorldOrientation(partialTicks).transform(new Vector3f(0.0F, 0.0F, (float)distanceFromCenter));
      return this.getGlobalPosition(partialTicks).add(offset.x, 0.0625 + offset.y, offset.z);
   }

   public Vec3 getMuzzlePosition(float partialTicks) {
      return this.getPointAlongBarrel(partialTicks, 0.4063125);
   }

   public Vec3 getWickPosition(float partialTicks) {
      return this.getPointAlongBarrel(partialTicks, -0.4063125);
   }

   public boolean isOnMuzzle(Vec3 point) {
      double muzzleHitboxRadius = 0.35;
      return point.distanceToSqr(this.getMuzzlePosition(1.0F)) < muzzleHitboxRadius * muzzleHitboxRadius;
   }

   public void setRemoved() {
      this.dismount();
      super.setRemoved();
   }

   public void snapToWantedRotationInstantly() {
      this.orientation.tick();
      this.orientation.tick();
   }

   public void setLocalOrientation(Quaternionf localRot) {
      Quaternionf structureRot = this.getStructureAdditionalRotation();
      Quaternionf cannonRot = structureRot.invert().mul(localRot);
      this.orientation.orient(this.restraint.clamp(cannonRot));
   }

   public void setWorldOrientation(Quaternionf worldRot) {
      Quaternionf referenceRot = this.referenceFrame.getRotation(1.0F);
      Quaternionf inverseReferenceRot = referenceRot.invert(new Quaternionf());
      Quaternionf localRot = inverseReferenceRot.mul(worldRot, new Quaternionf());
      this.setLocalOrientation(localRot);
   }

   public Quaternionf getLocalOrientation(float partialTicks) {
      Quaternionf rot = this.orientation.getRotation(partialTicks);
      Quaternionf additionalRot = this.getStructureAdditionalRotation();
      return additionalRot.mul(rot);
   }

   public Quaternionf getWorldOrientation(float partialTicks) {
      Quaternionf localRot = this.getLocalOrientation(partialTicks);
      Quaternionf referenceRot = this.referenceFrame.getRotation(partialTicks);
      return referenceRot.mul(localRot);
   }

   private Quaternionf getWantedLocalRotation() {
      Quaternionf rot = this.orientation.getWantedRotation();
      Quaternionf additionalRot = this.getStructureAdditionalRotation();
      return additionalRot.mul(rot);
   }

   public void setTrustedInternalAttributes(
      Quaternionf localRotation, byte firePower, boolean fire, Entity controllingEntity, @Nullable BallisticData ballisticData
   ) {
      if (ballisticData != null) {
         this.trajectoryData = ballisticData;
      }

      this.setLocalOrientation(localRotation);
      this.setFirePower(firePower);
      if (fire) {
         this.ignite(controllingEntity);
      }
   }

   private Quaternionf getStructureAdditionalRotation() {
      return Axis.YP.rotationDegrees(-((Rotation)this.getBlockState().getValue(CannonBlock.ROTATE_TILE)).ordinal() * 90);
   }

   public Vector3f getGlobalFacing(float partialTicks) {
      Quaternionf rot = this.getWorldOrientation(partialTicks);
      Vector3f forward = new Vector3f(0.0F, 0.0F, 1.0F);
      rot.transform(forward);
      return forward;
   }

   private Vector3f getLocalFacing(float partialTicks) {
      Quaternionf rot = this.getLocalOrientation(partialTicks);
      Vector3f forward = new Vector3f(0.0F, 0.0F, 1.0F);
      rot.transform(forward);
      return forward;
   }

   public Vec3 getGlobalPosition(float partialTicks) {
      return this.referenceFrame.position(partialTicks);
   }

   public Vec3 getGlobalVelocity() {
      return this.referenceFrame.velocity();
   }

   public YawPitchRestraint getOrientationRestraints() {
      BlockState state = this.getBlockState();
      Direction dir = ((Direction)state.getValue(CannonBlock.FACING)).getOpposite();
      return this.restraint.rotated(dir);
   }

   public void syncToServer(boolean ignite, boolean removeOwner, Player playerWhoChangedIt) {
      this.referenceFrame.syncToServer(this, this.getWantedLocalRotation(), this.getPowerLevel(), ignite, removeOwner, playerWhoChangedIt);
   }

   public void syncToClients(boolean ignite) {
      this.referenceFrame.syncToClients(this, this.getWantedLocalRotation(), this.getPowerLevel(), ignite, Optional.of(this.trajectoryData));
   }

   public void sendOpenGuiRequest() {
      NetworkHelper.sendToServer(new ServerBoundRequestOpenCannonGuiMessage(this.referenceFrame.makeNetworkTarget()));
   }

   public boolean shouldRotatePlayerFaceWhenManeuvering() {
      return this.referenceFrame.shouldRotatePlayerFaceWhenManeuvering();
   }

   public boolean impedePlayerMovementWhenManeuvering() {
      return this.referenceFrame.impedePlayerMovementWhenManeuvering();
   }

   public boolean canManeuverFromGUI(Player player) {
      return this.referenceFrame.canManeuverFromGUI(player);
   }

   public boolean isInWorld() {
      return this.referenceFrame instanceof WorldReferenceFrame;
   }

   public static CompoundTag saveAimInNBT(CompoundTag base, BlockState state, Quaternionf localRot, byte firePower) {
      Quaternionf additional = Axis.YP.rotationDegrees(-((Rotation)state.getValue(CannonBlock.ROTATE_TILE)).ordinal() * 90);
      Quaternionf rig = localRot.mul(additional.invert(new Quaternionf()), new Quaternionf());
      base.put("orientation", (Tag)ExtraCodecs.QUATERNIONF.encodeStart(NbtOps.INSTANCE, rig).getOrThrow());
      base.putByte("fire_power", firePower);
      return base;
   }

   public void setRotationToMatchTrajectory(BallisticTrajectory3D trajectory3D, float partialTick) {
      BallisticTrajectory trajectory = trajectory3D.trajectory();
      float followSpeed = 1.0F;
      Quaternionf rot = this.getWorldOrientation(partialTick);
      EntityAngles eulerAngles = EntityAngles.fromQuaternion(rot);
      float newPitch = Mth.rotLerp(followSpeed, eulerAngles.pitch(), trajectory.pitch() * (180.0F / (float)Math.PI));
      float newYaw = trajectory3D.yaw() * (180.0F / (float)Math.PI);
      this.setWorldOrientation(EntityAngles.of(newPitch, newYaw).toQuaternion());
   }
}

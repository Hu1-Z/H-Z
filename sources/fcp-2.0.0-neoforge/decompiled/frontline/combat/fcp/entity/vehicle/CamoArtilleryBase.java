package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.data.gun.SoundInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeckoArtilleryEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.FcpWorldSettings;
import frontline.combat.fcp.balance.VehicleRearm;
import frontline.combat.fcp.entity.vehicle.engine.EngineControl;
import frontline.combat.fcp.entity.vehicle.engine.EngineControlled;
import frontline.combat.fcp.entity.vehicle.engine.IdleFuel;
import frontline.combat.fcp.entity.vehicle.engine.SquadWeaponFire;
import frontline.combat.fcp.menu.VehicleInventoryMenu;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.Nullable;

public abstract class CamoArtilleryBase extends GeckoArtilleryEntity implements FcpItemHandlerSource, VehicleInventory, EngineControlled {
   private int delayedShotTime;
   @Nullable
   private LivingEntity delayedShooter;
   @Nullable
   private UUID delayedUuid;
   @Nullable
   private Vec3 delayedTarget;
   private static final EntityDataAccessor<Byte> FCP_ENGINE_STATE = SynchedEntityData.defineId(CamoArtilleryBase.class, EntityDataSerializers.BYTE);
   private SimpleContainer vehicleInventory;
   @Nullable
   private IItemHandler ammoItemHandler;
   private double idleFuel;

   public boolean canBind() {
      return true;
   }

   public int getContainerSize() {
      return 1;
   }

   public Map<String, GunData> getGunDataMap() {
      Map<String, GunData> guns = super.getGunDataMap();
      GunData main = guns.get("Main");
      if (main != null) {
         FcpWorldSettings.trackArtilleryGun(main, EntityType.getKey(this.getType()).toString());
      }

      return guns;
   }

   public void beforeShoot(LivingEntity living, String weapon) {
   }

   public void baseTick() {
      super.baseTick();
      this.returnTrayToHold();
      this.tickDelayedShot();
   }

   private void returnTrayToHold() {
      if (!this.level().isClientSide() && !this.isWreck() && this.hasVehicleInventory() && !this.getItems().isEmpty()) {
         ItemStack tray = (ItemStack)this.getItems().get(0);
         if (!tray.isEmpty()) {
            ItemStack left = this.getVehicleInventory().addItem(tray.copy());
            this.setItem(0, left);
         }
      }
   }

   protected int fireDelayTicks() {
      return 0;
   }

   public void vehicleShoot(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      boolean mainGun = living == null || "Main".equals(this.getGunName(this.getSeatIndex(living)));
      if (this.fireDelayTicks() > 0 && !this.level().isClientSide() && !this.isWreck() && mainGun) {
         this.startDelayedShot(living, uuid, targetPos);
      } else {
         super.vehicleShoot(living, uuid, targetPos);
      }
   }

   public void vehicleShoot(@Nullable LivingEntity living, String weaponName, @Nullable Vec3 targetPos) {
      if (this.fireDelayTicks() > 0 && !this.level().isClientSide() && !this.isWreck() && "Main".equals(weaponName)) {
         this.startDelayedShot(living, null, targetPos);
      } else {
         super.vehicleShoot(living, weaponName, targetPos);
      }
   }

   private void startDelayedShot(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      GunData data = this.getGunData("Main");
      if (data != null && this.delayedShotTime == 0) {
         if (data.canShoot(this.getAmmoSupplier())) {
            this.delayedShotTime = this.fireDelayTicks();
            this.delayedShooter = living;
            this.delayedUuid = uuid;
            this.delayedTarget = targetPos;
            SoundInfo soundInfo = (SoundInfo)data.get(GunProp.SOUND_INFO);
            if (soundInfo != null && soundInfo.vehicleReload != null) {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), soundInfo.vehicleReload, SoundSource.PLAYERS, 1.0F, 1.0F);
            }

            this.playShootSound3p(living, "Main");
         }
      }
   }

   private void tickDelayedShot() {
      if (this.delayedShotTime > 0) {
         if (--this.delayedShotTime <= 0) {
            if (this.level() instanceof ServerLevel server && !this.isWreck()) {
               Vec3 dir = this.getShootVec("Main", 1.0F);
               Vec3 pos = this.getShootPos("Main", 1.0F);
               if (dir != null && pos != null) {
                  LivingEntity shooter = this.delayedShooter;
                  UUID uuid = this.delayedUuid;
                  Vec3 target = this.delayedTarget;
                  this.modifyGunData("Main", d -> {
                     if (d.canShoot(this.getAmmoSupplier())) {
                        d.shoot(new ShootParameters(this.getAmmoSupplier(), shooter, server, pos, dir, d, (Double)d.get(GunProp.SPREAD), true, uuid, target));
                     }
                  });
                  this.afterShoot(this.getGunData("Main"), dir);
               }
            }

            this.delayedShooter = null;
            this.delayedUuid = null;
            this.delayedTarget = null;
         }
      }
   }

   public CamoArtilleryBase(EntityType<? extends VehicleEntity> type, Level world) {
      super(type, world);
   }

   public boolean decoyInputDown() {
      Boolean gunner = GunnerSmoke.decoyInput(this);
      return gunner != null ? gunner : super.decoyInputDown();
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FCP_ENGINE_STATE, (byte)0);
   }

   @Override
   public byte fcp$getEngineState() {
      return (Byte)this.entityData.get(FCP_ENGINE_STATE);
   }

   @Override
   public void fcp$setEngineState(byte state) {
      this.entityData.set(FCP_ENGINE_STATE, state);
   }

   public boolean forwardInputDown() {
      return !EngineControl.blocksInput(this) && super.forwardInputDown();
   }

   public boolean backInputDown() {
      return !EngineControl.blocksInput(this) && super.backInputDown();
   }

   public boolean leftInputDown() {
      return !EngineControl.blocksInput(this) && super.leftInputDown();
   }

   public boolean rightInputDown() {
      return !EngineControl.blocksInput(this) && super.rightInputDown();
   }

   public boolean upInputDown() {
      return !EngineControl.blocksInput(this) && super.upInputDown();
   }

   public boolean downInputDown() {
      return !EngineControl.blocksInput(this) && super.downInputDown();
   }

   public void turretTurnSound(float diffX, float diffY, float pitch) {
      if (!SquadWeaponFire.TURRETS.contains(EngineControl.id(this))) {
         super.turretTurnSound(diffX, diffY, pitch);
      }
   }

   public void playShootSound3p(LivingEntity living, GunData data, Vec3 pos) {
      super.playShootSound3p(living, data, pos);
      SquadWeaponFire.onShoot(this, living, data);
   }

   public float getEngineSoundVolume() {
      return EngineControl.usesSquadSound(this) ? 0.0F : super.getEngineSoundVolume();
   }

   public ResourceLocation getCurrentTexture() {
      return VehicleSkins.currentTexture(this);
   }

   public InteractionResult interact(Player player, InteractionHand hand) {
      InteractionResult hold = this.openHoldInteraction(player, hand);
      return hold != null ? hold : super.interact(player, hand);
   }

   @Override
   public int inventorySize() {
      return 0;
   }

   private int vehicleInventorySlots() {
      if (this.inventoryStyle() == VehicleInventory.InventoryStyle.NONE) {
         return 0;
      } else {
         int perChannel = Math.max(0, this.inventorySize());
         if (perChannel == 0) {
            return 0;
         } else {
            return this.inventoryStyle() == VehicleInventory.InventoryStyle.BULK ? Math.max(1, this.bulkChannels()) * perChannel : (perChannel + 8) / 9 * 9;
         }
      }
   }

   @Override
   public final SimpleContainer getVehicleInventory() {
      if (this.vehicleInventory == null) {
         this.vehicleInventory = new SimpleContainer(this.vehicleInventorySlots()) {
            public boolean canPlaceItem(int slot, ItemStack stack) {
               return CamoArtilleryBase.this.acceptsFromOutside(slot, stack);
            }

            public ItemStack addItem(ItemStack stack) {
               return CamoArtilleryBase.this.inventoryStyle() == VehicleInventory.InventoryStyle.BULK
                  ? CamoArtilleryBase.this.storeItem(stack)
                  : super.addItem(stack);
            }
         };
         this.vehicleInventory.addListener(container -> this.setChanged());
      }

      return this.vehicleInventory;
   }

   @Nullable
   @Override
   public IItemHandler fcp$itemHandler() {
      if (!this.hasVehicleInventory()) {
         return null;
      }

      if (this.ammoItemHandler == null) {
         this.ammoItemHandler = new InvWrapper(this.getVehicleInventory());
      }

      return this.ammoItemHandler;
   }

   public void tick() {
      super.tick();
      EngineControl.tick(this);
      this.chargeFromInventoryEnergyItems();
      this.idleFuel = IdleFuel.tick(this, this.idleFuel);
      VehicleRearm.onFirstTick(this);
   }

   private void chargeFromInventoryEnergyItems() {
      if (!this.level().isClientSide() && this.hasEnergyStorage() && this.hasVehicleInventory()) {
         if (this.tickCount % 20 == 0) {
            SimpleContainer inventory = this.getVehicleInventory();

            for (int i = 0; i < inventory.getContainerSize(); i++) {
               int needed = this.getMaxEnergy() - this.getEnergy();
               if (needed <= 0) {
                  break;
               }

               ItemStack stack = inventory.getItem(i);
               if (!stack.isEmpty()) {
                  IEnergyStorage source = (IEnergyStorage)stack.getCapability(EnergyStorage.ITEM);
                  if (source != null && source.getEnergyStored() > 0) {
                     int extracted = source.extractEnergy(Math.min(source.getEnergyStored(), needed), false);
                     if (extracted > 0) {
                        this.setEnergy(this.getEnergy() + extracted);
                     }
                  }
               }
            }
         }
      }
   }

   public boolean acceptsFromOutside(int slot, ItemStack stack) {
      if (!this.canPlaceIntoStorage()) {
         return false;
      }

      if (!this.canStoreItem(stack)) {
         return false;
      }

      if (this.inventoryStyle() != VehicleInventory.InventoryStyle.BULK) {
         return true;
      }

      int channel = slot / Math.max(1, this.bulkSlotsPerChannel());
      ItemStack type = this.bulkTypeOf(channel);
      return !type.isEmpty() ? ItemStack.isSameItemSameComponents(type, stack) : this.bulkChannelOf(stack) < 0;
   }

   @Override
   public void openVehicleInventory(ServerPlayer player) {
      if (this.opensVehicleScreen()) {
         if (!FcpWorldSettings.refuseInventory(player)) {
            this.normalizeBulkChannels();
            SimpleContainer inventory = this.getVehicleInventory();
            player.openMenu(
               new SimpleMenuProvider(
                  (id, playerInv, p) -> new VehicleInventoryMenu(id, playerInv, inventory, this, this.inventoryStyle(), Math.max(1, this.bulkChannels())),
                  this.getDisplayName()
               ),
               buf -> {
                  buf.writeVarInt(this.getId());
                  buf.writeVarInt(inventory.getContainerSize());
                  buf.writeVarInt(this.inventoryStyle().ordinal());
                  buf.writeVarInt(Math.max(1, this.bulkChannels()));
               }
            );
         }
      }
   }

   protected double renderCullPadding() {
      return 0.0;
   }

   public AABB getBoundingBoxForCulling() {
      double padding = this.renderCullPadding();
      AABB box = super.getBoundingBoxForCulling();
      return padding <= 0.0 ? box : box.inflate(padding);
   }

   public boolean shouldRenderAtSqrDistance(double distanceSq) {
      if (this.renderCullPadding() <= 0.0) {
         return super.shouldRenderAtSqrDistance(distanceSq);
      }

      double size = this.getBoundingBoxForCulling().getSize();
      if (Double.isNaN(size)) {
         size = 1.0;
      }

      size = size * 64.0 * getViewScale();
      return distanceSq < size * size;
   }

   public boolean isDriver(Player player) {
      List<Entity> riders = this.getPassengers();
      return !riders.isEmpty() && riders.get(0) == player;
   }

   @Nullable
   protected InteractionResult openHoldInteraction(Player player, InteractionHand hand) {
      if (!player.getItemInHand(hand).isEmpty()) {
         return null;
      }

      if (!this.opensVehicleScreen()) {
         return null;
      }

      if (!this.opensHoldOnPlainClick() && !player.isShiftKeyDown()) {
         return null;
      }

      if (this.level().isClientSide()) {
         return InteractionResult.SUCCESS;
      }

      if (player instanceof ServerPlayer serverPlayer) {
         this.openVehicleInventory(serverPlayer);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   public void openHoldForRider(ServerPlayer player) {
      if (this.opensVehicleScreen()) {
         if (player.getVehicle() == this || player.getRootVehicle() == this) {
            this.openVehicleInventory(player);
         }
      }
   }

   protected boolean opensHoldOnPlainClick() {
      return false;
   }

   public List<ItemStack> getRetrieveItems() {
      if (!this.level().isClientSide() && this.hasVehicleInventory() && !FcpWorldSettings.current().lockInventories()) {
         SimpleContainer inventory = this.getVehicleInventory();
         if (!inventory.isEmpty()) {
            Containers.dropContents(this.level(), this, inventory);
            inventory.clearContent();
         }
      }

      return super.getRetrieveItems();
   }

   public void remove(RemovalReason reason) {
      if (!this.level().isClientSide() && reason.shouldDestroy() && this.hasVehicleInventory() && !FcpWorldSettings.current().lockInventories()) {
         Containers.dropContents(this.level(), this, this.getVehicleInventory());
      }

      super.remove(reason);
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putByte("FcpEngineState", this.fcp$getEngineState());
      if (this.hasVehicleInventory()) {
         compound.put("VehicleInventory", this.getVehicleInventory().createTag(this.registryAccess()));
      }
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("FcpEngineState")) {
         this.fcp$setEngineState(compound.getByte("FcpEngineState"));
      }

      VehicleSkins.migrateLegacyCamo(this, compound);
      if (this.hasVehicleInventory() && compound.contains("VehicleInventory", 9)) {
         this.getVehicleInventory().fromTag(compound.getList("VehicleInventory", 10), this.registryAccess());
         this.normalizeBulkChannels();
      }
   }

   public void normalizeBulkChannels() {
      if (this.inventoryStyle() == VehicleInventory.InventoryStyle.BULK && this.hasVehicleInventory()) {
         SimpleContainer inventory = this.getVehicleInventory();
         int channels = Math.max(1, this.bulkChannels());
         int per = this.bulkSlotsPerChannel();
         if (per > 0) {
            for (int channel = 0; channel < channels; channel++) {
               int start = channel * per;
               int end = Math.min(start + per, inventory.getContainerSize());
               ItemStack type = ItemStack.EMPTY;

               for (int i = start; i < end; i++) {
                  ItemStack stack = inventory.getItem(i);
                  if (!stack.isEmpty()) {
                     if (type.isEmpty()) {
                        type = stack;
                     } else if (!ItemStack.isSameItemSameComponents(type, stack)) {
                        int target = this.bulkChannelOf(stack);
                        if (target < 0) {
                           target = this.firstFreeBulkChannel();
                        }

                        if (target >= 0 && target != channel) {
                           ItemStack moving = stack.copy();
                           inventory.setItem(i, ItemStack.EMPTY);
                           ItemStack leftover = this.moveIntoChannel(target, moving);
                           if (!leftover.isEmpty()) {
                              inventory.setItem(i, leftover);
                           }
                        }
                     }
                  }
               }
            }

            inventory.setChanged();
         }
      }
   }

   private ItemStack moveIntoChannel(int channel, ItemStack stack) {
      SimpleContainer inventory = this.getVehicleInventory();
      int per = this.bulkSlotsPerChannel();
      int start = channel * per;
      int end = Math.min(start + per, inventory.getContainerSize());

      for (int i = start; i < end && !stack.isEmpty(); i++) {
         ItemStack slot = inventory.getItem(i);
         if (slot.isEmpty()) {
            inventory.setItem(i, stack.split(Math.min(stack.getCount(), stack.getMaxStackSize())));
         } else if (ItemStack.isSameItemSameComponents(slot, stack)) {
            int space = slot.getMaxStackSize() - slot.getCount();
            if (space > 0) {
               int moved = Math.min(space, stack.getCount());
               slot.grow(moved);
               stack.shrink(moved);
            }
         }
      }

      return stack;
   }
}

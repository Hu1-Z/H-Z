package net.mehvahdjukaar.supplementaries.common.entities;

import java.util.UUID;
import net.mehvahdjukaar.moonlight.api.block.IOneUserInteractable;
import net.mehvahdjukaar.moonlight.api.entity.IControllableVehicle;
import net.mehvahdjukaar.moonlight.api.entity.ITileEntityCarry;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CannonBlock;
import net.mehvahdjukaar.supplementaries.common.block.cannon.BoatReferenceFrame;
import net.mehvahdjukaar.supplementaries.common.block.cannon.YawPitchRestraint;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.inventories.CannonContainerMenu;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CannonBoatEntity extends Boat implements HasCustomInventoryScreen, ContainerEntity, IControllableVehicle, ITileEntityCarry, IOneUserInteractable {
   private static final EntityDataAccessor<WoodType> DATA_WOOD_TYPE = SynchedEntityData.defineId(
      CannonBoatEntity.class, (EntityDataSerializer)WoodType.ENTITY_SERIALIZER.get()
   );
   private static final EntityDataAccessor<ItemStack> BANNER_ITEM = SynchedEntityData.defineId(CannonBoatEntity.class, EntityDataSerializers.ITEM_STACK);
   @NotNull
   private final CannonBlockTile cannon = new CannonBlockTile(
      BlockPos.ZERO, (BlockState)ModRegistry.CANNON.get().defaultBlockState().setValue(CannonBlock.FACING, Direction.UP)
   );

   public CannonBoatEntity(EntityType<CannonBoatEntity> entityType, Level level) {
      super(entityType, level);
      this.cannon.setReferenceFrame(new BoatReferenceFrame(this));
      this.cannon.setRestraint(new YawPitchRestraint(50.0F, 310.0F, 0.0F, 180.0F));
      this.cannon.setLevel(level);
      this.setWoodType(VanillaWoodTypes.OAK);
   }

   public CannonBoatEntity(Level level, double x, double y, double z, WoodType type) {
      this(ModEntities.CANNON_BOAT.get(), level);
      this.setPos(x, y, z);
      this.xo = x;
      this.yo = y;
      this.zo = z;
      this.setWoodType(type);
   }

   public BlockEntity getCarriedTileEntity() {
      return this.cannon;
   }

   public Component getDisplayName() {
      return super.getDisplayName();
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_WOOD_TYPE, VanillaWoodTypes.OAK);
      builder.define(BANNER_ITEM, ItemStack.EMPTY);
   }

   public ItemStack getBannerItem() {
      return (ItemStack)this.entityData.get(BANNER_ITEM);
   }

   public void setBannerItem(ItemStack stack) {
      this.entityData.set(BANNER_ITEM, stack);
   }

   public WoodType getWoodType() {
      return (WoodType)this.entityData.get(DATA_WOOD_TYPE);
   }

   public void setWoodType(WoodType type) {
      this.entityData.set(DATA_WOOD_TYPE, type);
      this.setVariant(type.toVanillaBoatOrOak());
   }

   protected float getSinglePassengerXOffset() {
      return 0.275F;
   }

   protected int getMaxPassengers() {
      return 1;
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("WoodType", this.getWoodType().getId().toString());
      CompoundTag cannonTag = this.cannon.saveWithoutMetadata(this.registryAccess());
      compound.put("Cannon", cannonTag);
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      String woodTypeId = compound.getString("WoodType");
      WoodType type = (WoodType)WoodTypeRegistry.INSTANCE.get(ResourceLocation.parse(woodTypeId));
      if (type != null) {
         this.setWoodType(type);
      }

      if (compound.contains("Cannon")) {
         CompoundTag cannonTag = compound.getCompound("Cannon");
         this.cannon.loadWithComponents(cannonTag, this.registryAccess());
      }
   }

   public void destroy(DamageSource source) {
      this.destroy(this.getDropItem());
      this.chestVehicleDestroyed(source, this.level(), this);
      ItemStack bannerItem = this.getBannerItem();
      if (!bannerItem.isEmpty()) {
         this.spawnAtLocation(bannerItem);
      }
   }

   public void remove(RemovalReason reason) {
      if (!this.level().isClientSide && reason.shouldDestroy()) {
         Containers.dropContents(this.level(), this, this);
      }

      super.remove(reason);
   }

   public InteractionResult interact(Player player, InteractionHand hand) {
      if (!player.isSecondaryUseActive()) {
         InteractionResult interactionResult = super.interact(player, hand);
         if (interactionResult != InteractionResult.PASS) {
            return interactionResult;
         }
      } else {
         ItemStack item = player.getItemInHand(hand);
         boolean hasNoBanner = this.getBannerItem().isEmpty();
         if (hasNoBanner && item.is(ItemTags.BANNERS)) {
            this.setBannerItem(item.copyWithCount(1));
            this.playSound(((BlockItem)item.getItem()).getBlock().defaultBlockState().getSoundType().getPlaceSound(), 1.0F, 1.2F);
            if (!player.getAbilities().instabuild) {
               item.shrink(1);
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide);
         }
      }

      if (this.canAddPassenger(player) && !player.isSecondaryUseActive()) {
         return InteractionResult.PASS;
      }

      InteractionResult interactionResult = this.interactWithContainerVehicle(player);
      if (interactionResult.consumesAction()) {
         this.gameEvent(GameEvent.CONTAINER_OPEN, player);
         PiglinAi.angerNearbyPiglins(player, true);
      }

      return interactionResult;
   }

   public InteractionResult interactWithContainerVehicle(Player player) {
      if (player instanceof ServerPlayer sp && this.cannon.canBeUsedBy(this.blockPosition(), player)) {
         PlatHelper.openCustomMenu(sp, this);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.CONSUME;
      }
   }

   public Item getDropItem() {
      return (Item)ModRegistry.CANNON_BOAT_ITEMS.get(this.getWoodType());
   }

   public void clearContent() {
      this.cannon.clearContent();
   }

   public int getContainerSize() {
      return this.cannon.getContainerSize();
   }

   public ItemStack getItem(int slot) {
      return this.cannon.getItem(slot);
   }

   public ItemStack removeItem(int slot, int amount) {
      return this.cannon.removeItem(slot, amount);
   }

   public ItemStack removeItemNoUpdate(int slot) {
      return this.cannon.removeItemNoUpdate(slot);
   }

   public void setItem(int slot, ItemStack stack) {
      this.cannon.setItem(slot, stack);
   }

   public SlotAccess getSlot(int slot) {
      return this.getChestVehicleSlot(slot);
   }

   public void setChanged() {
      this.cannon.setChanged();
   }

   public boolean stillValid(Player player) {
      return this.isChestVehicleStillValid(player);
   }

   public void openCannonGui(ServerPlayer player) {
      PlatHelper.openCustomMenu(player, this);
   }

   public void openCustomInventoryScreen(Player player) {
      if (player instanceof ServerPlayer sp) {
         this.openCannonGui(sp);
      }

      if (!player.level().isClientSide) {
         this.gameEvent(GameEvent.CONTAINER_OPEN, player);
      }
   }

   @Nullable
   public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
      return inv.player.isSpectator() ? null : new CannonContainerMenu(id, inv, this.cannon);
   }

   @Nullable
   public ResourceKey<LootTable> getLootTable() {
      return this.cannon.getLootTable();
   }

   public void setLootTable(@Nullable ResourceKey<LootTable> lootTable) {
      this.cannon.setLootTable(lootTable);
   }

   public long getLootTableSeed() {
      return this.cannon.getLootTableSeed();
   }

   public void setLootTableSeed(long lootTableSeed) {
      this.cannon.setLootTableSeed(lootTableSeed);
   }

   public NonNullList<ItemStack> getItemStacks() {
      return this.cannon.getItems();
   }

   public void clearItemStacks() {
      this.cannon.clearContent();
   }

   public void stopOpen(Player player) {
      this.cannon.stopOpen(player);
   }

   public CannonBlockTile getInternalCannon() {
      return this.cannon;
   }

   protected void clampRotation(Entity entityToUpdate) {
      super.clampRotation(entityToUpdate);
   }

   @OnlyIn(Dist.CLIENT)
   public void onInputUpdate(boolean b, boolean b1, boolean b2, boolean b3, boolean ctrl, boolean jump) {
      if (jump && this.level().isClientSide) {
         CannonController.startControlling(this.cannon);
      }

      if (ctrl && this.cannon.readyToFire()) {
         this.cannon.syncToServer(true, false, ClientHelper.getLocalPlayer());
      }
   }

   public void tick() {
      super.tick();
      this.cannon.tick();
      Entity controlling = this.getControllingPassenger();
      if (controlling != null) {
         this.cannon.setCurrentUser(controlling.getUUID());
      }
   }

   public Vec3 getCannonOffset() {
      if (this.getWoodType().isBambooLike()) {
         float backOff = 0.375F;
         return new Vec3(0.0, 1.0, backOff);
      } else {
         float backOff = 0.4375F;
         return new Vec3(0.0, 0.75, backOff);
      }
   }

   public void setCurrentUser(@Nullable UUID uuid) {
      this.cannon.setCurrentUser(uuid);
   }

   @Nullable
   public UUID getCurrentUser() {
      return this.cannon.getCurrentUser();
   }
}

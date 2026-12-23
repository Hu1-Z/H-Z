package dev.lopyluna.dndesires.content.blocks.logistics.smart_hopper;

import com.simibubi.create.content.logistics.chute.SmartChuteBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryTrackerBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.item.ItemHelper.ExtractionCountMode;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SmartHopperBE extends SmartBlockEntity implements MenuProvider {
   HopperInventory inv;
   FilteringBehaviour filtering;
   VersionedInventoryTrackerBehaviour invVersionTracker;
   private final EnumMap<Direction, BlockCapabilityCache<IItemHandler, @Nullable Direction>> capCaches = new EnumMap<>(Direction.class);

   public SmartHopperBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.inv = new HopperInventory(5, this);
      this.setLazyTickRate(8);
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(ItemHandler.BLOCK, (BlockEntityType)DesiresBETypes.SMART_HOPPER.get(), (be, context) -> be.inv);
   }

   public void lazyTick() {
      super.lazyTick();
      if (this.level != null) {
         BlockState state = this.getBlockState();
         Direction facing = (Direction)state.getValue(SmartHopperBlock.FACING);
         boolean clientSide = this.level.isClientSide && !this.isVirtual();
         if (this.inv != null) {
            if (!clientSide) {
               this.suckInItems(state, this.level);
               this.handleInput(this.grabCapability(Direction.UP), state);
            }

            IItemHandler output = this.grabCapability(facing);
            if (this.handleOutput(output, state, true)) {
               this.handleOutput(output, state, clientSide);
            }
         }
      }
   }

   private void handleInput(@Nullable IItemHandler inv, BlockState state) {
      if (inv != null) {
         if (!this.cantActivate(state)) {
            if (!this.invVersionTracker.stillWaiting(inv)) {
               Predicate<ItemStack> canAccept = s -> !this.cantAcceptItem(s, state);
               int count = this.getExtractionAmount();
               ExtractionCountMode mode = this.getExtractionMode();
               ItemStack extractedSimulated = ItemHelper.extract(inv, canAccept, mode, count, true);
               if (!extractedSimulated.isEmpty()) {
                  int transferable = this.getTransferableAmount(extractedSimulated, mode, count);
                  if (transferable > 0) {
                     ItemStack extracted = ItemHelper.extract(inv, canAccept, mode, transferable, false);
                     if (!extracted.isEmpty()) {
                        ItemStack remainder = this.insertItem(extracted, false);
                        if (!remainder.isEmpty()) {
                           ItemHandlerHelper.insertItemStacked(inv, remainder, false);
                        }

                        return;
                     }
                  }
               }

               this.invVersionTracker.awaitNewVersion(inv);
            }
         }
      }
   }

   private boolean handleOutput(IItemHandler inv, BlockState state, boolean simulate) {
      assert this.level != null;
      if (this.cantActivate(state)) {
         return false;
      }

      if (inv != null) {
         if (this.level.isClientSide && !this.isVirtual()) {
            return false;
         }

         if (this.invVersionTracker.stillWaiting(inv)) {
            return false;
         }

         ItemStack extracted = ItemHelper.extract(this.inv, s -> this.filtering.test(s), simulate);
         if (extracted.isEmpty()) {
            return false;
         }

         ItemStack remainder = ItemHandlerHelper.insertItemStacked(inv, extracted, simulate);
         if (!simulate) {
            this.insertItem(remainder, false);
         }

         if (remainder.getCount() != extracted.getCount()) {
            return true;
         }

         this.invVersionTracker.awaitNewVersion(inv);
      }

      return true;
   }

   public ItemStack insertItem(ItemStack stack, boolean simulate) {
      ItemStack remainder = ItemHandlerHelper.insertItemStacked(this.inv, stack, simulate);
      this.invVersionTracker.reset();
      assert this.level != null;
      if (!this.level.isClientSide) {
         this.notifyUpdate();
      }

      return remainder;
   }

   private int getTransferableAmount(ItemStack stack, ExtractionCountMode mode, int requestedAmount) {
      ItemStack remainder = ItemHandlerHelper.insertItemStacked(this.inv, stack.copy(), true);
      int transferable = stack.getCount() - remainder.getCount();
      return mode == ExtractionCountMode.EXACTLY && transferable < requestedAmount ? 0 : transferable;
   }

   @Nullable
   private IItemHandler grabCapability(@NotNull Direction side) {
      BlockPos pos = this.worldPosition.relative(side);
      if (this.level == null) {
         return null;
      }

      if (this.capCaches.get(side) == null) {
         if (this.level instanceof ServerLevel serverLevel) {
            BlockCapabilityCache<IItemHandler, Direction> cache = BlockCapabilityCache.create(ItemHandler.BLOCK, serverLevel, pos, side.getOpposite());
            this.capCaches.put(side, cache);
            return (IItemHandler)cache.getCapability();
         } else {
            return (IItemHandler)this.level.getCapability(ItemHandler.BLOCK, pos, side.getOpposite());
         }
      } else {
         return (IItemHandler)this.capCaches.get(side).getCapability();
      }
   }

   protected boolean cantAcceptItem(ItemStack stack, BlockState state) {
      ItemStack remainder = ItemHandlerHelper.insertItemStacked(this.inv, stack.copy(), true);
      return remainder.getCount() == stack.getCount() || this.cantActivate(state) || !this.filtering.test(stack);
   }

   protected boolean cantActivate(BlockState state) {
      return state.hasProperty(SmartChuteBlock.POWERED) && (Boolean)state.getValue(SmartChuteBlock.POWERED);
   }

   protected int getExtractionAmount() {
      return this.filtering.isCountVisible() && !this.filtering.anyAmount() ? this.filtering.getAmount() : 64;
   }

   protected ExtractionCountMode getExtractionMode() {
      return this.filtering.isCountVisible() && !this.filtering.anyAmount() && !this.filtering.upTo ? ExtractionCountMode.EXACTLY : ExtractionCountMode.UPTO;
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      behaviours.add(
         this.filtering = new FilteringBehaviour(this, new SmartHopperFilterSlotPositioning()).showCount().withCallback($ -> this.invVersionTracker.reset())
      );
      behaviours.add(this.invVersionTracker = new VersionedInventoryTrackerBehaviour(this));
   }

   public void destroy() {
      super.destroy();
      ItemHelper.dropContents(this.level, this.worldPosition, this.inv);
   }

   public void invalidate() {
      if (this.inv != null) {
         this.invalidateCapabilities();
      }

      this.capCaches.clear();
      super.invalidate();
   }

   public boolean isEmpty() {
      return this.inv.isEmpty();
   }

   public void setChanged() {
      super.setChanged();
      this.inv.setChanged();
   }

   protected void write(CompoundTag tag, Provider registries, boolean clientPacket) {
      super.write(tag, registries, clientPacket);
      this.inv.save(tag, registries);
   }

   protected void read(CompoundTag tag, Provider registries, boolean clientPacket) {
      super.read(tag, registries, clientPacket);
      this.inv.load(tag, registries);
   }

   @NotNull
   public Component getDisplayName() {
      return this.getBlockState().getBlock().getName();
   }

   @Nullable
   public AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory, @NotNull Player player) {
      if (this.inv == null) {
         this.inv = new HopperInventory(5, this);
      }

      return new HopperMenu(id, inventory, this.inv);
   }

   public void suckInItems(BlockState state, Level level) {
      if (!this.cantActivate(state)) {
         BlockPos blockpos = BlockPos.containing(this.getLevelX(), this.getLevelY() + 1.0, this.getLevelZ());
         BlockState blockstate = level.getBlockState(blockpos);
         BlockPos pos = this.getBlockPos();
         boolean flag = !blockstate.isCollisionShapeFullBlock(level, blockpos) || blockstate.is(BlockTags.DOES_NOT_BLOCK_HOPPERS);
         if (flag) {
            for (ItemEntity entity : this.getItemsAtAndAbove(level)) {
               ItemStack stack = entity.getItem().copy();
               if (!stack.isEmpty()
                  && entity.getBoundingBox().move(-pos.getX(), -pos.getY(), -pos.getZ()).intersects(SmartHopperBlock.SUCK_AABB)
                  && !this.cantAcceptItem(stack, state)) {
                  entity.setItem(this.handleExtracting(stack, state));
               }
            }
         }
      }
   }

   public ItemStack handleExtracting(ItemStack stack, BlockState state) {
      if (stack.isEmpty()) {
         return stack;
      }

      int count = this.getExtractionAmount();
      ExtractionCountMode mode = this.getExtractionMode();
      int amountExtract = Math.min(count, stack.getCount());
      ItemStack extract = this.extract(stack, state, mode, count, amountExtract);
      if (extract.isEmpty()) {
         return stack;
      }

      int newCount = stack.getCount();
      newCount -= amountExtract;
      ItemStack leftOver = ItemHandlerHelper.insertItemStacked(this.inv, extract, false);
      newCount += leftOver.getCount();
      return stack.copyWithCount(newCount);
   }

   public ItemStack extract(ItemStack itemStack, BlockState state, ExtractionCountMode mode, int amount, int amountExtract) {
      ItemStack empty = ItemStack.EMPTY;
      ItemStack toExtract = ItemStack.EMPTY;
      boolean amountRequired = mode == ExtractionCountMode.EXACTLY;
      toExtract = itemStack.copyWithCount(amountExtract);
      if (!toExtract.isEmpty() && !this.cantAcceptItem(toExtract, state)) {
         return amountRequired && toExtract.getCount() < amount ? empty : toExtract;
      } else {
         return empty;
      }
   }

   public List<ItemEntity> getItemsAtAndAbove(Level level) {
      return level.getEntitiesOfClass(
         ItemEntity.class,
         SmartHopperBlock.SUCK_AABB.move(this.getLevelX() - 0.5, this.getLevelY() - 0.5, this.getLevelZ() - 0.5),
         EntitySelector.ENTITY_STILL_ALIVE
      );
   }

   public double getLevelX() {
      return this.worldPosition.getX() + 0.5;
   }

   public double getLevelY() {
      return this.worldPosition.getY() + 0.5;
   }

   public double getLevelZ() {
      return this.worldPosition.getZ() + 0.5;
   }
}

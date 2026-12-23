package dev.lopyluna.dndesires.content.blocks.logistics.roll_table;

import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.advancement.CreateAdvancement;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.BlockHelper;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;

public class RollTableBE extends SmartBlockEntity {
   TransportedItemStack heldItem;
   Map<Direction, RollTableItemHandler> itemHandlers = new IdentityHashMap<>();

   public RollTableBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);

      for (Direction d : Iterate.horizontalDirections) {
         this.itemHandlers.put(d, new RollTableItemHandler(this, d));
      }
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(
         ItemHandler.BLOCK,
         (BlockEntityType)DesiresBETypes.ROLL_TABLE.get(),
         (be, context) -> context != null && context.getAxis().isHorizontal() ? be.itemHandlers.get(context) : null
      );
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      behaviours.add(new DirectBeltInputBehaviour(this).allowingBeltFunnels().setInsertionHandler(this::tryInsertingFromSide));
      this.registerAwardables(behaviours, new CreateAdvancement[]{AllAdvancements.CHAINED_DRAIN});
   }

   public ItemStack getHeldItemStack() {
      return this.heldItem == null ? ItemStack.EMPTY : this.heldItem.stack;
   }

   public ItemStack tryInsertingFromSide(TransportedItemStack transportedStack, Direction side, boolean simulate) {
      ItemStack inserted = transportedStack.stack;
      ItemStack returned = ItemStack.EMPTY;
      if (!this.getHeldItemStack().isEmpty()) {
         return inserted;
      }

      if (inserted.getCount() > 1 && GenericItemEmptying.canItemBeEmptied(this.level, inserted)) {
         returned = inserted.copyWithCount(inserted.getCount() - 1);
         inserted = inserted.copyWithCount(1);
      }

      if (simulate) {
         return returned;
      }

      transportedStack = transportedStack.copy();
      transportedStack.stack = inserted.copy();
      transportedStack.beltPosition = side.getAxis().isVertical() ? 0.5F : 0.0F;
      transportedStack.prevSideOffset = transportedStack.sideOffset;
      transportedStack.prevBeltPosition = transportedStack.beltPosition;
      this.setHeldItem(transportedStack, side);
      this.setChanged();
      this.sendData();
      return returned;
   }

   public void setHeldItem(TransportedItemStack heldItem, Direction insertedFrom) {
      this.heldItem = heldItem;
      this.heldItem.insertedFrom = insertedFrom;
   }

   protected void write(CompoundTag tag, Provider registries, boolean clientPacket) {
      if (this.heldItem != null) {
         tag.put("HeldItem", this.heldItem.serializeNBT(registries));
      }

      super.write(tag, registries, clientPacket);
   }

   protected void read(CompoundTag tag, Provider registries, boolean clientPacket) {
      this.heldItem = null;
      if (tag.contains("HeldItem")) {
         this.heldItem = TransportedItemStack.read(tag.getCompound("HeldItem"), registries);
      }

      super.read(tag, registries, clientPacket);
   }

   private float itemMovementPerTick() {
      return 0.125F;
   }

   public void tick() {
      super.tick();
      if (this.level != null && this.heldItem != null) {
         boolean onClient = this.level.isClientSide && !this.isVirtual();
         this.heldItem.prevBeltPosition = this.heldItem.beltPosition;
         this.heldItem.prevSideOffset = this.heldItem.sideOffset;
         this.heldItem.beltPosition = this.heldItem.beltPosition + this.itemMovementPerTick();
         if (this.heldItem.beltPosition > 1.0F) {
            this.heldItem.beltPosition = 1.0F;
            if (!onClient) {
               Direction side = this.heldItem.insertedFrom;
               ItemStack tryExportingToBeltFunnel = ((DirectBeltInputBehaviour)this.getBehaviour(DirectBeltInputBehaviour.TYPE))
                  .tryExportingToBeltFunnel(this.heldItem.stack, side.getOpposite(), false);
               if (tryExportingToBeltFunnel != null) {
                  if (tryExportingToBeltFunnel.getCount() != this.heldItem.stack.getCount()) {
                     if (tryExportingToBeltFunnel.isEmpty()) {
                        this.heldItem = null;
                     } else {
                        this.heldItem.stack = tryExportingToBeltFunnel;
                     }

                     this.notifyUpdate();
                     return;
                  }

                  if (!tryExportingToBeltFunnel.isEmpty()) {
                     return;
                  }
               }

               BlockPos nextPosition = this.worldPosition.relative(side);
               DirectBeltInputBehaviour directBeltInputBehaviour = (DirectBeltInputBehaviour)BlockEntityBehaviour.get(
                  this.level, nextPosition, DirectBeltInputBehaviour.TYPE
               );
               if (directBeltInputBehaviour == null) {
                  if (!BlockHelper.hasBlockSolidSide(this.level.getBlockState(nextPosition), this.level, nextPosition, side.getOpposite())) {
                     ItemStack ejected = this.heldItem.stack;
                     Vec3 outPos = VecHelper.getCenterOf(this.worldPosition).add(Vec3.atLowerCornerOf(side.getNormal()).scale(0.75));
                     float movementSpeed = this.itemMovementPerTick();
                     Vec3 outMotion = Vec3.atLowerCornerOf(side.getNormal()).scale(movementSpeed).add(0.0, 0.125, 0.0);
                     outPos.add(outMotion.normalize());
                     ItemEntity entity = new ItemEntity(this.level, outPos.x, outPos.y + 0.375, outPos.z, ejected);
                     entity.setDeltaMovement(outMotion);
                     entity.setDefaultPickUpDelay();
                     entity.hurtMarked = true;
                     this.level.addFreshEntity(entity);
                     this.heldItem = null;
                     this.notifyUpdate();
                  }
               } else if (directBeltInputBehaviour.canInsertFromSide(side)) {
                  ItemStack returned = directBeltInputBehaviour.handleInsertion(this.heldItem.copy(), side, false);
                  if (returned.isEmpty()) {
                     if (this.level.getBlockEntity(nextPosition) instanceof RollTableBE) {
                        this.award(AllAdvancements.CHAINED_DRAIN);
                     }

                     this.heldItem = null;
                     this.notifyUpdate();
                  } else if (returned.getCount() != this.heldItem.stack.getCount()) {
                     this.heldItem.stack = returned;
                     this.notifyUpdate();
                  }
               }
            }
         } else {
            if (this.heldItem.prevBeltPosition < 0.5F && this.heldItem.beltPosition >= 0.5F) {
               if (!GenericItemEmptying.canItemBeEmptied(this.level, this.heldItem.stack)) {
                  return;
               }

               this.heldItem.beltPosition = 0.5F;
               if (onClient) {
                  return;
               }

               this.sendData();
            }
         }
      }
   }

   public void invalidate() {
      super.invalidate();
      this.invalidateCapabilities();
   }
}

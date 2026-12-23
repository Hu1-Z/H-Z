package com.github.talrey.createdeco.blocks;

import com.github.talrey.createdeco.BlockRegistry;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.api.packager.InventoryIdentifier;
import com.simibubi.create.api.packager.InventoryIdentifier.Bounds;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.foundation.ICapabilityProvider;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryWrapper;
import com.simibubi.create.foundation.utility.SameSizeCombinedInvWrapper;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class ShippingContainerBlock extends ItemVaultBlock {
   public final DyeColor COLOR;
   public static final SoundType SILENCED_METAL = new SoundType(
      0.1F,
      1.5F,
      SoundEvents.NETHERITE_BLOCK_BREAK,
      SoundEvents.NETHERITE_BLOCK_STEP,
      SoundEvents.NETHERITE_BLOCK_PLACE,
      SoundEvents.NETHERITE_BLOCK_HIT,
      SoundEvents.NETHERITE_BLOCK_FALL
   );

   public ShippingContainerBlock(Properties properties, DyeColor color) {
      super(properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(LARGE, false));
      this.COLOR = color;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder);
   }

   public static DyeColor getColor(BlockState state) {
      return state.getBlock() instanceof ShippingContainerBlock scb ? scb.COLOR : DyeColor.BLUE;
   }

   public boolean isSameType(BlockState other) {
      return other.getBlock() instanceof ShippingContainerBlock container && container.COLOR == this.COLOR;
   }

   public static boolean isVault(BlockState state) {
      return state.getBlock() instanceof ShippingContainerBlock;
   }

   public static boolean isLarge(BlockState state) {
      return !isVault(state) ? false : (Boolean)state.getValue(LARGE);
   }

   @Nullable
   public static Axis getVaultBlockAxis(BlockState state) {
      return !isVault(state) ? null : (Axis)state.getValue(HORIZONTAL_AXIS);
   }

   public BlockEntityType<? extends ItemVaultBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends ItemVaultBlockEntity>)BlockRegistry.CONTAINER_ENTITIES.get(this.COLOR).get();
   }

   public static class Entity extends ItemVaultBlockEntity {
      public Entity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
         super(type, pos, state);
      }

      public static void registerCapabilities(RegisterCapabilitiesEvent event) {
         for (BlockEntityEntry<ShippingContainerBlock.Entity> vault : BlockRegistry.CONTAINER_ENTITIES.values()) {
            event.registerBlockEntity(ItemHandler.BLOCK, (BlockEntityType)vault.get(), (be, context) -> {
               be.initCapability();
               return be.itemCapability == null ? null : (IItemHandler)be.itemCapability.getCapability();
            });
         }
      }

      public InventoryIdentifier getInvId() {
         this.initCapability();
         return this.invId;
      }

      public ShippingContainerBlock.Entity getControllerBE() {
         if (this.isController()) {
            return this;
         } else {
            return this.level.getBlockEntity(this.controller) instanceof ShippingContainerBlock.Entity entity ? entity : null;
         }
      }

      protected void updateConnectivity() {
         this.updateConnectivity = false;
         if (!this.level.isClientSide()) {
            if (this.isController()) {
               ConnectivityHandler.formMulti(this);
            }
         }
      }

      public void notifyMultiUpdated() {
         BlockState state = this.getBlockState();
         if (ShippingContainerBlock.isVault(state)) {
            this.level.setBlock(this.getBlockPos(), (BlockState)state.setValue(ItemVaultBlock.LARGE, this.radius > 2), 6);
         }

         super.notifyMultiUpdated();
      }

      public void removeController(boolean keepContents) {
         BlockState state = this.getBlockState();
         if (ShippingContainerBlock.isVault(state)) {
            state = (BlockState)state.setValue(ItemVaultBlock.LARGE, false);
            this.getLevel().setBlock(this.worldPosition, state, 22);
         }

         super.removeController(keepContents);
      }

      private void initCapability() {
         if (this.itemCapability == null || this.itemCapability.getCapability() == null) {
            if (!this.isController()) {
               ShippingContainerBlock.Entity controllerBE = this.getControllerBE();
               if (controllerBE != null) {
                  controllerBE.initCapability();
                  this.itemCapability = ICapabilityProvider.of(() -> {
                     if (controllerBE.isRemoved()) {
                        return null;
                     } else {
                        return controllerBE.itemCapability == null ? null : (IItemHandler)controllerBE.itemCapability.getCapability();
                     }
                  });
                  this.invId = controllerBE.invId;
               }
            } else {
               boolean alongZ = ItemVaultBlock.getVaultBlockAxis(this.getBlockState()) == Axis.Z;
               IItemHandlerModifiable[] invs = new IItemHandlerModifiable[this.length * this.radius * this.radius];

               for (int yOffset = 0; yOffset < this.length; yOffset++) {
                  for (int xOffset = 0; xOffset < this.radius; xOffset++) {
                     for (int zOffset = 0; zOffset < this.radius; zOffset++) {
                        BlockPos vaultPos = alongZ
                           ? this.worldPosition.offset(xOffset, zOffset, yOffset)
                           : this.worldPosition.offset(yOffset, xOffset, zOffset);
                        ShippingContainerBlock.Entity vaultAt = (ShippingContainerBlock.Entity)ConnectivityHandler.partAt(
                           this.getType(), this.getLevel(), vaultPos
                        );
                        invs[yOffset * this.radius * this.radius + xOffset * this.radius + zOffset] = vaultAt != null
                           ? vaultAt.inventory
                           : new ItemStackHandler();
                     }
                  }
               }

               this.itemCapability = ICapabilityProvider.of(new VersionedInventoryWrapper(SameSizeCombinedInvWrapper.create(invs)));
               BlockPos farCorner = alongZ
                  ? this.worldPosition.offset(this.radius, this.radius, this.length)
                  : this.worldPosition.offset(this.length, this.radius, this.radius);
               BoundingBox bounds = BoundingBox.fromCorners(this.worldPosition, farCorner);
               this.invId = new Bounds(bounds);
            }
         }
      }
   }
}

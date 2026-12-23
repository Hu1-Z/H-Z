package com.copycatsplus.copycats.foundation.copycat;

import com.copycatsplus.copycats.utility.BlockEntityUtils;
import com.copycatsplus.copycats.utility.ItemUtils;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.api.schematic.nbt.PartialSafeNBT;
import com.simibubi.create.api.schematic.requirement.SpecialBlockEntityItemRequirement;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.redstone.RoseQuartzLampBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.foundation.blockEntity.IMergeableBE;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.data.Iterate;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface ICopycatBlockEntity extends SpecialBlockEntityItemRequirement, TransformableBlockEntity, PartialSafeNBT, IMergeableBE {
   void notifyUpdate();

   Level getLevel();

   BlockPos getBlockPos();

   BlockState getBlockState();

   HolderGetter<Block> blockHolderGetter();

   void setBlockState(BlockState var1);

   void setLevel(Level var1);

   BlockState getMaterial();

   ItemStack getConsumedItem();

   boolean isCTEnabled();

   @OverrideOnly
   void setMaterialInternal(BlockState var1);

   @OverrideOnly
   void setConsumedItemInternal(ItemStack var1);

   @OverrideOnly
   void setCTEnabledInternal(boolean var1);

   default void init() {
      this.setMaterialInternal(AllBlocks.COPYCAT_BASE.getDefaultState());
      this.setConsumedItemInternal(ItemStack.EMPTY);
      this.setCTEnabledInternal(true);
   }

   default void onLoad() {
      BlockEntityUtils.updateLight((BlockEntity)this);
   }

   default ICopycatBlock getBlock() {
      return this.getBlockState().getBlock() instanceof ICopycatBlock copycatBlock ? copycatBlock : new ICopycatBlock() {};
   }

   default boolean hasCustomMaterial() {
      return !AllBlocks.COPYCAT_BASE.has(this.getMaterial());
   }

   default void setMaterial(BlockState blockState) {
      BlockState wrapperState = this.getBlockState();
      if (!this.getMaterial().is(blockState.getBlock())) {
         for (Direction side : Iterate.directions) {
            BlockPos neighbour = this.getBlockPos().relative(side);
            BlockState neighbourState = this.getLevel().getBlockState(neighbour);
            if (neighbourState == wrapperState && this.getLevel().getBlockEntity(neighbour) instanceof ICopycatBlockEntity cbe) {
               BlockState otherMaterial = cbe.getMaterial();
               if (otherMaterial.is(blockState.getBlock())) {
                  blockState = otherMaterial;
                  break;
               }
            }
         }
      }

      this.setMaterialInternal(blockState);
      BlockEntityUtils.redraw((BlockEntity)this);
   }

   default boolean cycleMaterial() {
      BlockState material = this.getMaterial();
      if (material.hasProperty(TrapDoorBlock.HALF) && material.getOptionalValue(TrapDoorBlock.OPEN).orElse(false)) {
         this.setMaterial((BlockState)material.cycle(TrapDoorBlock.HALF));
      } else if (material.hasProperty(BlockStateProperties.FACING)) {
         this.setMaterial((BlockState)material.cycle(BlockStateProperties.FACING));
      } else if (material.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
         this.setMaterial(
            (BlockState)material.setValue(
               BlockStateProperties.HORIZONTAL_FACING, ((Direction)material.getValue(BlockStateProperties.HORIZONTAL_FACING)).getClockWise()
            )
         );
      } else if (material.hasProperty(BlockStateProperties.AXIS)) {
         this.setMaterial((BlockState)material.cycle(BlockStateProperties.AXIS));
      } else if (material.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
         this.setMaterial((BlockState)material.cycle(BlockStateProperties.HORIZONTAL_AXIS));
      } else if (material.hasProperty(BlockStateProperties.LIT)) {
         this.setMaterial((BlockState)material.cycle(BlockStateProperties.LIT));
      } else {
         if (!material.hasProperty(RoseQuartzLampBlock.POWERING)) {
            return false;
         }

         this.setMaterial((BlockState)material.cycle(RoseQuartzLampBlock.POWERING));
      }

      return true;
   }

   default void setConsumedItem(ItemStack stack) {
      this.setConsumedItemInternal(ItemUtils.copyStackWithSize(stack, 1));
      this.notifyUpdate();
   }

   default void setCTEnabled(boolean value) {
      this.setCTEnabledInternal(value);
      this.notifyUpdate();
   }

   default ItemRequirement getRequiredItems(BlockState state) {
      return this.getConsumedItem().isEmpty() ? ItemRequirement.NONE : new ItemRequirement(ItemUseType.CONSUME, this.getConsumedItem());
   }

   default void accept(BlockEntity other) {
      if (other instanceof ICopycatBlockEntity be) {
         this.setMaterial(be.getMaterial());
         this.setConsumedItem(be.getConsumedItem());
         this.setCTEnabled(be.isCTEnabled());
         BlockEntityUtils.redraw((BlockEntity)this);
      }
   }

   default void transform(BlockEntity blockEntity, StructureTransform transform) {
      this.setMaterialInternal(transform.apply(this.getMaterial()));
      this.notifyUpdate();
   }

   static void read(ICopycatBlockEntity self, CompoundTag tag, Provider registries, boolean clientPacket) {
      if (tag.contains("EnableCT")) {
         self.setCTEnabled(tag.getBoolean("EnableCT"));
      } else {
         self.setCTEnabled(true);
      }

      self.setConsumedItem(ItemStack.parseOptional(registries, tag.getCompound("Item")));
      BlockState prevMaterial = self.getMaterial();
      if (!tag.contains("Material")) {
         self.setConsumedItem(ItemStack.EMPTY);
      } else {
         self.setMaterialInternal(NbtUtils.readBlockState(self.blockHolderGetter(), tag.getCompound("Material")));
         if (self.getMaterial() != null && !clientPacket) {
            BlockState blockState = self.getBlockState();
            if (blockState == null) {
               return;
            }

            if (!(blockState.getBlock() instanceof ICopycatBlock cb)) {
               return;
            }

            BlockState acceptedBlockState = cb.getAcceptedBlockState(self.getLevel(), self.getBlockPos(), self.getConsumedItem(), null);
            if (acceptedBlockState != null && self.getMaterial().is(acceptedBlockState.getBlock())) {
               return;
            }

            self.setConsumedItem(ItemStack.EMPTY);
            self.setMaterialInternal(AllBlocks.COPYCAT_BASE.getDefaultState());
         }

         if (prevMaterial != self.getMaterial()) {
            BlockEntityUtils.redraw((BlockEntity)self);
         }
      }
   }

   static void writeSafe(ICopycatBlockEntity self, CompoundTag tag, Provider registries) {
      ItemStack stackWithoutNBT = self.getConsumedItem().copy();
      ItemStack stackWithoutComponents = new ItemStack(stackWithoutNBT.getItemHolder(), stackWithoutNBT.getCount(), DataComponentPatch.EMPTY);
      BlockEntityUtils.saveMetadata((BlockEntity)self, tag);
      write(tag, stackWithoutComponents, self.getMaterial(), registries, self.isCTEnabled());
   }

   static void write(ICopycatBlockEntity self, CompoundTag tag, Provider registries, boolean clientPacket) {
      write(tag, self.getConsumedItem(), self.getMaterial(), registries, self.isCTEnabled());
   }

   @Internal
   static void write(CompoundTag tag, ItemStack stack, BlockState material, Provider registries, boolean enableCT) {
      tag.put("Item", ItemUtils.serializeNBT(stack, registries));
      tag.put("Material", NbtUtils.writeBlockState(material));
      tag.putBoolean("EnableCT", enableCT);
   }
}

package com.railwayteam.railways.content.buffer.headstock;

import com.railwayteam.railways.content.buffer.DyeableBlockEntity;
import com.railwayteam.railways.content.buffer.IMaterialAdaptingBuffer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class HeadstockBlockEntity extends DyeableBlockEntity implements IMaterialAdaptingBuffer {
   protected BlockState material = Blocks.SPRUCE_PLANKS.defaultBlockState();

   public HeadstockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @NotNull
   @Override
   public BlockState getMaterial() {
      return this.material;
   }

   public InteractionResult applyMaterialIfValid(ItemStack stack) {
      if (stack.getItem() instanceof BlockItem blockItem) {
         BlockState material = blockItem.getBlock().defaultBlockState();
         if (material == this.material) {
            return InteractionResult.PASS;
         }

         if (!material.is(BlockTags.PLANKS)) {
            return InteractionResult.PASS;
         }

         if (this.level.isClientSide() && !this.isVirtual()) {
            return InteractionResult.SUCCESS;
         }

         this.material = material;
         this.notifyUpdate();
         this.level.levelEvent(2001, this.worldPosition, Block.getId(material));
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   protected void read(CompoundTag compound, Provider lookupProvider, boolean clientPacket) {
      super.read(compound, lookupProvider, clientPacket);
      BlockState prevMaterial = this.material;
      if (compound.contains("Material")) {
         this.material = NbtUtils.readBlockState(this.blockHolderGetter(), compound.getCompound("Material"));
         if (this.material.isAir()) {
            this.material = Blocks.SPRUCE_PLANKS.defaultBlockState();
         }

         if (clientPacket && prevMaterial != this.material) {
            this.redraw();
         }
      }
   }

   @Override
   public void write(CompoundTag compound, Provider lookupProvider, boolean clientPacket) {
      super.write(compound, lookupProvider, clientPacket);
      compound.put("Material", NbtUtils.writeBlockState(this.material));
   }
}

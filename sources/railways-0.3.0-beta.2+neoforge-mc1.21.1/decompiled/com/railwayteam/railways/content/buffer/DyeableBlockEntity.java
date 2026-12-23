package com.railwayteam.railways.content.buffer;

import com.railwayteam.railways.util.BlockStateUtils;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DyeableBlockEntity extends SmartBlockEntity implements IDyedBuffer {
   @Nullable
   protected DyeColor color;

   public DyeableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Nullable
   @Override
   public DyeColor getColor() {
      return this.color;
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
   }

   protected void write(CompoundTag tag, Provider lookupProvider, boolean clientPacket) {
      super.write(tag, lookupProvider, clientPacket);
      if (this.color != null) {
         tag.putInt("Color", this.color.getId());
      }
   }

   protected void read(CompoundTag tag, Provider lookupProvider, boolean clientPacket) {
      super.read(tag, lookupProvider, clientPacket);
      DyeColor prevColor = this.color;
      if (tag.contains("Color")) {
         this.color = DyeColor.byId(tag.getInt("Color"));
      } else {
         this.color = null;
      }

      if (clientPacket && prevColor != this.color) {
         this.redraw();
      }
   }

   protected void redraw() {
      if (this.hasLevel()) {
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 16);
         this.level.getChunkSource().getLightEngine().checkBlock(this.worldPosition);
      }
   }

   public InteractionResult applyDyeIfValid(ItemStack stack) {
      if (stack.getItem() instanceof DyeItem dyeItem) {
         DyeColor color = dyeItem.getDyeColor();
         if (color == this.color) {
            return InteractionResult.PASS;
         }

         if (this.level.isClientSide() && !this.isVirtual()) {
            return InteractionResult.SUCCESS;
         }

         this.color = color;
         this.notifyUpdate();
         this.level.levelEvent(2001, this.worldPosition, Block.getId(BlockStateUtils.getWoolBlock(color).defaultBlockState()));
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }
}

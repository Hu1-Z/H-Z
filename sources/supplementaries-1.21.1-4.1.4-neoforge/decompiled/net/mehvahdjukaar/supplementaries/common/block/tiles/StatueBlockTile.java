package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.supplementaries.common.block.blocks.NoticeBoardBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.StatueBlock;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.common.utils.StatueSkins;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class StatueBlockTile extends ItemDisplayTile {
   private StatueBlockTile.StatuePose pose = StatueBlockTile.StatuePose.STANDING;
   private boolean isWaving = false;
   private BlockState candle = null;

   public StatueBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.STATUE_TILE.get(), pos, state);
   }

   public StatueBlockTile.StatuePose getPose() {
      return this.pose;
   }

   public boolean isWaving() {
      return this.isWaving;
   }

   public BlockState hasCandle() {
      return this.candle;
   }

   @Nullable
   public ResolvableProfile getPlayerSkin() {
      return this.hasCustomName() ? StatueSkins.get(this.getCustomName().getString()) : null;
   }

   public void clientSideUpdateWhenChanged(Provider registries) {
      super.clientSideUpdateWhenChanged(registries);
      ItemStack stack = this.getDisplayedItem();
      this.pose = StatueBlockTile.StatuePose.getPose(stack);
      this.isWaving = (Boolean)this.getBlockState().getValue(StatueBlock.POWERED);
      if (this.pose == StatueBlockTile.StatuePose.CANDLE) {
         Block b = ((BlockItem)stack.getItem()).getBlock();
         if (!(b instanceof CandleBlock)) {
            b = Blocks.CANDLE;
         }

         this.candle = (BlockState)b.defaultBlockState().setValue(CandleBlock.LIT, true);
      }
   }

   public void serverSideUpdateWhenChanged(Provider registries) {
      super.serverSideUpdateWhenChanged(registries);
      boolean flag = StatueBlockTile.StatuePose.getPose(this.getDisplayedItem()) == StatueBlockTile.StatuePose.CANDLE;
      if (flag != (Boolean)this.getBlockState().getValue(StatueBlock.LIT)) {
         this.level.setBlockAndUpdate(this.getBlockPos(), (BlockState)this.getBlockState().setValue(StatueBlock.LIT, flag));
      }
   }

   public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
      return this.canPlaceItem(index, stack);
   }

   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
      return true;
   }

   public Direction getDirection() {
      return (Direction)this.getBlockState().getValue(NoticeBoardBlock.FACING);
   }

   public enum StatuePose {
      STANDING,
      HOLDING,
      CANDLE,
      SWORD,
      TOOL,
      GLOBE,
      SEPIA_GLOBE;

      public static StatueBlockTile.StatuePose getPose(ItemStack stack) {
         if (stack.isEmpty()) {
            return STANDING;
         } else {
            Item i = stack.getItem();
            if (MiscUtils.isSword(i)) {
               return SWORD;
            } else if (MiscUtils.isTool(i)) {
               return TOOL;
            } else if (i == ModRegistry.GLOBE_ITEM.get()) {
               return GLOBE;
            } else if (i == ModRegistry.GLOBE_SEPIA_ITEM.get()) {
               return SEPIA_GLOBE;
            } else {
               return stack.is(ItemTags.CANDLES) ? CANDLE : HOLDING;
            }
         }
      }

      public boolean isGlobe() {
         return this == GLOBE || this == SEPIA_GLOBE;
      }
   }
}

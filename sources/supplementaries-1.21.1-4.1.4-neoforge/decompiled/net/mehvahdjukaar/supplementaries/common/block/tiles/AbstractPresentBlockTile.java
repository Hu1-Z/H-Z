package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.OpenableContainerBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.IWeakContainer;
import net.mehvahdjukaar.supplementaries.common.items.PresentItem;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractPresentBlockTile extends OpenableContainerBlockTile implements IWeakContainer {
   protected AbstractPresentBlockTile(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState state) {
      super(blockEntityType, pos, state, 1);
   }

   public abstract InteractionResult interact(Level var1, BlockPos var2, BlockState var3, Player var4);

   protected void updateBlockState(BlockState state, boolean b) {
   }

   protected void playOpenSound(BlockState state) {
   }

   protected void playCloseSound(BlockState state) {
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      return MiscUtils.isAllowedInShulker(stack, this.level) && !(stack.getItem() instanceof PresentItem);
   }

   public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
      return false;
   }

   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
      return false;
   }
}

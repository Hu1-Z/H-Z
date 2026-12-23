package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SignPostBlockTile;
import net.mehvahdjukaar.supplementaries.integration.platform.FramedBlocksCompatImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class FramedBlocksCompat {
   public static BlockState getFramedFence() {
      return FramedBlocksCompatImpl.getFramedFence();
   }

   public static Block tryGettingFramedBlock(Block var0, Level var1, BlockPos var2) {
      return FramedBlocksCompatImpl.tryGettingFramedBlock(var0, var1, var2);
   }

   public static boolean interactWithFramedSignPost(SignPostBlockTile var0, Player var1, InteractionHand var2, ItemStack var3, Level var4, BlockPos var5) {
      return FramedBlocksCompatImpl.interactWithFramedSignPost(var0, var1, var2, var3, var4, var5);
   }

   public static ExtraModelData getModelData(BlockState var0) {
      return FramedBlocksCompatImpl.getModelData(var0);
   }
}

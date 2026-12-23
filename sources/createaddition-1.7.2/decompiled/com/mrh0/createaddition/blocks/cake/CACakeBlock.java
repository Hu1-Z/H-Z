package com.mrh0.createaddition.blocks.cake;

import com.mrh0.createaddition.datagen.Models.BlockGenHelper;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder.PartBuilder;

public class CACakeBlock extends CakeBlock {
   public CACakeBlock(Properties props) {
      super(props);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      return level.isClientSide ? InteractionResult.CONSUME : eat(level, pos, state, player);
   }

   protected static InteractionResult eat(LevelAccessor world, BlockPos pos, BlockState state, Player player) {
      if (!player.canEat(false)) {
         return InteractionResult.PASS;
      }

      player.awardStat(Stats.EAT_CAKE_SLICE);
      player.getFoodData().eat(3, 0.3F);
      int i = (Integer)state.getValue(BITES);
      if (i < 6) {
         world.setBlock(pos, (BlockState)state.setValue(BITES, i + 1), 3);
      } else {
         world.removeBlock(pos, false);
      }

      return InteractionResult.SUCCESS;
   }

   public static <T extends Block> void makeBlockState(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider provider) {
      BlockModelProvider models = provider.models();
      String basePath = "block/" + BlockGenHelper.getBlockName((Block)ctx.get()) + "/";
      MultiPartBlockStateBuilder builder = provider.getMultipartBuilder((Block)ctx.get());

      for (Integer bytes : BITES.getPossibleValues()) {
         if (bytes == 0) {
            ((PartBuilder)builder.part()
                  .modelFile(models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePath + "cake")))
                  .addModel())
               .condition(BITES, new Integer[]{0})
               .end();
         } else {
            ((PartBuilder)builder.part()
                  .modelFile(models.getExistingFile(ResourceLocation.fromNamespaceAndPath("createaddition", basePath + "slice" + bytes)))
                  .addModel())
               .condition(BITES, new Integer[]{bytes})
               .end();
         }
      }
   }
}

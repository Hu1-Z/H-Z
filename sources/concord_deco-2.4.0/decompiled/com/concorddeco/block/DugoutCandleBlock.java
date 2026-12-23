package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class DugoutCandleBlock extends DecoStructureBlock {
   public static final BooleanProperty LIT = BooleanProperty.create("lit");
   public static final int LIGHT = 12;
   private static final double FLAME_HEIGHT = 6.3;

   public DugoutCandleBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   public static int light(BlockState state) {
      return state.getValue(LIT) ? 12 : 0;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LIT});
   }

   @Override
   public BlockState stateFor(Direction facing, int cell) {
      return (BlockState)super.stateFor(facing, cell).setValue(LIT, true);
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!player.getItemInHand(hand).isEmpty()) {
         return InteractionResult.PASS;
      }

      if (!level.isClientSide) {
         boolean lit = !(Boolean)state.getValue(LIT);
         level.setBlock(anchor, (BlockState)state.setValue(LIT, lit), 3);
         level.playSound(null, anchor, lit ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(LIT)) {
         double x = pos.getX() + 0.5;
         double y = pos.getY() + 0.39375;
         double z = pos.getZ() + 0.5;
         if (random.nextFloat() < 0.3F) {
            level.addParticle(ParticleTypes.SMOKE, x, y + 0.05, z, 0.0, 0.0, 0.0);
            if (random.nextFloat() < 0.17F) {
               level.playLocalSound(x, y, z, SoundEvents.CANDLE_AMBIENT, SoundSource.BLOCKS, 1.0F + random.nextFloat(), random.nextFloat() * 0.7F + 0.3F, false);
            }
         }

         level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0, 0.0, 0.0);
      }
   }
}

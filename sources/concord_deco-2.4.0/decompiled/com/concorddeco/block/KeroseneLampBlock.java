package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class KeroseneLampBlock extends DecoStructureBlock {
   public static final BooleanProperty LIT = BooleanProperty.create("lit");
   public static final int WICK_STEPS = 4;
   public static final IntegerProperty WICK = IntegerProperty.create("wick", 1, 4);

   public KeroseneLampBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   public static int light(BlockState state) {
      return state.getValue(LIT) ? 3 + 3 * (Integer)state.getValue(WICK) : 0;
   }

   public static String modelPath(DecoBlock definition, boolean lit) {
      return "block/" + definition.path() + (lit ? "" : "_off");
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LIT, WICK});
   }

   @Override
   public BlockState stateFor(Direction facing, int cell) {
      return (BlockState)((BlockState)super.stateFor(facing, cell).setValue(LIT, true)).setValue(WICK, 3);
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!player.getItemInHand(hand).isEmpty()) {
         return InteractionResult.PASS;
      }

      if (!level.isClientSide) {
         if (player.isSecondaryUseActive()) {
            int wick = (Integer)state.getValue(WICK) % 4 + 1;
            level.setBlock(anchor, (BlockState)state.setValue(WICK, wick), 3);
            level.playSound(null, anchor, (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.3F, 0.6F + 0.2F * wick);
            player.displayClientMessage(Component.translatable("message.concord_deco.kerosene_lamp.wick", new Object[]{wick, 4}), true);
         } else {
            boolean lit = !(Boolean)state.getValue(LIT);
            level.setBlock(anchor, (BlockState)state.setValue(LIT, lit), 3);
            level.playSound(null, anchor, lit ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
         }
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }
}

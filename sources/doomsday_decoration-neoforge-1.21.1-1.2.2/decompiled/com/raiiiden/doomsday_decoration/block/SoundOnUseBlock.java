package com.raiiiden.doomsday_decoration.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class SoundOnUseBlock extends FacingWaterDecoBlock {
   private final Supplier<SoundEvent> sound;

   public SoundOnUseBlock(Properties props, ShapeProvider shape, boolean transparent, int light, boolean fluidOverlay, Supplier<SoundEvent> sound) {
      super(props, shape, transparent, light, fluidOverlay);
      this.sound = sound;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
      super.useWithoutItem(state, world, pos, player, hit);
      SoundEvent event = this.sound.get();
      if (!world.isClientSide()) {
         world.playSound(null, pos, event, SoundSource.NEUTRAL, 1.0F, 1.0F);
      } else {
         world.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), event, SoundSource.NEUTRAL, 1.0F, 1.0F, false);
      }

      return InteractionResult.SUCCESS;
   }
}

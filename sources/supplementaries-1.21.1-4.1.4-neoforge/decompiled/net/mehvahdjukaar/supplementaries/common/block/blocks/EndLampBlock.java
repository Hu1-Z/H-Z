package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class EndLampBlock extends Block {
   public static final EnumProperty<ModBlockProperties.Rune> RUNE = ModBlockProperties.RUNE;

   public EndLampBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(RUNE, ModBlockProperties.Rune.A));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{RUNE});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      RandomSource r = RandomSource.create(context.getClickedPos().asLong());
      return (BlockState)this.defaultBlockState().setValue(RUNE, ModBlockProperties.Rune.values()[r.nextInt(ModBlockProperties.Rune.values().length)]);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (!level.isClientSide) {
         int inc = player.isShiftKeyDown() ? -1 : 1;
         level.setBlockAndUpdate(
            pos,
            (BlockState)state.setValue(
               RUNE,
               ModBlockProperties.Rune.values()[(((ModBlockProperties.Rune)state.getValue(RUNE)).ordinal() + inc + ModBlockProperties.Rune.values().length)
                  % ModBlockProperties.Rune.values().length]
            )
         );
         level.playSound(null, pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 0.25F, 1.7F);
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.SUCCESS;
      }
   }
}

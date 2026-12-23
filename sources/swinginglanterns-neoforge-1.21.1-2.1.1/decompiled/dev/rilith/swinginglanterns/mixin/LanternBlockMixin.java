package dev.rilith.swinginglanterns.mixin;

import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.registry.SwingingLanternBlockEntityTypes;
import dev.rilith.swinginglanterns.util.LanternBlockEntityCreationGuard;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LanternBlock.class)
public abstract class LanternBlockMixin extends Block implements EntityBlock {
   protected LanternBlockMixin(Properties settings) {
      super(settings);
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      if (LanternBlockEntityCreationGuard.isCreating()) {
         return null;
      } else if (!state.hasProperty(LanternBlock.HANGING) || !(Boolean)state.getValue(LanternBlock.HANGING)) {
         return null;
      } else {
         return !SwingingLanternBlockEntityTypes.LANTERN.isValid(state) ? null : new SwingingLanternBlockEntity(pos, state);
      }
   }

   protected RenderShape getRenderShape(BlockState state) {
      return LanternChainHelper.shouldHideStaticLanternEntirely(state) ? RenderShape.INVISIBLE : super.getRenderShape(state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
      return null;
   }
}

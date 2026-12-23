package com.concorddeco.block;

import com.concorddeco.block.entity.PeriscopeBlockEntity;
import com.concorddeco.block.entity.PeriscopePartBlockEntity;
import com.concorddeco.client.sight.SightView;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class PeriscopePartBlock extends DecoStructureBlock {
   private final PeriscopePartBlock.Part part;

   public PeriscopePartBlock(Properties properties, DecoBlock definition, PeriscopePartBlock.Part part) {
      super(properties, definition);
      this.part = part;
   }

   public PeriscopePartBlock.Part part() {
      return this.part;
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.ENTITYBLOCK_ANIMATED;
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return (BlockEntity)(this.part == PeriscopePartBlock.Part.OCULUS ? new PeriscopeBlockEntity(pos, state) : new PeriscopePartBlockEntity(pos, state));
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return type != ModBlockEntities.PERISCOPE.get() ? null : (tickLevel, pos, tickState, eyepiece) -> eyepiece.tick();
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      boolean emptyHanded = hand == InteractionHand.MAIN_HAND && player.getItemInHand(hand).isEmpty();
      if (!emptyHanded && !player.isSecondaryUseActive()) {
         return InteractionResult.PASS;
      }

      Periscope.Assembly assembly = Periscope.containing(level, anchor);
      if (assembly == null) {
         if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.concord_deco.periscope.incomplete"), true);
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         if (level.isClientSide) {
            SightView.open(assembly.oculus());
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      }
   }

   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         Periscope.brokenAt(level, pos);
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public enum Part {
      OCULUS,
      TUBE,
      VISOR;
   }
}

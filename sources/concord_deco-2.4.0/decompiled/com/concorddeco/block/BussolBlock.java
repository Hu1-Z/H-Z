package com.concorddeco.block;

import com.concorddeco.block.entity.BussolBlockEntity;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.item.ArtilleryNotebookItem;
import com.concorddeco.util.Gunnery;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class BussolBlock extends TripodBlock {
   public BussolBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (level.getBlockEntity(anchor) instanceof BussolBlockEntity bussol) {
         if (!player.isSecondaryUseActive()) {
            return hand == InteractionHand.MAIN_HAND ? lookThrough(level, anchor) : InteractionResult.PASS;
         }

         ItemStack stack = player.getItemInHand(hand);
         if (!(stack.getItem() instanceof ArtilleryNotebookItem)) {
            return InteractionResult.PASS;
         }

         if (!level.isClientSide) {
            this.layOn(level, anchor, player, bussol, ArtilleryNotebookItem.target(stack));
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   private void layOn(Level level, BlockPos anchor, Player player, BussolBlockEntity bussol, Optional<BlockPos> target) {
      if (target.isEmpty()) {
         player.displayClientMessage(Component.translatable("message.concord_deco.bussol.no_target"), true);
      } else {
         bussol.setTarget(target.get());
         level.playSound(null, anchor, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.BLOCKS, 1.0F, 1.2F);
         Vec3 sight = bussol.sightPosition();
         Vec3 point = Gunnery.centreOf(target.get());
         player.displayClientMessage(
            Component.translatable(
               "message.concord_deco.bussol.laid", new Object[]{Gunnery.bearing(Gunnery.azimuth(sight, point)), Math.round(Gunnery.groundRange(sight, point))}
            ),
            true
         );
      }
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide && type == this.definition.animatedType() ? (tickLevel, pos, tickState, entity) -> {
         if (entity instanceof BussolBlockEntity bussol) {
            bussol.clientTick();
         }
      } : null;
   }
}

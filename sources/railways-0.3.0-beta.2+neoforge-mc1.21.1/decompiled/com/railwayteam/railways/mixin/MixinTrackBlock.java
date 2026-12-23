package com.railwayteam.railways.mixin;

import com.railwayteam.railways.content.bogey_menu.handler.BogeyMenuHandlerServer;
import com.railwayteam.railways.content.custom_tracks.CustomTrackBlock;
import com.railwayteam.railways.content.custom_tracks.casing.CasingCollisionUtils;
import com.railwayteam.railways.content.custom_tracks.monorail.MonorailTrackBlock;
import com.railwayteam.railways.content.roller_extensions.TrackReplacePaver;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.railwayteam.railways.registry.CRShapes;
import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import java.util.Optional;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TrackBlock.class, remap = false)
public class MixinTrackBlock {
   @Inject(method = "use", at = @At("HEAD"), cancellable = true, remap = true)
   private void extendedUse(
      BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir
   ) {
      if (!(this instanceof MonorailTrackBlock)) {
         InteractionResult result = CustomTrackBlock.casingUse(state, world, pos, player, hand, hit);
         if (result != null) {
            cir.setReturnValue(result);
         }
      }
   }

   @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true, remap = true)
   private void railways$extendedUseItemOn(
      ItemStack stack,
      BlockState state,
      Level world,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit,
      CallbackInfoReturnable<ItemInteractionResult> cir
   ) {
      if (!(this instanceof MonorailTrackBlock)) {
         InteractionResult result = CustomTrackBlock.casingUse(state, world, pos, player, hand, hit);
         if (result != null) {
            if (result == InteractionResult.FAIL) {
               cir.setReturnValue(ItemInteractionResult.FAIL);
            } else if (result.consumesAction()) {
               cir.setReturnValue(ItemInteractionResult.sidedSuccess(world.isClientSide));
            } else {
               cir.setReturnValue(ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
            }
         }
      }
   }

   @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true, remap = true)
   private void railways$extendedUseWithoutItem(
      BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir
   ) {
      if (!(this instanceof MonorailTrackBlock)) {
         InteractionResult result = CustomTrackBlock.casingUse(state, world, pos, player, InteractionHand.MAIN_HAND, hit);
         if (result != null) {
            cir.setReturnValue(result);
         }
      }
   }

   @Inject(method = "getBogeyAnchor", at = @At("HEAD"), cancellable = true)
   private void placeCustomStyle(BlockGetter world, BlockPos pos, BlockState state, CallbackInfoReturnable<BlockState> cir) {
      if (BogeyMenuHandlerServer.getCurrentPlayer() != null) {
         Pair<BogeyStyle, BogeySize> styleData = BogeyMenuHandlerServer.getStyle(BogeyMenuHandlerServer.getCurrentPlayer());
         BogeyStyle style = (BogeyStyle)styleData.getFirst();
         TrackType trackType = ((TrackBlock)this).getMaterial().trackType;
         Optional<BogeyStyle> mappedStyleOptional = CRBogeyStyles.getMapped(style, trackType, true);
         if (mappedStyleOptional.isPresent()) {
            style = mappedStyleOptional.get();
         }

         BogeySize selectedSize = (BogeySize)styleData.getSecond();
         if (style != AllBogeyStyles.STANDARD) {
            BogeySize size = selectedSize != null ? selectedSize : (BogeySize)BogeySizes.allSortedIncreasing().get(0);

            for (int escape = BogeySizes.allSortedIncreasing().size(); !style.validSizes().contains(size); escape--) {
               if (escape < 0) {
                  return;
               }

               size = size.nextBySize();
            }

            Block block = style.getBlockForSize(size);
            cir.setReturnValue(
               (BlockState)block.defaultBlockState()
                  .setValue(BlockStateProperties.HORIZONTAL_AXIS, state.getValue(TrackBlock.SHAPE) == TrackShape.XO ? Axis.X : Axis.Z)
            );
         }
      }
   }

   @ModifyArg(
      method = "onPlace",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
      ),
      index = 2,
      remap = true
   )
   private int maybeMakeTickInstant(int original) {
      return TrackReplacePaver.tickInstantly ? 0 : original;
   }

   @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true, remap = true)
   private void casingCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext, CallbackInfoReturnable<VoxelShape> cir) {
      if (pLevel.getBlockEntity(pPos) instanceof TrackBlockEntity tbe && CasingCollisionUtils.shouldMakeCollision(tbe, pState)) {
         cir.setReturnValue(CRShapes.BOTTOM_SLAB);
      }
   }

   @Inject(method = "onRemove", at = @At("HEAD"), remap = true)
   private void removeCasingCollisions(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving, CallbackInfo ci) {
      if (pLevel.getBlockEntity(pPos) instanceof TrackBlockEntity tbe) {
         CasingCollisionUtils.manageTracks(tbe, true);
      }
   }
}

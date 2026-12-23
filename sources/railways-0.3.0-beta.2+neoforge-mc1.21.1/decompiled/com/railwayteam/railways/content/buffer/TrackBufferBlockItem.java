package com.railwayteam.railways.content.buffer;

import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackTargetingBlockItem;
import com.simibubi.create.content.trains.track.TrackBlockOutline.BezierPointSelection;
import com.simibubi.create.content.trains.track.TrackTargetingBlockItem.OverlapResult;
import com.simibubi.create.foundation.utility.CreateLang;
import com.tterrag.registrate.util.nullness.NonNullBiFunction;
import net.createmod.catnip.data.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TrackBufferBlockItem extends TrackTargetingBlockItem {
   public static <T extends Block> NonNullBiFunction<? super T, Properties, TrackTargetingBlockItem> ofType(EdgePointType<?> type) {
      return (b, p) -> new TrackBufferBlockItem(b, p, type);
   }

   public TrackBufferBlockItem(Block pBlock, Properties pProperties, EdgePointType<?> type) {
      super(pBlock, pProperties, type);
   }

   @Nullable
   protected BlockState getPlacementState(@NotNull BlockPlaceContext context) {
      if (context instanceof BufferBlockPlaceContext bufferContext && bufferContext.overrideBlock != null) {
         BlockState blockState = bufferContext.overrideBlock.getStateForPlacement(context);
         return blockState != null && this.canPlace(context, blockState) ? blockState : null;
      } else {
         return super.getPlacementState(context);
      }
   }

   private static boolean isOkShape(BlockState state) {
      TrackShape shape = (TrackShape)state.getValue(TrackBlock.SHAPE);

      return switch (shape) {
         case ZO, XO, PD, ND, TE, TN, TS, TW -> true;
         default -> false;
      };
   }

   public InteractionResult useOn(UseOnContext context) {
      ItemStack stack = context.getItemInHand();
      BlockPos pos = context.getClickedPos();
      Level level = context.getLevel();
      BlockState state = level.getBlockState(pos);
      Player player = context.getPlayer();
      if (player == null) {
         return InteractionResult.FAIL;
      } else if (!(state.getBlock() instanceof ITrackBlock track)) {
         return InteractionResult.PASS;
      } else {
         if (level.isClientSide) {
            return InteractionResult.SUCCESS;
         }

         Vec3 lookAngle = player.getLookAngle();
         Pair<Vec3, AxisDirection> nearestTrackAxis = track.getNearestTrackAxis(level, pos, state, lookAngle);
         boolean front = nearestTrackAxis.getSecond() == AxisDirection.NEGATIVE;
         Vec3 biasedDirection = ((Vec3)nearestTrackAxis.getFirst()).yRot(10.0F);
         Axis axis = Direction.getNearest(biasedDirection.x, biasedDirection.y, biasedDirection.z).getAxis();
         EdgePointType<?> type = this.getType(stack);
         MutableObject<OverlapResult> result = new MutableObject(null);
         withGraphLocation(level, pos, front, null, type, (overlap, location) -> result.setValue(overlap));
         if (((OverlapResult)result.getValue()).feedback != null) {
            player.displayClientMessage(
               CreateLang.translateDirect(((OverlapResult)result.getValue()).feedback, new Object[0]).withStyle(ChatFormatting.RED), true
            );
            AllSoundEvents.DENY.play(level, null, pos, 0.5F, 1.0F);
            return InteractionResult.FAIL;
         }

         if (!isOkShape(state)) {
            player.displayClientMessage(Component.translatable("railways.buffer.invalid_shape").withStyle(ChatFormatting.RED), true);
            AllSoundEvents.DENY.play(level, null, pos, 0.5F, 1.0F);
            return InteractionResult.FAIL;
         }

         CustomData existing = (CustomData)stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY);
         CompoundTag oldTeTag = existing.copyTag();
         CompoundTag teTag = new CompoundTag();
         if (oldTeTag.contains("Material", 10)) {
            teTag.put("Material", oldTeTag.get("Material"));
         }

         if (oldTeTag.contains("Color", 3)) {
            teTag.put("Color", oldTeTag.get("Color"));
         }

         teTag.putBoolean("TargetDirection", front);
         BlockPos placedPos = pos.above();
         Direction placeDirection = Direction.UP;
         TrackBufferBlock<?> overrideBlock = null;
         if (track.getMaterial().trackType == CRTrackMaterials.CRTrackType.NARROW_GAUGE) {
            overrideBlock = (TrackBufferBlock<?>)CRBlocks.TRACK_BUFFER_NARROW.get();
         } else if (track.getMaterial().trackType == CRTrackMaterials.CRTrackType.WIDE_GAUGE) {
            overrideBlock = (TrackBufferBlock<?>)CRBlocks.TRACK_BUFFER_WIDE.get();
         } else if (track.getMaterial().trackType == CRTrackMaterials.CRTrackType.MONORAIL) {
            overrideBlock = (TrackBufferBlock<?>)CRBlocks.TRACK_BUFFER_MONO.get();
            placedPos = context.getClickedFace() == Direction.DOWN ? pos.below() : pos.above();
            placeDirection = context.getClickedFace();
         }

         TrackBufferBlock<?> bufferBlock = overrideBlock != null ? overrideBlock : (TrackBufferBlock)this.getBlock();
         teTag.putString("id", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(bufferBlock.getBlockEntityType()).toString());
         teTag.put("TargetTrack", NbtUtils.writeBlockPos(pos.subtract(placedPos)));
         stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(teTag));
         TrackShape shape = (TrackShape)state.getValue(TrackBlock.SHAPE);
         boolean diagonal = shape == TrackShape.PD || shape == TrackShape.ND;
         InteractionResult useOn = this.place(
            BufferBlockPlaceContext.at(
               new BlockPlaceContext(context),
               placedPos,
               placeDirection,
               Direction.fromAxisAndDirection(axis, (AxisDirection)nearestTrackAxis.getSecond()),
               overrideBlock,
               diagonal
            )
         );
         teTag.remove("TargetTrack");
         teTag.remove("TargetDirection");
         return useOn;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public boolean useOnCurve(BezierPointSelection selection, ItemStack stack) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      Level level = mc.level;
      if (player != null) {
         player.displayClientMessage(CreateLang.translateDirect("track_target.invalid", new Object[0]).withStyle(ChatFormatting.RED), true);
         AllSoundEvents.DENY.play(level, player, player.position(), 0.5F, 1.0F);
         return false;
      } else {
         return false;
      }
   }
}

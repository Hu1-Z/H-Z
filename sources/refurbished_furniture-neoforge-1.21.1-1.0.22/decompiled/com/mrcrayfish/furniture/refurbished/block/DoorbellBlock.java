package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mrcrayfish.furniture.refurbished.blockentity.DoorbellBlockEntity;
import com.mrcrayfish.furniture.refurbished.client.FurnitureScreens;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class DoorbellBlock extends FurnitureHorizontalEntityBlock implements BlockTagSupplier {
   private static final MapCodec<DoorbellBlock> CODEC = simpleCodec(DoorbellBlock::new);

   public DoorbellBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH)).setValue(ENABLED, false)
      );
   }

   protected MapCodec<DoorbellBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(14.0, 4.0, 5.0, 16.0, 12.0, 11.0);
      return ImmutableMap.copyOf(
         states.stream()
            .collect(
               Collectors.toMap(state -> (BlockState)state, state -> VoxelShapeHelper.rotateHorizontally(baseShape, (Direction)state.getValue(DIRECTION)))
            )
      );
   }

   @Override
   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return state.getValue(ENABLED) ? 16 : 0;
   }

   @Override
   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public boolean canSurvive(BlockState state, LevelReader reader, BlockPos pos) {
      Direction facing = (Direction)state.getValue(DIRECTION);
      BlockPos relativePos = pos.relative(facing);
      return reader.getBlockState(relativePos).isFaceSturdy(reader, relativePos, facing.getOpposite());
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState relativeState, LevelAccessor level, BlockPos pos, BlockPos relativePos) {
      return !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, relativeState, level, pos, relativePos);
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack stack) {
      if (entity instanceof Player) {
         if (!level.isClientSide()) {
            if (level.getBlockEntity(pos) instanceof DoorbellBlockEntity doorbell) {
               doorbell.setOwner(entity.getUUID());
            }
         } else {
            FurnitureScreens.openNameableScreen(pos, Utils.translation("gui", "set_doorbell_name"), 32);
         }
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction face = context.getClickedFace();
      return face.getAxis().isHorizontal() ? (BlockState)this.defaultBlockState().setValue(DIRECTION, face.getOpposite()) : null;
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      if ((Boolean)state.getValue(ENABLED)) {
         return InteractionResult.CONSUME;
      } else if (level.getBlockEntity(pos) instanceof DoorbellBlockEntity doorbell && doorbell.isNodePowered()) {
         level.setBlock(pos, (BlockState)state.setValue(ENABLED, true), 3);
         level.scheduleTick(pos, this, 20);
         level.playSound(null, pos, (SoundEvent)ModSounds.BLOCK_DOORBELL_CHIME.get(), SoundSource.BLOCKS);
         level.updateNeighbourForOutputSignal(pos, this);
         doorbell.sendNotificationToOwner(player);
         return InteractionResult.sidedSuccess(level.isClientSide());
      } else {
         return InteractionResult.FAIL;
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(ENABLED)) {
         level.setBlock(pos, (BlockState)state.setValue(ENABLED, false), 3);
         level.updateNeighbourForOutputSignal(pos, this);
      }
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{ENABLED});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new DoorbellBlockEntity(pos, state);
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE);
   }
}

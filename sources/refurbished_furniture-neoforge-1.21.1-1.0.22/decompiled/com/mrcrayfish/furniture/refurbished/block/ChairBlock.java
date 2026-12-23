package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.core.ModTags;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.entity.Seat;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ChairBlock extends FurnitureHorizontalBlock implements BlockTagSupplier {
   private static final MapCodec<ChairBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(WoodType.CODEC.fieldOf("wood_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, ChairBlock::new)
   );
   public static final BooleanProperty TUCKED = BooleanProperty.create("tucked");
   private final WoodType type;

   public ChairBlock(WoodType type, Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH)).setValue(TUCKED, false)
      );
      this.type = type;
   }

   public WoodType getWoodType() {
      return this.type;
   }

   protected MapCodec<ChairBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape backrestShape = Block.box(12.0, 10.0, 2.0, 14.0, 20.0, 14.0);
      VoxelShape seatShape = Block.box(2.0, 8.0, 2.0, 14.0, 10.0, 14.0);
      VoxelShape backLeftLegShape = Shapes.box(0.75, 0.0, 0.75, 0.875, 0.5, 0.875);
      VoxelShape backRightLegShape = Shapes.box(0.75, 0.0, 0.125, 0.875, 0.5, 0.25);
      VoxelShape frontLeftLegShape = Shapes.box(0.125, 0.0, 0.75, 0.25, 0.5, 0.875);
      VoxelShape frontRightLegShape = Shapes.box(0.125, 0.0, 0.125, 0.25, 0.5, 0.25);
      VoxelShape chairShape = VoxelShapeHelper.combine(
         List.of(backrestShape, seatShape, backLeftLegShape, backRightLegShape, frontLeftLegShape, frontRightLegShape)
      );
      Builder<BlockState, VoxelShape> builder = new Builder();
      UnmodifiableIterator var10 = states.iterator();

      while (var10.hasNext()) {
         BlockState state = (BlockState)var10.next();
         Direction direction = (Direction)state.getValue(DIRECTION);
         VoxelShape rotatedChairShape = VoxelShapeHelper.rotateHorizontally(chairShape, direction);
         if ((Boolean)state.getValue(TUCKED)) {
            rotatedChairShape = rotatedChairShape.move(-0.5 * direction.getStepX(), 0.0, -0.5 * direction.getStepZ());
         }

         builder.put(state, rotatedChairShape);
      }

      return builder.build();
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbourBlock, BlockPos neighbourPos, boolean $$5) {
      if (!this.canTuck(state, level, pos) && (Boolean)state.getValue(TUCKED)) {
         level.setBlock(pos, (BlockState)state.setValue(TUCKED, false), 3);
      }
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      if (player.isCrouching() && Seat.availableAt(level, pos) && this.canTuck(state, level, pos)) {
         level.playSound(null, pos, (SoundEvent)ModSounds.BLOCK_CHAIR_SLIDE.get(), SoundSource.BLOCKS, 1.0F, 0.9F + 0.1F * level.random.nextFloat());
         level.setBlock(pos, (BlockState)state.setValue(TUCKED, !(Boolean)state.getValue(TUCKED)), 3);
         return InteractionResult.SUCCESS;
      } else {
         return !state.getValue(TUCKED) && Seat.sit(player, pos, Utils.pixels(10.0), ((Direction)state.getValue(DIRECTION)).getOpposite())
            ? InteractionResult.CONSUME
            : InteractionResult.SUCCESS;
      }
   }

   @Override
   protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{TUCKED});
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_AXE);
   }

   protected boolean canTuck(BlockState state, Level level, BlockPos pos) {
      BlockPos front = pos.relative(((Direction)state.getValue(DIRECTION)).getOpposite());
      return level.getBlockState(front).is(ModTags.Blocks.TUCKABLE);
   }
}

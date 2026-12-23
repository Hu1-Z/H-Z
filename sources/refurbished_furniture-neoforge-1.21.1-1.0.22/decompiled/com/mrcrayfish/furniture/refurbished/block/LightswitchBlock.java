package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.blockentity.LightswitchBlockEntity;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.data.DropWithName;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LightswitchBlock extends FurnitureAttachedFaceBlock implements EntityBlock, BlockTagSupplier, DropWithName {
   private static final MapCodec<LightswitchBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(MetalType.CODEC.fieldOf("metal_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, LightswitchBlock::new)
   );
   public static final BooleanProperty ENABLED = BlockStateProperties.ENABLED;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   protected final MetalType type;

   public LightswitchBlock(MetalType type, Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(FACING, Direction.NORTH))
                  .setValue(FACE, AttachFace.WALL))
               .setValue(ENABLED, false))
            .setValue(POWERED, false)
      );
      this.type = type;
   }

   public MetalType getMetalType() {
      return this.type;
   }

   protected MapCodec<LightswitchBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape wallShape = Block.box(14.0, 4.0, 5.0, 16.0, 12.0, 11.0);
      VoxelShape ceilingShape = Block.box(4.0, 14.0, 5.0, 12.0, 16.0, 11.0);
      VoxelShape floorShape = Block.box(4.0, 0.0, 5.0, 12.0, 2.0, 11.0);
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, state -> {
         Direction facing = (Direction)state.getValue(FACING);
         AttachFace face = (AttachFace)state.getValue(FACE);

         return switch (face) {
            case FLOOR -> VoxelShapeHelper.rotateHorizontally(floorShape, facing.getOpposite());
            case CEILING -> VoxelShapeHelper.rotateHorizontally(ceilingShape, facing.getOpposite());
            case WALL -> VoxelShapeHelper.rotateHorizontally(wallShape, facing.getOpposite());
            default -> throw new MatchException(null, null);
         };
      })));
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      boolean enabled = !(Boolean)state.getValue(ENABLED);
      level.setBlock(pos, (BlockState)state.setValue(ENABLED, enabled), 3);
      Vec3 sound = this.getPositionForSound(state, pos);
      level.playSound(null, sound.x, sound.y, sound.z, (SoundEvent)ModSounds.BLOCK_LIGHTSWITCH_FLICK.get(), SoundSource.BLOCKS, 0.7F, enabled ? 1.0F : 0.8F);
      return InteractionResult.sidedSuccess(level.isClientSide());
   }

   private Vec3 getPositionForSound(BlockState state, BlockPos pos) {
      Vec3 center = pos.getCenter();
      AttachFace face = (AttachFace)state.getValue(FACE);

      return switch (face) {
         case FLOOR -> center.subtract(0.0, 0.5, 0.0);
         case CEILING -> center.add(0.0, 0.5, 0.0);
         case WALL -> {
            Direction dir = ((Direction)state.getValue(FACING)).getOpposite();
            yield center.add(dir.getStepX() * 0.5, 0.0, dir.getStepZ() * 0.5);
         }
         default -> throw new MatchException(null, null);
      };
   }

   @Override
   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   @Override
   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return state.getValue(ENABLED) ? 1 : 0;
   }

   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      super.onRemove(state, level, pos, newState, isMoving);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{ENABLED});
      builder.add(new Property[]{POWERED});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new LightswitchBlockEntity(pos, state);
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE);
   }
}

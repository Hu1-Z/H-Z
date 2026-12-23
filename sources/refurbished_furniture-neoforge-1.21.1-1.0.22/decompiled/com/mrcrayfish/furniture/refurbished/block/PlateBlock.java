package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mrcrayfish.furniture.refurbished.blockentity.PlateBlockEntity;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.entity.Seat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class PlateBlock extends FallingBlock implements EntityBlock, BlockTagSupplier {
   private static final MapCodec<PlateBlock> CODEC = simpleCodec(PlateBlock::new);
   protected final Map<BlockState, VoxelShape> shapes = this.generateShapes(this.getStateDefinition().getPossibleStates());

   public PlateBlock(Properties properties) {
      super(properties);
   }

   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(3.0, 0.0, 3.0, 13.0, 1.5, 13.0);
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, state -> baseShape)));
   }

   protected MapCodec<PlateBlock> codec() {
      return CODEC;
   }

   public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
      return this.shapes.get(state);
   }

   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result
   ) {
      if (level.getBlockEntity(pos) instanceof PlateBlockEntity plate) {
         if (!level.isClientSide()) {
            if (player.getVehicle() instanceof Seat && plate.eat(player)) {
               return ItemInteractionResult.CONSUME;
            }

            if (plate.placeItem(player, stack)) {
               if (!player.isCreative()) {
                  stack.shrink(1);
               }

               return ItemInteractionResult.CONSUME;
            } else {
               return plate.popItem() ? ItemInteractionResult.CONSUME : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
         } else {
            return ItemInteractionResult.SUCCESS;
         }
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof Container container) {
         Containers.dropContents(level, pos, container);
         level.updateNeighbourForOutputSignal(pos, this);
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new PlateBlockEntity(pos, state);
   }

   protected void falling(FallingBlockEntity entity) {
      entity.disableDrop();
   }

   public void onBrokenAfterFall(Level level, BlockPos pos, FallingBlockEntity entity) {
      if (level instanceof ServerLevel serverLevel) {
         Vec3 center = Vec3.atBottomCenterOf(pos);
         serverLevel.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, this.defaultBlockState()), center.x, center.y + 0.0625, center.z, 10, 0.25, 0.25, 0.25, 0.0
         );
         serverLevel.playSound(null, center.x, center.y, center.z, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0F, 0.5F + 0.2F * level.random.nextFloat());
      }
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE);
   }
}

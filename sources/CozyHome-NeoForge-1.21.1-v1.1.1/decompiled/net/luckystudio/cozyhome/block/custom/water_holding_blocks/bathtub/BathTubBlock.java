package net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.AbstractWaterHoldingBlockEntity;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.block.util.ModLiquidCompat;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.enums.DoubleLongPart;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.luckystudio.cozyhome.block.util.interfaces.WaterHoldingBlock;
import net.luckystudio.cozyhome.entity.ModEntities;
import net.luckystudio.cozyhome.entity.custom.SeatEntity;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BathTubBlock extends BaseEntityBlock implements SimpleWaterloggedBlock, SeatBlock, WaterHoldingBlock {
   public static final MapCodec<BathTubBlock> CODEC = simpleCodec(BathTubBlock::new);
   public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS;
   public static final EnumProperty<DoubleLongPart> PART = ModProperties.DOUBLE_LONG_PART;
   public static final IntegerProperty LEVEL = ModProperties.FILLED_LEVEL_0_2;
   private static final VoxelShape[] SHAPES = new VoxelShape[8];

   public BathTubBlock(Properties settings) {
      super(settings);
      this.generateShapes();
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)super.defaultBlockState().setValue(TRIGGERED, false))
                        .setValue(WATERLOGGED, false))
                     .setValue(FACING, Direction.NORTH))
                  .setValue(CONTAINS, ContainsBlock.NONE))
               .setValue(PART, DoubleLongPart.FRONT))
            .setValue(LEVEL, 0)
      );
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new BathTubBlockEntity(pos, state);
   }

   protected MapCodec<BathTubBlock> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{TRIGGERED, WATERLOGGED, FACING, CONTAINS, PART, LEVEL}));
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPES[getShapeIndex((Direction)state.getValue(FACING), (DoubleLongPart)state.getValue(PART))];
   }

   private static int getShapeIndex(Direction facing, DoubleLongPart part) {
      return facing.get2DDataValue() + (part == DoubleLongPart.BACK ? 4 : 0);
   }

   private void generateShapes() {
      for (Direction direction : Plane.HORIZONTAL) {
         for (DoubleLongPart part : DoubleLongPart.values()) {
            SHAPES[getShapeIndex(direction, part)] = this.createShape(direction, part);
         }
      }
   }

   private VoxelShape createShape(Direction facing, DoubleLongPart part) {
      boolean front = part == DoubleLongPart.FRONT;
      VoxelShape topShape = Block.box(0.0, 10.0, 0.0, 16.0, 12.0, 16.0);
      int minX = 1;
      int maxX = 15;
      int minZ = 1;
      int maxZ = 15;
      switch (facing) {
         case WEST:
            if (front) {
               minX = 0;
            } else {
               maxX = 16;
            }
            break;
         case EAST:
            if (front) {
               maxX = 16;
            } else {
               minX = 0;
            }
            break;
         case NORTH:
            if (front) {
               minZ = 0;
            } else {
               maxZ = 16;
            }
            break;
         case SOUTH:
            if (front) {
               maxZ = 16;
            } else {
               minZ = 0;
            }
      }

      VoxelShape baseShape = Shapes.or(topShape, Block.box(minX, 1.0, minZ, maxX, 10.0, maxZ));
      int holeMinX = 2;
      int holeMaxX = 14;
      int holeMinZ = 2;
      int holeMaxZ = 14;
      switch (facing) {
         case WEST:
            if (front) {
               holeMinX = 0;
            } else {
               holeMaxX = 16;
            }
            break;
         case EAST:
            if (front) {
               holeMaxX = 16;
            } else {
               holeMinX = 0;
            }
            break;
         case NORTH:
            if (front) {
               holeMinZ = 0;
            } else {
               holeMaxZ = 16;
            }
            break;
         case SOUTH:
            if (front) {
               holeMaxZ = 16;
            } else {
               holeMinZ = 0;
            }
      }

      VoxelShape holeShape = Block.box(holeMinX, 2.0, holeMinZ, holeMaxX, 12.0, holeMaxZ);
      return Shapes.joinUnoptimized(baseShape, holeShape, BooleanOp.ONLY_FIRST);
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      if (direction != getDirectionTowardsOtherPart((DoubleLongPart)state.getValue(PART), (Direction)state.getValue(FACING))) {
         return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
      } else {
         return neighborState.is(this) && neighborState.getValue(PART) != state.getValue(PART) ? state : Blocks.AIR.defaultBlockState();
      }
   }

   private static Direction getDirectionTowardsOtherPart(DoubleLongPart part, Direction direction) {
      return part == DoubleLongPart.FRONT ? direction : direction.getOpposite();
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      Item item = stack.getItem();
      ContainsBlock contents = (ContainsBlock)state.getValue(CONTAINS);
      int level = (Integer)state.getValue(LEVEL);
      if (player.isSecondaryUseActive()) {
         BlockState stateToRun = state.getValue(PART) == DoubleLongPart.BACK ? state : getOtherPartState(state, world, pos);
         BlockPos posToRun = state.getValue(PART) == DoubleLongPart.BACK ? pos : getOtherPartPos(state, pos);
         return WaterHoldingBlock.toggleSwitch(stateToRun, world, posToRun, player);
      }

      if (WaterHoldingBlock.trySoup(item, world, pos, player, hand, contents)) {
         return ItemInteractionResult.SUCCESS;
      }

      if (item == Items.BUCKET && level >= 1) {
         ItemStack filledBucket = ModLiquidCompat.getFilledBucket(contents);
         if (filledBucket.isEmpty()) {
            return this.sitDownInBathtub(state, world, pos, player);
         }

         SoundEvent soundEvent = ModLiquidCompat.getBucketFillSound(contents);
         player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filledBucket));
         player.awardStat(Stats.USE_CAULDRON);
         player.awardStat(Stats.ITEM_USED.get(item));
         world.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
         if (level - 1 == 0) {
            world.setBlock(pos, (BlockState)((BlockState)state.setValue(LEVEL, 0)).setValue(CONTAINS, ContainsBlock.NONE), 3);
            world.setBlock(
               getOtherPartPos(state, pos),
               (BlockState)((BlockState)getOtherPartState(state, world, pos).setValue(LEVEL, 0)).setValue(CONTAINS, ContainsBlock.NONE),
               3
            );
         } else {
            world.setBlock(pos, (BlockState)state.setValue(LEVEL, level - 1), 3);
            world.setBlock(getOtherPartPos(state, pos), (BlockState)getOtherPartState(state, world, pos).setValue(LEVEL, level - 1), 3);
         }

         world.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
         return ItemInteractionResult.SUCCESS;
      } else {
         ContainsBlock bucketContents = ModLiquidCompat.getLiquidFromBucket(item);
         if (bucketContents != ContainsBlock.NONE && level < 2) {
            ContainsBlock newContents = bucketContents;
            if (contents != ContainsBlock.NONE && contents != newContents) {
               return this.sitDownInBathtub(state, world, pos, player);
            }

            SoundEvent soundEvent = ModLiquidCompat.getBucketEmptySound(newContents);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            world.setBlock(pos, (BlockState)((BlockState)state.setValue(LEVEL, level + 1)).setValue(CONTAINS, newContents), 3);
            world.setBlock(
               getOtherPartPos(state, pos),
               (BlockState)((BlockState)getOtherPartState(state, world, pos).setValue(LEVEL, level + 1)).setValue(CONTAINS, newContents),
               3
            );
            world.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
            world.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            return ItemInteractionResult.SUCCESS;
         } else {
            return this.sitDownInBathtub(state, world, pos, player);
         }
      }
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
      return state.getValue(PART) == DoubleLongPart.BACK && state.getValue(TRIGGERED)
         ? createTickerHelper(type, ModBlockEntityTypes.BATHTUB_BLOCK_ENTITY, AbstractWaterHoldingBlockEntity::tick)
         : null;
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      super.animateTick(state, world, pos, random);
      if (state.getValue(CONTAINS) == ContainsBlock.WATER
         && (Integer)state.getValue(LEVEL) > 0
         && world.getBlockState(pos.below()).getBlock() == Blocks.MAGMA_BLOCK) {
         float randomOffset = (float)(Math.random() * 0.5 - 0.25);
         world.addParticle(
            ParticleTypes.CAMPFIRE_COSY_SMOKE,
            pos.getX() + 0.5 + randomOffset,
            pos.getY() + this.getLiquidLevelHeight(state),
            pos.getZ() + 0.5 + randomOffset,
            0.0,
            0.0,
            0.0
         );
         world.addParticle(
            ParticleTypes.BUBBLE_COLUMN_UP,
            pos.getX() + 0.5 + randomOffset,
            pos.getY() + this.getLiquidLevelHeight(state),
            pos.getZ() + 0.5 + randomOffset,
            0.0,
            0.0,
            0.0
         );
      }
   }

   private ItemInteractionResult sitDownInBathtub(BlockState state, Level world, BlockPos pos, Player player) {
      if (world.isClientSide) {
         return ItemInteractionResult.SUCCESS;
      } else {
         AABB seatBox = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
         boolean occupied = !world.getEntities(null, seatBox, entity -> entity instanceof SeatEntity).isEmpty();
         if (occupied) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         } else {
            SeatEntity seat = new SeatEntity(ModEntities.SEAT_ENTITY, world);
            seat.setPos(pos.getX() + 0.5F, pos.getY(), pos.getZ() + 0.5F);
            seat.setYRot(this.getSeatRotation(state, world, pos));
            seat.absRotateTo(this.getSeatRotation(state, world, pos), 0.0F);
            if (!world.addFreshEntity(seat)) {
               return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            } else if (!player.startRiding(seat)) {
               seat.remove(RemovalReason.DISCARDED);
               return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            } else {
               return ItemInteractionResult.SUCCESS;
            }
         }
      }
   }

   public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
      if (!world.isClientSide && player.isCreative()) {
         DoubleLongPart tubPart = (DoubleLongPart)state.getValue(PART);
         if (tubPart == DoubleLongPart.FRONT) {
            BlockPos blockPos = pos.relative(getDirectionTowardsOtherPart(tubPart, (Direction)state.getValue(FACING)));
            BlockState blockState = world.getBlockState(blockPos);
            if (blockState.is(this) && blockState.getValue(PART) == DoubleLongPart.BACK) {
               world.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 35);
               world.levelEvent(player, 2001, blockPos, Block.getId(blockState));
            }
         }
      }

      return super.playerWillDestroy(world, pos, state, player);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction direction = ctx.getHorizontalDirection();
      BlockPos blockPos = ctx.getClickedPos();
      BlockPos blockPos2 = blockPos.relative(direction);
      Level world = ctx.getLevel();
      return world.getBlockState(blockPos2).canBeReplaced(ctx) && world.getWorldBorder().isWithinBounds(blockPos2)
         ? (BlockState)this.defaultBlockState().setValue(FACING, direction)
         : null;
   }

   public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
      super.setPlacedBy(world, pos, state, placer, itemStack);
      if (!world.isClientSide) {
         BlockPos backPos = pos.relative((Direction)state.getValue(FACING));
         boolean isWater = world.getFluidState(backPos).isSourceOfType(Fluids.WATER);
         BlockState backState = (BlockState)((BlockState)state.setValue(PART, DoubleLongPart.BACK)).setValue(WATERLOGGED, isWater);
         world.setBlock(backPos, backState, 3);
         world.blockUpdated(pos, Blocks.AIR);
         state.updateNeighbourShapes(world, pos, 3);
      }
   }

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   @Override
   public float getSeatRotation(BlockState state, Level world, BlockPos pos) {
      return ModProperties.setSeatRotationFromFacing(state) + (state.getValue(PART) == DoubleLongPart.FRONT ? 0 : 180);
   }

   @Override
   public float getSeatHeight(BlockState state) {
      return 0.2F;
   }

   public static BlockPos getOtherPartPos(BlockState state, BlockPos pos) {
      Direction facing = (Direction)state.getValue(FACING);
      return state.getValue(PART) == DoubleLongPart.FRONT ? pos.relative(facing) : pos.relative(facing.getOpposite());
   }

   public static BlockState getOtherPartState(BlockState state, Level world, BlockPos pos) {
      Direction facing = (Direction)state.getValue(FACING);
      BlockPos otherPartPos = state.getValue(PART) == DoubleLongPart.FRONT ? pos.relative(facing) : pos.relative(facing.getOpposite());
      return world.getBlockState(otherPartPos);
   }

   @Override
   public void setTriggered(BlockState state, Level world, BlockPos pos, boolean triggered) {
      world.setBlock(pos, (BlockState)state.setValue(TRIGGERED, triggered), 3);
      BlockPos otherPartPos = getOtherPartPos(state, pos);
      BlockState otherPartState = world.getBlockState(otherPartPos);
      if (otherPartState.is(this)) {
         world.setBlock(otherPartPos, (BlockState)otherPartState.setValue(TRIGGERED, triggered), 3);
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand_while_sneaking").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.toggle_switch")));
      tooltip.add(Component.translatable("tooltip.cozyhome.pulls_water_from").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.behind")));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.below")));
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   @Override
   public float getLiquidLevelHeight(BlockState state) {
      int level = (Integer)state.getValue(LEVEL);

      return switch (level) {
         case 0 -> 0.125F;
         case 1 -> 0.5F;
         case 2 -> 0.6875F;
         default -> throw new IllegalStateException("Unexpected value: " + level);
      };
   }

   @Override
   public List<Direction> getDirectionsToPull(BlockState state) {
      Direction behind = (Direction)state.getValue(FACING);
      return List.of(behind);
   }

   @Override
   public List<BlockPos> getPositionsToPull(BlockState state, Level world, BlockPos pos) {
      Direction behind = (Direction)state.getValue(FACING);
      BlockPos otherPartPos = getOtherPartPos(state, pos);
      return List.of(pos.relative(behind), pos.relative(behind, 2), pos.below(), pos.below(2), otherPartPos.below(), otherPartPos.below(2));
   }

   @Override
   public boolean isFull(BlockState state) {
      return (Integer)state.getValue(LEVEL) == 2;
   }

   @Override
   public void addLiquid(BlockState state, Level world, BlockPos pos, BlockState pullState, BlockPos pullPos) {
      int level = (Integer)state.getValue(LEVEL);
      int newLevel = Math.min(2, level + 1);
      ContainsBlock contains = ModLiquidCompat.getLiquidFromSource(pullState);
      if (contains != ContainsBlock.NONE && ModLiquidCompat.isValidLiquidSource(pullState, world)) {
         if (pullState.getBlock() == Blocks.WATER_CAULDRON || pullState.getBlock() == Blocks.LAVA_CAULDRON) {
            world.setBlock(pullPos, Blocks.CAULDRON.defaultBlockState(), 3);
         } else if (ModLiquidCompat.shouldConsumeSourceBlock(contains)) {
            world.setBlock(pullPos, Blocks.AIR.defaultBlockState(), 3);
         }

         world.setBlock(pos, (BlockState)((BlockState)state.setValue(LEVEL, newLevel)).setValue(CONTAINS, contains), 3);
         world.setBlock(
            getOtherPartPos(state, pos),
            (BlockState)((BlockState)getOtherPartState(state, world, pos).setValue(LEVEL, newLevel)).setValue(CONTAINS, contains),
            3
         );
      }
   }

   @Override
   public void removeLiquid(BlockState state, Level world, BlockPos pos) {
      int level = (Integer)state.getValue(LEVEL);
      int newLevel = Math.max(0, level - 1);
      ContainsBlock contains = newLevel == 0 ? ContainsBlock.NONE : (ContainsBlock)state.getValue(CONTAINS);
      world.setBlock(pos, (BlockState)((BlockState)state.setValue(LEVEL, newLevel)).setValue(CONTAINS, contains), 3);
      world.setBlock(
         getOtherPartPos(state, pos), (BlockState)((BlockState)getOtherPartState(state, world, pos).setValue(LEVEL, newLevel)).setValue(CONTAINS, contains), 3
      );
      world.gameEvent(GameEvent.BLOCK_CHANGE, pos, Context.of(state));
      world.gameEvent(GameEvent.BLOCK_CHANGE, getOtherPartPos(state, pos), Context.of(getOtherPartState(state, world, pos)));
   }

   protected void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
      if (entity instanceof LivingEntity && !world.isClientSide && (entity.xOld != entity.getX() || entity.zOld != entity.getZ())) {
         if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
            entity.makeStuckInBlock(state, new Vec3(0.8F, 0.75, 0.8F));
            entity.hurt(world.damageSources().lava(), 3.0F);
            entity.igniteForSeconds(2.0F);
         } else if (state.getValue(CONTAINS) == ContainsBlock.WATER && entity.isOnFire()) {
            entity.clearFire();
            if (entity.mayInteract(world, pos)) {
               this.removeLiquid(state, world, pos);
            }
         }
      }
   }
}

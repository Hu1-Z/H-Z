package com.tryken.trydeas_meleez.block;

import com.mojang.serialization.MapCodec;
import com.tryken.trydeas_meleez.block.entity.InventorTableEntity;
import com.tryken.trydeas_meleez.block.entity.ModBlockEntities;
import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class InventorTable extends BaseEntityBlock {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   private static final Map<Direction, VoxelShape> SHAPES = createRotatedShapes();

   public InventorTable() {
      super(Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.0F, 4.0F).sound(SoundType.METAL).pushReaction(PushReaction.PUSH_ONLY).noOcclusion());
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return simpleCodec(properties -> new InventorTable());
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext pContext) {
      return (BlockState)this.defaultBlockState().setValue(FACING, pContext.getHorizontalDirection().getOpposite());
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      pBuilder.add(new Property[]{FACING});
   }

   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return SHAPES.get(pState.getValue(FACING));
   }

   private static Map<Direction, VoxelShape> createRotatedShapes() {
      VoxelShape shapeNorth = Shapes.empty();
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.0, 0.75, 0.0, 1.0, 1.0, 0.9375), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.15625, 1.0, 0.5625, 0.84375, 1.015625, 0.625), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.15625, 1.0, 0.1875, 0.84375, 1.015625, 0.25), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.15625, 1.0, 0.375, 0.84375, 1.015625, 0.4375), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.84375, 1.0, 0.1875, 0.90625, 1.015625, 0.625), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.09375, 1.0, 0.1875, 0.15625, 1.015625, 0.625), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.65625, 1.0, 0.25, 0.71875, 1.015625, 0.375), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.46875, 1.0, 0.25, 0.53125, 1.015625, 0.375), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.28125, 1.0, 0.25, 0.34375, 1.015625, 0.375), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.28125, 1.0, 0.4375, 0.34375, 1.015625, 0.5625), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.46875, 1.0, 0.4375, 0.53125, 1.015625, 0.5625), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.65625, 1.0, 0.4375, 0.71875, 1.015625, 0.5625), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.0, 0.4375, 0.9375, 1.0, 1.5625, 1.0), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.065625, 0.3125, 0.0640625, 0.934375, 0.4375, 0.934375), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.0625, 0.0, 0.0625, 0.1875, 0.75, 0.1875), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.8125, 0.0, 0.0625, 0.9375, 0.75, 0.1875), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.8125, 0.0, 0.8125, 0.9375, 0.75, 0.9375), BooleanOp.OR);
      shapeNorth = Shapes.join(shapeNorth, Shapes.box(0.0625, 0.0, 0.8125, 0.1875, 0.75, 0.9375), BooleanOp.OR);
      shapeNorth = shapeNorth.optimize();
      VoxelShape shapeEast = rotateShape(shapeNorth, Direction.EAST).optimize();
      VoxelShape shapeSouth = rotateShape(shapeNorth, Direction.SOUTH).optimize();
      VoxelShape shapeWest = rotateShape(shapeNorth, Direction.WEST).optimize();
      return Map.of(Direction.NORTH, shapeNorth, Direction.EAST, shapeEast, Direction.SOUTH, shapeSouth, Direction.WEST, shapeWest);
   }

   private static VoxelShape rotateShape(VoxelShape shape, Direction to) {
      if (to == Direction.NORTH) {
         return shape;
      }

      Stream<VoxelShape> rotatedShapeStream = shape.toAabbs().stream().map(aabb -> {
         double minX = aabb.minX;
         double minY = aabb.minY;
         double minZ = aabb.minZ;
         double maxX = aabb.maxX;
         double maxY = aabb.maxY;
         double maxZ = aabb.maxZ;
         switch (to) {
            case SOUTH:
               return new AABB(1.0 - maxX, minY, 1.0 - maxZ, 1.0 - minX, maxY, 1.0 - minZ);
            case WEST:
               return new AABB(minZ, minY, 1.0 - maxX, maxZ, maxY, 1.0 - minX);
            case EAST:
               return new AABB(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX);
            default:
               return (AABB)aabb;
         }
      }).map(Shapes::create);
      return rotatedShapeStream.reduce(Shapes.empty(), Shapes::or);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return ((BlockEntityType)ModBlockEntities.INVENTOR_TABLE_ENTITY.get()).create(pPos, pState);
   }

   public RenderShape getRenderShape(BlockState pState) {
      return RenderShape.MODEL;
   }

   public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
      if (!pState.is(pNewState.getBlock())) {
         super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
      }
   }

   public InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHit) {
      if (!pLevel.isClientSide()) {
         if (!(pLevel.getBlockEntity(pPos) instanceof InventorTableEntity inventorTableEntity)) {
            throw new IllegalStateException("Entidad de Bloque Inventor Table no encontrada");
         }

         ((ServerPlayer)pPlayer).openMenu(inventorTableEntity, pPos);
      }

      return InteractionResult.SUCCESS;
   }
}

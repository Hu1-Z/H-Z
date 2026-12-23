package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import com.concorddeco.item.WireCuttersItem;
import com.concorddeco.wire.Wire;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

public class BrunoSpiralBlock extends DecoStructureBlock {
   public static final Vec3 SLOWDOWN = new Vec3(0.3, 0.4, 0.3);
   public static final float DAMAGE = 3.0F;
   public static final int HAND_BREAK_TICKS = 160;
   public static final int CUTTER_BREAK_TICKS = 40;
   private static final VoxelShape OUTLINE = Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);
   private static final VoxelShape BARRIER = Block.box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0);
   public static final BooleanProperty DIAGONAL = BooleanProperty.create("diagonal");

   public BrunoSpiralBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(DIAGONAL, false));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{DIAGONAL});
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      if (state == null) {
         return null;
      }

      int eighth = Math.floorMod(Math.round(context.getRotation() / 45.0F), 8);
      return eighth % 2 == 0
         ? (BlockState)state.setValue(DIAGONAL, false)
         : (BlockState)((BlockState)state.setValue(FACING, Direction.fromYRot((eighth - 1) * 45.0F))).setValue(DIAGONAL, true);
   }

   @Override
   public List<Matrix4f> modelCopies(BlockState state) {
      if (!(Boolean)state.getValue(DIAGONAL)) {
         return List.of(new Matrix4f());
      }

      boolean alongX = ((Direction)state.getValue(FACING)).getAxis() == Axis.Z;
      float stretch = (float)Math.sqrt(2.0);
      return List.of(
         new Matrix4f()
            .translate(0.5F, 0.0F, 0.5F)
            .rotateY((float)Math.toRadians(-45.0))
            .scale(alongX ? stretch : 1.0F, 1.0F, alongX ? 1.0F : stretch)
            .translate(-0.5F, 0.0F, -0.5F)
      );
   }

   @Override
   public boolean transformsModel() {
      return true;
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return OUTLINE;
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return context instanceof EntityCollisionContext entityContext && entityContext.getEntity() != null && !Wire.catches(entityContext.getEntity())
         ? Shapes.empty()
         : BARRIER;
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      Wire.entangle(entity, state, SLOWDOWN, 3.0F);
   }

   @Override
   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }

   @Nullable
   public PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
      return PathType.DAMAGE_OTHER;
   }

   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      if (WireCuttersItem.holds(player)) {
         return 0.025F;
      }

      Wire.prickHands(player, player.tickCount);
      return 0.00625F;
   }

   public void attack(BlockState state, Level level, BlockPos pos, Player player) {
      if (!WireCuttersItem.holds(player)) {
         Wire.prickHands(player, 0);
      }

      super.attack(state, level, pos, player);
   }
}

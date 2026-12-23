package com.mrh0.createaddition.blocks.connector.base;

import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.energy.IWireNode;
import com.mrh0.createaddition.energy.LocalNode;
import com.mrh0.createaddition.energy.NodeRotation;
import com.simibubi.create.api.contraption.transformable.TransformableBlock;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractConnectorBlock<BE extends AbstractConnectorBlockEntity> extends Block implements IBE<BE>, IWrenchable, TransformableBlock {
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final EnumProperty<ConnectorMode> MODE = EnumProperty.create("mode", ConnectorMode.class);
   public static final EnumProperty<ConnectorVariant> VARIANT = EnumProperty.create("variant", ConnectorVariant.class);
   private static final VoxelShape boxwe = Block.box(0.0, 7.0, 7.0, 10.0, 9.0, 9.0);
   private static final VoxelShape boxsn = Block.box(7.0, 7.0, 0.0, 9.0, 9.0, 10.0);

   public AbstractConnectorBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(MODE, ConnectorMode.None))
               .setValue(NodeRotation.ROTATION, NodeRotation.NONE))
            .setValue(VARIANT, ConnectorVariant.Default)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, MODE, NodeRotation.ROTATION, VARIANT});
   }

   public BlockState getStateForPlacement(BlockPlaceContext c) {
      Direction dir = c.getClickedFace().getOpposite();
      ConnectorMode mode = ConnectorMode.test(c.getLevel(), c.getClickedPos().relative(dir), c.getClickedFace());
      ConnectorVariant variant = ConnectorVariant.test(c.getLevel(), c.getClickedPos().relative(dir), c.getClickedFace());
      return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, dir)).setValue(MODE, mode)).setValue(VARIANT, variant);
   }

   public static void playWireBreakSound(Level level, BlockPos pos) {
      level.playSound(null, pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.0F, 2.0F + level.random.nextFloat() * 0.1F);
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (!level.isClientSide() && level.getBlockEntity(pos) instanceof IWireNode cte) {
         if (cte.hasAnyConnection()) {
            playWireBreakSound(level, pos);
         }

         cte.dropWires(level, !player.isCreative());
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      if (!stack.is(Items.SHEARS)) {
         return super.useItemOn(stack, state, level, pos, player, hand, hit);
      }

      if (!level.isClientSide() && level.getBlockEntity(pos) instanceof IWireNode wireNode && wireNode.hasAnyConnection()) {
         List<IWireNode> remoteNodes = new ArrayList<>();
         List<Integer> remoteIndices = new ArrayList<>();

         for (int i = 0; i < wireNode.getNodeCount(); i++) {
            LocalNode local = wireNode.getLocalNode(i);
            if (local != null) {
               remoteNodes.add(wireNode.getWireNode(i));
               remoteIndices.add(local.getOtherIndex());
            }
         }

         for (int i = 0; i < wireNode.getNodeCount(); i++) {
            wireNode.removeNode(i, !player.isCreative());
         }

         for (int i = 0; i < remoteNodes.size(); i++) {
            if (remoteNodes.get(i) != null) {
               remoteNodes.get(i).removeNode(remoteIndices.get(i), false);
            }
         }

         playWireBreakSound(level, pos);
         level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F + level.random.nextFloat() * 0.1F);
      }

      return ItemInteractionResult.SUCCESS;
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext c) {
      if (c.getLevel().isClientSide()) {
         c.getLevel()
            .playLocalSound(
               c.getClickedPos().getX(), c.getClickedPos().getY(), c.getClickedPos().getZ(), SoundEvents.BONE_BLOCK_HIT, SoundSource.BLOCKS, 1.0F, 1.0F, false
            );
      }

      c.getLevel().setBlockAndUpdate(c.getClickedPos(), (BlockState)state.setValue(MODE, ((ConnectorMode)state.getValue(MODE)).getNext()));
      return InteractionResult.SUCCESS;
   }

   public InteractionResult onSneakWrenched(BlockState state, UseOnContext c) {
      BlockEntity be = c.getLevel().getBlockEntity(c.getClickedPos());
      if (be == null) {
         return super.onSneakWrenched(state, c);
      }

      if (be instanceof IWireNode cbe) {
         if (!c.getLevel().isClientSide() && c.getPlayer() != null) {
            cbe.dropWires(c.getLevel(), c.getPlayer(), !c.getPlayer().isCreative());
         }

         return super.onSneakWrenched(state, c);
      } else {
         return super.onSneakWrenched(state, c);
      }
   }

   public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {
      BlockEntity blockEntity = state.hasBlockEntity() ? worldIn.getBlockEntity(pos) : null;
      if (!state.canSurvive(worldIn, pos)) {
         dropResources(state, worldIn, pos, blockEntity);
         if (blockEntity instanceof IWireNode) {
            ((IWireNode)blockEntity).dropWires(worldIn, true);
         }

         worldIn.removeBlock(pos, false);

         for (Direction direction : Direction.values()) {
            worldIn.updateNeighborsAt(pos.relative(direction), this);
         }
      }
   }

   public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      Direction dir = (Direction)state.getValue(FACING);
      return !Shapes.joinIsNotEmpty(
            world.getBlockState(pos.relative(dir)).getBlockSupportShape(world, pos.relative(dir)).getFaceShape(dir.getOpposite()), boxwe, BooleanOp.ONLY_SECOND
         )
         || !Shapes.joinIsNotEmpty(
            world.getBlockState(pos.relative(dir)).getBlockSupportShape(world, pos.relative(dir)).getFaceShape(dir.getOpposite()), boxsn, BooleanOp.ONLY_SECOND
         )
         || world.getBlockState(pos.relative(dir)).isFaceSturdy(world, pos, dir.getOpposite(), SupportType.CENTER)
         || (Boolean)CommonConfig.CONNECTOR_IGNORE_FACE_CHECK.get();
   }

   public BlockState rotate(BlockState state, Rotation direction) {
      return (BlockState)state.setValue(FACING, direction.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState rotate(BlockState state, LevelAccessor world, BlockPos pos, Rotation direction) {
      return this.rotate(state, direction);
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return (BlockState)state.setValue(FACING, mirror.mirror((Direction)state.getValue(FACING)));
   }

   public BlockState transform(BlockState state, StructureTransform transform) {
      NodeRotation rotation = NodeRotation.get(transform.rotationAxis, transform.rotation);
      if (transform.mirror != null) {
         state = this.mirror(state, transform.mirror);
      }

      state = (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING), false));
      return (BlockState)state.setValue(NodeRotation.ROTATION, rotation);
   }
}

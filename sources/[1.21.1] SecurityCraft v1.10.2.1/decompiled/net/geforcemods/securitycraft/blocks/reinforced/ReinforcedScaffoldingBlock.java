package net.geforcemods.securitycraft.blocks.reinforced;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.api.OwnableBlockEntity;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;

public class ReinforcedScaffoldingBlock extends ScaffoldingBlock implements EntityBlock, IReinforcedBlock {
   private final float destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();

   public ReinforcedScaffoldingBlock(Properties properties) {
      super(OwnableBlock.withReinforcedDestroyTime(properties));
   }

   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      return BlockUtils.getDestroyProgress(
         (x$0, x$1, x$2, x$3) -> super.getDestroyProgress(x$0, x$1, x$2, x$3), this.destroyTimeForOwner, state, player, level, pos
      );
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (placer instanceof Player player) {
         NeoForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
      }
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new OwnableBlockEntity(pos, state);
   }

   @Override
   public Block getVanillaBlock() {
      return Blocks.SCAFFOLDING;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      if (ctx instanceof EntityCollisionContext ectx && this.ownsScaffolding(level, pos, ectx.getEntity())) {
         return super.getShape(state, level, pos, ctx);
      } else {
         return state.getValue(BOTTOM) ? UNSTABLE_SHAPE : STABLE_SHAPE;
      }
   }

   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return ctx instanceof EntityCollisionContext ectx && this.ownsScaffolding(level, pos, ectx.getEntity())
         ? super.getCollisionShape(state, level, pos, ctx)
         : Shapes.empty();
   }

   public boolean isScaffolding(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
      return this.ownsScaffolding(level, pos, entity);
   }

   public boolean isLadder(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
      return super.isLadder(state, level, pos, entity) && this.ownsScaffolding(level, pos, entity);
   }

   public boolean ownsScaffolding(BlockGetter level, BlockPos pos, Entity entity) {
      return !(entity instanceof LivingEntity) || level.getBlockEntity(pos) instanceof IOwnable ownable && ownable.isOwnedBy(entity);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos pos = context.getClickedPos();
      Level level = context.getLevel();
      int distance = getDistance(level, pos);
      return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER))
            .setValue(DISTANCE, distance))
         .setValue(BOTTOM, this.isBottom(level, pos, distance));
   }

   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      int distance = getDistance(level, pos);
      BlockState newState = (BlockState)((BlockState)state.setValue(DISTANCE, distance)).setValue(BOTTOM, this.isBottom(level, pos, distance));
      if ((Integer)newState.getValue(DISTANCE) == 7) {
         if ((Integer)state.getValue(DISTANCE) == 7) {
            CompoundTag data = level.getBlockEntity(pos).saveWithoutMetadata(level.registryAccess());
            FallingBlockEntity entity = FallingBlockEntity.fall(level, pos, newState);
            entity.blockData = data;
         } else {
            level.destroyBlock(pos, true);
         }
      } else if (state != newState) {
         level.setBlock(pos, newState, 3);
      }
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return getDistance(level, pos) < 7;
   }

   public static int getDistance(BlockGetter level, BlockPos pos) {
      MutableBlockPos mutable = pos.mutable().move(Direction.DOWN);
      BlockState mutableState = level.getBlockState(mutable);
      int distance = 7;
      if (mutableState.is(SCContent.REINFORCED_SCAFFOLDING)) {
         distance = (Integer)mutableState.getValue(DISTANCE);
      } else if (mutableState.isFaceSturdy(level, mutable, Direction.UP)) {
         return 0;
      }

      for (Direction direction : Plane.HORIZONTAL) {
         BlockState offsetState = level.getBlockState(mutable.setWithOffset(pos, direction));
         if (offsetState.is(SCContent.REINFORCED_SCAFFOLDING)) {
            distance = Math.min(distance, (Integer)offsetState.getValue(DISTANCE) + 1);
            if (distance == 1) {
               break;
            }
         }
      }

      return distance;
   }
}

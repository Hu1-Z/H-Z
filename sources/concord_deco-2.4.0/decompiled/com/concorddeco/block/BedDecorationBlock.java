package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BedDecorationBlock extends DecoStructureBlock {
   private static final double BED_HEIGHT = 0.5625;
   private static final double REACH = 3.0;
   private static final double HEIGHT = 2.0;
   private static final double MONSTER_RANGE = 8.0;
   private static final double MONSTER_HEIGHT = 5.0;
   private static final int HEAD = 1;

   public BedDecorationBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
      if (this.shape.cellCount() != 2) {
         throw new IllegalStateException(definition.name() + ": a bed model must span exactly two cells, not " + this.shape.cellCount());
      }
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      VoxelShape model = super.getShape(state, level, pos, context);
      if (model.isEmpty()) {
         return model;
      }

      AABB bounds = model.bounds();
      return Shapes.box(bounds.minX, 0.0, bounds.minZ, bounds.maxX, Math.min(bounds.maxY, 0.5625), bounds.maxZ);
   }

   public boolean isBed(BlockState state, BlockGetter level, BlockPos pos, LivingEntity player) {
      return true;
   }

   public void setBedOccupied(BlockState state, Level level, BlockPos pos, LivingEntity sleeper, boolean occupied) {
   }

   public Direction getBedDirection(BlockState state, LevelReader level, BlockPos pos) {
      return ((Direction)state.getValue(FACING)).getOpposite();
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!(level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer)) {
         return InteractionResult.CONSUME;
      } else if (serverPlayer.isSleeping()) {
         serverPlayer.stopSleepInBed(true, true);
         return InteractionResult.SUCCESS;
      } else {
         BlockPos head = this.cellPos(anchor, (Direction)state.getValue(FACING), 1);
         String refusal = refusal(serverLevel, serverPlayer, head);
         if (refusal != null) {
            serverPlayer.displayClientMessage(Component.translatable(refusal), true);
            return InteractionResult.SUCCESS;
         } else {
            serverPlayer.startSleeping(head);
            serverPlayer.setRespawnPosition(serverLevel.dimension(), head, serverPlayer.getYRot(), false, true);
            serverPlayer.displayClientMessage(Component.translatable("block.concord_deco.bed.respawn_set"), true);
            serverLevel.updateSleepingPlayerList();
            return InteractionResult.SUCCESS;
         }
      }
   }

   private static String refusal(ServerLevel level, ServerPlayer player, BlockPos head) {
      if (level.dimensionType().bedWorks() && level.isNight()) {
         Vec3 centre = Vec3.atBottomCenterOf(head);
         if (!(Math.abs(player.getX() - centre.x) > 3.0) && !(Math.abs(player.getZ() - centre.z) > 3.0) && !(Math.abs(player.getY() - centre.y) > 2.0)) {
            AABB area = new AABB(centre.x - 8.0, centre.y - 5.0, centre.z - 8.0, centre.x + 8.0, centre.y + 5.0, centre.z + 8.0);
            return !player.isCreative() && !level.getEntitiesOfClass(Monster.class, area, monster -> monster.isPreventingPlayerRest(player)).isEmpty()
               ? "block.minecraft.bed.not_safe"
               : null;
         } else {
            return "block.minecraft.bed.too_far_away";
         }
      } else {
         return "block.minecraft.bed.no_sleep";
      }
   }

   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         for (Player player : level.players()) {
            if (player.isSleeping() && pos.equals(player.getSleepingPos().orElse(null))) {
               player.stopSleepInBed(true, true);
            }
         }
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }
}

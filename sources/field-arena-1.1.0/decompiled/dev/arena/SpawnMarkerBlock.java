package dev.arena;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

final class SpawnMarkerBlock extends Block {
   private final int team;
   SpawnMarkerBlock(int team) {
      super(Properties.of().strength(-1.0F, 3600000.0F).noCollission().noOcclusion().pushReaction(PushReaction.BLOCK));
      this.team = team;
   }

   @Override
   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return box(1, 0, 1, 15, 2, 15);
   }

   @Override
   public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (!(world instanceof ServerLevel level)) return;
      if (placer instanceof ServerPlayer player && FieldArena.admin(player)) {
         ArenaData data = ArenaData.get(level);
         for (Arena arena : data.matches.values()) {
            if (arena.stage != Arena.Stage.FLAGS || !arena.validSpawn(level, pos)) continue;
            BlockPos previous = team == Arena.RED ? arena.redSpawn : arena.blueSpawn;
            if (team == Arena.RED) arena.redSpawn = pos.immutable(); else arena.blueSpawn = pos.immutable();
            if (previous != null && !previous.equals(pos) && level.getBlockState(previous).is(this)) level.removeBlock(previous, false);
            arena.revision++;
            data.setDirty();
            player.sendSystemMessage(Component.literal((team == Arena.RED ? "Красный" : "Синий") + " спавн: " + pos.toShortString()));
            return;
         }
      }
      level.removeBlock(pos, false);
      if (placer instanceof ServerPlayer player) {
         if (!player.isCreative()) {
            ItemStack refund = new ItemStack(this);
            if (!player.addItem(refund)) player.drop(refund, false);
         }
         player.sendSystemMessage(Component.literal("Поставьте плиту в области расстановки арены на безопасной поверхности."));
      }
   }

   @Override
   protected void onRemove(BlockState old, Level world, BlockPos pos, BlockState next, boolean moving) {
      if (world instanceof ServerLevel level && !next.is(this)) {
         ArenaData data = ArenaData.get(level);
         for (Arena arena : data.matches.values()) {
            BlockPos current = team == Arena.RED ? arena.redSpawn : arena.blueSpawn;
            if (!pos.equals(current)) continue;
            if (arena.stage == Arena.Stage.RUNNING) arena.finish(level);
            if (team == Arena.RED) arena.redSpawn = null; else arena.blueSpawn = null;
            arena.clear(level);
            arena.stage = Arena.Stage.FLAGS;
            arena.revision++;
            data.setDirty();
         }
      }
      super.onRemove(old, world, pos, next, moving);
   }
}

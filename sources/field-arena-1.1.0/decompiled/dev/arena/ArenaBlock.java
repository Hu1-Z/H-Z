package dev.arena;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

class ArenaBlock extends Block {
   private final boolean flag;

   ArenaBlock(boolean var1) {
      super(Properties.of().strength(-1.0F, 3600000.0F).noOcclusion().pushReaction(PushReaction.BLOCK));
      this.flag = var1;
   }

   protected VoxelShape getShape(BlockState var1, BlockGetter var2, BlockPos var3, CollisionContext var4) {
      return this.flag ? box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0) : super.getShape(var1, var2, var3, var4);
   }

   protected InteractionResult useWithoutItem(BlockState var1, Level var2, BlockPos var3, Player var4, BlockHitResult var5) {
      if (this.flag) {
         return InteractionResult.PASS;
      }

      if (var4 instanceof ServerPlayer var6 && FieldArena.admin(var6)) {
         Arena var7 = ArenaData.get(var6.serverLevel()).matches.get(var3);
         CompoundTag var8 = ArenaData.get(var6.serverLevel()).draft(var3, var6);
         boolean var9 = var7 != null && var7.stage == Arena.Stage.ENDED && var8.contains("fields") && var7.revision == var8.getLong("revision");
         FieldArena.menu(var6, var3, var7, var7 == null || var9, "");
      }

      return InteractionResult.sidedSuccess(var2.isClientSide);
   }

   public void setPlacedBy(Level var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
      if (this.flag && var1 instanceof ServerLevel var6 && var4 instanceof ServerPlayer var7) {
         ArenaData var8 = ArenaData.get(var6);

         for (Arena var10 : var8.matches.values()) {
            if (var10.stage == Arena.Stage.FLAGS && var10.contains(Vec3.atCenterOf(var2)) && var10.flags.size() < 10 && FieldArena.admin(var7)) {
               var10.addFlag(var2);
               var10.revision++;
               var8.setDirty();
               var7.sendSystemMessage(Component.literal("Точка " + var10.flags.get(var2).getString("label") + " • " + var2.toShortString()));
               return;
            }
         }

         var6.removeBlock(var2, false);
         if (!var7.isCreative()) {
            ItemStack var11 = new ItemStack(this);
            if (!var7.addItem(var11)) {
               var7.drop(var11, false);
            }
         }

         var7.sendSystemMessage(Component.literal("Поставьте флаг в области настройки CP. Максимум 10 точек."));
      }
   }

   protected void onRemove(BlockState var1, Level var2, BlockPos var3, BlockState var4, boolean var5) {
      if (var2 instanceof ServerLevel var6 && !var4.is(this)) {
         ArenaData var7 = ArenaData.get(var6);
         if (this.flag) {
            for (Arena var9 : var7.matches.values()) {
               if (var9.flags.remove(var3) != null) {
                  if (var9.stage != Arena.Stage.FLAGS) {
                     var9.finish(var6);
                  }

                  var9.stage = Arena.Stage.FLAGS;
                  var9.revision++;
                  var7.setDirty();
               }
            }
         } else {
            Arena var10 = var7.matches.get(var3);
            if (var10 != null) {
               var7.remove(var6, var10);
            } else {
               var7.clearDrafts(var3);
            }
         }
      }

      super.onRemove(var1, var2, var3, var4, var5);
   }
}

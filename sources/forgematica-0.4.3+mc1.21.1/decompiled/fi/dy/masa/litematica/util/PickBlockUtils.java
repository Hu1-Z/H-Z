package fi.dy.masa.litematica.util;

import fi.dy.masa.litematica.materials.MaterialCache;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.game.PlacementUtils;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class PickBlockUtils {
   @Nullable
   public static InteractionHand doPickBlockForStack(ItemStack stack) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player == null) {
         return null;
      }

      boolean ignoreNbt = false;
      InteractionHand hand = EntityUtils.getUsedHandForItem(player, stack, ignoreNbt);
      if (!stack.isEmpty() && hand == null) {
         fi.dy.masa.malilib.util.InventoryUtils.swapItemToMainHand(stack, mc);
         hand = InteractionHand.MAIN_HAND;
      }

      if (hand != null) {
         InventoryUtils.preRestockHand(player, hand, 6, true);
      }

      return hand;
   }

   @Nullable
   public static InteractionHand pickBlockLast() {
      Minecraft mc = Minecraft.getInstance();
      Level world = mc.level;
      BlockPos pos = Registry.BLOCK_PLACEMENT_POSITION_HANDLER.getCurrentPlacementPosition();
      if (mc.player == null) {
         return null;
      }

      if (pos == null) {
         double reach = mc.player.blockInteractionRange();
         Entity entity = mc.getCameraEntity();
         pos = RayTraceUtils.getPickBlockLastTrace(world, entity, reach, true);
      }

      return pos != null && PlacementUtils.isReplaceable(world, pos, true) ? doPickBlockForPosition(pos) : null;
   }

   @Nullable
   private static InteractionHand doPickBlockForPosition(BlockPos pos) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player == null) {
         return null;
      }

      Level world = SchematicWorldHandler.getSchematicWorld();
      Level clientWorld = mc.level;
      if (world != null && clientWorld != null) {
         BlockState state = world.getBlockState(pos);
         ItemStack stack = MaterialCache.getInstance().getRequiredBuildItemForState(state, world, pos);
         boolean ignoreNbt = false;
         if (!stack.isEmpty()) {
            InteractionHand hand = EntityUtils.getUsedHandForItem(player, stack, ignoreNbt);
            if (hand == null) {
               if (player.isCreative() && GuiBase.isCtrlDown()) {
                  BlockEntity te = world.getBlockEntity(pos);
                  if (te != null && mc.level.isEmptyBlock(pos)) {
                     stack = stack.copy();
                     te.saveToItem(stack, clientWorld.registryAccess());
                  }
               }

               return doPickBlockForStack(stack);
            } else {
               return hand;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }
}

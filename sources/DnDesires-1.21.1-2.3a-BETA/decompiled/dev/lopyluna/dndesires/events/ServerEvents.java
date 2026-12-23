package dev.lopyluna.dndesires.events;

import dev.lopyluna.dndesires.content.items.IOnBlockBreak;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;

@EventBusSubscriber(modid = "dndesires")
public class ServerEvents {
   @SubscribeEvent
   public static void onBlockDestroyed(BreakEvent event) {
      Player player = event.getPlayer();
      LevelAccessor level = event.getLevel();
      BlockPos pos = event.getPos();
      BlockState state = event.getState();
      ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
      if (held.getItem() instanceof IOnBlockBreak ext) {
         ext.onBlockBreak(held, level, pos, state, player);
      }
   }
}

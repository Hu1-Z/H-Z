package glitchcore.neoforge.handlers;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.datafixers.util.Pair;
import java.util.function.Predicate;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent;

@EventBusSubscriber(bus = Bus.GAME)
public class ToolModificationEventHandler {
   public static final Multimap<Block, Pair<Predicate<UseOnContext>, BlockState>> tillables = HashMultimap.create();

   @SubscribeEvent
   public static void onToolModification(BlockToolModificationEvent event) {
      BlockState originalState = event.getState();
      if (event.getItemAbility() == ItemAbilities.HOE_TILL && tillables.containsKey(originalState.getBlock())) {
         for (Pair<Predicate<UseOnContext>, BlockState> tillable : tillables.get(originalState.getBlock())) {
            if (((Predicate)tillable.getFirst()).test(event.getContext())) {
               event.setFinalState((BlockState)tillable.getSecond());
               return;
            }
         }
      }
   }
}

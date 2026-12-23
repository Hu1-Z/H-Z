package com.ordana.immersive_weathering.neoforge;

import com.ordana.immersive_weathering.ImmersiveWeathering;
import com.ordana.immersive_weathering.events.ModEvents;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;

@Mod("immersive_weathering")
public class ImmersiveWeatheringNeoForge {
   public static final String MOD_ID = "immersive_weathering";

   public ImmersiveWeatheringNeoForge(IEventBus modBus) {
      ImmersiveWeathering.commonInit();
      NeoForge.EVENT_BUS.register(this);
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public void onRightClickBlock(RightClickBlock event) {
      InteractionResult ret = ModEvents.onBlockCLicked(event.getItemStack(), event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
      if (ret != InteractionResult.PASS) {
         event.setCanceled(true);
         event.setCancellationResult(ret);
      }
   }
}

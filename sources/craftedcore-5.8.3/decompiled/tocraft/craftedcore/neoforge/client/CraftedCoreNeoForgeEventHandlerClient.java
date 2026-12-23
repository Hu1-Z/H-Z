package tocraft.craftedcore.neoforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Pre;
import net.neoforged.neoforge.client.event.RenderGuiEvent.Post;
import tocraft.craftedcore.event.client.ClientPlayerEvents;
import tocraft.craftedcore.event.client.ClientTickEvents;
import tocraft.craftedcore.event.client.RenderEvents;

@OnlyIn(Dist.CLIENT)
public class CraftedCoreNeoForgeEventHandlerClient {
   @SubscribeEvent
   public void event(Post event) {
      RenderEvents.HUD_RENDERING.invoke().render(event.getGuiGraphics(), event.getPartialTick());
   }

   @SubscribeEvent
   public void event(Pre event) {
      ClientTickEvents.CLIENT_PRE.invoke().tick(Minecraft.getInstance());
   }

   @SubscribeEvent
   public void event(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
      ClientTickEvents.CLIENT_POST.invoke().tick(Minecraft.getInstance());
   }

   @SubscribeEvent
   public void event(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event) {
      switch (event.getName().getPath()) {
         case "player_health":
            InteractionResult resultxxx = RenderEvents.RENDER_HEALTH.invoke().render(event.getGuiGraphics(), Minecraft.getInstance().player);
            if (resultxxx == InteractionResult.FAIL) {
               event.setCanceled(true);
            }
            break;
         case "food_level":
            InteractionResult resultxx = RenderEvents.RENDER_FOOD.invoke().render(event.getGuiGraphics(), Minecraft.getInstance().player);
            if (resultxx == InteractionResult.FAIL) {
               event.setCanceled(true);
            }
            break;
         case "air_level":
            InteractionResult resultx = RenderEvents.RENDER_BREATH.invoke().render(event.getGuiGraphics(), Minecraft.getInstance().player);
            if (resultx == InteractionResult.FAIL) {
               event.setCanceled(true);
            }
            break;
         case "vehicle_health":
            InteractionResult result = RenderEvents.RENDER_MOUNT_HEALTH.invoke().render(event.getGuiGraphics(), Minecraft.getInstance().player);
            if (result == InteractionResult.FAIL) {
               event.setCanceled(true);
            }
      }
   }

   @SubscribeEvent
   public void event(LoggingOut event) {
      ClientPlayerEvents.CLIENT_PLAYER_QUIT.invoke().quit(event.getPlayer());
   }
}

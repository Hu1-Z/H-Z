package noppes.npcs.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress;
import noppes.npcs.client.controllers.OverlayController;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = Dist.CLIENT, modid = "customnpcs")
public class OverlayEventHandler {
   @SubscribeEvent
   public static void onRenderOverlay(BossEventProgress event) {
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      OverlayController.getInstance().renderOverlays(event.getGuiGraphics());
      RenderSystem.disableBlend();
   }
}

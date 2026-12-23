package net.geforcemods.securitycraft.misc;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;

@EventBusSubscriber(modid = "securitycraft", value = Dist.CLIENT)
public class LayerToggleHandler {
   private static final List<ResourceLocation> DISABLED_LAYERS = new ArrayList<>();

   private LayerToggleHandler() {
   }

   @SubscribeEvent
   public static void onRenderGuiOverlayPre(Pre event) {
      if (isDisabled(event.getName())) {
         event.setCanceled(true);
      }
   }

   public static boolean isDisabled(ResourceLocation layer) {
      return DISABLED_LAYERS.contains(layer);
   }

   public static void enable(ResourceLocation layer) {
      DISABLED_LAYERS.remove(layer);
   }

   public static void disable(ResourceLocation layer) {
      if (!isDisabled(layer)) {
         DISABLED_LAYERS.add(layer);
      }
   }
}

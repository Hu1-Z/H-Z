package ru.liko.warbornrenewed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import ru.liko.warbornrenewed.content.item.BinocularItem;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "warbornrenewed", value = Dist.CLIENT)
public class BinocularClientEvents {
   private static final float BINOCULAR_FOV_MODIFIER = 0.1F;
   private static final float ZOOM_SPEED = 3.0F;
   private static float currentZoom = 1.0F;

   @SubscribeEvent
   public static void onComputeFov(ComputeFovModifierEvent event) {
      Player player = event.getPlayer();
      if (player != null) {
         boolean usingBinocular = player.isUsingItem() && player.getUseItem().getItem() instanceof BinocularItem;
         float targetZoom = usingBinocular ? 0.1F : 1.0F;
         Minecraft mc = Minecraft.getInstance();
         float delta = (mc.level != null ? mc.getTimer().getGameTimeDeltaPartialTick(false) : 0.05F) * 3.0F;
         if (currentZoom < targetZoom) {
            currentZoom = Math.min(currentZoom + delta, targetZoom);
         } else if (currentZoom > targetZoom) {
            currentZoom = Math.max(currentZoom - delta, targetZoom);
         }

         if (usingBinocular) {
            event.setNewFovModifier(event.getNewFovModifier() * currentZoom);
         } else {
            currentZoom = 1.0F;
         }
      }
   }
}

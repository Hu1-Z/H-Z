package net.karto.mc2.mc2_interactivefoliage.platform.neoforge;

import net.karto.mc2.mc2_interactivefoliage.gpu.SnowShakeParticles;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "mc2_interactivefoliage", value = Dist.CLIENT)
public class NeoforgeClientEventSubscriber {
   @SubscribeEvent
   public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
      NeoforgeKeyBindings.register(event::register);
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      NeoforgeKeyBindings.tick(Minecraft.getInstance());
      SnowShakeParticles.tick();
   }
}

package com.alcatrazescapee.primalwinter;

import com.alcatrazescapee.primalwinter.client.ClientEventHandler;
import com.alcatrazescapee.primalwinter.platform.client.ParticleProviderCallback;
import java.util.function.Function;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

public final class ForgePrimalWinterClient {
   public static void setupClient() {
      ForgePrimalWinter.EVENT_BUS.addListener(event -> ClientEventHandler.setupClient());
      ForgePrimalWinter.EVENT_BUS.addListener(event -> ClientEventHandler.setupBlockColors(event::register));
      ForgePrimalWinter.EVENT_BUS.addListener(event -> ClientEventHandler.setupItemColors(event::register));
      ForgePrimalWinter.EVENT_BUS.addListener(event -> ClientEventHandler.setupParticleFactories(new ParticleProviderCallback() {
         @Override
         public <T extends ParticleOptions> void accept(ParticleType<T> type, Function<SpriteSet, ParticleProvider<T>> provider) {
            event.registerSpriteSet(type, provider::apply);
         }
      }));
      NeoForge.EVENT_BUS.addListener(event -> ClientEventHandler.renderFogColors(event.getCamera(), (float)event.getPartialTick(), (red, green, blue) -> {
         event.setRed(red);
         event.setBlue(blue);
         event.setGreen(green);
      }));
      NeoForge.EVENT_BUS.addListener(event -> ClientEventHandler.renderFogDensity(event.getCamera(), (nearPlane, farPlane) -> {
         event.scaleNearPlaneDistance(nearPlane);
         event.scaleFarPlaneDistance(farPlane);
         event.setCanceled(true);
      }));
      ForgePrimalWinter.MOD.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
   }
}

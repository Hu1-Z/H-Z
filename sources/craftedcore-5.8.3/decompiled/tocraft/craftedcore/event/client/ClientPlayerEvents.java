package tocraft.craftedcore.event.client;

import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import tocraft.craftedcore.event.Event;
import tocraft.craftedcore.event.EventFactory;

@OnlyIn(Dist.CLIENT)
public final class ClientPlayerEvents {
   public static final Event<ClientPlayerEvents.ClientPlayerJoin> CLIENT_PLAYER_JOIN = EventFactory.createWithVoid();
   public static final Event<ClientPlayerEvents.ClientPlayerQuit> CLIENT_PLAYER_QUIT = EventFactory.createWithVoid();
   public static final Event<ClientPlayerEvents.ClientPlayerRespawn> CLIENT_PLAYER_RESPAWN = EventFactory.createWithVoid();

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   public interface ClientPlayerJoin {
      void join(LocalPlayer var1);
   }

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   public interface ClientPlayerQuit {
      void quit(LocalPlayer var1);
   }

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   public interface ClientPlayerRespawn {
      void respawn(LocalPlayer var1, LocalPlayer var2);
   }
}

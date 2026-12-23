package tocraft.craftedcore.event.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import tocraft.craftedcore.event.Event;
import tocraft.craftedcore.event.EventFactory;

@OnlyIn(Dist.CLIENT)
public final class ClientTickEvents {
   public static final Event<ClientTickEvents.Client> CLIENT_PRE = EventFactory.createWithVoid();
   public static final Event<ClientTickEvents.Client> CLIENT_POST = EventFactory.createWithVoid();

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   public interface Client {
      void tick(Minecraft var1);
   }
}

package frontline.combat.fcp.entity.vehicle;

import frontline.combat.fcp.init.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;

@EventBusSubscriber(modid = "fcp", bus = Bus.MOD)
public final class FcpCapabilities {
   private FcpCapabilities() {
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void register(RegisterCapabilitiesEvent event) {
      ModEntities.ENTITY_TYPES
         .getEntries()
         .forEach(
            type -> event.registerEntity(
               ItemHandler.ENTITY, (EntityType)type.get(), (entity, context) -> entity instanceof FcpItemHandlerSource source ? source.fcp$itemHandler() : null
            )
         );
   }
}

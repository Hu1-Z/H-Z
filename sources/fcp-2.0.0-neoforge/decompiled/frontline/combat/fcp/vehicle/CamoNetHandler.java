package frontline.combat.fcp.vehicle;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.init.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;

@EventBusSubscriber(modid = "fcp")
public final class CamoNetHandler {
   private CamoNetHandler() {
   }

   @SubscribeEvent
   public static void onInteractSpecific(EntityInteractSpecific event) {
      if (event.getItemStack().getItem() == ModItems.CAMO_NET.get()
         && event.getTarget() instanceof CamoNetVehicle tank
         && event.getTarget() instanceof VehicleEntity vehicle) {
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.SUCCESS);
         if (!event.getLevel().isClientSide()) {
            if (vehicle.isWreck()) {
               event.getEntity().displayClientMessage(Component.translatable("tips.fcp.camo_net.wreck"), true);
               return;
            }

            String tip = event.getEntity().isShiftKeyDown()
               ? "tips.fcp.camo_net.color." + tank.cycleCamoNetColor()
               : "tips.fcp.camo_net." + tank.cycleCamoNet();
            event.getLevel().playSound(null, vehicle.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1.0F, 1.0F);
            event.getEntity().displayClientMessage(Component.translatable(tip), true);
         }

         event.getEntity().swing(event.getHand());
      }
   }
}

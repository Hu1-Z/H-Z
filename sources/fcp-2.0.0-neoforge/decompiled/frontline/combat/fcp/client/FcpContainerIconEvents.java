package frontline.combat.fcp.client;

import com.atsuishio.superbwarfare.init.ModItems;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;

@EventBusSubscriber(modid = "fcp", bus = Bus.MOD, value = Dist.CLIENT)
public class FcpContainerIconEvents {
   @SubscribeEvent
   public static void onRegisterDecorations(RegisterItemDecorationsEvent event) {
      event.register((ItemLike)ModItems.CONTAINER.get(), new FcpContainerIconDecorator());
   }
}

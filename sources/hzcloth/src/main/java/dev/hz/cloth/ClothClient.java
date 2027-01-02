package dev.hz.cloth;

import com.raiiiden.packengine.api.PackEngineArmorClientApi;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid=HZCloth.ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class ClothClient {
    private ClothClient() {}
    @SubscribeEvent public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(()->PackEngineArmorClientApi.addRenderHook(new R15Renderer()));
    }
}

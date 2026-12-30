package dev.hz.undead;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid="hzundead",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class RegionClient {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e){RegionNetwork.clientReceiver=RegionScreen::receive;}
}

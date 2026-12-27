package dev.hz.undead;

import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid="hzundead",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class HearthClient {
    private HearthClient(){}
    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event){
        event.register(Hearths.MENU.get(),HearthScreen::new);
    }
}

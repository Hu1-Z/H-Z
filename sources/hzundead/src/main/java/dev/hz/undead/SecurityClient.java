package dev.hz.undead;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid="hzundead",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class SecurityClient {
    @SubscribeEvent public static void register(RegisterMenuScreensEvent e){
        e.register(SecurityBlocks.KEYPAD.get(),KeypadScreen::new);
        e.register(SecurityBlocks.SMALL_MENU.get(),SafeScreen::new);
        e.register(SecurityBlocks.LARGE_MENU.get(),SafeScreen::new);
    }
}

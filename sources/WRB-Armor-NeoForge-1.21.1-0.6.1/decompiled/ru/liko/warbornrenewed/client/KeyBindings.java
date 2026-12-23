package ru.liko.warbornrenewed.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "warbornrenewed", bus = Bus.MOD, value = Dist.CLIENT)
public class KeyBindings {
   public static final String CATEGORY = "key.categories.warbornrenewed";
   public static final KeyMapping NVG_TOGGLE = new KeyMapping(
      "key.warbornrenewed.nvg_toggle", KeyConflictContext.IN_GAME, Type.KEYSYM, 78, "key.categories.warbornrenewed"
   );
   public static final KeyMapping REB_BACKPACK_TOGGLE = new KeyMapping(
      "key.warbornrenewed.reb_backpack_toggle", KeyConflictContext.IN_GAME, Type.KEYSYM, 66, "key.categories.warbornrenewed"
   );

   @SubscribeEvent
   public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
      event.register(NVG_TOGGLE);
      event.register(REB_BACKPACK_TOGGLE);
   }
}

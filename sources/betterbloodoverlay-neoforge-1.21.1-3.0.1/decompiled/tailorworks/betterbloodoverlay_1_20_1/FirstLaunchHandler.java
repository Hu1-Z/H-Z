package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;
import net.neoforged.neoforge.client.event.ScreenEvent.Init.Post;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "betterbloodoverlay_1_20_1", value = Dist.CLIENT)
public class FirstLaunchHandler {
   private static boolean handledThisSession = false;

   static void resetForTest() {
      handledThisSession = false;
   }

   @SubscribeEvent
   public static void onScreenOpening(Opening event) {
      if (!handledThisSession) {
         if (event.getNewScreen() instanceof TitleScreen title) {
            handledThisSession = true;

            String defaultCode;
            boolean done;
            try {
               done = (Boolean)BloodConfig.CLIENT.setupDone.get();
               defaultCode = (String)BloodConfig.CLIENT.defaultPreset.get();
            } catch (IllegalStateException e) {
               return;
            }

            if (!done) {
               BloodPreset preset = BloodPreset.decode(defaultCode);
               if (preset != null) {
                  preset.applyToConfig();
                  BloodConfig.CLIENT.setupDone.set(true);
                  BloodConfig.CLIENT_SPEC.save();
               } else {
                  event.setNewScreen(new BloodSettingsScreen(title, 0));
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onOptionsScreenInit(Post event) {
      if (event.getScreen() instanceof OptionsScreen options) {
         event.addListener(
            Button.builder(Component.literal("Blood..."), b -> Minecraft.getInstance().setScreen(new BloodSettingsScreen(options)))
               .bounds(options.width - 64, 6, 58, 20)
               .tooltip(Tooltip.create(Component.literal("BetterBloodOverlay — visual effects setup")))
               .build()
         );
      }
   }

   @SubscribeEvent
   public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
      event.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("bloodsetup").executes(ctx -> {
         Minecraft mc = Minecraft.getInstance();
         mc.tell(() -> mc.setScreen(new BloodSettingsScreen(null)));
         return 1;
      }));
   }
}

package ru.liko.warbornrenewed.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import ru.liko.warbornrenewed.Warbornrenewed;
import ru.liko.warbornrenewed.network.NetworkHandler;
import ru.liko.warbornrenewed.network.ReloadPacksPacket;
import ru.liko.warbornrenewed.packs.WarbornPackManager;

@EventBusSubscriber(modid = "warbornrenewed", bus = Bus.GAME)
public class WarbornCommands {
   @SubscribeEvent
   public static void onRegisterCommands(RegisterCommandsEvent event) {
      CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
      dispatcher.register(
         (LiteralArgumentBuilder)Commands.literal("warbornrenewed")
            .then(((LiteralArgumentBuilder)Commands.literal("reload").requires(source -> source.hasPermission(2))).executes(WarbornCommands::reloadPacks))
      );
   }

   private static int reloadPacks(CommandContext<CommandSourceStack> context) {
      try {
         int beforeCount = WarbornPackManager.getAllArmorDefs().size();
         WarbornPackManager.loadPacks();
         int afterCount = WarbornPackManager.getAllArmorDefs().size();
         NetworkHandler.sendToAllClients(new ReloadPacksPacket());
         ((CommandSourceStack)context.getSource())
            .sendSuccess(() -> Component.literal("§a[WarbornRenewed] §fPacks reloaded! Loaded §e" + afterCount + "§f armor definition(s)."), true);
         if (beforeCount != afterCount) {
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal("§7(was " + beforeCount + ", now " + afterCount + ")"), false);
         }

         return afterCount;
      } catch (Exception e) {
         ((CommandSourceStack)context.getSource()).sendFailure(Component.literal("§c[WarbornRenewed] §fFailed to reload packs: " + e.getMessage()));
         Warbornrenewed.LOGGER.error("Failed to reload packs", e);
         return 0;
      }
   }
}

package tocraft.craftedcore;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import tocraft.craftedcore.event.common.CommandEvents;
import tocraft.craftedcore.network.ModernNetworking;
import tocraft.craftedcore.patched.CCommandSourceStack;
import tocraft.craftedcore.patched.TComponent;

public class CraftedCoreCommand {
   public static void initialize() {
      CommandEvents.REGISTRATION.register((dispatcher, ctx, selection) -> register(dispatcher));
   }

   private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      LiteralCommandNode<CommandSourceStack> craftedcore = ((LiteralArgumentBuilder)Commands.literal("craftedcore")
            .then(Commands.literal("clear").then(Commands.literal("cache").executes(context -> {
               CraftedCore.clearCache();

               for (ServerLevel level : ((CommandSourceStack)context.getSource()).getServer().getAllLevels()) {
                  ModernNetworking.sendToPlayers(level.players(), CraftedCore.CLEAR_CACHE_PACKET, new CompoundTag());
               }

               CCommandSourceStack.sendSuccess((CommandSourceStack)context.getSource(), TComponent.translatable("craftedcore.command.clear_cache"), true);
               return 1;
            }))))
         .build();
      dispatcher.getRoot().addChild(craftedcore);
   }
}

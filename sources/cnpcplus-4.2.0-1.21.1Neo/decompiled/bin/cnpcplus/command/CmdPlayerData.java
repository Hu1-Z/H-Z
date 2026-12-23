package bin.cnpcplus.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import noppes.npcs.controllers.data.PlayerData;

public final class CmdPlayerData {
   private CmdPlayerData() {
   }

   @SubscribeEvent
   public static void onRegisterCommands(RegisterCommandsEvent event) {
      CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
      LiteralCommandNode<CommandSourceStack> root = dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("cnpcplus").requires(s -> s.hasPermission(4)))
            .then(
               Commands.literal("playerdata")
                  .then(
                     Commands.literal("load")
                        .then(
                           Commands.argument("player", EntityArgument.player())
                              .executes(ctx -> load((CommandSourceStack)ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                        )
                  )
            )
      );
   }

   private static int load(CommandSourceStack source, ServerPlayer target) {
      UUID uuid = target.getUUID();

      try {
         PlayerData current = PlayerData.get(target);
         current.save(false);
         CompoundTag tag = PlayerData.loadPlayerData(uuid.toString());
         if (tag.isEmpty()) {
            source.sendFailure(Component.literal("磁盘上没有 " + target.getGameProfile().getName() + " 的 CNPC 数据文件"));
            return 0;
         } else {
            current.setNBT(target.registryAccess(), tag);
            current.updateClient = true;
            source.sendSuccess(() -> Component.literal("已从磁盘重载 " + target.getGameProfile().getName() + " 的 CNPC 数据"), true);
            return 1;
         }
      } catch (Exception e) {
         source.sendFailure(Component.literal("读档失败: " + e.getMessage()));
         return 0;
      }
   }
}

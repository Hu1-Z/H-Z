package noppes.npcs.packets;

import java.util.Locale;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import noppes.npcs.CustomItems;
import noppes.npcs.CustomNpcsPermissions;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.entity.EntityNPCInterface;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class PacketServerBasic implements CustomPacketPayload {
   private static final Logger LOGGER = LogManager.getLogger();
   public ServerPlayer player;
   public EntityNPCInterface npc;

   public boolean requiresNpc() {
      return false;
   }

   public PermissionNode<Boolean> getPermission() {
      return null;
   }

   public boolean toolAllowed(ItemStack item) {
      return item.getItem() == CustomItems.wand;
   }

   public static void handle(PacketServerBasic msg, MinecraftServer server, ServerPlayer player) {
      server.execute(() -> {
         msg.player = player;
         msg.npc = NoppesUtilServer.getEditingNpc(msg.player);
         if (!msg.requiresNpc() || msg.npc != null) {
            if (msg.getPermission() == null || CustomNpcsPermissions.hasPermission(msg.player, msg.getPermission())) {
               if (!msg.toolAllowed(msg.player.getInventory().getSelected())) {
                  msg.warn("tried to use custom npcs without a tool in hand, possibly a hacker");
               } else {
                  msg.handle();
               }
            }
         }
      });
   }

   public Type<? extends CustomPacketPayload> type() {
      return new Type(ResourceLocation.parse("customnpcs:" + this.getClass().getSimpleName().toLowerCase(Locale.ROOT)));
   }

   private void warn(String warning) {
      LOGGER.warn(this.player.getName().getString() + ": " + warning + " - " + this);
   }

   protected abstract void handle();
}

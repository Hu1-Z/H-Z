package bin.cnpcplus.trader.client;

import bin.cnpcplus.trader.TraderPager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.containers.ContainerNPCTrader;
import noppes.npcs.containers.ContainerNPCTraderSetup;
import noppes.npcs.roles.RoleTrader;
import noppes.npcs.shared.client.gui.components.GuiBasicContainer;

public final class TraderPageSyncClient {
   private TraderPageSyncClient() {
   }

   public static void apply(Player player, int page) {
      if (player != null) {
         RoleTrader role = roleOf(player.containerMenu);
         if (role != null) {
            TraderPager.setPageOnly(role, page);
            if (Minecraft.getInstance().screen instanceof GuiBasicContainer gui && gui.getMenu() == player.containerMenu) {
               gui.init();
            }
         }
      }
   }

   private static RoleTrader roleOf(Object menu) {
      if (menu instanceof ContainerNPCTrader c) {
         return c.role;
      } else {
         return menu instanceof ContainerNPCTraderSetup s ? s.role : null;
      }
   }
}

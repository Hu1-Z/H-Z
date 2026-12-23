package frontline.combat.fcp.client;

import com.mojang.logging.LogUtils;
import frontline.combat.fcp.client.screen.VehicleInventoryScreen;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import frontline.combat.fcp.network.FCPNetwork;
import frontline.combat.fcp.network.OpenVehicleHoldPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "fcp", bus = Bus.MOD, value = Dist.CLIENT)
public final class VehicleInventoryKeyHandler {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static boolean DEBUG = false;
   private static boolean registered = false;
   private static int pending = 0;
   private static final int PENDING_TICKS = 40;

   private VehicleInventoryKeyHandler() {
   }

   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(VehicleInventoryKeyHandler::register);
   }

   public static void register() {
      if (!registered) {
         registered = true;
         NeoForge.EVENT_BUS.register(new VehicleInventoryKeyHandler.Listener());
         LOGGER.info("[FCP] vehicle hold inventory-redirect handler registered");
      }
   }

   private static boolean isRedirectableScreen(Screen screen) {
      if (screen == null) {
         return false;
      } else {
         Minecraft mc = Minecraft.getInstance();
         Player player = mc.player;
         if (player == null) {
            return false;
         } else if (screen instanceof InventoryScreen) {
            return true;
         } else if (screen instanceof CreativeModeInventoryScreen) {
            return true;
         } else if (isSbwVehicleContainer(screen)) {
            return true;
         } else if (screen instanceof AbstractContainerScreen<?> container && container.getMenu() == player.inventoryMenu) {
            return true;
         } else {
            if (DEBUG && findVehicle(player) != null) {
               LOGGER.info("[FCP] screen not redirected (unrecognised): {}", screen.getClass().getName());
            }

            return false;
         }
      }
   }

   private static boolean isSbwVehicleContainer(Screen screen) {
      String name = screen.getClass().getName();
      return name.startsWith("com.atsuishio.superbwarfare.") && name.endsWith("VehicleContainerScreen");
   }

   private static boolean shouldRedirect() {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player == null) {
         return false;
      }

      VehicleInventory vehicle = findVehicle(player);
      if (vehicle == null) {
         Entity raw = player.getVehicle();
         if (DEBUG && raw != null) {
            LOGGER.info(
               "[FCP] no redirect: riding {} which is not an FCP vehicle (root={})", raw.getClass().getName(), player.getRootVehicle().getClass().getName()
            );
         }

         return false;
      } else if (!vehicle.opensVehicleScreen()) {
         if (DEBUG) {
            LOGGER.info(
               "[FCP] no redirect: {} has no hold (style={}, size={})",
               new Object[]{vehicle.getClass().getSimpleName(), vehicle.inventoryStyle(), vehicle.inventorySize()}
            );
         }

         return false;
      } else {
         return true;
      }
   }

   private static VehicleInventory findVehicle(Player player) {
      if (player.getVehicle() instanceof VehicleInventory camo) {
         return camo;
      } else {
         return player.getRootVehicle() instanceof VehicleInventory camo ? camo : null;
      }
   }

   private static void openHold() {
      pending = 40;
      FCPNetwork.FCP_HANDLER.sendToServer(new OpenVehicleHoldPacket());
   }

   private static final class Listener {
      @SubscribeEvent
      public void onScreenOpening(Opening event) {
         if (event.getNewScreen() instanceof VehicleInventoryScreen) {
            VehicleInventoryKeyHandler.pending = 0;
         } else if (VehicleInventoryKeyHandler.pending <= 0) {
            if (VehicleInventoryKeyHandler.isRedirectableScreen(event.getNewScreen())) {
               if (VehicleInventoryKeyHandler.shouldRedirect()) {
                  event.setCanceled(true);
                  VehicleInventoryKeyHandler.openHold();
               }
            }
         }
      }

      @SubscribeEvent
      public void onClientTick(Post event) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.screen instanceof VehicleInventoryScreen) {
            VehicleInventoryKeyHandler.pending = 0;
         } else if (VehicleInventoryKeyHandler.pending > 0) {
            VehicleInventoryKeyHandler.pending--;
         } else if (VehicleInventoryKeyHandler.isRedirectableScreen(mc.screen)) {
            if (VehicleInventoryKeyHandler.shouldRedirect()) {
               mc.setScreen(null);
               VehicleInventoryKeyHandler.openHold();
            }
         }
      }
   }
}

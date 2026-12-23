package frontline.combat.fcp.client;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import frontline.combat.fcp.entity.vehicle.engine.EngineControl;
import frontline.combat.fcp.network.EngineControlPacket;
import frontline.combat.fcp.network.FCPNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class EngineKeyHandler {
   private static final int STOP_HOLD_TICKS = 10;
   private static boolean wasDown;
   private static int stopHeld = -1;
   private static boolean starting;
   private static VehicleEntity hudVehicle;
   private static byte hudState = -1;
   private static int startObservedTick;

   private EngineKeyHandler() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      VehicleEntity vehicle = player != null && player.getVehicle() instanceof VehicleEntity v && v.getFirstPassenger() == player && EngineControl.appliesTo(v)
         ? v
         : null;
      trackStart(vehicle);
      boolean down = vehicle != null && mc.screen == null && isKeyDown(mc);
      if (down && !wasDown) {
         byte state = EngineControl.state(vehicle);
         if (state == 2) {
            stopHeld = 0;
            starting = false;
         } else {
            starting = true;
         }
      }

      if (!down) {
         starting = false;
         stopHeld = -1;
      }

      if (stopHeld >= 0 && ++stopHeld >= 10) {
         FCPNetwork.FCP_HANDLER.sendToServer(new EngineControlPacket((byte)1));
         stopHeld = -1;
      }

      if (starting && EngineControl.state(vehicle) != 2) {
         FCPNetwork.FCP_HANDLER.sendToServer(new EngineControlPacket((byte)0));
      } else {
         starting = false;
      }

      wasDown = down;
   }

   private static void trackStart(VehicleEntity vehicle) {
      byte state = vehicle == null ? -1 : EngineControl.state(vehicle);
      if (vehicle != hudVehicle || state != hudState) {
         if (state == 1) {
            startObservedTick = vehicle.tickCount;
         }

         hudVehicle = vehicle;
         hudState = state;
      }
   }

   public static float startProgress(VehicleEntity vehicle, float partialTick) {
      if (vehicle == hudVehicle && hudState == 1) {
         float elapsed = vehicle.tickCount - startObservedTick + partialTick;
         return Mth.clamp(elapsed / EngineControl.startTicks(vehicle), 0.0F, 1.0F);
      } else {
         return 0.0F;
      }
   }

   private static boolean isKeyDown(Minecraft mc) {
      if (FCPKeybinds.ENGINE_TOGGLE.isDown()) {
         return true;
      }

      Key key = FCPKeybinds.ENGINE_TOGGLE.getKey();
      return key.getType() == Type.KEYSYM
         && key.getValue() != InputConstants.UNKNOWN.getValue()
         && InputConstants.isKeyDown(mc.getWindow().getWindow(), key.getValue());
   }
}

package frontline.combat.fcp.client;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.entity.vehicle.engine.EngineControl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.world.entity.player.Player;

public final class EngineHud {
   public static final int X = 84;
   public static final int BAR_WIDTH = 30;

   private EngineHud() {
   }

   public static String keyLabel() {
      return FCPKeybinds.ENGINE_TOGGLE.getTranslatedKeyMessage().getString();
   }

   public static int width(Font font) {
      return Math.max(8, font.width(keyLabel())) + 2 + 30;
   }

   public static boolean shown(Player player) {
      return player != null
         && player.getVehicle() instanceof VehicleEntity vehicle
         && EngineControl.appliesTo(vehicle)
         && vehicle.getFirstPassenger() == player;
   }

   public static int hoverTextX(int sbwX) {
      Minecraft mc = Minecraft.getInstance();
      return !shown(mc.player) ? sbwX : Math.max(sbwX, 84 + width(mc.font) + 4);
   }
}

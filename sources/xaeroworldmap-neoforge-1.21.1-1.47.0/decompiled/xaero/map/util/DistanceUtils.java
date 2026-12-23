package xaero.map.util;

import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import xaero.lib.client.config.ClientConfigManager;
import xaero.lib.common.util.NumberFormatUtils;
import xaero.map.common.config.option.WorldMapProfiledConfigOptions;
import xaero.map.entity.util.EntityUtil;
import xaero.map.gui.IRightClickableElement;
import xaero.map.gui.dropdown.rightclick.RightClickOption;

public class DistanceUtils {
   public static String getDistanceText(double distance, int precision, double convertToKmThreshold) {
      return convertToKmThreshold != -1.0 && distance >= convertToKmThreshold
         ? NumberFormatUtils.getPrecisionFormat(precision).format(distance / 1000.0) + "km"
         : NumberFormatUtils.getPrecisionFormat(precision).format(distance) + "m";
   }

   public static void addDistanceRightClickOption(
      double posX,
      double posY,
      double posZ,
      boolean is3D,
      IRightClickableElement target,
      Entity fromEntity,
      float partialTicks,
      ClientConfigManager configManager,
      ArrayList<RightClickOption> options
   ) {
      if (fromEntity != null) {
         boolean distancesConfig = (Boolean)configManager.getEffective(WorldMapProfiledConfigOptions.DISTANCES);
         if (distancesConfig) {
            int precisionConfig = (Integer)configManager.getEffective(WorldMapProfiledConfigOptions.DISTANCE_PRECISION);
            int kmAtConfig = (Integer)configManager.getEffective(WorldMapProfiledConfigOptions.DISTANCE_TO_KM_AT);
            double renderEntityX = EntityUtil.getEntityX(fromEntity, partialTicks);
            double renderEntityY = is3D ? EntityUtil.getEntityY(fromEntity, partialTicks) : 0.0;
            double renderEntityZ = EntityUtil.getEntityZ(fromEntity, partialTicks);
            double fromRenderEntityX = posX - renderEntityX;
            double fromRenderEntityY = is3D ? posY - renderEntityY : 0.0;
            double fromRenderEntityZ = posZ - renderEntityZ;
            double distance = Math.sqrt(fromRenderEntityX * fromRenderEntityX + fromRenderEntityY * fromRenderEntityY + fromRenderEntityZ * fromRenderEntityZ);
            String distanceText = getDistanceText(distance, precisionConfig, kmAtConfig);
            options.add(new RightClickOption(distanceText, Style.EMPTY.withColor(ChatFormatting.GRAY), options.size(), target) {
               @Override
               public void onAction(Screen screen) {
               }
            });
         }
      }
   }
}

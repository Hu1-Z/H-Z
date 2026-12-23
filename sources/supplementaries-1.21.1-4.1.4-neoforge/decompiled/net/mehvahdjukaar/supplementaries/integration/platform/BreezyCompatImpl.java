package net.mehvahdjukaar.supplementaries.integration.platform;

import codyhuh.breezy.common.network.BreezyNetworking;
import codyhuh.breezy.common.network.NewWindSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class BreezyCompatImpl {
   public static float getWindAngle(BlockPos pos, Level level) {
      NewWindSavedData data = BreezyNetworking.CLIENT_CACHE;
      return data != null ? (float)data.getWindAtHeight(pos.getY(), level) - 90.0F : 90.0F;
   }
}

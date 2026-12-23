package noppes.npcs;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.PortalForcer;
import net.minecraft.world.phys.Vec3;

public class CustomTeleporter extends PortalForcer {
   private float yRot;
   private float xRot;
   private Vec3 pos;

   public CustomTeleporter(ServerLevel par1ServerLevel, Vec3 pos, float yRot, float xRot) {
      super(par1ServerLevel);
      this.pos = pos;
      this.yRot = yRot;
      this.xRot = xRot;
   }

   public Optional<BlockPos> findClosestPortalPosition(BlockPos exitPos, boolean isNether, WorldBorder worldBorder) {
      return Optional.empty();
   }
}

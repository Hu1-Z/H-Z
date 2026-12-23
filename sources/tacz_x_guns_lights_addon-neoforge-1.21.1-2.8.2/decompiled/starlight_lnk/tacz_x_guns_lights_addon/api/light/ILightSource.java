package starlight_lnk.tacz_x_guns_lights_addon.api.light;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public interface ILightSource {
   UUID getId();

   LightSourceType getType();

   Vec3 getPosition();

   default BlockPos getBlockPos() {
      Vec3 pos = this.getPosition();
      return BlockPos.containing(pos.x, pos.y, pos.z);
   }

   int getLightLevel();

   default LightColor getColor() {
      return LightColor.WHITE;
   }

   default float getRadius() {
      return this.getLightLevel();
   }

   int getRemainingTicks();

   default boolean isPersistent() {
      return this.getRemainingTicks() < 0;
   }

   default void onSpawn(LightHandle handle) {
   }

   boolean tick();

   default void onRemoved() {
   }

   default boolean shouldRender(Vec3 viewerPos) {
      return viewerPos.distanceToSqr(this.getPosition()) < 16384.0;
   }

   @Nullable
   default Integer getAttachedEntityId() {
      return null;
   }
}

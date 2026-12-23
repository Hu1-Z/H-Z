package net.karto.mc2.mc2_interactivefoliage.mixin;

import com.github.razorplay01.sway.client.behavior.force.ProximityForceBehavior;
import com.github.razorplay01.sway.config.SwayConfig;
import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageInteraction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ProximityForceBehavior.class)
public abstract class SwayProximityForceMixin {
   @Redirect(
      method = "contributeForce",
      remap = false,
      at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/world/entity/Entity;getBoundingBox()Lnet/minecraft/world/phys/AABB;")
   )
   private AABB mc2$plantHitbox(Entity entity) {
      return GpuFoliageInteraction.plantHitbox(entity.getBoundingBox());
   }

   @Redirect(
      method = "contributeForce",
      remap = false,
      at = @At(value = "FIELD", target = "Lcom/github/razorplay01/sway/config/SwayConfig;intensity:F", opcode = 180)
   )
   private float mc2$plantPushIntensity(SwayConfig config) {
      return GpuFoliageInteraction.plantPushIntensity(config.intensity);
   }
}

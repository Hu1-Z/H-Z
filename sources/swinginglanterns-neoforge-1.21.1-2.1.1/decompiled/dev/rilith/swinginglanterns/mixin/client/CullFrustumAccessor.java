package dev.rilith.swinginglanterns.mixin.client;

import net.minecraft.client.renderer.culling.Frustum;
import org.joml.FrustumIntersection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Frustum.class)
public interface CullFrustumAccessor {
   @Accessor("frustumIntersection")
   FrustumIntersection swinginglanterns$getIntersection();

   @Accessor("x")
   double swinginglanterns$getX();

   @Accessor("y")
   double swinginglanterns$getY();

   @Accessor("z")
   double swinginglanterns$getZ();
}

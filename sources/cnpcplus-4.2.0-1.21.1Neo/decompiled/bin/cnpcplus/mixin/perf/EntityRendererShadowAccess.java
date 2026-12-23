package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.client.ShadowRadiusAccess;
import net.minecraft.client.renderer.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = EntityRenderer.class, remap = false)
public interface EntityRendererShadowAccess extends ShadowRadiusAccess {
   @Accessor(value = "shadowRadius", remap = false)
   @Override
   void cnpcplus$setShadowRadius(float var1);
}

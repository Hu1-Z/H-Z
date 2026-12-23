package hz.performance.mixin;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets="com.atsuishio.superbwarfare.client.layer.vehicle.DroneLayer",remap=false)
abstract class DroneLayerMixin {
    // Opt in only. A shared type can affect buffer batching in third-party shader packs.
    @Unique private static final boolean hz$drone = Boolean.getBoolean("hz.superb.drone");
    @Unique private ResourceLocation hz$layer;
    @Unique private RenderType hz$glow;
    @Redirect(method="render",at=@At(value="INVOKE",
        target="Lnet/minecraft/client/renderer/RenderType;energySwirl(Lnet/minecraft/resources/ResourceLocation;FF)Lnet/minecraft/client/renderer/RenderType;"),require=0)
    private RenderType hz$swirl(ResourceLocation layer, float x, float y) {
        if (!hz$drone || x != 1 || y != 1) return RenderType.energySwirl(layer,x,y);
        if (hz$glow == null || !layer.equals(hz$layer)) {
            hz$glow = RenderType.energySwirl(layer,x,y);
            hz$layer = layer;
        }
        return hz$glow;
    }
}

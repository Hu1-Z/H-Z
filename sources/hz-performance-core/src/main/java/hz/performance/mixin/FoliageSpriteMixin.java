package hz.performance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.IdentityHashMap;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets="net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer", remap=false)
abstract class FoliageSpriteMixin {
    @Unique private static final boolean hz$sprites = Boolean.parseBoolean(System.getProperty("hz.sodium.sprites","true"));
    @WrapOperation(method="collectDraws(Lnet/minecraft/client/renderer/culling/Frustum;Ljava/lang/Object;Ljava/lang/Object;)Z",
        at=@At(value="INVOKE",target="Lnet/karto/mc2/mc2_interactivefoliage/gpu/SodiumBridge;markActive([Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"),require=1)
    private static void hz$mark(TextureAtlasSprite[] batch, Operation<Void> original,
            @Share("hzSeen") LocalRef<IdentityHashMap<TextureAtlasSprite,Boolean>> seen) {
        if (!hz$sprites) { original.call((Object)batch); return; }
        var map = seen.get();
        if (map == null) { map = new IdentityHashMap<>(); seen.set(map); }
        for (TextureAtlasSprite sprite : batch) {
            if (!map.containsKey(sprite)) {
                original.call((Object)batch);
                for (TextureAtlasSprite marked : batch) map.put(marked,Boolean.TRUE);
                return;
            }
        }
        hz.performance.Metrics.SPRITE_BATCH_SKIP.inc();
    }
}

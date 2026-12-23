package hz.performance.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import hz.performance.foliage.MeshPacker;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer", remap=false)
abstract class FoliageMeshMixin {
    @Shadow private static ByteBuffer weightScratch;
    @Unique private static final boolean hz$pack = Boolean.parseBoolean(System.getProperty("hz.foliage.pack","true"));

    // MC2 2.2.1: exactly two absolute writes per vertex to the freshly allocated output.
    @Redirect(method="meshSection", at=@At(value="INVOKE", target="Ljava/nio/ByteBuffer;put(ILjava/nio/ByteBuffer;II)Ljava/nio/ByteBuffer;"),
              require=2, allow=2, remap=false)
    private static ByteBuffer hz$interleave(ByteBuffer out, int index, ByteBuffer src, int base, int length,
            Minecraft minecraft, ClientLevel level, long key, @Share("hzPacked") LocalBooleanRef packed) {
        if (index == 0 && hz$pack)
            packed.set(MeshPacker.current().pack(key,out,src,base,length,weightScratch));
        return packed.get() ? out : out.put(index,src,base,length);
    }
}

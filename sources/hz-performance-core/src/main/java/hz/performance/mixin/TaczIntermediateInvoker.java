package hz.performance.mixin;

import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Invoke upstream math unchanged, on exclusively owned quaternion inputs. */
@Mixin(targets="com.tacz.guns.api.client.animation.interpolator.CustomInterpolator", remap=false)
public interface TaczIntermediateInvoker {
    @Invoker(value="intermediate", remap=false)
    static float[] hz$intermediate(Quaternionf a, Quaternionf b, Quaternionf c) {
        throw new AssertionError("Mixin invoker not applied");
    }
}

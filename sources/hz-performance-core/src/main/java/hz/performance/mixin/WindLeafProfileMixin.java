package hz.performance.mixin;

import hz.performance.profile.ClientProfiles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="com.macatmovie.livingwind.client.WindLeafSpawner",remap=false)
abstract class WindLeafProfileMixin {
    @Shadow public static void reset() { throw new AssertionError(); }
    @Unique private static boolean hz$suppressed;
    @Inject(method="tick",at=@At("HEAD"),cancellable=true,require=1)
    private static void hz$leaves(CallbackInfo ci) {
        if (!ClientProfiles.get().leaves()) {
            if (!hz$suppressed) {
                reset();
                hz$suppressed=true;
            }
            ci.cancel();
        } else hz$suppressed=false;
    }
}

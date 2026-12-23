package hz.performance.mixin;

import hz.performance.profile.ClientProfiles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="com.macatmovie.livingwind.client.WindStreakSpawner",remap=false)
abstract class WindStreakProfileMixin {
    @Shadow private static float spawnCredit;
    @Inject(method="tick",at=@At("HEAD"),cancellable=true,require=1)
    private static void hz$streaks(CallbackInfo ci) {
        if (!ClientProfiles.get().streaks()) {
            spawnCredit=0f;
            ci.cancel();
        }
    }
}

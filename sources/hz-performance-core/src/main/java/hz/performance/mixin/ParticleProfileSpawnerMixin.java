package hz.performance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import hz.performance.profile.ClientProfiles;
import hz.performance.profile.VisualProfile;
import pigcart.particlerain.config.ConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="pigcart.particlerain.ParticleSpawner",remap=false)
abstract class ParticleProfileSpawnerMixin {
    @Shadow public static int particleCount;

    @ModifyExpressionValue(method={"tick","getSkyParticleDensity","tickSurfaceFX"},
        at=@At(value="FIELD",target="Lpigcart/particlerain/config/ConfigData$PerformanceOptions;particleAmount:I"),
        require=3,allow=3)
    private static int hz$weatherAmount(int original) {
        return ClientProfiles.get().amount(original);
    }

    @ModifyExpressionValue(method="getSkyParticleDensity",at=@At(value="FIELD",
        target="Lpigcart/particlerain/config/ConfigData$PerformanceOptions;particleStormDensity:F"),require=1)
    private static float hz$storm(float original) {
        return ClientProfiles.get().storm(original);
    }

    @ModifyExpressionValue(method="tickSkyFX",at=@At(value="FIELD",
        target="Lpigcart/particlerain/config/ConfigData$PerformanceOptions;particleDistance:I"),require=3,allow=3)
    private static int hz$radius(int original) {
        return ClientProfiles.get().distance(original);
    }

    // Block effects use a separate path from the regular weather budget.
    @Inject(method="tickBlockFX",at=@At("HEAD"),cancellable=true,require=1)
    private static void hz$blockBudget(CallbackInfo ci) {
        VisualProfile profile = ClientProfiles.get();
        if (profile != VisualProfile.QUALITY && particleCount >= profile.amount(ConfigManager.getConfig().perf.particleAmount)) {
            ci.cancel();
        }
    }
}

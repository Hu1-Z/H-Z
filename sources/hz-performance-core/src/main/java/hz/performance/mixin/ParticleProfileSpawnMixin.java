package hz.performance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hz.performance.profile.ClientProfiles;
import hz.performance.profile.VisualProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import pigcart.particlerain.ParticleSpawner;
import pigcart.particlerain.config.ConfigManager;
import pigcart.particlerain.config.ParticleData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets="pigcart.particlerain.ParticleSpawner",remap=false)
abstract class ParticleProfileSpawnMixin {
    // Limit each weather spawn, including bursts inside the three existing loops.
    @WrapOperation(method={"tickBlockFX","tickSkyFX","tickSurfaceFX"},
        at=@At(value="INVOKE",target="Lpigcart/particlerain/config/ParticleData$ParticleStyle;spawn(Lnet/minecraft/client/multiplayer/ClientLevel;DDDLpigcart/particlerain/config/ParticleData;)V"),require=3,allow=3)
    private static void hz$limitSpawn(ParticleData.ParticleStyle style, ClientLevel level, double x, double y, double z, ParticleData data, Operation<Void> original) {
        VisualProfile profile = ClientProfiles.get();
        if (profile == VisualProfile.QUALITY || ParticleSpawner.particleCount < profile.amount(ConfigManager.getConfig().perf.particleAmount))
            original.call(style,level,x,y,z,data);
        else hz.performance.Metrics.PROFILE_RAIN_BLOCKED.inc();
    }
}

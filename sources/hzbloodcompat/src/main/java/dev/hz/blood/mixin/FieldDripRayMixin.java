package dev.hz.blood.mixin;

import dev.hz.blood.SnowSurface;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="dev.fieldmed.HealthNetwork",remap=false)
abstract class FieldDripRayMixin {
    // The medical drip packets carry the server's hit position, not a BloodFlight ray.
    @Redirect(method="drip",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;",remap=false))
    private static BlockHitResult hz$visibleSnow(ServerLevel level,ClipContext original){
        return level.clip(SnowSurface.medicalDripContext(original));
    }
}

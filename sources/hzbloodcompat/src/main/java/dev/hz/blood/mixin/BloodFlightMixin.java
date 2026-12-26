package dev.hz.blood.mixin;
import dev.hz.blood.SnowSurface;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="tailorworks.betterbloodoverlay_1_20_1.BloodFlight",remap=false)
abstract class BloodFlightMixin {
    /** Only the original droplet trajectory ray uses a snow-aware clip context. */
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/client/multiplayer/ClientLevel;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;",remap=false))
    private static BlockHitResult hz$flight(ClientLevel level,ClipContext original){
        return level.clip(SnowSurface.flightContext(original));
    }
}

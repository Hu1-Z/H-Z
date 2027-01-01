package dev.hz.blood.mixin;
import dev.hz.blood.SnowSurface;
import dev.hz.blood.DropletBudget;
import dev.hz.blood.FlightLaunch;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tailorworks.betterbloodoverlay_1_20_1.BloodFlight;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="tailorworks.betterbloodoverlay_1_20_1.BloodFlight",remap=false)
abstract class BloodFlightMixin {
    @Shadow @Final private static List<?> drops;
    @Shadow static int cap(){throw new AssertionError();}
    @Unique private static final DropletBudget.Deferred<FlightLaunch> hz$deferred=new DropletBudget.Deferred<>();
    @Inject(method="launch",at=@At("HEAD"),cancellable=true)
    private static void hz$defer(Vec3 pos,Vec3 velocity,float volume,float[] color,CallbackInfo ci){
        if(hz$deferred.offer(new FlightLaunch(pos,velocity,volume,color),cap()))ci.cancel();
    }
    @Inject(method="tick",at=@At("HEAD"))
    private static void hz$begin(ClientLevel level,CallbackInfo ci){
        hz$trim();hz$deferred.begin();
    }
    @Inject(method="tick",at=@At("RETURN"))
    private static void hz$end(ClientLevel level,CallbackInfo ci){
        var pending=hz$deferred.end();
        hz$trim(); // the original tick adds split children as a batch, bypassing launch's cap.
        for(FlightLaunch l:pending)BloodFlight.launch(l.pos(),l.velocity(),l.volume(),l.color());
        hz$trim();
    }
    @Unique private static void hz$trim(){DropletBudget.trim(drops,cap(),d->((BloodDropAccessor)d).hz$volume());}

    /** Only the original droplet trajectory ray uses a snow-aware clip context. */
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/client/multiplayer/ClientLevel;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;",remap=false))
    private static BlockHitResult hz$flight(ClientLevel level,ClipContext original){
        return level.clip(SnowSurface.flightContext(original));
    }
}

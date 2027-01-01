package dev.hz.blood.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(targets="tailorworks.betterbloodoverlay_1_20_1.BloodFlight$Drop",remap=false)
public interface BloodDropAccessor {
    @Accessor("vol") float hz$volume();
}

package hz.performance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import hz.performance.map.MapBudget;
import hz.performance.map.MapTiming;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Xaero's World Map 1.47.0. Preserve upstream cursor, locks, GL and fast-write semantics. */
@Mixin(targets = "xaero.map.MapWriter", remap = false)
abstract class MapWriterBudgetMixin {
    @Unique
    private static final int hz$budgetMicros = Math.max(0,
        Math.min(4348, Integer.getInteger("hz.map.budgetMicros", 0)));
    @Unique
    private static final boolean hz$timing = Boolean.getBoolean("hz.map.timing");
    @Unique
    private long hz$start;

    @ModifyExpressionValue(method = "onRender", at = @At(value = "INVOKE",
        target = "Ljava/lang/Math;min(JJ)J", remap = false), require = 1, remap = false)
    private long hz$capWriteBudget(long original) {
        if (!hz.performance.RuntimeSwitch.enabled()) return original;
        Minecraft mc = Minecraft.getInstance();
        return MapBudget.limit(original, mc.level != null && mc.screen == null, hz$budgetMicros);
    }

    @Inject(method = "onRender", at = @At("HEAD"), require = 1, remap = false)
    private void hz$beginTiming(CallbackInfo ci) {
        hz$start=0;
        if (hz.performance.RuntimeSwitch.enabled() && hz$timing) hz$start = System.nanoTime();
    }
    @Inject(method = "onRender", at = @At("RETURN"), require = 1, remap = false)
    private void hz$endTiming(CallbackInfo ci) {
        if (hz.performance.RuntimeSwitch.enabled() && hz$start!=0) MapTiming.record(System.nanoTime() - hz$start);
    }
}

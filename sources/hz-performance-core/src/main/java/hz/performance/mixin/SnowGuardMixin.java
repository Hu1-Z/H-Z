package hz.performance.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Never merge distinct snow entities, remove snow or change a server tick. */
@Mixin(value=ClientLevel.class,remap=false)
abstract class SnowGuardMixin {
    @Unique private static final boolean hz$guard = Boolean.parseBoolean(System.getProperty("hz.snow.guard","true"));
    @Unique private static final int hz$threshold = Math.clamp(Integer.getInteger("hz.snow.warn",256),16,65536);
    @Unique private int hz$recentSnow;
    @Unique private long hz$windowStart;

    @Inject(method="addEntity(Lnet/minecraft/world/entity/Entity;)V",at=@At("HEAD"),cancellable=true)
    private void hz$snow(Entity entity, CallbackInfo ci) {
        if (!hz$guard || !(entity instanceof FallingBlockEntity block) || !block.getBlockState().is(Blocks.SNOW)) return;
        ClientLevel level = (ClientLevel)(Object)this;
        if (level.getEntity(entity.getId()) == entity && !entity.isRemoved()) {
            hz.performance.Metrics.SNOW_DUPLICATE.inc();
            ci.cancel();
            return;
        }
        long tick = level.getGameTime();
        if (tick < hz$windowStart || tick - hz$windowStart >= 100) {
            hz$windowStart = tick;
            hz$recentSnow = 0;
        }
        if (++hz$recentSnow == hz$threshold)
            LoggerFactory.getLogger("H-Z Snow").warn("At least {} falling snow spawns within 100 ticks at {}. Check server snow updates.",hz$threshold,entity.blockPosition());
    }
}

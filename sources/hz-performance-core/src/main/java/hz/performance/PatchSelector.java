package hz.performance;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Remove disabled injections before validation so a switch can recover from a mixin conflict. */
public final class PatchSelector implements IMixinConfigPlugin {
    private static boolean on(String key) {
        return Boolean.parseBoolean(System.getProperty("hz."+key, "true"));
    }
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        if (!hz.performance.profile.OptimizationSwitch.enabledAtStartup()) return false;
        return switch (mixin.substring(mixin.lastIndexOf('.')+1)) {
            case "FoliageMeshMixin" -> on("foliage.pack");
            case "FoliageCurveMixin" -> on("foliage.curve");
            case "FoliageNearestMixin" -> on("foliage.prune");
            case "FoliageLightingCacheMixin" -> on("foliage.lightCache");
            case "FoliageLightingScopeMixin" -> on("foliage.lightCache") || Boolean.getBoolean("hz.stats");
            case "FoliageSpriteMixin" -> on("sodium.sprites");
            case "ParticleCollisionMixin","WeatherParticleAccessor" -> on("particle.skipFinishedCollision");
            case "ParticleStateMixin" -> on("particle.state");
            case "ParticleFlipMixin" -> on("particle.flip");
            case "MapHeightMixin" -> on("map.topDown");
            case "MapWriterBudgetMixin" -> Integer.getInteger("hz.map.budgetMicros",0)>0 ||
                Boolean.getBoolean("hz.map.timing") || Boolean.getBoolean("hz.stats");
            case "TaczIntermediateInvoker","TaczReloadMixin","TaczSquadMixin" -> on("tacz.squadCache");
            case "SuperbBoneMixin" -> on("superb.bones");
            case "DroneLayerMixin" -> Boolean.getBoolean("hz.superb.drone");
            case "ParticleProfileSpawnerMixin","ParticleProfileSpawnMixin","ParticleProfileRadiusMixin",
                 "WindLeafProfileMixin","WindLeafParticleProfileMixin","WindStreakProfileMixin","PrimalSnowProfileMixin" -> on("visualProfiles");
            case "SnowGuardMixin" -> on("snow.guard");
            default -> true;
        };
    }
    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo info) {}
}

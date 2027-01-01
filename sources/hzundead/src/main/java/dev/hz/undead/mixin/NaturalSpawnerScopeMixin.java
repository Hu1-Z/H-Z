package dev.hz.undead.mixin;
import dev.hz.undead.RegionalSpawnScope;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NaturalSpawner.class)
abstract class NaturalSpawnerScopeMixin {
    @Inject(method="spawnForChunk",at=@At("HEAD"))
    private static void hz$enter(ServerLevel level,LevelChunk chunk,NaturalSpawner.SpawnState state,
                                boolean enemies,boolean friends,boolean persistent,CallbackInfo ci){
        RegionalSpawnScope.enter(level.dimension().equals(Level.OVERWORLD));
    }
    @Inject(method="spawnForChunk",at=@At("RETURN"))
    private static void hz$leave(ServerLevel level,LevelChunk chunk,NaturalSpawner.SpawnState state,
                                boolean enemies,boolean friends,boolean persistent,CallbackInfo ci){
        RegionalSpawnScope.leave();
    }
}

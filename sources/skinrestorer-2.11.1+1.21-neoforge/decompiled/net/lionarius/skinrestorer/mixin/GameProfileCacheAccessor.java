package net.lionarius.skinrestorer.mixin;

import java.util.Map;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.server.players.GameProfileCache.GameProfileInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GameProfileCache.class)
public interface GameProfileCacheAccessor {
   @Accessor
   Map<String, GameProfileInfo> getProfilesByName();
}

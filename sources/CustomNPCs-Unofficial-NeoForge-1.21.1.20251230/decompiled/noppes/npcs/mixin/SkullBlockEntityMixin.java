package noppes.npcs.mixin;

import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SkullBlockEntity.class)
public interface SkullBlockEntityMixin {
   @Invoker("fetchGameProfile")
   static CompletableFuture<Optional<GameProfile>> callFetchGameProfile(String p_298654_) {
      return null;
   }
}

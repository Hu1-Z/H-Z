package noppes.npcs.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer extends Player {
   public MixinServerPlayer(Level level, BlockPos pos, float yRot, GameProfile gameProfile) {
      super(level, pos, yRot, gameProfile);
   }
}

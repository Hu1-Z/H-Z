package bin.cnpcplus.mixin.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinEntityNPCInterfaceReset {
   @Redirect(method = "reset()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;getPlayers()Ljava/util/List;"), remap = false)
   private List<ServerPlayer> cnpcplus$filterSameDimension(PlayerList playerList) {
      EntityNPCInterface self = (EntityNPCInterface)this;
      List<ServerPlayer> filtered = new ArrayList<>();

      for (ServerPlayer p : playerList.getPlayers()) {
         if (p.level() == self.level()) {
            filtered.add(p);
         }
      }

      return filtered;
   }
}

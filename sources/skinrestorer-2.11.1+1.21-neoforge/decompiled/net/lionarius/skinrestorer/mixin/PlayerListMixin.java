package net.lionarius.skinrestorer.mixin;

import java.util.List;
import java.util.UUID;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.skin.SkinService;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
   @Shadow
   @Final
   private MinecraftServer server;

   @Shadow
   public abstract List<ServerPlayer> getPlayers();

   @Inject(method = "remove", at = @At("TAIL"))
   private void remove(ServerPlayer player, CallbackInfo ci) {
      SkinRestorer.Events.onPlayerDisconnect(player);
   }

   @Inject(method = "removeAll", at = @At("HEAD"))
   private void removeAll(CallbackInfo ci) {
      for (ServerPlayer player : this.getPlayers()) {
         SkinRestorer.Events.onPlayerDisconnect(player);
      }
   }

   @Inject(method = "placeNewPlayer", at = @At("HEAD"))
   private void placeNewPlayer(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
      int delay = SkinRestorer.getConfig().join().applyDelay();
      if (delay <= 0) {
         skinrestorer$tryApplySkin(player);
      } else {
         UUID uuid = player.getUUID();
         SkinRestorer.getTickedScheduler().schedule(() -> {
            ServerPlayer actualPlayer = this.server.getPlayerList().getPlayer(uuid);
            if (actualPlayer != null) {
               skinrestorer$tryApplySkin(actualPlayer);
            }
         }, delay, uuid);
      }
   }

   @Unique
   private static void skinrestorer$tryApplySkin(ServerPlayer player) {
      if (SkinRestorer.getSkinStorage().hasSavedSkin(player.getUUID())) {
         SkinService.applySkin(player, SkinRestorer.getSkinStorage().getSkin(player.getUUID()), true);
      }
   }
}

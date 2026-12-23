package fi.dy.masa.malilib.mixin.client;

import fi.dy.masa.malilib.event.InitializationHandler;
import fi.dy.masa.malilib.event.TickHandler;
import fi.dy.masa.malilib.event.WorldLoadHandler;
import fi.dy.masa.malilib.hotkeys.KeybindMulti;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen.Reason;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraftClient {
   @Shadow
   public ClientLevel level;
   @Unique
   private ClientLevel worldBefore;

   @Inject(method = "<init>(Lnet/minecraft/client/main/GameConfig;)V", at = @At("RETURN"))
   private void onInitComplete(GameConfig args, CallbackInfo ci) {
      ((InitializationHandler)InitializationHandler.getInstance()).onGameInitDone();
   }

   @Inject(
      method = "doWorldLoad(Lnet/minecraft/world/level/storage/LevelStorageSource$LevelStorageAccess;Lnet/minecraft/server/packs/repository/PackRepository;Lnet/minecraft/server/WorldStem;Z)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/GameProfileCache;setUsesAuthentication(Z)V", shift = Shift.BEFORE)
   )
   private void malilib_onStartIntegratedServer(
      LevelStorageAccess session, PackRepository dataPackManager, WorldStem saveLoader, boolean newWorld, CallbackInfo ci
   ) {
      ((WorldLoadHandler)WorldLoadHandler.getInstance()).onWorldLoadImmutable(saveLoader.registries().compositeAccess());
   }

   @Inject(method = "tick()V", at = @At("RETURN"))
   private void onPostKeyboardInput(CallbackInfo ci) {
      KeybindMulti.reCheckPressedKeys();
      TickHandler.getInstance().onClientTick((Minecraft)this);
   }

   @Inject(
      method = "setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/gui/screens/ReceivingLevelScreen$Reason;)V",
      at = @At("HEAD")
   )
   private void onLoadWorldPre(ClientLevel worldClientIn, Reason worldEntryReason, CallbackInfo ci) {
      if (this.level != null) {
         this.worldBefore = this.level;
         ((WorldLoadHandler)WorldLoadHandler.getInstance()).onWorldLoadPre(this.level, worldClientIn, (Minecraft)this);
      }
   }

   @Inject(
      method = "setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/gui/screens/ReceivingLevelScreen$Reason;)V",
      at = @At("RETURN")
   )
   private void onLoadWorldPost(ClientLevel worldClientIn, Reason worldEntryReason, CallbackInfo ci) {
      if (this.worldBefore != null) {
         ((WorldLoadHandler)WorldLoadHandler.getInstance()).onWorldLoadPost(this.worldBefore, worldClientIn, (Minecraft)this);
         this.worldBefore = null;
      }
   }

   @Inject(method = "clearClientLevel(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("HEAD"))
   private void onReconfigurationPre(Screen screen, CallbackInfo ci) {
      this.worldBefore = this.level;
      ((WorldLoadHandler)WorldLoadHandler.getInstance()).onWorldLoadPre(this.worldBefore, null, (Minecraft)this);
   }

   @Inject(method = "clearClientLevel(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("RETURN"))
   private void onReconfigurationPost(Screen screen, CallbackInfo ci) {
      ((WorldLoadHandler)WorldLoadHandler.getInstance()).onWorldLoadPost(this.worldBefore, null, (Minecraft)this);
      this.worldBefore = null;
   }

   @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At("HEAD"))
   private void onDisconnectPre(Screen screen, boolean bl, CallbackInfo ci) {
      this.worldBefore = this.level;
      ((WorldLoadHandler)WorldLoadHandler.getInstance()).onWorldLoadPre(this.worldBefore, null, (Minecraft)this);
   }

   @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At("RETURN"))
   private void onDisconnectPost(Screen screen, boolean bl, CallbackInfo ci) {
      ((WorldLoadHandler)WorldLoadHandler.getInstance()).onWorldLoadPost(this.worldBefore, null, (Minecraft)this);
      this.worldBefore = null;
   }
}

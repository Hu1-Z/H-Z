package dev.fieldmed.mixin;

import dev.fieldmed.client.BackRifleLayer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerRenderer.class})
abstract class BackRiflePlayerLayerMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
   protected BackRiflePlayerLayerMixin(Context var1, PlayerModel<AbstractClientPlayer> var2, float var3) {
      super(var1, var2, var3);
   }

   @Inject(
      method = {"<init>(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;Z)V"},
      at = {@At("RETURN")}
   )
   private void fieldmed$addBackRifles(Context var1, boolean var2, CallbackInfo var3) {
      this.addLayer(new BackRifleLayer(this));
   }
}

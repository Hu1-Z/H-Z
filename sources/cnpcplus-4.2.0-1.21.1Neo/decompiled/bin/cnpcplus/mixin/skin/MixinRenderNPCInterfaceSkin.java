package bin.cnpcplus.mixin.skin;

import com.mojang.authlib.GameProfile;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.client.renderer.RenderNPCInterface;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RenderNPCInterface.class, remap = false)
public class MixinRenderNPCInterfaceSkin {
   @Inject(
      method = "getTextureLocation(Lnoppes/npcs/entity/EntityNPCInterface;)Lnet/minecraft/resources/ResourceLocation;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void cnpcplus$playerSkin(EntityNPCInterface npc, CallbackInfoReturnable<ResourceLocation> cir) {
      if (npc != null) {
         if (npc.textureLocation == null) {
            if (npc.display != null && npc.display.skinType == 1) {
               GameProfile profile = npc.display.playerProfile;
               if (profile != null) {
                  if (profile.getId() == null) {
                     cir.setReturnValue(DefaultPlayerSkin.getDefaultTexture());
                  } else {
                     Minecraft mc = Minecraft.getInstance();
                     if (mc.getSkinManager() != null) {
                        CompletableFuture<PlayerSkin> future;
                        try {
                           future = mc.getSkinManager().getOrLoad(profile);
                        } catch (Exception e) {
                           return;
                        }

                        if (future != null) {
                           if (future.isDone() && !future.isCompletedExceptionally()) {
                              PlayerSkin skin = future.getNow(null);
                              if (skin == null || skin.texture() == null) {
                                 cir.setReturnValue(DefaultPlayerSkin.getDefaultTexture());
                              } else if (cnpcplus$isDefault(skin, profile)) {
                                 cir.setReturnValue(skin.texture());
                              } else {
                                 npc.textureLocation = skin.texture();
                                 cir.setReturnValue(npc.textureLocation);
                              }
                           } else {
                              cir.setReturnValue(DefaultPlayerSkin.getDefaultTexture());
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Unique
   private static boolean cnpcplus$isDefault(PlayerSkin skin, GameProfile profile) {
      try {
         PlayerSkin fallback = DefaultPlayerSkin.get(profile);
         return fallback != null && fallback.texture() != null && fallback.texture().equals(skin.texture());
      } catch (Exception e) {
         return false;
      }
   }
}

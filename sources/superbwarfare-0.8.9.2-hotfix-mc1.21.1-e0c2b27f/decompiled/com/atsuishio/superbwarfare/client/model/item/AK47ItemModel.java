package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.rifle.AK47Item;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class AK47ItemModel extends CustomGunModel<AK47Item> {
   public static float rotXBipod = 0.0F;

   public void setCustomAnimations(AK47Item animatable, long instanceId, AnimationState<AK47Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone scope = this.getAnimationProcessor().getBone("Scope1");
            GeoBone scope2 = this.getAnimationProcessor().getBone("Scope2");
            GeoBone scope3 = this.getAnimationProcessor().getBone("Scope3");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            int type = GunData.from(stack).attachment.get(AttachmentType.SCOPE);

            float posYAlt = switch (type) {
               case 2 -> 0.45F;
               case 3 -> 0.5F;
               default -> 0.0F;
            };

            float posX = switch (type) {
               case 0, 1, 3 -> 1.962F;
               case 2 -> 1.852F;
               default -> 0.0F;
            };

            float posY = switch (type) {
               case 0 -> 1.071F;
               case 1 -> 0.261F;
               case 2 -> 0.162F + posYAlt;
               case 3 -> 0.099F + posYAlt;
               default -> 0.0F;
            };

            float scaleZ = switch (type) {
               case 0 -> 0.55F;
               case 1 -> 0.2F;
               case 2 -> 0.87F;
               case 3 -> 0.84F;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0, 1 -> 2.8F;
               case 2 -> 4.74F;
               case 3 -> 4.5F;
               default -> 0.0F;
            };
            gun.setPosX(posX * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz) - posYAlt);
            gun.setPosZ(posZ * (float)zp + (float)(0.2F * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
            scope.setScaleZ(1.0F - 0.4F * (float)zp);
            scope2.setScaleZ(1.0F - 0.3F * (float)zp);
            scope3.setScaleZ(1.0F - 0.7F * (float)zp);
            GeoBone shen;
            if (zt < 0.5) {
               shen = this.getAnimationProcessor().getBone("fireRootNormal");
            } else {
               shen = switch (type) {
                  case 0 -> this.getAnimationProcessor().getBone("fireRoot0");
                  case 1 -> this.getAnimationProcessor().getBone("fireRoot1");
                  case 2 -> this.getAnimationProcessor().getBone("fireRoot2");
                  case 3 -> this.getAnimationProcessor().getBone("fireRoot3");
                  default -> this.getAnimationProcessor().getBone("fireRootNormal");
               };
            }

            ClientEventHandler.handleShootAnimation(shen, 1.0F, -1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.5F, 0.8F);
            GeoBone shuan = this.getAnimationProcessor().getBone("shuan");
            shuan.setPosZ(3.0F * (float)ClientEventHandler.boltMove);
            CrossHairOverlay.gunRot = shen.getRotZ();
            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            rotXBipod = Mth.lerp(1.5F * times, rotXBipod, ClientEventHandler.isProne(player) ? -90.0F : 0.0F);
            l.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            r.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.98 * zt);
            float numP = (float)(1.0 - 0.92 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 1.0F, 0.35F);
         }
      }
   }
}

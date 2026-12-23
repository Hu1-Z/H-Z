package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.sniper.SvdItem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class SvdItemModel extends CustomGunModel<SvdItem> {
   public static float rotXBipod = 0.0F;

   public void setCustomAnimations(SvdItem animatable, long instanceId, AnimationState<SvdItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone bolt = this.getAnimationProcessor().getBone("bolt");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            double fp = ClientEventHandler.boltMove;
            GunData data = GunData.from(stack);
            int type = data.attachment.get(AttachmentType.SCOPE);

            float posX = switch (type) {
               case 0, 1 -> 1.701F;
               case 2 -> 1.531F;
               case 3 -> 1.708F;
               default -> 0.0F;
            };

            float posY = switch (type) {
               case 0 -> 1.02F;
               case 1 -> 0.04F;
               case 2 -> 0.12F;
               case 3 -> -0.13F;
               default -> 0.0F;
            };

            float scaleZ = switch (type) {
               case 0 -> 0.4F;
               case 1 -> 0.45F;
               case 2 -> 0.85F;
               case 3 -> 0.95F;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0 -> 7.0F;
               case 1 -> 7.5F;
               case 2 -> 12.85F;
               case 3 -> 14.08F;
               default -> 0.0F;
            };
            gun.setPosX(posX * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(posZ * (float)zp + (float)(0.3F * zpz));
            gun.setRotZ((float)(0.05F * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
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

            ClientEventHandler.handleShootAnimation(shen, 0.8F, 0.5F, 2.0F, 1.5F, 2.0F, 1.4F, 0.4F, 0.7F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            bolt.setPosZ(4.5F * (float)fp);
            if (data.holdOpen.get()) {
               bolt.setPosZ(3.5F);
            }

            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            rotXBipod = Mth.lerp(1.5F * times, rotXBipod, ClientEventHandler.isProne(player) ? -90.0F : 0.0F);
            l.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            r.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.96 * zt);
            float numP = (float)(1.0 - 0.9 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 1.0F, 0.65F);
         }
      }
   }
}

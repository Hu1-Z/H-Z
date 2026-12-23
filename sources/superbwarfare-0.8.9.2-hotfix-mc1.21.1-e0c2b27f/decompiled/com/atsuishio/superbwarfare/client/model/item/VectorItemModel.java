package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.smg.VectorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class VectorItemModel extends CustomGunModel<VectorItem> {
   public static float rotXSight = 0.0F;

   public void setCustomAnimations(VectorItem animatable, long instanceId, AnimationState<VectorItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone scope = this.getAnimationProcessor().getBone("Scope1");
            GeoBone kmj = this.getAnimationProcessor().getBone("kuaimanji");
            GeoBone sight1fold = this.getAnimationProcessor().getBone("SightFold1");
            GeoBone sight2fold = this.getAnimationProcessor().getBone("SightFold2");
            GunData data = GunData.from(stack);
            switch (data.selectedFireModeInfo().mode) {
               case SEMI:
                  kmj.setRotX((float) (-Math.PI * 2.0 / 3.0));
                  break;
               case BURST:
                  kmj.setRotX((float) (-Math.PI / 3));
                  break;
               case AUTO:
                  kmj.setRotX(0.0F);
            }

            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            int type = GunData.from(stack).attachment.get(AttachmentType.SCOPE);

            float posY = switch (type) {
               case 1 -> 0.74F;
               case 2 -> 0.12F;
               default -> 0.07F;
            };
            gun.setPosX(2.356F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ((type == 2 ? 6 : 5) * (float)zp + (float)(0.3F * zpz));
            gun.setScaleZ(1.0F - 0.5F * (float)zp);
            scope.setScaleZ(1.0F - 0.2F * (float)zp);
            GeoBone shen;
            if (zt < 0.5) {
               shen = this.getAnimationProcessor().getBone("fireRootNormal");
            } else {
               shen = switch (type) {
                  case 0 -> this.getAnimationProcessor().getBone("fireRoot0");
                  case 1 -> this.getAnimationProcessor().getBone("fireRoot1");
                  case 2 -> this.getAnimationProcessor().getBone("fireRoot2");
                  default -> this.getAnimationProcessor().getBone("fireRootNormal");
               };
            }

            ClientEventHandler.handleShootAnimation(shen, 1.0F, -0.75F, 1.2F, 0.3F, 1.6F, 1.0F, 0.5F, 0.7F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            rotXSight = Mth.lerp(1.5F * times, rotXSight, type == 0 ? 0.0F : 90.0F);
            sight1fold.setRotX(rotXSight * (float) (Math.PI / 180.0));
            sight2fold.setRotX(rotXSight * (float) (Math.PI / 180.0));
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 1.0F, 0.0F, 3.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.92 * zt);
            float numP = (float)(1.0 - 0.88 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 1.2F, 0.45F);
         }
      }
   }
}

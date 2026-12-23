package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.rifle.AK12Item;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class AK12ItemModel extends CustomGunModel<AK12Item> {
   public static float rotXBipod = 0.0F;

   public void setCustomAnimations(AK12Item animatable, long instanceId, AnimationState<AK12Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone scope1 = this.getAnimationProcessor().getBone("Scope1");
            GeoBone scope2 = this.getAnimationProcessor().getBone("Scope2");
            GeoBone scope3 = this.getAnimationProcessor().getBone("Scope3");
            GeoBone frontSight = this.getAnimationProcessor().getBone("qianjimiao");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            int type = GunData.from(stack).attachment.get(AttachmentType.SCOPE);

            float posY = switch (type) {
               case 0 -> 0.781F;
               case 1 -> 0.371F;
               case 2 -> -0.021F;
               case 3 -> -0.01F;
               default -> 0.0F;
            };

            float scaleZ = switch (type) {
               case 0 -> 0.52F;
               case 1 -> 0.6F;
               case 2 -> 0.77F;
               case 3 -> 0.84F;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0 -> 3.0F;
               case 1 -> 3.4F;
               case 2 -> 4.1F;
               case 3 -> 5.14F;
               default -> 0.0F;
            };
            if (type == 2) {
               frontSight.setPosY(-0.4F * (float)zp);
            }

            gun.setPosX(1.96F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(posZ * (float)zp + (float)(0.5 * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
            scope1.setScaleZ(1.0F - 0.4F * (float)zp);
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

            ClientEventHandler.handleShootAnimation(shen, 0.95F, -0.95F, 0.85F, 0.8F, 0.9F, 1.0F, 0.5F, 0.8F);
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
            float numR = (float)(1.0 - 0.94 * zt);
            float numP = (float)(1.0 - 0.8 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 1.0F, 0.35F);
         }
      }
   }
}

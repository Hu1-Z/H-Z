package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.rifle.Qbz191Item;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class Qbz191ItemModel extends CustomGunModel<Qbz191Item> {
   public static float rotXSight = 0.0F;
   public static float rotXBipod = 0.0F;

   public void setCustomAnimations(Qbz191Item animatable, long instanceId, AnimationState<Qbz191Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone scope = this.getAnimationProcessor().getBone("Scope1");
            GeoBone scope2 = this.getAnimationProcessor().getBone("Scope2");
            GeoBone scope3 = this.getAnimationProcessor().getBone("Scope3");
            GeoBone sight1fold = this.getAnimationProcessor().getBone("sight1fold");
            GeoBone sight2fold = this.getAnimationProcessor().getBone("sight2fold");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            int type = GunData.from(stack).attachment.get(AttachmentType.SCOPE);
            rotXSight = Mth.lerp(1.5F * times, rotXSight, type == 0 ? 0.0F : 90.0F);

            float posY = switch (type) {
               case 0 -> 0.52F;
               case 1 -> 0.63F;
               case 2 -> 0.43F;
               case 3 -> 0.27F;
               default -> 0.0F;
            };

            float scaleZ = switch (type) {
               case 0, 1 -> 0.5F;
               case 2 -> 0.85F;
               case 3 -> 0.94F;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0 -> 3.4F;
               case 1 -> 3.5F;
               case 2 -> 6.6F;
               case 3 -> 6.4F;
               default -> 0.0F;
            };
            sight1fold.setRotX(rotXSight * (float) (Math.PI / 180.0));
            sight2fold.setRotX(rotXSight * (float) (Math.PI / 180.0));
            gun.setPosX(3.21F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(posZ * (float)zp + (float)(0.2F * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
            gun.setRotZ((float)(0.05F * zpz));
            scope.setScaleZ(1.0F - 0.4F * (float)zp);
            scope2.setScaleZ(1.0F - 0.27F * (float)zp);
            scope3.setScaleZ(1.0F + 0.2F * (float)zp);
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

            ClientEventHandler.handleShootAnimation(shen, 0.95F, -0.95F, 0.85F, 0.8F, 0.9F, 1.0F, 0.5F, 0.75F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            GeoBone bolt = this.getAnimationProcessor().getBone("bolt");
            bolt.setPosZ(3.0F * (float)ClientEventHandler.boltMove);
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 2.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.985 * zt);
            float numP = (float)(1.0 - 0.92 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 1.0F, 0.55F);
         }
      }
   }
}

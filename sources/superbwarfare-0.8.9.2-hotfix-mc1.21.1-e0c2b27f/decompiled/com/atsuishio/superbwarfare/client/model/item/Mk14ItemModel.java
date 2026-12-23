package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.rifle.Mk14Item;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class Mk14ItemModel extends CustomGunModel<Mk14Item> {
   public static float rotXBipod = 0.0F;

   public void setCustomAnimations(Mk14Item animatable, long instanceId, AnimationState<Mk14Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bones");
            GeoBone action = this.getAnimationProcessor().getBone("action");
            GeoBone scope2 = this.getAnimationProcessor().getBone("Scope2");
            GeoBone scope3 = this.getAnimationProcessor().getBone("Scope3");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            double fp = ClientEventHandler.boltMove;
            int type = GunData.from(stack).attachment.get(AttachmentType.SCOPE);

            float posY = switch (type) {
               case 0 -> 1.68F;
               case 1 -> 0.23F;
               case 2 -> -0.05F;
               case 3 -> -0.07F;
               default -> 0.0F;
            };

            float scaleZ = switch (type) {
               case 0 -> 0.4F;
               case 1 -> 0.5F;
               case 2 -> 0.8F;
               case 3 -> 0.84F;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0 -> 2.0F;
               case 1 -> 3.0F;
               case 2 -> 5.0F;
               case 3 -> 5.2F;
               default -> 0.0F;
            };
            gun.setPosX(2.714F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(posZ * (float)zp + (float)(0.3F * zpz));
            gun.setRotZ((float)(0.05F * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
            scope2.setScaleZ(1.0F - 0.8F * (float)zp);
            scope3.setScaleZ(1.0F - 0.55F * (float)zp);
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

            ClientEventHandler.handleShootAnimation(shen, 1.0F, -0.4F, 1.0F, 1.1F, 1.0F, 1.0F, 0.5F, 0.7F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            action.setPosZ(2.5F * (float)fp);
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.98 * zt);
            float numP = (float)(1.0 - 0.97 * zt);
            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            rotXBipod = Mth.lerp(1.5F * times, rotXBipod, ClientEventHandler.isProne(player) ? -90.0F : 0.0F);
            l.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            r.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            AnimationHelper.handleShellsAnimation(this.getAnimationProcessor(), 1.2F, 0.55F);
            GeoBone shell = this.getAnimationProcessor().getBone("shell");
            GunData data = GunData.from(stack);
            if (data.holdOpen.get()) {
               action.setPosZ(2.5F);
               shell.setScaleX(0.0F);
               shell.setScaleY(0.0F);
               shell.setScaleZ(0.0F);
            } else {
               shell.setScaleX(1.0F);
               shell.setScaleY(1.0F);
               shell.setScaleZ(1.0F);
            }
         }
      }
   }
}

package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.sniper.Ntw20Item;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class Ntw20ItemModel extends CustomGunModel<Ntw20Item> {
   public static float rotXBipod = 0.0F;

   public void setCustomAnimations(Ntw20Item animatable, long instanceId, AnimationState<Ntw20Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone action = this.getAnimationProcessor().getBone("action");
            GeoBone lh = this.getAnimationProcessor().getBone("lh");
            GeoBone scope = this.getAnimationProcessor().getBone("Scope1");
            GeoBone scope2 = this.getAnimationProcessor().getBone("Scope2");
            GeoBone scope3 = this.getAnimationProcessor().getBone("Scope3");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            GunData data = GunData.from(stack);
            int type = data.attachment.get(AttachmentType.SCOPE);

            float posY = switch (type) {
               case 0 -> -0.25F;
               case 1 -> -0.24F;
               case 2 -> -0.5F;
               case 3 -> -0.28F;
               default -> 0.0F;
            };

            float scaleZ = switch (type) {
               case 0, 1 -> 0.5F;
               case 2 -> 0.8F;
               case 3 -> 0.78F;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0, 1 -> 7.0F;
               case 2 -> 9.8F;
               case 3 -> 9.9F;
               default -> 0.0F;
            };
            gun.setPosX(4.5525F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(posZ * (float)zp + (float)(0.3F * zpz));
            gun.setRotZ((float)(0.05F * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
            scope.setScaleZ(1.0F - 0.6F * (float)zp);
            scope2.setScaleZ(1.0F - 0.8F * (float)zp);
            scope3.setScaleZ(1.0F - 0.5F * (float)zp);
            GeoBone shen = this.getAnimationProcessor().getBone("fire");
            ClientEventHandler.handleShootAnimation(shen, 0.5F, 2.0F, 3.0F, 2.5F, 0.3F, 0.5F, 0.4F, 0.45F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            action.setPosZ(3.0F * (float)ClientEventHandler.boltMove);
            lh.setPosZ(-3.0F * (float)ClientEventHandler.boltMove);
            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            rotXBipod = Mth.lerp(1.5F * times, rotXBipod, ClientEventHandler.isProne(player) ? -90.0F : 0.0F);
            l.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            r.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 2.0F, false);
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float numR = (float)(1.0 - 0.98 * zt);
            float numP = (float)(1.0 - 0.88 * zt);
            if (data.reload.time() > 0 || data.bolt.actionTimer.get() > 0) {
               main.setRotX(numR * main.getRotX());
               main.setRotY(numR * main.getRotY());
               main.setRotZ(numR * main.getRotZ());
               main.setPosX(numP * main.getPosX());
               main.setPosY(numP * main.getPosY());
               main.setPosZ(numP * main.getPosZ());
               camera.setRotX(numR * camera.getRotX());
               camera.setRotY(numR * camera.getRotY());
               camera.setRotZ(numR * camera.getRotZ());
            }

            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
         }
      }
   }
}

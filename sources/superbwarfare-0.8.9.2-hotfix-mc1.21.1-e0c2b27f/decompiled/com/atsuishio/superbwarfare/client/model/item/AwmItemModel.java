package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.sniper.AwmItem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class AwmItemModel extends CustomGunModel<AwmItem> {
   public static float rotXBipod = 0.0F;
   public static float rotXSight = 0.0F;

   public void setCustomAnimations(AwmItem animatable, long instanceId, AnimationState<AwmItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            GeoBone scope = this.getAnimationProcessor().getBone("Scope1");
            GeoBone scope2 = this.getAnimationProcessor().getBone("Scope2");
            GeoBone scope3 = this.getAnimationProcessor().getBone("Scope3");
            GeoBone button = this.getAnimationProcessor().getBone("button");
            GeoBone button6 = this.getAnimationProcessor().getBone("button6");
            GeoBone button7 = this.getAnimationProcessor().getBone("button7");
            GeoBone strike = this.getAnimationProcessor().getBone("jizhen");
            GunData data = GunData.from(stack);
            int type = data.attachment.get(AttachmentType.SCOPE);
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;

            float posY = switch (type) {
               case 0 -> 0.15F;
               case 1 -> 0.28F;
               case 2 -> -0.06F;
               case 3 -> 0.135F;
               default -> 0.0F;
            };

            float scaleZ = switch (type) {
               case 0 -> 0.55F;
               case 1 -> 0.5F;
               case 2 -> 0.9F;
               case 3 -> 0.91F;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0 -> 3.5F;
               case 1 -> 2.5F;
               case 2 -> 5.5F;
               case 3 -> 6.7F;
               default -> 0.0F;
            };
            gun.setPosX(2.71F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(posZ * (float)zp + (float)(0.3F * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
            gun.setRotZ((float)(0.02F * zpz));
            scope.setScaleZ(1.0F - 0.6F * (float)zp);
            scope2.setScaleZ(1.0F - 0.2F * (float)zp);
            scope3.setScaleZ(1.0F - 0.2F * (float)zp);
            button.setScaleY(1.0F - 0.85F * (float)zp);
            button6.setScaleX(1.0F - 0.8F * (float)zp);
            button7.setScaleX(1.0F - 0.8F * (float)zp);
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 0.0F, 0.0F, 0.0F, false);
            GeoBone shen = this.getAnimationProcessor().getBone("fire");
            ClientEventHandler.handleShootAnimation(shen, 0.5F, 2.0F, 3.0F, 2.5F, 0.3F, 0.5F, 0.4F, 0.45F);
            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            rotXBipod = Mth.lerp(1.5F * times, rotXBipod, ClientEventHandler.isProne(player) ? -90.0F : 0.0F);
            l.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            r.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            GeoBone sight1fold = this.getAnimationProcessor().getBone("SightFold1");
            GeoBone sight2fold = this.getAnimationProcessor().getBone("SightFold2");
            rotXSight = Mth.lerp(1.5F * times, rotXSight, type == 0 ? 0.0F : 90.0F);
            sight1fold.setRotX(rotXSight * (float) (Math.PI / 180.0));
            sight2fold.setRotX(rotXSight * (float) (Math.PI / 180.0));
            if (data.closeStrike.get()) {
               strike.setPosZ(-0.2F);
            }

            float numR = (float)(1.0 - 0.92 * zt);
            float numP = (float)(1.0 - 0.82 * zt);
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

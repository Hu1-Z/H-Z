package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.handgun.TracheliumItem;
import com.atsuishio.superbwarfare.tools.NBTTool;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class TracheliumItemModel extends CustomGunModel<TracheliumItem> {
   public static float posYAlt = -0.83F;
   public static float scaleZAlt = 0.8F;
   public static float posZAlt = 13.7F;
   public static float rotXBipod = 0.0F;

   public void setCustomAnimations(TracheliumItem animatable, long instanceId, AnimationState<TracheliumItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone hammer = this.getAnimationProcessor().getBone("jichui");
            GeoBone lun = this.getAnimationProcessor().getBone("lun");
            GeoBone barrel1 = this.getAnimationProcessor().getBone("Barrel1");
            GeoBone barrel2 = this.getAnimationProcessor().getBone("Barrel2");
            GeoBone flare = this.getAnimationProcessor().getBone("flare");
            GeoBone camera = this.getAnimationProcessor().getBone("camera");
            GeoBone main = this.getAnimationProcessor().getBone("0");
            GeoBone scope2 = this.getAnimationProcessor().getBone("Scope2");
            float times = 0.4F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            GunData data = GunData.from(stack);
            int stockType = data.attachment.get(AttachmentType.STOCK);
            int barrelType = data.attachment.get(AttachmentType.BARREL);
            int scopeType = data.attachment.get(AttachmentType.SCOPE);
            int gripType = data.attachment.get(AttachmentType.GRIP);
            posYAlt = Mth.lerp(times, posYAlt, NBTTool.getTag(stack).getBoolean("ScopeAlt") ? -1.98F : -0.83F);
            scaleZAlt = Mth.lerp(times, scaleZAlt, NBTTool.getTag(stack).getBoolean("ScopeAlt") ? 0.4F : 0.8F);
            TracheliumItemModel.posZAlt = Mth.lerp(times, TracheliumItemModel.posZAlt, NBTTool.getTag(stack).getBoolean("ScopeAlt") ? 7.5F : 13.7F);

            float posY = switch (scopeType) {
               case 0, 3 -> 1.1F;
               case 1 -> -0.18F;
               case 2 -> posYAlt;
               default -> 0.0F;
            };

            float scaleZ = switch (scopeType) {
               case 0, 3 -> 0.2F;
               case 1 -> 0.6F;
               case 2 -> scaleZAlt;
               default -> 0.0F;
            };

            float posZ = switch (scopeType) {
               case 0, 3 -> 1.0F;
               case 1 -> 6.0F;
               case 2 -> TracheliumItemModel.posZAlt;
               default -> 0.0F;
            };
            float posZAlt = stockType == 2 ? 1.0F : 0.0F;
            gun.setPosX((float)(3.48F * zp));
            gun.setPosY((float)(posY * zp - 0.2F * zpz));
            gun.setPosZ((float)(posZ * zp + 0.2F * zpz) + posZAlt);
            gun.setScaleZ((float)(1.0 - scaleZ * zp));
            scope2.setScaleZ(1.0F - 0.7F * (float)zp);
            GeoBone shen;
            if (zt < 0.5) {
               shen = this.getAnimationProcessor().getBone("fireRootNormal");
            } else {
               shen = switch (scopeType) {
                  case 0 -> this.getAnimationProcessor().getBone("fireRoot0");
                  case 1 -> this.getAnimationProcessor().getBone("fireRoot1");
                  case 2 -> this.getAnimationProcessor().getBone("fireRoot2");
                  case 3 -> this.getAnimationProcessor().getBone("fireRoot3");
                  default -> this.getAnimationProcessor().getBone("fireRootNormal");
               };
            }

            ClientEventHandler.handleShootAnimation(shen, 1.25F, -2.0F, 1.85F, 3.5F, 1.3F, 1.0F, 0.2F, 0.75F);
            CrossHairOverlay.gunRot = shen.getRotZ();
            hammer.setRotX(0.87266463F * (float)ClientEventHandler.revolverPreTime);
            lun.setRotZ((float) (-Math.PI / 3) * (float)ClientEventHandler.revolverWheelPreTime);
            GeoBone ammo = this.getAnimationProcessor().getBone("ammo");
            GeoBone ammohole = this.getAnimationProcessor().getBone("ammohole");
            ammo.setRotZ((float) (Math.PI / 3) * (float)ClientEventHandler.revolverWheelPreTime);
            ammohole.setRotZ((float) (-Math.PI / 3) * (float)ClientEventHandler.revolverWheelPreTime);
            if (data.reload.empty()) {
               lun.setRotZ(0.0F);
               ammo.setRotZ(0.0F);
               ammohole.setRotZ(0.0F);
            }

            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 2.0F, 0.0F, 3.0F, false);
            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            rotXBipod = Mth.lerp(1.5F * times, rotXBipod, ClientEventHandler.isProne(player) ? -90.0F : 0.0F);
            l.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            r.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            float numR = (float)(1.0 - 0.22 * zt);
            float numP = (float)(1.0 - 0.48 * zt);
            AnimationHelper.handleReloadShakeAnimation(stack, main, camera, numR, numP);
            ClientEventHandler.handleReloadShake(
               (180.0F / (float)Math.PI) * camera.getRotX(), (180.0F / (float)Math.PI) * camera.getRotY(), (180.0F / (float)Math.PI) * camera.getRotZ()
            );
            barrel1.setPosZ(scopeType == 0 && gripType == 0 ? 17.9F : 0.0F);
            barrel2.setPosZ(scopeType == 0 && gripType == 0 ? 15.3F : 3.0F);
            float flarePosZ = 0.0F;
            if (scopeType <= 0 && gripType <= 0) {
               if (barrelType == 1) {
                  flarePosZ = -3.0F;
               }
            } else if (barrelType == 1) {
               flarePosZ = -21.0F;
            } else {
               flarePosZ = -18.0F;
            }

            flare.setPosZ(flarePosZ);
         }
      }
   }
}

package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.sniper.Ql1031Item;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class Ql1031ItemModel extends CustomGunModel<Ql1031Item> {
   public static float posYAlt = 0.4325F;
   public static float scaleZAlt = 0.88F;
   public static float posZAlt = 7.8F;
   public static float rotXSight = 0.0F;
   public static float rotXBipod = 0.0F;

   public void setCustomAnimations(Ql1031Item animatable, long instanceId, AnimationState<Ql1031Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone scope = this.getAnimationProcessor().getBone("Scope1");
            GeoBone scope2 = this.getAnimationProcessor().getBone("Scope2");
            GeoBone scope3 = this.getAnimationProcessor().getBone("Scope3");
            GeoBone sight2fold = this.getAnimationProcessor().getBone("SightFold2");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            GunData data = GunData.from(stack);
            int type = data.attachment.get(AttachmentType.SCOPE);
            CompoundTag tag = data.tag;
            posYAlt = Mth.lerp(times, posYAlt, tag.getBoolean("ScopeAlt") ? -0.7375F : 0.4325F);
            scaleZAlt = Mth.lerp(times, scaleZAlt, tag.getBoolean("ScopeAlt") ? 0.4F : 0.88F);
            posZAlt = Mth.lerp(times, posZAlt, tag.getBoolean("ScopeAlt") ? 5.5F : 8.3F);
            rotXSight = Mth.lerp(1.5F * times, rotXSight, type == 0 ? 0.0F : 90.0F);

            float posY = switch (type) {
               case 0 -> 0.68F;
               case 1 -> 0.0225F;
               case 2 -> posYAlt;
               case 3 -> 0.29F;
               default -> 0.0F;
            };

            float scaleZ = switch (type) {
               case 0 -> 0.58F;
               case 1 -> 0.6F;
               case 2 -> scaleZAlt;
               case 3 -> 0.94F;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0 -> 5.4F;
               case 1 -> 5.5F;
               case 2 -> posZAlt;
               case 3 -> 9.15F;
               default -> 0.0F;
            };
            sight2fold.setRotX(rotXSight * (float) (Math.PI / 180.0));
            gun.setPosX(2.71F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(posZ * (float)zp + (float)(0.2F * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
            gun.setRotZ((float)(0.05F * zpz));
            scope.setScaleZ(1.0F - 0.4F * (float)zp);
            scope2.setScaleZ(1.0F - 0.4F * (float)zp);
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

            if (data.selectedFireModeInfo().name.equals("Hold")) {
               ClientEventHandler.handleShootAnimation(shen, 1.25F, 2.0F, 3.0F, 2.5F, 1.3F, 1.0F, 0.7F, 0.55F);
            } else {
               switch (data.selectedFireModeInfo().mode) {
                  case SEMI:
                     ClientEventHandler.handleShootAnimation(shen, 2.5F, 0.5F, 2.0F, 1.5F, 2.0F, 1.4F, 0.65F, 0.7F);
                     break;
                  case AUTO:
                     ClientEventHandler.handleShootAnimation(shen, 0.95F, -0.95F, 0.85F, 0.8F, 0.9F, 1.0F, 0.6F, 0.75F);
               }
            }

            CrossHairOverlay.gunRot = shen.getRotZ();
            GeoBone flare = this.getAnimationProcessor().getBone("flare");
            int BarrelType = data.attachment.get(AttachmentType.BARREL);
            if (BarrelType == 1) {
               flare.setPosZ(-2.0F);
            }

            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            rotXBipod = Mth.lerp(1.5F * times, rotXBipod, ClientEventHandler.isProne(player) ? -90.0F : 0.0F);
            l.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            r.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 2.0F, 0.0F, 0.0F, false);
            GeoBone main = this.getAnimationProcessor().getBone("0");
            float num = (float)(1.0 - 0.95 * zt);
            main.setRotX(num * main.getRotX());
            main.setRotY(num * main.getRotY());
            main.setRotZ(num * main.getRotZ());
            main.setPosX(num * main.getPosX());
            main.setPosY(num * main.getPosY());
            main.setPosZ(num * main.getPosZ());
         }
      }
   }
}

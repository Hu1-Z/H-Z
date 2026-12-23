package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.rifle.M4Item;
import com.atsuishio.superbwarfare.tools.NBTTool;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class M4ItemModel extends CustomGunModel<M4Item> {
   public static float posYAlt = 0.5625F;
   public static float scaleZAlt = 0.88F;
   public static float posZAlt = 7.6F;
   public static float rotXSight = 0.0F;
   public static float rotXBipod = 0.0F;

   public void setCustomAnimations(M4Item animatable, long instanceId, AnimationState<M4Item> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            GeoBone gun = this.getAnimationProcessor().getBone("bone");
            GeoBone scope = this.getAnimationProcessor().getBone("Scope1");
            GeoBone scope2 = this.getAnimationProcessor().getBone("Scope2");
            GeoBone scope3 = this.getAnimationProcessor().getBone("Scope3");
            GeoBone lh = this.getAnimationProcessor().getBone("Lefthand");
            GeoBone sight1fold = this.getAnimationProcessor().getBone("sight1fold");
            GeoBone sight2fold = this.getAnimationProcessor().getBone("sight2fold");
            GeoBone button = this.getAnimationProcessor().getBone("button");
            GeoBone button6 = this.getAnimationProcessor().getBone("button6");
            GeoBone button7 = this.getAnimationProcessor().getBone("button7");
            float times = 0.6F * (float)Math.min(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), 0.8);
            double zt = ClientEventHandler.zoomTime;
            double zp = ClientEventHandler.zoomPos;
            double zpz = ClientEventHandler.zoomPosZ;
            int type = GunData.from(stack).attachment.get(AttachmentType.SCOPE);
            posYAlt = Mth.lerp(times, posYAlt, NBTTool.getTag(stack).getBoolean("ScopeAlt") ? -0.6875F : 0.5625F);
            scaleZAlt = Mth.lerp(times, scaleZAlt, NBTTool.getTag(stack).getBoolean("ScopeAlt") ? 0.4F : 0.88F);
            posZAlt = Mth.lerp(times, posZAlt, NBTTool.getTag(stack).getBoolean("ScopeAlt") ? 5.5F : 7.6F);
            rotXSight = Mth.lerp(1.5F * times, rotXSight, type == 0 ? 0.0F : 90.0F);

            float posY = switch (type) {
               case 0 -> 0.65F;
               case 1 -> 0.2225F;
               case 2 -> posYAlt;
               case 3 -> 0.6525F;
               default -> 0.0F;
            };

            float scaleZ = switch (type) {
               case 0 -> 0.2F;
               case 1 -> 0.4F;
               case 2 -> scaleZAlt;
               case 3 -> 0.94F;
               default -> 0.0F;
            };

            float posZ = switch (type) {
               case 0 -> 3.0F;
               case 1 -> 3.5F;
               case 2 -> posZAlt;
               case 3 -> 8.4F;
               default -> 0.0F;
            };
            sight1fold.setRotX(rotXSight * (float) (Math.PI / 180.0));
            sight2fold.setRotX(rotXSight * (float) (Math.PI / 180.0));
            gun.setPosX(2.935F * (float)zp);
            gun.setPosY(posY * (float)zp - (float)(0.2F * zpz));
            gun.setPosZ(posZ * (float)zp + (float)(0.2F * zpz));
            gun.setScaleZ(1.0F - scaleZ * (float)zp);
            gun.setRotZ((float)(0.05F * zpz));
            scope.setScaleZ(1.0F - 0.4F * (float)zp);
            scope2.setScaleZ(1.0F - 0.4F * (float)zp);
            scope3.setScaleZ(1.0F + 0.2F * (float)zp);
            button.setScaleY(1.0F - 0.85F * (float)zp);
            button6.setScaleX(1.0F - 0.5F * (float)zp);
            button7.setScaleX(1.0F - 0.5F * (float)zp);
            if (type == 3 && zt > 0.5) {
               lh.setPosY((float)(-zt * 4.0));
            }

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
            GeoBone flare = this.getAnimationProcessor().getBone("flare");
            int BarrelType = GunData.from(stack).attachment.get(AttachmentType.BARREL);
            if (BarrelType == 1) {
               flare.setPosZ(-2.0F);
            }

            GeoBone l = this.getAnimationProcessor().getBone("l");
            GeoBone r = this.getAnimationProcessor().getBone("r");
            rotXBipod = Mth.lerp(1.5F * times, rotXBipod, ClientEventHandler.isProne(player) ? -90.0F : 0.0F);
            l.setRotX(rotXBipod * (float) (Math.PI / 180.0));
            r.setRotX(rotXBipod * (float) (Math.PI / 180.0));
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

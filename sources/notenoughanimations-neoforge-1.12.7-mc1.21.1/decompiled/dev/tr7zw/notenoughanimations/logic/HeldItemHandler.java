package dev.tr7zw.notenoughanimations.logic;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tr7zw.notenoughanimations.animations.held.LanternAnimation;
import dev.tr7zw.notenoughanimations.animations.held.MapAnimation;
import dev.tr7zw.notenoughanimations.animations.held.OffhandHidingAnimation;
import dev.tr7zw.notenoughanimations.api.HeldAnimation;
import dev.tr7zw.notenoughanimations.util.NMSWrapper;
import dev.tr7zw.notenoughanimations.versionless.NEABaseMod;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class HeldItemHandler {
   private final List<HeldAnimation> heldAnimations = Arrays.asList(new OffhandHidingAnimation(), new MapAnimation(), new LanternAnimation());

   public void onLoad() {
      for (HeldAnimation animation : this.heldAnimations) {
         animation.onLoad();
      }
   }

   public void onRenderItem(
      LivingEntity entity,
      EntityModel<?> model,
      ItemStack itemStack,
      HumanoidArm arm,
      PoseStack matrices,
      MultiBufferSource vertexConsumers,
      int light,
      CallbackInfo info
   ) {
      if (entity != null) {
         if (entity.isSleeping()) {
            if (NEABaseMod.config.dontHoldItemsInBed) {
               info.cancel();
            }
         } else if (!NMSWrapper.hasCustomModel(itemStack)) {
            HeldAnimation.HeldAnimationData data = new HeldAnimation.HeldAnimationData();
            data.setItemStack(itemStack);
            data.setEntity(entity);
            data.setModel(model);
            data.setArm(arm);
            data.setMatrices(matrices);
            data.setVertexConsumers(vertexConsumers);
            data.setLight(light);

            for (HeldAnimation animation : this.heldAnimations) {
               if (animation.applyAnimation(data)) {
                  info.cancel();
                  return;
               }
            }
         }
      }
   }
}

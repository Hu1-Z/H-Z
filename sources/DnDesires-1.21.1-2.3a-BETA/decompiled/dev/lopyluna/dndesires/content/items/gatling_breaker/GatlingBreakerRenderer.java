package dev.lopyluna.dndesires.content.items.gatling_breaker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModel;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModelRenderer;
import com.simibubi.create.foundation.item.render.PartialItemModelRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.lopyluna.dndesires.DnDesires;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class GatlingBreakerRenderer extends CustomRenderedItemModelRenderer {
   protected static final PartialModel CORE = PartialModel.of(DnDesires.loc("item/gatling_breaker/core"));
   protected static final PartialModel CORE_GLOW = PartialModel.of(DnDesires.loc("item/gatling_breaker/core_glow"));
   protected static final PartialModel GEAR = PartialModel.of(DnDesires.loc("item/gatling_breaker/gear"));

   protected void render(
      ItemStack stack,
      CustomRenderedItemModel model,
      PartialItemModelRenderer renderer,
      ItemDisplayContext transformType,
      PoseStack ms,
      MultiBufferSource buffer,
      int light,
      int overlay
   ) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (stack.getItem() instanceof GatlingBreakerItem item && player != null) {
         float worldTime = AnimationTickHolder.getRenderTime() / 20.0F;
         renderer.renderSolid(model.getOriginalModel(), light);
         boolean mainHand = player.getMainHandItem() == stack;
         boolean offHand = player.getOffhandItem() == stack;
         float animation = 1.1F - item.shotSpeed / 20.0F;
         float multiplier;
         if (!mainHand && !offHand) {
            multiplier = Mth.sin(worldTime * 5.0F);
         } else {
            multiplier = animation;
         }

         int lightIntensity = (int)(15.0F * Mth.clamp(multiplier, 0.0F, 1.0F));
         int glowLight = LightTexture.pack(lightIntensity, Math.max(lightIntensity, 4));
         renderer.renderSolidGlowing(CORE.get(), glowLight);
         renderer.renderGlowing(CORE_GLOW.get(), glowLight);
         float angle = worldTime * -25.0F;
         if (mainHand || offHand) {
            angle += 360.0F;
         }

         angle %= 360.0F;
         float offset = -0.1875F;
         ms.translate(0.0F, offset, 0.0F);
         ms.mulPose(Axis.ZP.rotationDegrees(angle));
         ms.translate(0.0F, -offset, 0.0F);
         renderer.render(GEAR.get(), light);
      }
   }
}

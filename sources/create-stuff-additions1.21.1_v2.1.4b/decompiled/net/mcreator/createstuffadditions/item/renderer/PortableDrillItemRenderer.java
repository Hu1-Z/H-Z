package net.mcreator.createstuffadditions.item.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.CreateClient;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModel;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModelRenderer;
import com.simibubi.create.foundation.item.render.PartialItemModelRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class PortableDrillItemRenderer extends CustomRenderedItemModelRenderer {
   protected static final PartialModel COG = PartialModel.of(ResourceLocation.parse("create_sa:item_renderer/portable_drill_cog"));
   protected static final PartialModel HEAD = PartialModel.of(ResourceLocation.parse("create_sa:item_renderer/portable_drill_head"));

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
      Minecraft mc = Minecraft.getInstance();
      ItemRenderer itemRenderer = mc.getItemRenderer();
      renderer.render(model.getOriginalModel(), light);
      LocalPlayer player = mc.player;
      boolean mainHand = player.getMainHandItem() == stack;
      boolean offHand = player.getOffhandItem() == stack;
      boolean leftHanded = player.getMainArm() == HumanoidArm.LEFT;
      float offset = -0.125F;
      float worldTime = AnimationTickHolder.getRenderTime() / 10.0F;
      float angle = worldTime * -12.5F;
      IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
      int fuel = 0;
      int water = 0;
      if (handler != null) {
         fuel = Math.round(handler.getFluidInTank(0).getAmount() * 0.1F);
         water = Math.round(handler.getFluidInTank(1).getAmount() * 0.1F);
      }

      if (fuel > 0 && water > 0) {
         angle = worldTime * (-12.5F + (float)Math.round((fuel + water) / CreateSaModVariables.MapVariables.get(player.level()).gadgetCapacity * -15.0) * 4.0F);
      }

      float speed = CreateClient.POTATO_CANNON_RENDER_HANDLER.getAnimation(mainHand ^ leftHanded, AnimationTickHolder.getPartialTicks());
      if (mainHand || offHand) {
         angle += 360.0F * Mth.clamp(speed * 5.0F, 0.0F, 1.0F);
      }

      angle %= 360.0F;
      ms.pushPose();
      ms.translate(0.0F, offset, 0.0F);
      ms.mulPose(Axis.ZP.rotationDegrees(angle));
      ms.translate(0.0F, -offset, 0.0F);
      renderer.render(COG.get(), light);
      ms.translate(0.0F, offset, 0.0F);
      ms.mulPose(Axis.ZP.rotationDegrees(angle * 1.5F));
      ms.translate(0.0F, -offset, 0.0F);
      renderer.render(HEAD.get(), light);
      ms.popPose();
      if (transformType == ItemDisplayContext.GUI) {
         ms.pushPose();
         ms.mulPose(Axis.ZP.rotationDegrees(-16.0F));
         ms.mulPose(Axis.YP.rotationDegrees(-133.0F));
         ms.mulPose(Axis.XP.rotationDegrees(-23.0F));
         ms.translate(-0.14F, -0.065F, 0.0F);
         SteamBarItemRenderer.renderBars(stack, ms, buffer, light);
         ms.popPose();
      }
   }
}

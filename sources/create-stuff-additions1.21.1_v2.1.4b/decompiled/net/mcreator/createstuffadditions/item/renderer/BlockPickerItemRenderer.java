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
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class BlockPickerItemRenderer extends CustomRenderedItemModelRenderer {
   protected static final PartialModel COG = PartialModel.of(ResourceLocation.parse("create_sa:item_renderer/block_picker_cog"));
   protected static final PartialModel MAGNET = PartialModel.of(ResourceLocation.parse("create_sa:item_renderer/block_picker_magnet"));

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
      if (((IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() > 0) {
         angle = worldTime
            * (
               -12.5F
                  + (float)Math.round(
                        ((IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount()
                           / (CreateSaModVariables.MapVariables.get(player.level()).gadgetCapacity * 5.0)
                           * -15.0
                     )
                     * 4.0F
            );
         if (((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("tagAction")) {
            angle = worldTime * -180.0F;
         }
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
      ms.popPose();
      ms.pushPose();
      ms.translate(0.0F, offset, 0.0F);
      if (((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("tagAction")) {
         ms.mulPose(Axis.ZP.rotationDegrees(Mth.cos(angle * -100.0F) * 3.2F));
      }

      ms.translate(0.0F, -offset, 0.0F);
      renderer.render(MAGNET.get(), light);
      ms.popPose();
   }
}

package net.mcreator.createstuffadditions.client.renderer.exoskeleton;

import net.mcreator.createstuffadditions.client.model.Modelandesite_exoskeleton;
import net.mcreator.createstuffadditions.init.CreateSaModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;

@EventBusSubscriber(Dist.CLIENT)
public class AndesiteExoskeletonFirstPersonRenderer {
   private static final ResourceLocation ARMOR_LOCATION = ResourceLocation.parse("create_sa:textures/entities/andesite_exoskeleton/andesite_exoskeleton_1.png");
   private static boolean rendererActive = false;

   public static void clientTick() {
      Minecraft mc = Minecraft.getInstance();
      rendererActive = mc.player != null && CreateSaModItems.ANDESITE_EXOSKELETON_CHESTPLATE.get() == mc.player.getItemBySlot(EquipmentSlot.CHEST).getItem();
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onRenderPlayerHand(RenderArmEvent event) {
      if (rendererActive) {
         Minecraft mc = Minecraft.getInstance();
         LocalPlayer player = mc.player;
         MultiBufferSource buffer = event.getMultiBufferSource();
         if (mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer pr) {
            Modelandesite_exoskeleton var7 = new Modelandesite_exoskeleton(
               Minecraft.getInstance().getEntityModels().bakeLayer(Modelandesite_exoskeleton.LAYER_LOCATION)
            );
            ((PlayerModel)pr.getModel()).copyPropertiesTo(var7);
            var7.setupAnim(player, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
            ModelPart armPart = event.getArm() == HumanoidArm.LEFT ? var7.leftArm : var7.rightArm;
            armPart.xRot = 0.0F;
            armPart.render(
               event.getPoseStack(), buffer.getBuffer(RenderType.entityCutoutNoCull(ARMOR_LOCATION)), event.getPackedLight(), OverlayTexture.NO_OVERLAY
            );
            event.setCanceled(true);
         }
      }
   }
}

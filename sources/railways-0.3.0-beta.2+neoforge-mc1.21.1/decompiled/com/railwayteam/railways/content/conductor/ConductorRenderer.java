package com.railwayteam.railways.content.conductor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.mixin.client.AccessorLivingEntityRenderer;
import com.railwayteam.railways.registry.CRBlockPartials;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ConductorRenderer extends MobRenderer<ConductorEntity, ConductorEntityModel<ConductorEntity>> {
   public static final ResourceLocation TEXTURE = Railways.asResource("textures/entity/conductor.png");

   public ConductorRenderer(Context ctx) {
      super(ctx, new ConductorEntityModel(ctx.bakeLayer(ConductorEntityModel.LAYER_LOCATION)), 0.2F);
      this.addLayer(
         new HumanoidArmorLayer(
            this,
            new ConductorEntityModel(ctx.bakeLayer(ModelLayers.ARMOR_STAND_INNER_ARMOR)),
            new ConductorEntityModel(ctx.bakeLayer(ModelLayers.ARMOR_STAND_OUTER_ARMOR)),
            ctx.getModelManager()
         )
      );
      this.addLayer(new ConductorCapLayer(this));
      this.addLayer(new ConductorSecondaryHeadLayer(this, ctx.getModelSet(), ctx.getItemInHandRenderer()));
      this.addLayer(new ConductorToolboxLayer(this));
      this.addLayer(new ConductorFlagLayer(this));
      this.addLayer(new ConductorRemoteLayer(this));
      this.addLayer(new ConductorElytraLayer(this, ctx.getModelSet()));
   }

   private ResourceLocation ensurePng(ResourceLocation loc) {
      return loc.getPath().endsWith(".png") ? loc : ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), loc.getPath() + ".png");
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull ConductorEntity conductor) {
      ItemStack headItem = conductor.getItemBySlot(EquipmentSlot.HEAD);
      String name = CRBlockPartials.normalizeCustomCapName(headItem.getHoverName().getString());
      ResourceLocation capSkin = CRBlockPartials.getCustomConductorSkinForName(name);
      if (!headItem.isEmpty() && headItem.getItem() instanceof ConductorCapItem && capSkin != null) {
         return this.ensurePng(capSkin);
      }

      if (conductor.getCustomName() != null) {
         ResourceLocation conductorNameSkin = CRBlockPartials.getCustomConductorNameSkin(conductor.getCustomName().getString());
         if (conductorNameSkin != null) {
            return this.ensurePng(conductorNameSkin);
         }
      }

      return TEXTURE;
   }

   public void render(ConductorEntity entity, float f1, float f2, PoseStack stack, MultiBufferSource source, int i1) {
      if (entity.isPassenger()) {
         stack.pushPose();
         stack.translate(0.0, -0.15, 0.0);
         super.render(entity, f1, f2, stack, source, i1);
         stack.popPose();
      } else {
         super.render(entity, f1, f2, stack, source, i1);
      }
   }

   protected void setupRotations(ConductorEntity entityLiving, PoseStack matrixStack, float ageInTicks, float rotationYaw, float partialTicks, float scale) {
      if (entityLiving.visualBaseEntity != null
         && Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entityLiving.visualBaseEntity) instanceof LivingEntityRenderer<?, ?> livingRenderer
         )
       {
         ((AccessorLivingEntityRenderer)livingRenderer)
            .callSetupRotations(entityLiving.visualBaseEntity, matrixStack, ageInTicks, rotationYaw, partialTicks, entityLiving.getScale());
      } else {
         super.setupRotations(entityLiving, matrixStack, ageInTicks, rotationYaw, partialTicks, scale);
      }
   }
}

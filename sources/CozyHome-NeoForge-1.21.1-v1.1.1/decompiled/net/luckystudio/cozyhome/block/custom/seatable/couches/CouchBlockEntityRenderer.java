package net.luckystudio.cozyhome.block.custom.seatable.couches;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Map;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.client.ModEntityModelLayers;
import net.luckystudio.cozyhome.item.ModItems;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.minecraft.Util;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.DyedItemColor;

public class CouchBlockEntityRenderer implements BlockEntityRenderer<CouchBlockEntity> {
   private final ModelPart cushion;
   private static final Map<Item, ResourceLocation> CUSHION_TEXTURES = (Map<Item, ResourceLocation>)Util.make(Maps.newHashMap(), map -> {
      map.put(ModItems.CUSHION, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/cushion/cushion.png"));
      map.put(ModItems.HAY_CUSHION, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/cushion/hay_cushion.png"));
      map.put(ModItems.TRADER_CUSHION, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/cushion/trader_cushion.png"));
   });

   public int getViewDistance() {
      return 64;
   }

   public CouchBlockEntityRenderer(Context ctx) {
      this.cushion = ctx.bakeLayer(ModEntityModelLayers.COUCH_CUSHION);
   }

   public void render(CouchBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      matrices.pushPose();
      matrices.translate(0.5, 1.5, 0.5);
      matrices.mulPose(Axis.XP.rotationDegrees(180.0F));
      matrices.mulPose(Axis.YP.rotationDegrees(ModProperties.setSeatRotationFromShape(entity.getBlockState()) + 180.0F));
      if (!entity.isEmpty() && entity.getTheItem().getItem() instanceof CushionItem) {
         Item item = entity.getTheItem().getItem();
         int colorItem = DyedItemColor.getOrDefault(entity.getTheItem(), -17170434);
         RenderType cushionRenderLayer = getCushionRenderLayer(item);
         VertexConsumer cushionVertexConsumer = vertexConsumers.getBuffer(cushionRenderLayer);
         this.cushion.render(matrices, cushionVertexConsumer, light, overlay, colorItem);
      }

      matrices.popPose();
   }

   public static RenderType getCushionRenderLayer(Item item) {
      ResourceLocation identifier = CUSHION_TEXTURES.get(item);
      return RenderType.entityCutoutNoCullZOffset(identifier);
   }
}

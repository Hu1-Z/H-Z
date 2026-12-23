package net.luckystudio.cozyhome.block.custom.seatable.sofas;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Map;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.client.ModEntityModelLayers;
import net.luckystudio.cozyhome.item.ModItems;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.Util;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.state.BlockState;

public class SofaBlockEntityRenderer implements BlockEntityRenderer<SofaBlockEntity> {
   private final ModelPart sofa;
   private final ModelPart cushion;
   private static final Map<SofaBlock.SofaType, ResourceLocation> SOFA_TEXTURES = (Map<SofaBlock.SofaType, ResourceLocation>)Util.make(
      Maps.newHashMap(), map -> {
         map.put(SofaBlock.Type.OAK, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/oak_sofa.png"));
         map.put(SofaBlock.Type.SPRUCE, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/spruce_sofa.png"));
         map.put(SofaBlock.Type.BIRCH, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/birch_sofa.png"));
         map.put(SofaBlock.Type.JUNGLE, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/jungle_sofa.png"));
         map.put(SofaBlock.Type.ACACIA, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/acacia_sofa.png"));
         map.put(SofaBlock.Type.DARK_OAK, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/dark_oak_sofa.png"));
         map.put(SofaBlock.Type.MANGROVE, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/mangrove_sofa.png"));
         map.put(SofaBlock.Type.CHERRY, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/cherry_sofa.png"));
         map.put(SofaBlock.Type.BAMBOO, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/bamboo_sofa.png"));
         map.put(SofaBlock.Type.CRIMSON, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/crimson_sofa.png"));
         map.put(SofaBlock.Type.WARPED, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/warped_sofa.png"));
         map.put(SofaBlock.Type.QUARTZ, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/quartz_sofa.png"));
         map.put(SofaBlock.Type.PRINCESS, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/princess_sofa.png"));
         map.put(SofaBlock.Type.IRON, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/iron_sofa.png"));
         map.put(SofaBlock.Type.GLASS, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/glass_sofa.png"));
         map.put(SofaBlock.Type.UNDEAD, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/undead_sofa.png"));
         map.put(SofaBlock.Type.OMINOUS, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/sofa/ominous_sofa_inactive.png"));
      }
   );
   private static final Map<Item, ResourceLocation> CUSHION_TEXTURES = (Map<Item, ResourceLocation>)Util.make(Maps.newHashMap(), map -> {
      map.put(ModItems.CUSHION, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/cushion/cushion.png"));
      map.put(ModItems.HAY_CUSHION, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/cushion/hay_cushion.png"));
      map.put(ModItems.TRADER_CUSHION, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/cushion/trader_cushion.png"));
   });

   public int getViewDistance() {
      return 64;
   }

   public SofaBlockEntityRenderer(Context ctx) {
      this.sofa = ctx.bakeLayer(ModEntityModelLayers.SOFA);
      this.cushion = ctx.bakeLayer(ModEntityModelLayers.SOFA_CUSHION);
   }

   public void render(SofaBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      matrices.pushPose();
      int color = ModColorHandler.getBlockColor(entity, -17170434);
      matrices.translate(0.5, 1.5, 0.5);
      matrices.mulPose(Axis.XP.rotationDegrees(180.0F));
      matrices.mulPose(Axis.YP.rotationDegrees(ModProperties.setSeatRotationFromRotation(entity.getBlockState())));
      BlockState blockState = entity.getBlockState();
      SofaBlock.SofaType sofaType = ((SofaBlock)blockState.getBlock()).getSofaType();
      RenderType sofaRenderLayer = getSofaRenderLayer(sofaType);
      VertexConsumer frameVertexConsumer = vertexConsumers.getBuffer(sofaRenderLayer);
      this.sofa.getChild("frame").render(matrices, frameVertexConsumer, light, overlay);
      VertexConsumer dyeableVertexConsumer = vertexConsumers.getBuffer(RenderType.entityCutout(SOFA_TEXTURES.get(sofaType)));
      this.sofa.getChild("dyeable").render(matrices, dyeableVertexConsumer, light, overlay, color);
      if (!entity.isEmpty() && entity.getTheItem().getItem() instanceof CushionItem) {
         Item item = entity.getTheItem().getItem();
         int colorItem = DyedItemColor.getOrDefault(entity.getTheItem(), -17170434);
         RenderType cushionRenderLayer = getCushionRenderLayer(item);
         VertexConsumer cushionVertexConsumer = vertexConsumers.getBuffer(cushionRenderLayer);
         this.cushion.render(matrices, cushionVertexConsumer, light, overlay, colorItem);
      }

      matrices.popPose();
   }

   public static RenderType getSofaRenderLayer(SofaBlock.SofaType type) {
      ResourceLocation identifier = SOFA_TEXTURES.get(type);
      return RenderType.entityCutoutNoCullZOffset(identifier);
   }

   public static RenderType getCushionRenderLayer(Item item) {
      ResourceLocation identifier = CUSHION_TEXTURES.get(item);
      return RenderType.entityCutoutNoCullZOffset(identifier);
   }
}

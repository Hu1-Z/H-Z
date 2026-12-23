package biomesoplenty.client.renderer;

import biomesoplenty.entity.BoatBOP;
import biomesoplenty.entity.ChestBoatBOP;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.WaterPatchModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import org.joml.Quaternionf;

public class BoatRendererBOP extends EntityRenderer<Boat> {
   private final Map<BoatBOP.ModelType, Pair<ResourceLocation, ListModel<Boat>>> boatResources;

   public BoatRendererBOP(Context context, boolean hasChest) {
      super(context);
      this.shadowRadius = 0.8F;
      this.boatResources = Stream.of(BoatBOP.ModelType.values())
         .collect(
            ImmutableMap.toImmutableMap(
               key -> key,
               model -> Pair.of(
                  ResourceLocation.fromNamespaceAndPath("biomesoplenty", getTextureLocation(model, hasChest)), this.createBoatModel(context, model, hasChest)
               )
            )
         );
   }

   public void render(Boat boat, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      poseStack.translate(0.0F, 0.375F, 0.0F);
      poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
      float f = boat.getHurtTime() - partialTicks;
      float f1 = boat.getDamage() - partialTicks;
      if (f1 < 0.0F) {
         f1 = 0.0F;
      }

      if (f > 0.0F) {
         poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(f) * f * f1 / 10.0F * boat.getHurtDir()));
      }

      float f2 = boat.getBubbleAngle(partialTicks);
      if (!Mth.equal(f2, 0.0F)) {
         poseStack.mulPose(new Quaternionf().setAngleAxis(boat.getBubbleAngle(partialTicks) * (float) (Math.PI / 180.0), 1.0F, 0.0F, 1.0F));
      }

      Pair<ResourceLocation, ListModel<Boat>> pair = this.getModelWithLocation(boat);
      ResourceLocation resourcelocation = (ResourceLocation)pair.getFirst();
      ListModel<Boat> listmodel = (ListModel<Boat>)pair.getSecond();
      poseStack.scale(-1.0F, -1.0F, 1.0F);
      poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
      listmodel.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);
      VertexConsumer vertexconsumer = bufferSource.getBuffer(listmodel.renderType(resourcelocation));
      listmodel.renderToBuffer(poseStack, vertexconsumer, packedLight, OverlayTexture.NO_OVERLAY);
      if (!boat.isUnderWater()) {
         VertexConsumer vertexconsumer1 = bufferSource.getBuffer(RenderType.waterMask());
         if (listmodel instanceof WaterPatchModel waterpatchmodel) {
            waterpatchmodel.waterPatch().render(poseStack, vertexconsumer1, packedLight, OverlayTexture.NO_OVERLAY);
         }
      }

      poseStack.popPose();
      super.render(boat, yaw, partialTicks, poseStack, bufferSource, packedLight);
   }

   public ResourceLocation getTextureLocation(Boat boat) {
      return (ResourceLocation)this.getModelWithLocation(boat).getFirst();
   }

   public Pair<ResourceLocation, ListModel<Boat>> getModelWithLocation(Boat boat) {
      return boat instanceof ChestBoatBOP ? this.boatResources.get(((ChestBoatBOP)boat).getModel()) : this.boatResources.get(((BoatBOP)boat).getModel());
   }

   private static String getTextureLocation(BoatBOP.ModelType model, boolean hasChest) {
      return hasChest ? "textures/entity/chest_boat/" + model.getName() + ".png" : "textures/entity/boat/" + model.getName() + ".png";
   }

   private static ModelLayerLocation createLocation(String name, String layer) {
      return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("biomesoplenty", name), layer);
   }

   public static ModelLayerLocation createBoatModelName(BoatBOP.ModelType model) {
      return createLocation("boat/" + model.getName(), "main");
   }

   public static ModelLayerLocation createChestBoatModelName(BoatBOP.ModelType model) {
      return createLocation("chest_boat/" + model.getName(), "main");
   }

   private BoatModel createBoatModel(Context context, BoatBOP.ModelType model, boolean hasChest) {
      ModelLayerLocation modellayerlocation = hasChest ? createChestBoatModelName(model) : createBoatModelName(model);
      ModelPart baked = context.bakeLayer(modellayerlocation);
      return (BoatModel)(hasChest ? new ChestBoatModel(baked) : new BoatModel(baked));
   }
}

package frontline.combat.fcp.client.renderer.T72;

import com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import frontline.combat.fcp.client.model.T72.T72Model;
import frontline.combat.fcp.client.renderer.FcpVehicleTexture;
import frontline.combat.fcp.entity.vehicle.T72.T72Entity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class T72Renderer extends VehicleRenderer<T72Entity> {
   public T72Renderer(Context renderManager) {
      super(renderManager, new T72Model());
      this.addRenderLayer(new T72Renderer.ShtoraLayer(this));
   }

   public ResourceLocation getTextureLocation(T72Entity entity) {
      return FcpVehicleTexture.resolve(entity, entity.getCurrentTexture());
   }

   private static final class ShtoraLayer extends GeoRenderLayer<T72Entity> {
      private static final ResourceLocation MASK = ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/t72/t90a_shtora_glow.png");
      private static final float FADE_IN = 0.8F;
      private static final float FADE_OUT = 0.4F;
      private static final float MAX_OPACITY = 1.0F;
      private final Map<T72Entity, float[]> levels = new WeakHashMap<>();
      private final Map<T72Entity, Long> updated = new WeakHashMap<>();

      ShtoraLayer(VehicleRenderer<T72Entity> renderer) {
         super(renderer);
      }

      public void render(
         PoseStack poseStack,
         T72Entity vehicle,
         BakedGeoModel model,
         RenderType renderType,
         MultiBufferSource bufferSource,
         VertexConsumer buffer,
         float partialTick,
         int packedLight,
         int packedOverlay
      ) {
         if ("t90a".equals(vehicle.variant())) {
            boolean on = !vehicle.isWreck() && "Shtora".equals(vehicle.getGunName(vehicle.computed().getTurretControllerIndex()));
            long now = System.nanoTime();
            float[] level = this.levels.computeIfAbsent(vehicle, v -> new float[1]);
            Long last = this.updated.put(vehicle, now);
            float dt = last == null ? 0.0F : Math.min((float)(now - last) / 1.0E9F, 0.25F);
            level[0] = on ? Math.min(1.0F, level[0] + dt / 0.8F) : Math.max(0.0F, level[0] - dt / 0.4F);
            if (!(level[0] <= 0.0F)) {
               float a = 1.0F * level[0] * level[0] * (3.0F - 2.0F * level[0]);
               RenderType glow = RenderType.entityTranslucentEmissive(MASK);
               this.getRenderer()
                  .reRender(
                     model,
                     poseStack,
                     bufferSource,
                     vehicle,
                     glow,
                     bufferSource.getBuffer(glow),
                     partialTick,
                     15728880,
                     OverlayTexture.NO_OVERLAY,
                     ARGB32.colorFromFloat(a, 1.0F, 1.0F, 1.0F)
                  );
            }
         }
      }
   }
}

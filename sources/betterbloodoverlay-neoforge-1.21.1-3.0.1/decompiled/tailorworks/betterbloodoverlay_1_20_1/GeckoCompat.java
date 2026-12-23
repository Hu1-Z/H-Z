package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.RenderUtil;

public final class GeckoCompat {
   private GeckoCompat() {
   }

   static int addLayers(Map<EntityType<?>, ?> renderers) {
      int n = 0;

      for (Entry<EntityType<?>, ?> entry : renderers.entrySet()) {
         if (entry.getValue() instanceof GeoEntityRenderer geo) {
            geo.addRenderLayer(new GeckoCompat.WoundLayer(geo));
            BloodOverlayRenderer.MESH_TYPES.add(entry.getKey());
            n++;
         }
      }

      return n;
   }

   static final class WoundLayer<T extends Entity & GeoAnimatable> extends GeoRenderLayer<T> {
      private final List<MeshBloodLayer.Box> boxes = new ArrayList<>();
      private Entity collecting;

      WoundLayer(GeoRenderer<T> renderer) {
         super(renderer);
      }

      public void renderForBone(
         PoseStack ps,
         T animatable,
         GeoBone bone,
         RenderType renderType,
         MultiBufferSource buffer,
         VertexConsumer vc,
         float partialTick,
         int light,
         int overlay
      ) {
         if (animatable instanceof LivingEntity le && WoundStore.hasServerMod()) {
            if (!WoundStore.getWounds(le.getUUID()).isEmpty()) {
               if (this.collecting != animatable) {
                  this.boxes.clear();
                  this.collecting = animatable;
               }

               if (!bone.isHidden()) {
                  for (GeoCube cube : bone.getCubes()) {
                     ps.pushPose();
                     RenderUtil.translateToPivotPoint(ps, cube);
                     RenderUtil.rotateMatrixAroundCube(ps, cube);
                     RenderUtil.translateAwayFromPivotPoint(ps, cube);
                     float[] mn = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
                     float[] mx = new float[]{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

                     for (GeoQuad q : cube.quads()) {
                        if (q != null) {
                           for (GeoVertex v : q.vertices()) {
                              Vector3f p = v.position();
                              mn[0] = Math.min(mn[0], p.x * 16.0F);
                              mx[0] = Math.max(mx[0], p.x * 16.0F);
                              mn[1] = Math.min(mn[1], p.y * 16.0F);
                              mx[1] = Math.max(mx[1], p.y * 16.0F);
                              mn[2] = Math.min(mn[2], p.z * 16.0F);
                              mx[2] = Math.max(mx[2], p.z * 16.0F);
                           }
                        }
                     }

                     int flat = 0;

                     for (int i = 0; i < 3; i++) {
                        if (mx[i] - mn[i] < 0.01F) {
                           flat++;
                        }
                     }

                     if (mn[0] <= mx[0] && flat == 0) {
                        this.boxes.add(MeshBloodLayer.Box.of(ps.last().pose(), ps.last().normal(), mn, mx));
                     }

                     ps.popPose();
                  }
               }
            }
         }
      }

      public void render(
         PoseStack ps,
         T animatable,
         BakedGeoModel model,
         RenderType renderType,
         MultiBufferSource buffer,
         VertexConsumer vc,
         float partialTick,
         int light,
         int overlay
      ) {
         try {
            if (!(animatable instanceof LivingEntity le) || this.collecting != animatable || this.boxes.isEmpty()) {
               return;
            }

            if (BloodOverlayRenderer.tooFarToRender(le)) {
               return;
            }

            List<WoundStore.ClientWound> wounds = WoundStore.getWounds(le.getUUID());
            if (!wounds.isEmpty()) {
               Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
               Matrix3f view = new Matrix3f();
               float yaw = (float)Math.toRadians(Mth.rotLerp(partialTick, le.yBodyRotO, le.yBodyRot));
               Vector3f up = view.transform(new Vector3f(0.0F, 1.0F, 0.0F)).normalize();
               Vector3f front = view.transform(new Vector3f(-Mth.sin(yaw), 0.0F, Mth.cos(yaw))).normalize();
               Vector3f right = view.transform(new Vector3f(-Mth.cos(yaw), 0.0F, -Mth.sin(yaw))).normalize();
               MeshBloodLayer.renderWounds(
                  buffer,
                  light,
                  LivingEntityRenderer.getOverlayCoords(le, 0.0F),
                  le,
                  wounds,
                  new ArrayList<>(this.boxes),
                  up,
                  front,
                  right,
                  view.transform(
                     new Vector3f(
                        (float)(Mth.lerp(partialTick, le.xo, le.getX()) - cam.getPosition().x),
                        (float)(Mth.lerp(partialTick, le.yo, le.getY()) - cam.getPosition().y),
                        (float)(Mth.lerp(partialTick, le.zo, le.getZ()) - cam.getPosition().z)
                     )
                  )
               );
               return;
            }
         } finally {
            this.boxes.clear();
            this.collecting = null;
         }
      }
   }
}

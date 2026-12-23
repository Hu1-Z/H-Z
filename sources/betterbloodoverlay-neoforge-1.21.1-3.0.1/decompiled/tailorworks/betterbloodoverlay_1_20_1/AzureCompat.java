package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import mod.azure.azurelib.common.cache.object.GeoCube;
import mod.azure.azurelib.common.cache.object.GeoQuad;
import mod.azure.azurelib.common.cache.object.GeoVertex;
import mod.azure.azurelib.common.model.AzBakedModel;
import mod.azure.azurelib.common.model.AzBone;
import mod.azure.azurelib.common.render.AzRendererPipelineContext;
import mod.azure.azurelib.common.render.entity.AzEntityRenderer;
import mod.azure.azurelib.common.render.layer.AzRenderLayer;
import mod.azure.azurelib.common.util.client.RenderUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Vector3f;

public final class AzureCompat {
   private AzureCompat() {
   }

   static int addLayers(Map<?, ?> renderers) {
      int n = 0;
      Iterator var2 = renderers.entrySet().iterator();

      while (true) {
         Entry<?, ?> entry;
         while (true) {
            if (!var2.hasNext()) {
               return n;
            }

            entry = (Entry<?, ?>)var2.next();
            if (entry.getValue() instanceof AzEntityRenderer az) {
               List layers = az.config().renderLayers();
               boolean has = false;

               for (Object l : layers) {
                  if (l instanceof AzureCompat.WoundLayer) {
                     has = true;
                     break;
                  }
               }

               if (!has) {
                  try {
                     layers.add(new AzureCompat.WoundLayer());
                     break;
                  } catch (UnsupportedOperationException immutable) {
                     try {
                        Field f = az.config().getClass().getDeclaredField("renderLayers");
                        f.setAccessible(true);
                        List copy = new ArrayList(layers);
                        copy.add(new AzureCompat.WoundLayer());
                        f.set(az.config(), copy);
                        break;
                     } catch (ReflectiveOperationException e) {
                     }
                  }
               }
            }
         }

         if (entry.getKey() instanceof EntityType<?> t) {
            BloodOverlayRenderer.MESH_TYPES.add(t);
         }

         n++;
      }
   }

   static final class WoundLayer implements AzRenderLayer {
      private final List<MeshBloodLayer.Box> boxes = new ArrayList<>();
      private Object collecting;

      public void preRender(AzRendererPipelineContext ctx) {
      }

      public void renderForBone(AzRendererPipelineContext ctx, AzBone bone) {
         if (ctx.animatable() instanceof LivingEntity le && WoundStore.hasServerMod()) {
            if (!WoundStore.getWounds(le.getUUID()).isEmpty()) {
               if (this.collecting != le) {
                  this.boxes.clear();
                  this.collecting = le;
               }

               if (!bone.isHidden()) {
                  PoseStack ps = ctx.poseStack();

                  for (GeoCube cube : bone.getCubes()) {
                     ps.pushPose();
                     RenderUtils.translateToPivotPoint(ps, cube);
                     RenderUtils.rotateMatrixAroundCube(ps, cube);
                     RenderUtils.translateAwayFromPivotPoint(ps, cube);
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

      public void render(AzRendererPipelineContext ctx) {
         try {
            if (!(ctx.animatable() instanceof LivingEntity le) || this.collecting != le || this.boxes.isEmpty()) {
               return;
            }

            if (BloodOverlayRenderer.tooFarToRender(le)) {
               return;
            }

            List<WoundStore.ClientWound> wounds = WoundStore.getWounds(le.getUUID());
            if (!wounds.isEmpty()) {
               float partialTick = ctx.partialTick();
               Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
               Matrix3f view = new Matrix3f();
               float yaw = (float)Math.toRadians(Mth.rotLerp(partialTick, le.yBodyRotO, le.yBodyRot));
               Vector3f up = view.transform(new Vector3f(0.0F, 1.0F, 0.0F)).normalize();
               Vector3f front = view.transform(new Vector3f(-Mth.sin(yaw), 0.0F, Mth.cos(yaw))).normalize();
               Vector3f right = view.transform(new Vector3f(-Mth.cos(yaw), 0.0F, -Mth.sin(yaw))).normalize();
               MeshBloodLayer.renderWounds(
                  ctx.multiBufferSource(),
                  ctx.packedLight(),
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

      public boolean sortsTranslucency() {
         return false;
      }

      public void reRenderWithBakedModel(AzRendererPipelineContext ctx, AzBakedModel model) {
      }

      public void reRenderWithAnimatedBakedModel(AzRendererPipelineContext ctx, AzBakedModel model, Supplier s) {
      }
   }
}

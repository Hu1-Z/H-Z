package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModList;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class MeshBloodLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
   private static boolean CITADEL = ModList.get() != null && ModList.get().isLoaded("citadel");
   private static final Vector3f[] LOCAL_AXES = new Vector3f[]{new Vector3f(1.0F, 0.0F, 0.0F), new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f(0.0F, 0.0F, 1.0F)};
   private static final Map<Long, ResourceLocation> PIX = new HashMap<>();
   private static final Map<Class<?>, List<Field>> PART_FIELDS = new HashMap<>();
   private static final int TEX_VARIANTS = 6;
   private static ResourceLocation[] tex;

   public MeshBloodLayer(RenderLayerParent<T, M> parent) {
      super(parent);
   }

   public void render(
      @Nonnull PoseStack poseStack,
      @Nonnull MultiBufferSource buffer,
      int packedLight,
      @Nonnull T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (WoundStore.hasServerMod()) {
         if (!BloodOverlayRenderer.tooFarToRender(entity)) {
            List<WoundStore.ClientWound> wounds = WoundStore.getWounds(entity.getUUID());
            if (!wounds.isEmpty()) {
               List<MeshBloodLayer.Box> cubes = new ArrayList<>();
               ModelWalker.collect(
                  this.getParentModel(),
                  poseStack,
                  (pose, cube) -> cubes.add(
                     MeshBloodLayer.Box.of(
                        pose.pose(), pose.normal(), new float[]{cube.minX, cube.minY, cube.minZ}, new float[]{cube.maxX, cube.maxY, cube.maxZ}
                     )
                  )
               );
               if (cubes.isEmpty() && CITADEL) {
                  try {
                     if (CitadelCompat.handles(this.getParentModel())) {
                        CitadelCompat.collect(this.getParentModel(), poseStack, cubes);
                     }
                  } catch (LinkageError e) {
                     CITADEL = false;
                  }
               }

               if (entity instanceof Sheep sh && !sh.isSheared()) {
                  List<MeshBloodLayer.Box> wool = new ArrayList<>();

                  for (MeshBloodLayer.Box b : cubes) {
                     float vol = (b.max()[0] - b.min()[0]) * (b.max()[1] - b.min()[1]) * (b.max()[2] - b.min()[2]);
                     float g = vol > 400.0F ? 1.75F : (vol > 200.0F ? 0.6F : 0.5F);
                     wool.add(MeshBloodLayer.Box.inflated(b.pose(), b.normal(), b.min(), b.max(), g));
                  }

                  cubes.clear();
                  cubes.addAll(wool);
               }

               if (Boolean.getBoolean("bbo.geodebug") && entity.tickCount % 40 == 0) {
                  LogUtils.getLogger()
                     .info(
                        "[BBO-MESH] {} model={} cubes={} citadel={}",
                        new Object[]{entity.getType(), this.getParentModel().getClass().getSimpleName(), cubes.size(), CITADEL}
                     );
               }

               if (!cubes.isEmpty()) {
                  Matrix3f rootN = poseStack.last().normal();
                  Vector3f up = rootN.transform(new Vector3f(0.0F, -1.0F, 0.0F)).normalize();
                  Vector3f front = rootN.transform(new Vector3f(0.0F, 0.0F, -1.0F)).normalize();
                  Vector3f right = rootN.transform(new Vector3f(-1.0F, 0.0F, 0.0F)).normalize();
                  Vector3f feet = poseStack.last().pose().transformPosition(0.0F, 1.501F, 0.0F, new Vector3f());
                  renderWounds(buffer, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), entity, wounds, cubes, up, front, right, feet);
               }
            }
         }
      }
   }

   static void renderWounds(
      MultiBufferSource buffer,
      int packedLight,
      int overlay,
      LivingEntity entity,
      List<WoundStore.ClientWound> wounds,
      List<MeshBloodLayer.Box> cubes,
      Vector3f up,
      Vector3f front,
      Vector3f right
   ) {
      renderWounds(buffer, packedLight, overlay, entity, wounds, cubes, up, front, right, null);
   }

   static void renderWounds(
      MultiBufferSource buffer,
      int packedLight,
      int overlay,
      LivingEntity entity,
      List<WoundStore.ClientWound> wounds,
      List<MeshBloodLayer.Box> cubes,
      Vector3f up,
      Vector3f front,
      Vector3f right,
      Vector3f feet
   ) {
      float minH = Float.MAX_VALUE;
      float maxH = -Float.MAX_VALUE;

      for (MeshBloodLayer.Box c : cubes) {
         float hgt = c.center().dot(up);
         minH = Math.min(minH, hgt);
         maxH = Math.max(maxH, hgt);
      }

      float span = Math.max(0.001F, maxH - minH);
      float[] species = BloodTypeRegistry.colorFor(entity.getType());
      long now = entity.level().getGameTime();

      for (WoundStore.ClientWound cw : wounds) {
         float alpha = BloodOverlayRenderer.computeAlpha(cw, now);
         if (!(alpha <= 0.01F)) {
            float[] color = meshColor(cw, species, now);

            Vector3f dir = switch (cw.data.faceIndex()) {
               case 1 -> new Vector3f(front).negate();
               case 2 -> new Vector3f(right);
               case 3 -> new Vector3f(right).negate();
               default -> new Vector3f(front);
            };
            int variant = Math.floorMod(cw.data.seed(), 6);
            float sev = Math.max(0.3F, Math.min(1.0F, cw.data.severity()));
            boolean bleeds = cw.data.category() == DamageCategory.BLOOD || cw.data.category() == DamageCategory.BULLET;
            float age = Math.max(0.0F, (float)(now - cw.createdAt));
            float run = bleeds && !cw.isDry ? sev * Math.min(1.0F, age / 100.0F) : 0.0F;
            MeshBloodLayer.Hit hit = cachedHit(cubes, cw);
            if (hit == null) {
               hit = castWound(cubes, cw, dir, up, front, right, bounds(cubes, up, front, right), feet, entity);
               if (hit != null) {
                  cw.meshBox = cubes.indexOf(hit.box());
                  cw.meshBoxCount = cubes.size();
                  cw.meshAxis = hit.nAxis();
                  cw.meshSign = hit.nSign();
                  cw.meshP = (float[])hit.p().clone();
               }
            }

            if (hit != null) {
               int big = 2 + Math.round(sev * 3.0F);
               int small = 1 + Math.round(sev * 1.5F);
               boolean tall = (cw.data.seed() & 1) == 0;
               float fur = bleeds ? furFactor(entity) : 0.0F;
               if (fur > 0.0F) {
                  float wick = fur * Math.min(1.0F, age / 200.0F);
                  int grow = Math.round(wick * (1.0F + sev * 2.5F));
                  float[] soaked = new float[]{color[0] * (1.0F - 0.3F * fur), color[1] * (1.0F - 0.3F * fur), color[2] * (1.0F - 0.3F * fur)};
                  stampAt(buffer, variant + 3, hit, up, soaked, alpha * 0.55F, packedLight, overlay, big + grow, big + grow, 0.0F);
                  stampAt(
                     buffer,
                     variant,
                     hit,
                     up,
                     soaked,
                     alpha,
                     packedLight,
                     overlay,
                     (tall ? small : big) + grow / 2,
                     (tall ? big : small) + grow / 2,
                     run * (1.0F - fur)
                  );
               } else {
                  stampAt(buffer, variant, hit, up, color, alpha, packedLight, overlay, tall ? small : big, tall ? big : small, run);
                  if (bleeds && sev > 0.55F) {
                     Random r = new Random(cw.data.seed() * 2654435761L);
                     int sats = sev > 0.8F ? 2 : 1;

                     for (int s = 0; s < sats; s++) {
                        MeshBloodLayer.Hit sh = hit.offset(Math.round((r.nextFloat() - 0.5F) * 8.0F), Math.round((r.nextFloat() - 0.5F) * 6.0F));
                        stampAt(buffer, variant + 1 + s, sh, up, color, alpha * 0.85F, packedLight, overlay, 1, 1, 0.0F);
                     }
                  }
               }
            } else {
               float frac = switch (cw.data.limb()) {
                  case HEAD -> 0.88F;
                  case TORSO -> 0.55F;
                  case RIGHT_ARM, LEFT_ARM -> 0.6F;
                  case RIGHT_LEG, LEFT_LEG -> 0.18F;
               };
               MeshBloodLayer.Box target = pickCube(cubes, up, dir, minH + frac * span, span);
               float u0 = Math.max(0.15F, Math.min(0.85F, cw.data.normU()));
               float v0 = Math.max(0.15F, Math.min(0.85F, cw.data.normV()));
               float kMain = 0.2F * (0.6F + 0.6F * sev);
               stamp(buffer, variant, target, dir, up, color, alpha, packedLight, overlay, u0, v0, kMain, run);
            }
         }
      }
   }

   private static float[] bounds(List<MeshBloodLayer.Box> cubes, Vector3f up, Vector3f front, Vector3f right) {
      float[] b = new float[]{Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE};

      for (MeshBloodLayer.Box c : cubes) {
         for (int i = 0; i < 8; i++) {
            Vector3f p = c.pose()
               .transformPosition(
                  ((i & 1) == 0 ? c.min()[0] : c.max()[0]) / 16.0F,
                  ((i & 2) == 0 ? c.min()[1] : c.max()[1]) / 16.0F,
                  ((i & 4) == 0 ? c.min()[2] : c.max()[2]) / 16.0F,
                  new Vector3f()
               );
            float r = p.dot(right);
            float u = p.dot(up);
            float f = p.dot(front);
            b[0] = Math.min(b[0], r);
            b[1] = Math.max(b[1], r);
            b[2] = Math.min(b[2], u);
            b[3] = Math.max(b[3], u);
            b[4] = Math.min(b[4], f);
            b[5] = Math.max(b[5], f);
         }
      }

      return b;
   }

   private static MeshBloodLayer.Hit castWound(
      List<MeshBloodLayer.Box> cubes,
      WoundStore.ClientWound cw,
      Vector3f dir,
      Vector3f up,
      Vector3f front,
      Vector3f right,
      float[] bb,
      Vector3f feet,
      LivingEntity entity
   ) {
      int face = cw.data.faceIndex();

      float[] band = switch (cw.data.limb()) {
         case HEAD -> new float[]{0.833F, 1.0F};
         case TORSO, RIGHT_ARM, LEFT_ARM -> new float[]{0.417F, 0.833F};
         case RIGHT_LEG, LEFT_LEG -> new float[]{0.0F, 0.417F};
      };
      float v = Math.max(0.05F, Math.min(0.95F, cw.data.normV()));
      float hFrac = band[1] - v * (band[1] - band[0]);
      float uN = Math.max(0.05F, Math.min(0.95F, cw.data.normU())) - 0.5F;
      Vector3f lat;
      float latMin;
      float latMax;
      switch (face) {
         case 1:
            lat = new Vector3f(right).negate();
            latMin = -bb[1];
            latMax = -bb[0];
            break;
         case 2:
            lat = new Vector3f(front);
            latMin = bb[4];
            latMax = bb[5];
            break;
         case 3:
            lat = new Vector3f(front).negate();
            latMin = -bb[5];
            latMax = -bb[4];
            break;
         default:
            lat = new Vector3f(right);
            latMin = bb[0];
            latMax = bb[1];
      }

      float latC = (latMin + latMax) / 2.0F;
      float latW = latMax - latMin;
      float far = Math.max(bb[1] - bb[0], Math.max(bb[3] - bb[2], bb[5] - bb[4])) * 2.0F + 1.0F;
      float side = uN >= 0.0F ? 1.0F : -1.0F;
      float[][] tries = new float[][]{
         {uN, hFrac},
         {uN * 0.5F, hFrac},
         {0.0F, hFrac},
         {0.28F * side, hFrac},
         {-0.28F * side, hFrac},
         {0.42F * side, hFrac},
         {-0.42F * side, hFrac},
         {0.0F, hFrac - 0.1F},
         {0.0F, hFrac + 0.1F},
         {0.28F * side, hFrac + 0.1F},
         {-0.28F * side, hFrac + 0.1F},
         {0.0F, 0.55F}
      };
      Vector3f rd = new Vector3f(dir).negate();

      for (float[] t : tries) {
         float hf = Math.max(0.02F, Math.min(0.98F, t[1]));
         float h;
         float l;
         if (feet != null) {
            h = feet.dot(up) + hf * entity.getBbHeight();
            l = feet.dot(lat) + t[0] * entity.getBbWidth();
         } else {
            h = bb[2] + hf * (bb[3] - bb[2]);
            l = latC + t[0] * latW * 0.9F;
         }

         Vector3f o = new Vector3f(up).mul(h).add(new Vector3f(lat).mul(l));
         float d0 = o.dot(dir);
         o.add(new Vector3f(dir).mul(far - d0 + centerAlong(bb, face)));
         MeshBloodLayer.Hit best = null;
         float bestT = Float.MAX_VALUE;

         for (MeshBloodLayer.Box c : cubes) {
            Matrix4f inv = new Matrix4f(c.pose()).invert();
            Vector3f lo = inv.transformPosition(o, new Vector3f()).mul(16.0F);
            Vector3f ld = inv.transformDirection(rd, new Vector3f()).mul(16.0F);
            float tNear = -Float.MAX_VALUE;
            float tFar = Float.MAX_VALUE;
            int axis = -1;
            float sign = 1.0F;
            boolean miss = false;
            float[] oo = new float[]{lo.x, lo.y, lo.z};
            float[] dd = new float[]{ld.x, ld.y, ld.z};

            for (int i = 0; i < 3 && !miss; i++) {
               if (Math.abs(dd[i]) < 1.0E-7F) {
                  if (oo[i] < c.min()[i] || oo[i] > c.max()[i]) {
                     miss = true;
                  }
               } else {
                  float t1 = (c.min()[i] - oo[i]) / dd[i];
                  float t2 = (c.max()[i] - oo[i]) / dd[i];
                  float s = -1.0F;
                  if (t1 > t2) {
                     float tmp = t1;
                     t1 = t2;
                     t2 = tmp;
                     s = 1.0F;
                  }

                  if (t1 > tNear) {
                     tNear = t1;
                     axis = i;
                     sign = s;
                  }

                  tFar = Math.min(tFar, t2);
                  if (tNear > tFar) {
                     miss = true;
                  }
               }
            }

            if (!miss && axis >= 0 && !(tFar < 0.0F) && tNear < bestT) {
               bestT = tNear;
               best = new MeshBloodLayer.Hit(c, axis, sign, new float[]{oo[0] + dd[0] * tNear, oo[1] + dd[1] * tNear, oo[2] + dd[2] * tNear});
            }
         }

         if (best != null) {
            return best;
         }
      }

      return null;
   }

   private static MeshBloodLayer.Hit cachedHit(List<MeshBloodLayer.Box> cubes, WoundStore.ClientWound cw) {
      if (cw.meshP != null && cw.meshBoxCount == cubes.size() && cw.meshBox >= 0 && cw.meshBox < cubes.size()) {
         MeshBloodLayer.Box b = cubes.get(cw.meshBox);
         float[] p = (float[])cw.meshP.clone();

         for (int i = 0; i < 3; i++) {
            p[i] = Math.max(b.min()[i], Math.min(b.max()[i], p[i]));
         }

         return new MeshBloodLayer.Hit(b, cw.meshAxis, cw.meshSign, p);
      } else {
         return null;
      }
   }

   private static float centerAlong(float[] bb, int face) {
      return switch (face) {
         case 1 -> -(bb[4] + bb[5]) / 2.0F;
         case 2 -> (bb[0] + bb[1]) / 2.0F;
         case 3 -> -(bb[0] + bb[1]) / 2.0F;
         default -> (bb[4] + bb[5]) / 2.0F;
      };
   }

   private static void stampAt(
      MultiBufferSource buffer, int variant, MeshBloodLayer.Hit hit, Vector3f up, float[] color, float alpha, int light, int overlay, int w, int h, float run
   ) {
      MeshBloodLayer.Box ref = hit.box();
      float[] min = ref.min();
      float[] max = ref.max();
      int nAxis = hit.nAxis();
      float nSign = hit.nSign();
      Vector3f[] view = new Vector3f[3];

      for (int i = 0; i < 3; i++) {
         view[i] = ref.normal().transform(new Vector3f(LOCAL_AXES[i])).normalize();
      }

      int a = (nAxis + 1) % 3;
      int b = (nAxis + 2) % 3;
      if (Math.abs(view[a].dot(up)) > Math.abs(view[b].dot(up))) {
         int t = a;
         a = b;
         b = t;
      }

      float bUp = view[b].dot(up) >= 0.0F ? 1.0F : -1.0F;
      int extA = Math.max(1, Math.round(max[a] - min[a]));
      int extB = Math.max(1, Math.round(max[b] - min[b]));
      int wT = Math.max(1, Math.min(extA, w));
      int hT = Math.max(1, Math.min(extB, h));
      int ka = Math.max(0, Math.min(extA - wT, Math.round(hit.p()[a] - min[a] - wT / 2.0F)));
      int kb = Math.max(0, Math.min(extB - hT, Math.round(hit.p()[b] - min[b] - hT / 2.0F)));
      float plane = (nSign > 0.0F ? max[nAxis] : min[nAxis]) + nSign * 0.15F;
      VertexConsumer vc = buffer.getBuffer(BloodRenderType.decal(pixTex(wT, hT, variant)));
      emit(vc, ref, light, overlay, color, alpha, nAxis, nSign, a, b, plane, min[a] + ka + wT / 2.0F, min[b] + kb + hT / 2.0F, wT / 2.0F, hT / 2.0F);
      if (run > 0.0F) {
         int below = bUp > 0.0F ? kb : extB - (kb + hT);
         int len = Math.min(below, Math.round(run * Math.min(8, below)));
         if (len >= 1) {
            int col = ka + Math.max(0, Math.min(wT - 1, variant * 7 % wT));
            int lo = bUp > 0.0F ? kb - len : kb + hT;
            int hi = lo + len;
            VertexConsumer dv = buffer.getBuffer(BloodRenderType.decal(pixTex(1, len, 999)));
            emit(
               dv,
               ref,
               light,
               overlay,
               color,
               alpha * 0.9F,
               nAxis,
               nSign,
               a,
               b,
               plane + nSign * 0.01F,
               min[a] + col + 0.5F,
               min[b] + (lo + hi) / 2.0F,
               0.5F,
               len / 2.0F
            );
         }
      }
   }

   static float furFactor(LivingEntity e) {
      if (e instanceof Sheep s) {
         return s.isSheared() ? 0.25F : 1.0F;
      } else {
         ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
         if (id == null) {
            return 0.0F;
         }

         return switch (id.getPath()) {
            case "llama", "trader_llama", "polar_bear", "panda", "goat" -> 0.8F;
            case "wolf", "fox", "rabbit", "ocelot", "cat", "sniffer", "bee" -> 0.5F;
            case "mooshroom", "cow", "horse", "donkey", "mule", "camel", "pig", "hoglin" -> 0.15F;
            default -> 0.0F;
         };
      }
   }

   private static float[] meshColor(WoundStore.ClientWound cw, float[] species, long now) {
      float age = Math.max(0.0F, (float)(now - cw.createdAt));

      return switch (cw.data.category()) {
         case BURN -> BloodChemistry.CHAR;
         case BRUISE -> BloodChemistry.bruise(age / BloodConfig.bruiseAgeTicks());
         case BLOOD, BULLET -> {
            float dry = cw.isDry ? 1.0F : BloodChemistry.dryness(age, cw.data.severity() * 1.5F);
            yield BloodChemistry.blood(species, dry, BloodChemistry.oxygenation(dry));
         }
      };
   }

   private static float reach(MeshBloodLayer.Box c, Vector3f dir) {
      float hx = (c.max()[0] - c.min()[0]) / 32.0F;
      float hy = (c.max()[1] - c.min()[1]) / 32.0F;
      float hz = (c.max()[2] - c.min()[2]) / 32.0F;
      Vector3f ax = c.pose().transformDirection(new Vector3f(hx, 0.0F, 0.0F));
      Vector3f ay = c.pose().transformDirection(new Vector3f(0.0F, hy, 0.0F));
      Vector3f az = c.pose().transformDirection(new Vector3f(0.0F, 0.0F, hz));
      return Math.abs(ax.dot(dir)) + Math.abs(ay.dot(dir)) + Math.abs(az.dot(dir));
   }

   private static MeshBloodLayer.Box pickCube(List<MeshBloodLayer.Box> cubes, Vector3f up, Vector3f dir, float targetH, float span) {
      float window = span * 0.22F;
      MeshBloodLayer.Box best = null;
      MeshBloodLayer.Box nearest = cubes.get(0);
      float bestOut = -Float.MAX_VALUE;
      float nearestD = Float.MAX_VALUE;

      for (MeshBloodLayer.Box c : cubes) {
         float d = Math.abs(c.center().dot(up) - targetH);
         if (d < nearestD) {
            nearestD = d;
            nearest = c;
         }

         if (!(d > window)) {
            float out = c.center().dot(dir) + reach(c, dir);
            if (out > bestOut) {
               bestOut = out;
               best = c;
            }
         }
      }

      return best != null ? best : nearest;
   }

   private static void stamp(
      MultiBufferSource buffer,
      int variant,
      MeshBloodLayer.Box ref,
      Vector3f dir,
      Vector3f up,
      float[] color,
      float alpha,
      int light,
      int overlay,
      float u,
      float v,
      float k,
      float dripFrac
   ) {
      float[] min = ref.min();
      float[] max = ref.max();
      int nAxis = 0;
      float nSign = 1.0F;
      float bestDot = -Float.MAX_VALUE;
      Vector3f[] view = new Vector3f[3];

      for (int i = 0; i < 3; i++) {
         view[i] = ref.normal().transform(new Vector3f(LOCAL_AXES[i])).normalize();
         float d = view[i].dot(dir);
         if (Math.abs(d) > bestDot) {
            bestDot = Math.abs(d);
            nAxis = i;
            nSign = d >= 0.0F ? 1.0F : -1.0F;
         }
      }

      int a = (nAxis + 1) % 3;
      int b = (nAxis + 2) % 3;
      if (Math.abs(view[a].dot(up)) > Math.abs(view[b].dot(up))) {
         int t = a;
         a = b;
         b = t;
      }

      float bUp = view[b].dot(up) >= 0.0F ? 1.0F : -1.0F;
      int extA = Math.max(1, Math.round(max[a] - min[a]));
      int extB = Math.max(1, Math.round(max[b] - min[b]));
      int wT = Math.max(1, Math.min(extA, Math.round(2.0F * extA * k)));
      int hT = Math.max(1, Math.min(extB, Math.round(2.0F * extB * k)));
      float ca = min[a] + u * extA;
      float vb = bUp > 0.0F ? max[b] - v * extB : min[b] + v * extB;
      int ka = Math.max(0, Math.min(extA - wT, Math.round(ca - min[a] - wT / 2.0F)));
      int kb = Math.max(0, Math.min(extB - hT, Math.round(vb - min[b] - hT / 2.0F)));
      float plane = (nSign > 0.0F ? max[nAxis] : min[nAxis]) + nSign * 0.15F;
      VertexConsumer vc = buffer.getBuffer(BloodRenderType.decal(pixTex(wT, hT, variant)));
      emit(vc, ref, light, overlay, color, alpha, nAxis, nSign, a, b, plane, min[a] + ka + wT / 2.0F, min[b] + kb + hT / 2.0F, wT / 2.0F, hT / 2.0F);
      if (dripFrac > 0.0F) {
         int len = Math.round(dripFrac * extB * 0.55F);
         int col = ka + wT / 2;
         int start = bUp > 0.0F ? kb : kb + hT;
         int lo = bUp > 0.0F ? Math.max(0, start - len) : start;
         int hi = bUp > 0.0F ? start : Math.min(extB, start + len);
         if (hi - lo >= 1) {
            VertexConsumer dv = buffer.getBuffer(BloodRenderType.decal(pixTex(1, hi - lo, 999)));
            emit(
               dv,
               ref,
               light,
               overlay,
               color,
               alpha * 0.9F,
               nAxis,
               nSign,
               a,
               b,
               plane + nSign * 0.01F,
               min[a] + col + 0.5F,
               min[b] + (lo + hi) / 2.0F,
               0.5F,
               (hi - lo) / 2.0F
            );
         }
      }
   }

   private static ResourceLocation pixTex(int w, int h, int variant) {
      int var = variant == 999 ? 999 : Math.floorMod(variant, 6);
      long key = (long)w << 32 | (long)h << 16 | var;
      return PIX.computeIfAbsent(key, kk -> {
         ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "mesh_wound/px_" + w + "x" + h + "_" + var);
         Minecraft.getInstance().getTextureManager().register(rl, new DynamicTexture(pixBlob(w, h, var)));
         return rl;
      });
   }

   private static NativeImage pixBlob(int w, int h, int variant) {
      NativeImage img = new NativeImage(Format.RGBA, w, h, false);
      Random rng = new Random(variant * 7919L + w * 31L + h);

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int al;
            if (variant == 999) {
               al = y < h - 1 ? 232 : 176;
            } else if (w <= 2 && h <= 2) {
               al = 232;
            } else {
               float dx = (x + 0.5F) / w * 2.0F - 1.0F;
               float dy = (y + 0.5F) / h * 2.0F - 1.0F;
               float r = dx * dx + dy * dy;
               float edge = 0.78F + (rng.nextFloat() - 0.5F) * 0.45F;
               al = r > edge ? 0 : (r < 0.3F ? 240 : 200);
            }

            int lum = al >= 240 ? 230 : 255;
            img.setPixelRGBA(x, y, al == 0 ? 0 : BloodColors.abgr(al, lum, lum, lum));
         }
      }

      return img;
   }

   private static void emit(
      VertexConsumer vc,
      MeshBloodLayer.Box ref,
      int light,
      int overlay,
      float[] col,
      float al,
      int nAxis,
      float nSign,
      int a,
      int b,
      float plane,
      float ca,
      float cb,
      float ha,
      float hb
   ) {
      float[][] corners = new float[][]{{-1.0F, -1.0F, 0.0F, 0.0F}, {1.0F, -1.0F, 1.0F, 0.0F}, {1.0F, 1.0F, 1.0F, 1.0F}, {-1.0F, 1.0F, 0.0F, 1.0F}};
      float[] n = new float[3];
      n[nAxis] = nSign;

      for (float[] c : corners) {
         float[] p = new float[3];
         p[nAxis] = plane;
         p[a] = ca + c[0] * ha;
         p[b] = cb + c[1] * hb;
         vc.addVertex(ref.pose(), p[0] / 16.0F, p[1] / 16.0F, p[2] / 16.0F)
            .setColor(col[0], col[1], col[2], al)
            .setUv(c[2], c[3])
            .setOverlay(overlay)
            .setLight(light)
            .setNormal(
               BloodRenderType.nx(ref.normal(), n[0], n[1], n[2]),
               BloodRenderType.ny(ref.normal(), n[0], n[1], n[2]),
               BloodRenderType.nz(ref.normal(), n[0], n[1], n[2])
            );
      }
   }

   private static float clamp(float v, float lo, float hi) {
      return lo > hi ? (lo + hi) * 0.5F : Math.max(lo, Math.min(hi, v));
   }

   private static List<ModelPart> roots(EntityModel<?> model) {
      if (model instanceof HierarchicalModel<?> hm) {
         try {
            return List.of(hm.root());
         } catch (Exception e) {
            return List.of();
         }
      } else {
         List<ModelPart> out = new ArrayList<>();

         for (Field f : PART_FIELDS.computeIfAbsent(model.getClass(), MeshBloodLayer::scanFields)) {
            try {
               if (f.get(model) instanceof ModelPart p) {
                  out.add(p);
               }
            } catch (Exception var7) {
            }
         }

         return out;
      }
   }

   private static List<Field> scanFields(Class<?> cls) {
      List<Field> fields = new ArrayList<>();

      for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
         for (Field f : c.getDeclaredFields()) {
            if (f.getType() == ModelPart.class) {
               try {
                  f.setAccessible(true);
                  fields.add(f);
               } catch (Exception var8) {
               }
            }
         }
      }

      return fields;
   }

   private static ResourceLocation tex(int i) {
      if (tex == null) {
         tex = new ResourceLocation[6];

         for (int k = 0; k < 6; k++) {
            tex[k] = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "mesh_wound/blob_" + k);
            Minecraft.getInstance().getTextureManager().register(tex[k], new DynamicTexture(blob(20903L + k * 48611L)));
         }
      }

      return tex[i % 6];
   }

   private static NativeImage blob(long seed) {
      int S = 24;
      NativeImage img = new NativeImage(Format.RGBA, 24, 24, false);

      for (int y = 0; y < 24; y++) {
         for (int x = 0; x < 24; x++) {
            img.setPixelRGBA(x, y, 0);
         }
      }

      Random rng = new Random(seed);
      int n = 3 + rng.nextInt(3);
      float[][] lobes = new float[n][3];

      for (int i = 0; i < n; i++) {
         double ang = rng.nextDouble() * Math.PI * 2.0;
         double dist = rng.nextDouble() * 5.5;
         lobes[i] = new float[]{12.0F + (float)(Math.cos(ang) * dist), 12.0F + (float)(Math.sin(ang) * dist), 4.5F + rng.nextFloat() * 3.5F};
      }

      for (int y = 0; y < 24; y++) {
         for (int x = 0; x < 24; x++) {
            float m = 0.0F;

            for (float[] l : lobes) {
               float dx = x + 0.5F - l[0];
               float dy = y + 0.5F - l[1];
               m = Math.max(m, 1.0F - (float)Math.sqrt(dx * dx + dy * dy) / l[2]);
            }

            if (!(m <= 0.0F)) {
               int al = (int)(Math.min(1.0F, m * 1.35F) * 224.0F);
               if (al > 3) {
                  int lum = 176 + rng.nextInt(64);
                  img.setPixelRGBA(x, y, BloodColors.abgr(al, lum, lum, lum));
               }
            }
         }
      }

      return img;
   }

   public record Box(Matrix4f pose, Matrix3f normal, float[] min, float[] max, Vector3f center) {
      static MeshBloodLayer.Box of(Matrix4f pose, Matrix3f normal, float[] min, float[] max) {
         Matrix4f m = new Matrix4f(pose);
         Vector3f c = m.transformPosition((min[0] + max[0]) / 32.0F, (min[1] + max[1]) / 32.0F, (min[2] + max[2]) / 32.0F, new Vector3f());
         return new MeshBloodLayer.Box(m, new Matrix3f(normal), min, max, c);
      }

      static MeshBloodLayer.Box inflated(Matrix4f pose, Matrix3f normal, float[] min, float[] max, float g) {
         float[] s = new float[3];

         for (int i = 0; i < 3; i++) {
            float size = max[i] - min[i];
            s[i] = size < 0.01F ? 1.0F : (size + 2.0F * g) / size;
         }

         float cx = (min[0] + max[0]) / 32.0F;
         float cy = (min[1] + max[1]) / 32.0F;
         float cz = (min[2] + max[2]) / 32.0F;
         Matrix4f m = new Matrix4f(pose).translate(cx, cy, cz).scale(s[0], s[1], s[2]).translate(-cx, -cy, -cz);
         return of(m, normal, min, max);
      }
   }

   record Hit(MeshBloodLayer.Box box, int nAxis, float nSign, float[] p) {
      MeshBloodLayer.Hit offset(int da, int db) {
         int a = (this.nAxis + 1) % 3;
         int b = (this.nAxis + 2) % 3;
         float[] q = (float[])this.p.clone();
         q[a] = Math.max(this.box.min()[a] + 0.5F, Math.min(this.box.max()[a] - 0.5F, q[a] + da));
         q[b] = Math.max(this.box.min()[b] + 0.5F, Math.min(this.box.max()[b] - 0.5F, q[b] + db));
         return new MeshBloodLayer.Hit(this.box, this.nAxis, this.nSign, q);
      }
   }
}

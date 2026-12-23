package frontline.combat.fcp.client.renderer;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.logging.LogUtils;
import frontline.combat.fcp.vehicle.CamoNetVehicle;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtil;

public final class VehicleCamoNet {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation[] TEXTURES = new ResourceLocation[]{
      ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/abrams/camo_net_jungle.png"),
      ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/abrams/camo_net_woodland.png"),
      ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/abrams/camo_net_olive.png"),
      ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/abrams/camo_net_timber.png"),
      ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/abrams/camo_net_desert.png")
   };
   private static final String[] SUFFIX = new String[]{null, "", "_heavy"};
   private static final int QUAD = 23;
   private static final Map<String, Map<String, float[]>> MESHES = new HashMap<>();
   private Map<String, float[]> mesh;
   private final Map<String, VehicleCamoNet.Frame> poses = new HashMap<>();

   public <T extends VehicleEntity & CamoNetVehicle> void begin(T vehicle) {
      this.poses.clear();
      this.mesh = !vehicle.isWreck() && vehicle.getCamoNet() > 0 && vehicle.getCamoNet() < SUFFIX.length
         ? mesh(vehicle.camoNetName() + SUFFIX[vehicle.getCamoNet()])
         : null;
      if (this.mesh != null && this.mesh.isEmpty()) {
         this.mesh = null;
      }
   }

   public void capture(PoseStack poseStack, GeoBone bone) {
      if (this.mesh != null && !bone.isHidden() && this.mesh.containsKey(bone.getName())) {
         poseStack.pushPose();
         RenderUtil.prepMatrixForBone(poseStack, bone);
         Pose last = poseStack.last();
         this.poses.put(bone.getName(), new VehicleCamoNet.Frame(new Matrix4f(last.pose()), new Matrix3f(last.normal())));
         poseStack.popPose();
      }
   }

   public void draw(CamoNetVehicle vehicle, MultiBufferSource bufferSource, int packedLight) {
      if (this.mesh != null && !this.poses.isEmpty()) {
         VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityCutout(TEXTURES[Math.floorMod(vehicle.getCamoNetColor(), TEXTURES.length)]));

         for (Entry<String, VehicleCamoNet.Frame> e : this.poses.entrySet()) {
            float[] q = this.mesh.get(e.getKey());
            Matrix4f pose = e.getValue().pose();
            Matrix3f normal = e.getValue().normal();

            for (int i = 0; i + 23 <= q.length; i += 23) {
               Vector3f n = normal.transform(q[i + 20], q[i + 21], q[i + 22], new Vector3f());

               for (int v = 0; v < 4; v++) {
                  int o = i + v * 5;
                  buffer.addVertex(pose, q[o], q[o + 1], q[o + 2])
                     .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                     .setUv(q[o + 3], q[o + 4])
                     .setOverlay(OverlayTexture.NO_OVERLAY)
                     .setLight(packedLight)
                     .setNormal(n.x(), n.y(), n.z());
               }
            }
         }

         this.poses.clear();
      }
   }

   private static Map<String, float[]> mesh(String geo) {
      return MESHES.computeIfAbsent(geo, VehicleCamoNet::load);
   }

   private static Map<String, float[]> load(String geo) {
      Map<String, float[]> out = new HashMap<>();
      ResourceLocation file = ResourceLocation.fromNamespaceAndPath("fcp", "camo_net/" + geo + ".json");
      Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(file);
      if (resource.isEmpty()) {
         return out;
      }

      try (Reader reader = resource.get().openAsReader()) {
         JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();

         for (Entry<String, JsonElement> e : json.entrySet()) {
            JsonArray arr = e.getValue().getAsJsonArray();
            float[] q = new float[arr.size()];

            for (int i = 0; i < q.length; i++) {
               q[i] = arr.get(i).getAsFloat();
            }

            out.put(e.getKey(), q);
         }
      } catch (Exception ex) {
         LOGGER.warn("Couldn't read camo net {}: {}", file, ex.toString());
      }

      return out;
   }

   private record Frame(Matrix4f pose, Matrix3f normal) {
   }
}

package net.conczin.immersive_furniture.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class ModelBoundingBoxFetcher {
   public static final ModelBoundingBoxFetcher INSTANCE = new ModelBoundingBoxFetcher();
   private final Map<Long, AABB> CACHE = new HashMap<>();
   private final RandomSource random = RandomSource.create();

   public AABB getModelBoundingBox(BakedModel bakedmodel) {
      long modelKey = System.identityHashCode(bakedmodel);
      return this.CACHE.computeIfAbsent(modelKey, k -> this.computeModelBoundingBox(bakedmodel));
   }

   private AABB computeModelBoundingBox(BakedModel bakedmodel) {
      float minX = 3.0F;
      float minY = 3.0F;
      float minZ = 3.0F;
      float maxX = -3.0F;
      float maxY = -3.0F;
      float maxZ = -3.0F;
      ItemTransform transform = bakedmodel.getTransforms().getTransform(ItemDisplayContext.FIXED);
      PoseStack poseStack = new PoseStack();
      transform.apply(false, poseStack);
      poseStack.translate(-0.5F, -0.5F, -0.5F);
      Matrix4f pose = poseStack.last().pose();

      for (int d = 0; d < 7; d++) {
         Direction direction = d == 6 ? null : Direction.from3DDataValue(d);

         for (BakedQuad quad : bakedmodel.getQuads(null, direction, this.random)) {
            if (quad.getDirection() != Direction.SOUTH && quad.getDirection() != Direction.NORTH) {
               int[] vertices = quad.getVertices();

               for (int i = 0; i < 4; i++) {
                  int offset = i * 8;
                  float x = Float.intBitsToFloat(vertices[offset]);
                  float y = Float.intBitsToFloat(vertices[offset + 1]);
                  float z = Float.intBitsToFloat(vertices[offset + 2]);
                  Vector4f pos = pose.transform(x, y, z, 1.0F, new Vector4f());
                  if (pos.x < minX) {
                     minX = pos.x;
                  }

                  if (pos.y < minY) {
                     minY = pos.y;
                  }

                  if (pos.z < minZ) {
                     minZ = pos.z;
                  }

                  if (pos.x > maxX) {
                     maxX = pos.x;
                  }

                  if (pos.y > maxY) {
                     maxY = pos.y;
                  }

                  if (pos.z > maxZ) {
                     maxZ = pos.z;
                  }
               }
            }
         }
      }

      return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
   }
}

package net.conczin.immersive_furniture.client.model;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.conczin.immersive_furniture.data.ElementRotation;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.ModelUtils;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3i;

public class AmbientOcclusion {
   private static final double SAMPLE_RESOLUTION = Math.sqrt(3.0);
   private static final float RESOLUTION = 0.25F;
   private static final float BOUNDS_EPSILON = 1.0E-4F;
   private static final long COORDINATE_MASK = 1048575L;
   private final Long2ObjectOpenHashMap<ObjectOpenHashSet<AmbientOcclusion.PrecomputedElement>> placementCache = new Long2ObjectOpenHashMap();
   private final Long2ObjectOpenHashMap<AmbientOcclusion.PrecomputedElement[]> elementCache = new Long2ObjectOpenHashMap();
   private boolean prepared;
   static final List<Vector3f> kernel = new ArrayList<>();

   private static long getKey(float x, float y, float z) {
      int gx = Math.round(x * 0.25F);
      int gy = Math.round(y * 0.25F);
      int gz = Math.round(z * 0.25F);
      return (gx & 1048575L) << 40 | (gy & 1048575L) << 20 | gz & 1048575L;
   }

   private ObjectOpenHashSet<AmbientOcclusion.PrecomputedElement> getElementsForPlacement(float x, float y, float z) {
      return (ObjectOpenHashSet<AmbientOcclusion.PrecomputedElement>)this.placementCache.computeIfAbsent(getKey(x, y, z), ignored -> new ObjectOpenHashSet());
   }

   private void prepare() {
      if (!this.prepared) {
         ObjectIterator var1 = this.placementCache.long2ObjectEntrySet().iterator();

         while (var1.hasNext()) {
            Entry<ObjectOpenHashSet<AmbientOcclusion.PrecomputedElement>> entry = (Entry<ObjectOpenHashSet<AmbientOcclusion.PrecomputedElement>>)var1.next();
            this.elementCache
               .put(
                  entry.getLongKey(),
                  (AmbientOcclusion.PrecomputedElement[])((ObjectOpenHashSet)entry.getValue()).toArray(new AmbientOcclusion.PrecomputedElement[0])
               );
         }

         this.placementCache.clear();
         this.prepared = true;
      }
   }

   public void place(FurnitureData.Element element, float opacity) {
      if (this.prepared) {
         throw new IllegalStateException("Cannot place elements after AO sampling has started");
      }

      Vector3f center = element.getCenter();
      Vector3i size = element.getSize();
      ElementRotation elementRotation = element.getRotation();
      Quaternionf rotation = ModelUtils.getElementRotation(elementRotation);
      AmbientOcclusion.PrecomputedElement precomputed = new AmbientOcclusion.PrecomputedElement(
         element, new Quaternionf(rotation).conjugate(), element.getOrigin().mul(16.0F), opacity
      );
      Vector3f nx = rotation.transform(new Vector3f(size.x(), 0.0F, 0.0F));
      Vector3f ny = rotation.transform(new Vector3f(0.0F, size.y(), 0.0F));
      Vector3f nz = rotation.transform(new Vector3f(0.0F, 0.0F, size.z()));
      float buffer = (float)(2.0 * SAMPLE_RESOLUTION * 0.25);
      int width = (int)Math.ceil(size.x() * SAMPLE_RESOLUTION * 0.25 + buffer);
      int height = (int)Math.ceil(size.y() * SAMPLE_RESOLUTION * 0.25 + buffer);
      int depth = (int)Math.ceil(size.z() * SAMPLE_RESOLUTION * 0.25 + buffer);

      for (int ix = 0; ix <= width; ix++) {
         for (int iy = 0; iy <= height; iy++) {
            for (int iz = 0; iz <= depth; iz++) {
               float sx = (ix - width / 2.0F) / (width - buffer);
               float sy = (iy - height / 2.0F) / (height - buffer);
               float sz = (iz - depth / 2.0F) / (depth - buffer);
               float x = nx.x * sx + ny.x * sy + nz.x * sz + center.x;
               float y = nx.y * sx + ny.y * sy + nz.y * sz + center.y;
               float z = nx.z * sx + ny.z * sy + nz.z * sz + center.z;
               this.getElementsForPlacement(x, y, z).add(precomputed);
            }
         }
      }
   }

   private float is(float x, float y, float z) {
      AmbientOcclusion.PrecomputedElement[] elements = (AmbientOcclusion.PrecomputedElement[])this.elementCache.get(getKey(x, y, z));
      if (elements == null) {
         return 0.0F;
      }

      for (AmbientOcclusion.PrecomputedElement p : elements) {
         float localX = x - p.originX;
         float localY = y - p.originY;
         float localZ = z - p.originZ;
         float transformedX = p.m00 * localX + (p.m01 * localY + p.m02 * localZ) + p.originX;
         if (transformedX > p.minX && transformedX < p.maxX) {
            float transformedY = p.m10 * localX + (p.m11 * localY + p.m12 * localZ) + p.originY;
            if (transformedY > p.minY && transformedY < p.maxY) {
               float transformedZ = p.m20 * localX + (p.m21 * localY + p.m22 * localZ) + p.originZ;
               if (transformedZ > p.minZ && transformedZ < p.maxZ) {
                  return p.opacity;
               }
            }
         }
      }

      return 0.0F;
   }

   AmbientOcclusion.Sampler createSampler(Vector3f normal) {
      this.prepare();
      List<Vector3f> offsets = new ArrayList<>();

      for (Vector3f offset : kernel) {
         float dot = normal.x * offset.x + normal.y * offset.y + normal.z * offset.z;
         if (!(dot <= 0.0F)) {
            offsets.add(offset);
         }
      }

      return new AmbientOcclusion.Sampler(offsets.toArray(new Vector3f[0]));
   }

   static {
      int radius = 4;

      for (float x = -radius; x <= radius; x++) {
         for (float y = -radius; y <= radius; y++) {
            for (float z = -radius; z <= radius; z++) {
               float distance = x * x + y * y + z * z;
               if (distance > 0.0F && distance <= radius * radius) {
                  kernel.add(new Vector3f(x, y, z));
               }
            }
         }
      }
   }

   private static final class PrecomputedElement {
      private final float originX;
      private final float originY;
      private final float originZ;
      private final float m00;
      private final float m01;
      private final float m02;
      private final float m10;
      private final float m11;
      private final float m12;
      private final float m20;
      private final float m21;
      private final float m22;
      private final float minX;
      private final float minY;
      private final float minZ;
      private final float maxX;
      private final float maxY;
      private final float maxZ;
      private final float opacity;

      private PrecomputedElement(FurnitureData.Element element, Quaternionf rotation, Vector3f origin, float opacity) {
         this.originX = origin.x;
         this.originY = origin.y;
         this.originZ = origin.z;
         float xx = rotation.x * rotation.x;
         float yy = rotation.y * rotation.y;
         float zz = rotation.z * rotation.z;
         float ww = rotation.w * rotation.w;
         float xy = rotation.x * rotation.y;
         float xz = rotation.x * rotation.z;
         float yz = rotation.y * rotation.z;
         float xw = rotation.x * rotation.w;
         float zw = rotation.z * rotation.w;
         float yw = rotation.y * rotation.w;
         float k = 1.0F / (xx + yy + zz + ww);
         this.m00 = (xx - yy - zz + ww) * k;
         this.m01 = 2.0F * (xy - zw) * k;
         this.m02 = 2.0F * (xz + yw) * k;
         this.m10 = 2.0F * (xy + zw) * k;
         this.m11 = (yy - xx - zz + ww) * k;
         this.m12 = 2.0F * (yz - xw) * k;
         this.m20 = 2.0F * (xz - yw) * k;
         this.m21 = 2.0F * (yz + xw) * k;
         this.m22 = (zz - xx - yy + ww) * k;
         this.minX = element.from.x + 1.0E-4F;
         this.minY = element.from.y + 1.0E-4F;
         this.minZ = element.from.z + 1.0E-4F;
         this.maxX = element.to.x - 1.0E-4F;
         this.maxY = element.to.y - 1.0E-4F;
         this.maxZ = element.to.z - 1.0E-4F;
         this.opacity = opacity;
      }
   }

   final class Sampler {
      private final Vector3f[] offsets;

      private Sampler(Vector3f[] offsets) {
         this.offsets = offsets;
      }

      float sample(Vector3f pos) {
         float value = 0.0F;

         for (Vector3f offset : this.offsets) {
            value += AmbientOcclusion.this.is(pos.x + offset.x, pos.y + offset.y, pos.z + offset.z);
         }

         return value / this.offsets.length;
      }
   }
}

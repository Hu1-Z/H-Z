package org.admany.taczt.platform.forge.client.gpu;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.FunctionalBedrockPart;
import com.tacz.guns.client.model.bedrock.BedrockCube;
import com.tacz.guns.client.model.bedrock.BedrockCubeBox;
import com.tacz.guns.client.model.bedrock.BedrockCubePerFace;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;

public final class GunMesh {
   public final List<BedrockPart> parts = new ArrayList<>();
   public final IdentityHashMap<BedrockPart, Integer> bones = new IdentityHashMap<>();
   private final List<Object[]> cubes = new ArrayList<>();
   private final List<Object[]> children = new ArrayList<>();
   private final List<Object> callbacks = new ArrayList<>();
   private final Object[] roots;
   public final byte[] vertices;
   public final int vertexCount;
   public final int[] paletteSlots;
   public final int paletteBones;

   public GunMesh(List<BedrockPart> roots) {
      this.roots = roots.toArray();

      for (BedrockPart part : roots) {
         this.visit(part);
      }

      this.paletteSlots = new int[this.parts.size()];
      Arrays.fill(this.paletteSlots, -1);
      int slots = 0;

      for (int bone = 0; bone < this.parts.size(); bone++) {
         if (!this.parts.get(bone).cubes.isEmpty()) {
            this.paletteSlots[bone] = slots++;
         }
      }

      this.paletteBones = slots;
      ArrayList<float[]> data = new ArrayList<>();
      PoseStack identity = new PoseStack();

      for (int bone = 0; bone < this.parts.size(); bone++) {
         GunMesh.Collector collector = new GunMesh.Collector(data, this.paletteSlots[bone]);
         ObjectListIterator v = this.parts.get(bone).cubes.iterator();

         while (v.hasNext()) {
            BedrockCube cube = (BedrockCube)v.next();
            cube.compile(identity.m_85850_(), collector, 0, 0, 1.0F, 1.0F, 1.0F, 1.0F);
         }
      }

      if (!data.isEmpty() && data.size() % 4 == 0 && data.size() <= 262144) {
         this.vertexCount = data.size();
         ByteBuffer buffer = ByteBuffer.allocate(this.vertexCount * 36).order(ByteOrder.nativeOrder());

         for (float[] v : data) {
            for (int i = 0; i < 8; i++) {
               buffer.putFloat(v[i]);
            }

            buffer.putInt((int)v[8]);
         }

         this.vertices = buffer.array();
      } else {
         throw new IllegalArgumentException("Unsupported mesh size");
      }
   }

   private void visit(BedrockPart part) {
      if (this.bones.containsKey(part) || this.parts.size() >= 1024) {
         throw new IllegalArgumentException("Repeated or excessive bones");
      } else if (part.getClass() != BedrockPart.class && part.getClass() != FunctionalBedrockPart.class) {
         throw new IllegalArgumentException("Custom part");
      } else if (part instanceof FunctionalBedrockPart functional
         && functional.functionalRenderer != null
         && !functional.functionalRenderer.getClass().getName().startsWith("com.tacz.guns.client.model.BedrockGunModel")) {
         throw new IllegalArgumentException("Custom callback");
      } else {
         ObjectListIterator var4 = part.cubes.iterator();

         while (var4.hasNext()) {
            BedrockCube cube = (BedrockCube)var4.next();
            if (cube.getClass() != BedrockCubeBox.class && cube.getClass() != BedrockCubePerFace.class) {
               throw new IllegalArgumentException("Custom cube");
            }
         }

         this.bones.put(part, this.parts.size());
         this.parts.add(part);
         this.callbacks.add(part instanceof FunctionalBedrockPart functional ? functional.functionalRenderer : null);
         this.cubes.add(part.cubes.toArray());
         this.children.add(part.children.toArray());
         var4 = part.children.iterator();

         while (var4.hasNext()) {
            BedrockPart child = (BedrockPart)var4.next();
            this.visit(child);
         }
      }
   }

   public boolean matches() {
      for (int i = 0; i < this.parts.size(); i++) {
         if (!this.matchesPart(i)) {
            return false;
         }
      }

      return true;
   }

   public boolean matchesRoots(List<BedrockPart> current) {
      return same(current, this.roots);
   }

   public boolean matchesPart(int bone) {
      BedrockPart part = this.parts.get(bone);
      return same(part.cubes, this.cubes.get(bone))
         && same(part.children, this.children.get(bone))
         && !(part instanceof FunctionalBedrockPart functional && functional.functionalRenderer != this.callbacks.get(bone));
   }

   private static boolean same(List<?> list, Object[] old) {
      if (list.size() != old.length) {
         return false;
      }

      for (int i = 0; i < old.length; i++) {
         if (list.get(i) != old[i]) {
            return false;
         }
      }

      return true;
   }

   public static final class Collector implements VertexConsumer {
      private final List<float[]> output;
      private final int bone;

      Collector(List<float[]> output, int bone) {
         this.output = output;
         this.bone = bone;
      }

      public void m_5954_(float x, float y, float z, float r, float g, float b, float a, float u, float v, int overlay, int light, float nx, float ny, float nz) {
         this.output.add(new float[]{x, y, z, u, v, nx, ny, nz, this.bone});
      }

      public VertexConsumer m_5483_(double x, double y, double z) {
         throw new UnsupportedOperationException();
      }

      public VertexConsumer m_6122_(int r, int g, int b, int a) {
         throw new UnsupportedOperationException();
      }

      public VertexConsumer m_7421_(float u, float v) {
         throw new UnsupportedOperationException();
      }

      public VertexConsumer m_7122_(int u, int v) {
         throw new UnsupportedOperationException();
      }

      public VertexConsumer m_7120_(int u, int v) {
         throw new UnsupportedOperationException();
      }

      public VertexConsumer m_5601_(float x, float y, float z) {
         throw new UnsupportedOperationException();
      }

      public void m_5752_() {
         throw new UnsupportedOperationException();
      }

      public void m_7404_(int r, int g, int b, int a) {
         throw new UnsupportedOperationException();
      }

      public void m_141991_() {
      }
   }
}

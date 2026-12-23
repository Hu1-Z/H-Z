package fr.madu59.fwa.rendering;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.Arrays;
import net.minecraft.client.renderer.block.model.BakedQuad;

public class QuadBatch {
   private Pose[] poses;
   private BakedQuad[] bakedQuads;
   private int[] lights;
   private int[] colors;
   private AnimationBlockData[] blockData;
   private int size;

   public QuadBatch() {
      this(32);
   }

   public QuadBatch(int capacity) {
      capacity = Math.max(1, capacity);
      this.poses = new Pose[capacity];
      this.bakedQuads = new BakedQuad[capacity];
      this.lights = new int[capacity];
      this.colors = new int[capacity];
      this.blockData = new AnimationBlockData[capacity];
      this.size = 0;
   }

   public void add(Pose pose, BakedQuad bakedQuad, int light, int color, AnimationBlockData data) {
      this.ensureCapacity(this.size + 1);
      this.poses[this.size] = pose;
      this.bakedQuads[this.size] = bakedQuad;
      this.lights[this.size] = light;
      this.colors[this.size] = color;
      this.blockData[this.size] = data;
      this.size++;
   }

   public int size() {
      return this.size;
   }

   public Pose pose(int index) {
      return this.poses[index];
   }

   public BakedQuad bakedQuad(int index) {
      return this.bakedQuads[index];
   }

   public int light(int index) {
      return this.lights[index];
   }

   public int color(int index) {
      return this.colors[index];
   }

   public AnimationBlockData blockData(int index) {
      return this.blockData[index];
   }

   private void ensureCapacity(int requiredCapacity) {
      if (requiredCapacity > this.poses.length) {
         this.poses = Arrays.copyOf(this.poses, this.size << 1);
         this.bakedQuads = Arrays.copyOf(this.bakedQuads, this.size << 1);
         this.lights = Arrays.copyOf(this.lights, this.size << 1);
         this.colors = Arrays.copyOf(this.colors, this.size << 1);
         this.blockData = Arrays.copyOf(this.blockData, this.size << 1);
      }
   }

   public void clear() {
      Arrays.fill(this.poses, 0, this.size, null);
      Arrays.fill(this.bakedQuads, 0, this.size, null);
      Arrays.fill(this.blockData, 0, this.size, null);
      this.size = 0;
   }
}

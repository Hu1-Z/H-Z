package com.github.razorplay01.sway.api.behavior.context;

import com.github.razorplay01.sway.client.SwayData;

public class ForceAccumulator {
   private float nx = 0.0F;
   private float nz = 0.0F;
   private float intensity = 0.0F;
   private boolean anyContribution = false;
   private float scaleMultiplier = 1.0F;

   public void contribute(float dirX, float dirZ, float intensity, ForceAccumulator.CombineStrategy strategy) {
      if (!(intensity <= 0.001F)) {
         float len = (float)Math.sqrt(dirX * dirX + dirZ * dirZ);
         if (!(len < 0.001F)) {
            float nDirX = dirX / len;
            float nDirZ = dirZ / len;
            switch (strategy) {
               case ADD:
                  float combinedIntensity = this.intensity + intensity;
                  if (combinedIntensity > 0.001F) {
                     float ratio = this.intensity / combinedIntensity;
                     this.nx = this.nx * ratio + nDirX * (1.0F - ratio);
                     this.nz = this.nz * ratio + nDirZ * (1.0F - ratio);
                     float newLen = (float)Math.sqrt(this.nx * this.nx + this.nz * this.nz);
                     if (newLen > 0.001F) {
                        this.nx /= newLen;
                        this.nz /= newLen;
                     }

                     this.intensity = combinedIntensity;
                  }
                  break;
               case VECTOR_SUM:
                  float vx = this.nx * this.intensity + nDirX * intensity;
                  float vz = this.nz * this.intensity + nDirZ * intensity;
                  float vLen = (float)Math.sqrt(vx * vx + vz * vz);
                  if (vLen > 0.001F) {
                     this.nx = vx / vLen;
                     this.nz = vz / vLen;
                     this.intensity = vLen;
                  }
                  break;
               case MAX:
                  if (intensity > this.intensity) {
                     this.nx = nDirX;
                     this.nz = nDirZ;
                     this.intensity = intensity;
                  }
                  break;
               case REPLACE:
                  this.nx = nDirX;
                  this.nz = nDirZ;
                  this.intensity = intensity;
            }

            this.anyContribution = true;
         }
      }
   }

   public void multiplyScale(float factor) {
      this.scaleMultiplier *= factor;
   }

   public boolean hasAnyContribution() {
      return this.anyContribution;
   }

   public float getNx() {
      return this.nx;
   }

   public float getNz() {
      return this.nz;
   }

   public float getIntensity() {
      return this.intensity * this.scaleMultiplier;
   }

   public SwayData toSwayData() {
      return new SwayData(this.nx, this.nz, this.getIntensity());
   }

   public void updateSwayData(SwayData existing) {
      existing.update(this.nx, this.nz, this.getIntensity());
   }

   public void reset() {
      this.nx = 0.0F;
      this.nz = 0.0F;
      this.intensity = 0.0F;
      this.anyContribution = false;
      this.scaleMultiplier = 1.0F;
   }

   public enum CombineStrategy {
      ADD,
      VECTOR_SUM,
      MAX,
      REPLACE;
   }
}

package com.mortennobel.imagescaling;

import java.awt.image.BufferedImage;

public class ThumbnailRescaleOp extends AdvancedResizeOp {
   private ThumbnailRescaleOp.Sampling sampling = ThumbnailRescaleOp.Sampling.S_8ROCKS;

   public ThumbnailRescaleOp(int destWidth, int destHeight) {
      this(DimensionConstrain.createAbsolutionDimension(destWidth, destHeight));
   }

   public ThumbnailRescaleOp(DimensionConstrain dimensionConstrain) {
      super(dimensionConstrain);
   }

   @Override
   protected BufferedImage doFilter(BufferedImage src, BufferedImage dest, int dstWidth, int dstHeight) {
      int numberOfChannels = ImageUtils.nrChannels(src);
      BufferedImage out;
      if (dest != null && dstWidth == dest.getWidth() && dstHeight == dest.getHeight()) {
         out = dest;
      } else {
         out = new BufferedImage(dstWidth, dstHeight, numberOfChannels == 4 ? 2 : 1);
      }

      float scaleX = (float)src.getWidth() / dstWidth;
      float scaleY = (float)src.getHeight() / dstHeight;
      float[][] scaledSampling = new float[this.sampling.points.length][2];

      for (int i = 0; i < this.sampling.points.length; i++) {
         float[] point = this.sampling.points[i];
         float ROUNDING_ERROR_MARGIN = 1.0E-4F;
         scaledSampling[i][0] = point[0] * scaleX + 1.0E-4F;
         scaledSampling[i][1] = point[1] * scaleY + 1.0E-4F;
      }

      int maxSrcX = src.getWidth() - 1;
      int maxSrcY = src.getHeight() - 1;
      float srcY = 0.0F;

      for (int dstY = 0; dstY < dstHeight; srcY += scaleY) {
         float srcX = 0.0F;

         for (int dstX = 0; dstX < dstWidth; srcX += scaleX) {
            int r = 0;
            int g = 0;
            int b = 0;
            int a = 0;

            for (float[] point : scaledSampling) {
               int x = (int)(srcX + point[0]);
               int y = (int)(srcY + point[1]);
               x = Math.max(0, Math.min(x, maxSrcX));
               y = Math.max(0, Math.min(y, maxSrcY));
               int rgb = src.getRGB(x, y);
               b += rgb & 0xFF;
               rgb >>>= 8;
               g += rgb & 0xFF;
               rgb >>>= 8;
               r += rgb & 0xFF;
               rgb >>>= 8;
               a += rgb & 0xFF;
            }

            r >>= this.sampling.rightshift;
            g >>= this.sampling.rightshift;
            b >>= this.sampling.rightshift;
            a >>= this.sampling.rightshift;
            int rgb = (a << 24) + (r << 16) + (g << 8) + b;
            out.setRGB(dstX, dstY, rgb);
            dstX++;
         }

         dstY++;
      }

      return out;
   }

   public void setSampling(ThumbnailRescaleOp.Sampling sampling) {
      this.sampling = sampling;
   }

   public enum Sampling {
      S_1SAMPLE(new float[][]{{0.5F, 0.5F}}),
      S_2X2_RGSS(new float[][]{{0.6F, 0.2F}, {0.2F, 0.4F}, {0.8F, 0.6F}, {0.4F, 0.8F}}),
      S_8ROCKS(
         new float[][]{
            {0.0F, 0.33333334F},
            {0.33333334F, 0.16666667F},
            {0.6666667F, 0.0F},
            {0.8333333F, 0.33333334F},
            {1.0F, 0.6666667F},
            {0.6666667F, 0.8333333F},
            {0.33333334F, 1.0F},
            {0.16666667F, 0.6666667F}
         }
      );

      final float[][] points;
      final int rightshift;

      Sampling(float[][] points) {
         this.points = points;
         this.rightshift = Integer.numberOfTrailingZeros(points.length);
      }
   }
}

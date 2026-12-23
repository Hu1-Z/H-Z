package com.mortennobel.imagescaling;

import java.awt.Dimension;

public class DimensionConstrain {
   protected DimensionConstrain() {
   }

   public Dimension getDimension(Dimension dimension) {
      return dimension;
   }

   public static DimensionConstrain createAbsolutionDimension(int width, int height) {
      assert width > 0 && height > 0 : "Dimension must be a positive integer";
      return new DimensionConstrain() {
         @Override
         public Dimension getDimension(Dimension dimension) {
            return new Dimension(width, height);
         }
      };
   }

   public static DimensionConstrain createRelativeDimension(float fraction) {
      return createRelativeDimension(fraction, fraction);
   }

   public static DimensionConstrain createRelativeDimension(float fractionWidth, float fractionHeight) {
      assert fractionHeight > 0.0F && fractionWidth > 0.0F : "Fractions must be larger than 0.0";
      return new DimensionConstrain() {
         @Override
         public Dimension getDimension(Dimension dimension) {
            int width = Math.max(1, Math.round(fractionWidth * dimension.width));
            int height = Math.max(1, Math.round(fractionHeight * dimension.height));
            return new Dimension(width, height);
         }
      };
   }

   public static DimensionConstrain createMaxDimension(int width, int height) {
      return createMaxDimension(width, height, false);
   }

   public static DimensionConstrain createMaxDimension(int width, int height, boolean neverEnlargeImage) {
      assert width > 0 && height > 0 : "Dimension must be larger that 0";
      final double scaleFactor = (double)width / height;
      return new DimensionConstrain() {
         @Override
         public Dimension getDimension(Dimension dimension) {
            double srcScaleFactor = (double)dimension.width / dimension.height;
            double scale;
            if (srcScaleFactor > scaleFactor) {
               scale = (double)width / dimension.width;
            } else {
               scale = (double)height / dimension.height;
            }

            if (neverEnlargeImage) {
               scale = Math.min(scale, 1.0);
            }

            int dstWidth = (int)Math.round(dimension.width * scale);
            int dstHeight = (int)Math.round(dimension.height * scale);
            return new Dimension(dstWidth, dstHeight);
         }
      };
   }

   public static DimensionConstrain createMaxDimensionNoOrientation(int length1, int length2) {
      return createMaxDimensionNoOrientation(length1, length2, false);
   }

   public static DimensionConstrain createMaxDimensionNoOrientation(int length1, int length2, boolean neverEnlargeImage) {
      assert length1 > 0 && length2 > 0 : "Dimension must be larger that 0";
      final double scaleFactor = (double)length1 / length2;
      return new DimensionConstrain() {
         @Override
         public Dimension getDimension(Dimension dimension) {
            double srcScaleFactor = (double)dimension.width / dimension.height;
            int width;
            int height;
            if (srcScaleFactor > scaleFactor) {
               width = length1;
               height = length2;
            } else {
               width = length2;
               height = length1;
            }

            double scaleFactorx = (double)width / height;
            double scale;
            if (srcScaleFactor > scaleFactorx) {
               scale = (double)width / dimension.width;
            } else {
               scale = (double)height / dimension.height;
            }

            if (neverEnlargeImage) {
               scale = Math.min(scale, 1.0);
            }

            int dstWidth = (int)Math.round(dimension.width * scale);
            int dstHeight = (int)Math.round(dimension.height * scale);
            return new Dimension(dstWidth, dstHeight);
         }
      };
   }
}

package com.mortennobel.imagescaling.experimental;

import com.mortennobel.imagescaling.AdvancedResizeOp;
import com.mortennobel.imagescaling.DimensionConstrain;
import com.mortennobel.imagescaling.ImageUtils;
import com.mortennobel.imagescaling.ResampleFilter;
import com.mortennobel.imagescaling.ResampleFilters;
import java.awt.image.BufferedImage;
import java.util.BitSet;

public class ResampleOpSingleThread extends AdvancedResizeOp {
   private final int MAX_CHANNEL_VALUE = 255;
   private int nrChannels;
   private int srcWidth;
   private int srcHeight;
   private int dstWidth;
   private int dstHeight;
   private ResampleOpSingleThread.SubSamplingData horizontalSubsamplingData;
   private ResampleOpSingleThread.SubSamplingData verticalSubsamplingData;
   private int processedItems;
   private int totalItems;
   private ResampleFilter filter = ResampleFilters.getLanczos3Filter();

   public ResampleOpSingleThread(int destWidth, int destHeight) {
      super(DimensionConstrain.createAbsolutionDimension(destWidth, destHeight));
   }

   public ResampleOpSingleThread(DimensionConstrain dimensionConstrain) {
      super(dimensionConstrain);
   }

   public ResampleFilter getFilter() {
      return this.filter;
   }

   public void setFilter(ResampleFilter filter) {
      this.filter = filter;
   }

   @Override
   public BufferedImage doFilter(BufferedImage srcImg, BufferedImage dest, int dstWidth, int dstHeight) {
      this.dstWidth = dstWidth;
      this.dstHeight = dstHeight;
      if (srcImg.getType() == 12 || srcImg.getType() == 13 || srcImg.getType() == 0) {
         srcImg = ImageUtils.convert(srcImg, srcImg.getColorModel().hasAlpha() ? 6 : 5);
      }

      this.nrChannels = ImageUtils.nrChannels(srcImg);
      assert this.nrChannels > 0;
      this.srcWidth = srcImg.getWidth();
      this.srcHeight = srcImg.getHeight();
      this.processedItems = 0;
      this.totalItems = this.srcHeight;
      this.horizontalSubsamplingData = this.createSubSampling(this.srcWidth, dstWidth);
      this.verticalSubsamplingData = this.createSubSampling(this.srcHeight, dstHeight);
      int bufferHeight = (int)Math.ceil(this.verticalSubsamplingData.width) * 2;
      byte[][] workPixels = new byte[this.srcHeight][];

      for (int i = 0; i < bufferHeight && i < this.srcHeight; i++) {
         workPixels[i] = new byte[dstWidth * this.nrChannels];
      }

      for (int i = bufferHeight; i < workPixels.length; i++) {
         workPixels[i] = workPixels[i % bufferHeight];
      }

      byte[][] workPixelsCopy = workPixels;
      BufferedImage out;
      if (dest != null && dstWidth == dest.getWidth() && dstHeight == dest.getHeight()) {
         out = dest;
      } else {
         out = new BufferedImage(dstWidth, dstHeight, this.getResultBufferedImageType(srcImg));
      }

      this.scale(srcImg, workPixelsCopy, out);
      return out;
   }

   private ResampleOpSingleThread.SubSamplingData createSubSampling(int srcSize, int dstSize) {
      float scale = (float)dstSize / srcSize;
      int[] arrN = new int[dstSize];
      float fwidth = this.filter.getSamplingRadius();
      int numContributors;
      float[] arrWeight;
      int[] arrPixel;
      float width;
      if (scale < 1.0F) {
         width = fwidth / scale;
         numContributors = (int)(width * 2.0F + 2.0F);
         arrWeight = new float[dstSize * numContributors];
         arrPixel = new int[dstSize * numContributors];
         float fNormFac = (float)(1.0 / (Math.ceil(width) / fwidth));

         for (int i = 0; i < dstSize; i++) {
            int subindex = i * numContributors;
            float center = i / scale;
            int left = (int)Math.floor(center - width);
            int right = (int)Math.ceil(center + width);
            assert right - left <= numContributors;

            for (int j = left; j <= right; j++) {
               float weight = this.filter.apply((center - j) * fNormFac);
               if (weight != 0.0F) {
                  int n;
                  if (j < 0) {
                     n = -j;
                  } else if (j >= srcSize) {
                     n = srcSize - j + srcSize - 1;
                  } else {
                     n = j;
                  }

                  int k = arrN[i];
                  arrN[i]++;
                  if (n < 0 || n >= srcSize) {
                     weight = 0.0F;
                  }

                  arrPixel[subindex + k] = n;
                  arrWeight[subindex + k] = weight;
               }
            }

            int max = arrN[i];
            float tot = 0.0F;

            for (int k = 0; k < max; k++) {
               tot += arrWeight[subindex + k];
            }

            if (tot != 0.0F) {
               for (int k = 0; k < max; k++) {
                  arrWeight[subindex + k] = arrWeight[subindex + k] / tot;
               }
            }
         }
      } else {
         width = fwidth;
         numContributors = (int)(fwidth * 2.0F + 1.0F);
         arrWeight = new float[dstSize * numContributors];
         arrPixel = new int[dstSize * numContributors];

         for (int i = 0; i < dstSize; i++) {
            int subindex = i * numContributors;
            float center = i / scale;
            int left = (int)Math.floor(center - fwidth);
            int right = (int)Math.ceil(center + fwidth);

            for (int j = left; j <= right; j++) {
               float weight = this.filter.apply(center - j);
               if (weight != 0.0F) {
                  int n;
                  if (j < 0) {
                     n = -j;
                  } else if (j >= srcSize) {
                     n = srcSize - j + srcSize - 1;
                  } else {
                     n = j;
                  }

                  int k = arrN[i];
                  arrN[i]++;
                  if (n < 0 || n >= srcSize) {
                     weight = 0.0F;
                  }

                  arrPixel[subindex + k] = n;
                  arrWeight[subindex + k] = weight;
               }
            }

            int max = arrN[i];
            float tot = 0.0F;

            for (int k = 0; k < max; k++) {
               tot += arrWeight[subindex + k];
            }

            assert tot != 0.0F : "should never happen except bug in filter";
            if (tot != 0.0F) {
               for (int k = 0; k < max; k++) {
                  arrWeight[subindex + k] = arrWeight[subindex + k] / tot;
               }
            }
         }
      }

      return new ResampleOpSingleThread.SubSamplingData(arrN, arrPixel, arrWeight, numContributors, width);
   }

   private void scale(BufferedImage srcImg, byte[][] workPixels, BufferedImage outImage) {
      int[] tempPixels = new int[this.srcWidth];
      byte[] srcPixels = new byte[this.srcWidth * this.nrChannels];
      byte[] dstPixels = new byte[this.dstWidth * this.nrChannels];
      BitSet isRowInitialized = new BitSet(this.srcHeight);

      for (int dstY = this.dstHeight - 1; dstY >= 0; dstY--) {
         int yTimesNumContributors = dstY * this.verticalSubsamplingData.numContributors;
         int max = this.verticalSubsamplingData.arrN[dstY];
         int index = yTimesNumContributors;

         for (int j = max - 1; j >= 0; j--) {
            int valueLocation = this.verticalSubsamplingData.arrPixel[index];
            index++;
            if (!isRowInitialized.get(valueLocation)) {
               isRowInitialized.set(valueLocation);
               ImageUtils.getPixelsBGR(srcImg, valueLocation, this.srcWidth, srcPixels, tempPixels);

               for (int channel = this.nrChannels - 1; channel >= 0; channel--) {
                  this.getSamplesHorizontal(srcPixels, channel, tempPixels);

                  for (int i = this.dstWidth - 1; i >= 0; i--) {
                     int sampleLocation = i * this.nrChannels;
                     int horizontalMax = this.horizontalSubsamplingData.arrN[i];
                     float sample = 0.0F;
                     int horizontalIndex = i * this.horizontalSubsamplingData.numContributors;

                     for (int jj = horizontalMax - 1; jj >= 0; jj--) {
                        sample += tempPixels[this.horizontalSubsamplingData.arrPixel[horizontalIndex]]
                           * this.horizontalSubsamplingData.arrWeight[horizontalIndex];
                        horizontalIndex++;
                     }

                     this.putSample(workPixels[valueLocation], channel, (int)sample, sampleLocation);
                  }
               }
            }
         }

         for (int x = 0; x < this.dstWidth; x++) {
            int xLocation = x * this.nrChannels;
            int sampleLocation = x * this.nrChannels;

            for (int channel = this.nrChannels - 1; channel >= 0; channel--) {
               float sample = 0.0F;
               int indexx = yTimesNumContributors;

               for (int j = max - 1; j >= 0; j--) {
                  int valueLocation = this.verticalSubsamplingData.arrPixel[indexx];
                  sample += (workPixels[valueLocation][xLocation + channel] & 0xFF) * this.verticalSubsamplingData.arrWeight[indexx];
                  indexx++;
               }

               this.putSample(dstPixels, channel, sample, sampleLocation);
            }
         }

         ImageUtils.setBGRPixels(dstPixels, outImage, 0, dstY, this.dstWidth, 1);
         this.setProgress(this.processedItems++, this.totalItems);
      }
   }

   private void putSample(byte[] image, int channel, float sample, int location) {
      int result = (int)sample;
      if (sample < 0.0F) {
         result = 0;
      } else if (result > 255) {
         result = 255;
      }

      image[location + channel] = (byte)result;
   }

   private void getSamplesHorizontal(byte[] src, int channel, int[] dest) {
      int xDest = 0;

      for (int x = channel; x < src.length; xDest++) {
         dest[xDest] = src[x] & 255;
         x += this.nrChannels;
      }
   }

   private void setProgress(int zeroBasedIndex, int totalItems) {
      this.fireProgressChanged((float)zeroBasedIndex / totalItems);
   }

   protected int getResultBufferedImageType(BufferedImage srcImg) {
      return this.nrChannels == 3 ? 5 : (this.nrChannels == 4 ? 6 : (srcImg.getSampleModel().getDataType() == 1 ? 11 : 10));
   }

   private class SubSamplingData {
      private final int[] arrN;
      private final int[] arrPixel;
      private final float[] arrWeight;
      private final int numContributors;
      private final float width;

      private SubSamplingData(int[] arrN, int[] arrPixel, float[] arrWeight, int numContributors, float width) {
         this.arrN = arrN;
         this.arrPixel = arrPixel;
         this.arrWeight = arrWeight;
         this.numContributors = numContributors;
         this.width = width;
      }
   }
}

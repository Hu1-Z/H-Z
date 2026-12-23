package com.mortennobel.imagescaling;

import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;

public class ResampleOp extends AdvancedResizeOp {
   private final int MAX_CHANNEL_VALUE = 255;
   private int nrChannels;
   private int srcWidth;
   private int srcHeight;
   private int dstWidth;
   private int dstHeight;
   private ResampleOp.SubSamplingData horizontalSubsamplingData;
   private ResampleOp.SubSamplingData verticalSubsamplingData;
   private int processedItems;
   private float totalItems;
   private int numberOfThreads = Runtime.getRuntime().availableProcessors();
   private AtomicInteger multipleInvocationLock = new AtomicInteger();
   private ResampleFilter filter = ResampleFilters.getLanczos3Filter();

   public ResampleOp(int destWidth, int destHeight) {
      this(DimensionConstrain.createAbsolutionDimension(destWidth, destHeight));
   }

   public ResampleOp(DimensionConstrain dimensionConstrain) {
      super(dimensionConstrain);
   }

   public ResampleFilter getFilter() {
      return this.filter;
   }

   public void setFilter(ResampleFilter filter) {
      this.filter = filter;
   }

   public int getNumberOfThreads() {
      return this.numberOfThreads;
   }

   public void setNumberOfThreads(int numberOfThreads) {
      this.numberOfThreads = numberOfThreads;
   }

   @Override
   public BufferedImage doFilter(BufferedImage srcImg, BufferedImage dest, int dstWidth, int dstHeight) {
      this.dstWidth = dstWidth;
      this.dstHeight = dstHeight;
      if (dstWidth >= 3 && dstHeight >= 3) {
         assert this.multipleInvocationLock.incrementAndGet() == 1 : "Multiple concurrent invocations detected";
         if (srcImg.getType() == 12 || srcImg.getType() == 13 || srcImg.getType() == 0) {
            srcImg = ImageUtils.convert(srcImg, srcImg.getColorModel().hasAlpha() ? 6 : 5);
         }

         this.nrChannels = ImageUtils.nrChannels(srcImg);
         assert this.nrChannels > 0;
         this.srcWidth = srcImg.getWidth();
         this.srcHeight = srcImg.getHeight();
         byte[][] workPixels = new byte[this.srcHeight][dstWidth * this.nrChannels];
         this.processedItems = 0;
         this.totalItems = this.srcHeight + dstWidth;
         this.horizontalSubsamplingData = createSubSampling(this.filter, this.srcWidth, dstWidth);
         this.verticalSubsamplingData = createSubSampling(this.filter, this.srcHeight, dstHeight);
         final BufferedImage scrImgCopy = srcImg;
         final byte[][] workPixelsCopy = workPixels;
         Thread[] threads = new Thread[this.numberOfThreads - 1];

         for (int i = 1; i < this.numberOfThreads; i++) {
            final int finalI = i;
            threads[i - 1] = new Thread(new Runnable() {
               @Override
               public void run() {
                  ResampleOp.this.horizontallyFromSrcToWork(scrImgCopy, workPixelsCopy, finalI, ResampleOp.this.numberOfThreads);
               }
            });
            threads[i - 1].start();
         }

         this.horizontallyFromSrcToWork(scrImgCopy, workPixelsCopy, 0, this.numberOfThreads);
         this.waitForAllThreads(threads);
         byte[] outPixels = new byte[dstWidth * dstHeight * this.nrChannels];
         final byte[] outPixelsCopy = outPixels;

         for (int i = 1; i < this.numberOfThreads; i++) {
            final int finalI = i;
            threads[i - 1] = new Thread(new Runnable() {
               @Override
               public void run() {
                  ResampleOp.this.verticalFromWorkToDst(workPixelsCopy, outPixelsCopy, finalI, ResampleOp.this.numberOfThreads);
               }
            });
            threads[i - 1].start();
         }

         this.verticalFromWorkToDst(workPixelsCopy, outPixelsCopy, 0, this.numberOfThreads);
         this.waitForAllThreads(threads);
         workPixels = (byte[][])null;
         BufferedImage out;
         if (dest != null && dstWidth == dest.getWidth() && dstHeight == dest.getHeight()) {
            out = dest;
            int nrDestChannels = ImageUtils.nrChannels(dest);
            if (nrDestChannels != this.nrChannels) {
               String errorMgs = String.format(
                  "Destination image must be compatible width source image. Source image had %d channels destination image had %d channels",
                  this.nrChannels,
                  nrDestChannels
               );
               throw new RuntimeException(errorMgs);
            }
         } else {
            out = new BufferedImage(dstWidth, dstHeight, this.getResultBufferedImageType(srcImg));
         }

         ImageUtils.setBGRPixels(outPixels, out, 0, 0, dstWidth, dstHeight);
         assert this.multipleInvocationLock.decrementAndGet() == 0 : "Multiple concurrent invocations detected";
         return out;
      } else {
         throw new RuntimeException("Error doing rescale. Target size was " + dstWidth + "x" + dstHeight + " but must be at least 3x3.");
      }
   }

   private void waitForAllThreads(Thread[] threads) {
      try {
         for (Thread t : threads) {
            t.join(Long.MAX_VALUE);
         }
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         throw new RuntimeException(e);
      }
   }

   static ResampleOp.SubSamplingData createSubSampling(ResampleFilter filter, int srcSize, int dstSize) {
      float scale = (float)dstSize / srcSize;
      int[] arrN = new int[dstSize];
      float fwidth = filter.getSamplingRadius();
      float centerOffset = 0.5F / scale;
      int numContributors;
      float[] arrWeight;
      int[] arrPixel;
      if (scale < 1.0F) {
         float width = fwidth / scale;
         numContributors = (int)(width * 2.0F + 2.0F);
         arrWeight = new float[dstSize * numContributors];
         arrPixel = new int[dstSize * numContributors];
         float fNormFac = (float)(1.0 / (Math.ceil(width) / fwidth));

         for (int i = 0; i < dstSize; i++) {
            int subindex = i * numContributors;
            float center = i / scale + centerOffset;
            int left = (int)Math.floor(center - width);
            int right = (int)Math.ceil(center + width);

            for (int j = left; j <= right; j++) {
               float weight = filter.apply((center - j) * fNormFac);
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
         numContributors = (int)(fwidth * 2.0F + 1.0F);
         arrWeight = new float[dstSize * numContributors];
         arrPixel = new int[dstSize * numContributors];

         for (int i = 0; i < dstSize; i++) {
            int subindex = i * numContributors;
            float center = i / scale + centerOffset;
            int left = (int)Math.floor(center - fwidth);
            int right = (int)Math.ceil(center + fwidth);

            for (int j = left; j <= right; j++) {
               float weight = filter.apply(center - j);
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

      return new ResampleOp.SubSamplingData(arrN, arrPixel, arrWeight, numContributors);
   }

   private void verticalFromWorkToDst(byte[][] workPixels, byte[] outPixels, int start, int delta) {
      if (this.nrChannels == 1) {
         this.verticalFromWorkToDstGray(workPixels, outPixels, start, this.numberOfThreads);
      } else {
         boolean useChannel3 = this.nrChannels > 3;
         int x = start;

         while (x < this.dstWidth) {
            int xLocation = x * this.nrChannels;

            for (int y = this.dstHeight - 1; y >= 0; y--) {
               int yTimesNumContributors = y * this.verticalSubsamplingData.numContributors;
               int max = this.verticalSubsamplingData.arrN[y];
               int sampleLocation = (y * this.dstWidth + x) * this.nrChannels;
               float sample0 = 0.0F;
               float sample1 = 0.0F;
               float sample2 = 0.0F;
               float sample3 = 0.0F;
               int index = yTimesNumContributors;

               for (int j = max - 1; j >= 0; j--) {
                  int valueLocation = this.verticalSubsamplingData.arrPixel[index];
                  float arrWeight = this.verticalSubsamplingData.arrWeight[index];
                  sample0 += (workPixels[valueLocation][xLocation] & 0xFF) * arrWeight;
                  sample1 += (workPixels[valueLocation][xLocation + 1] & 0xFF) * arrWeight;
                  sample2 += (workPixels[valueLocation][xLocation + 2] & 0xFF) * arrWeight;
                  if (useChannel3) {
                     sample3 += (workPixels[valueLocation][xLocation + 3] & 0xFF) * arrWeight;
                  }

                  index++;
               }

               outPixels[sampleLocation] = this.toByte(sample0);
               outPixels[sampleLocation + 1] = this.toByte(sample1);
               outPixels[sampleLocation + 2] = this.toByte(sample2);
               if (useChannel3) {
                  outPixels[sampleLocation + 3] = this.toByte(sample3);
               }
            }

            this.processedItems++;
            if (start == 0) {
               this.setProgress();
            }

            x += delta;
         }
      }
   }

   private void verticalFromWorkToDstGray(byte[][] workPixels, byte[] outPixels, int start, int delta) {
      int x = start;

      while (x < this.dstWidth) {
         int xLocation = x;

         for (int y = this.dstHeight - 1; y >= 0; y--) {
            int yTimesNumContributors = y * this.verticalSubsamplingData.numContributors;
            int max = this.verticalSubsamplingData.arrN[y];
            int sampleLocation = y * this.dstWidth + x;
            float sample0 = 0.0F;
            int index = yTimesNumContributors;

            for (int j = max - 1; j >= 0; j--) {
               int valueLocation = this.verticalSubsamplingData.arrPixel[index];
               float arrWeight = this.verticalSubsamplingData.arrWeight[index];
               sample0 += (workPixels[valueLocation][xLocation] & 0xFF) * arrWeight;
               index++;
            }

            outPixels[sampleLocation] = this.toByte(sample0);
         }

         this.processedItems++;
         if (start == 0) {
            this.setProgress();
         }

         x += delta;
      }
   }

   private void horizontallyFromSrcToWork(BufferedImage srcImg, byte[][] workPixels, int start, int delta) {
      if (this.nrChannels == 1) {
         this.horizontallyFromSrcToWorkGray(srcImg, workPixels, start, delta);
      } else {
         int[] tempPixels = new int[this.srcWidth];
         byte[] srcPixels = new byte[this.srcWidth * this.nrChannels];
         boolean useChannel3 = this.nrChannels > 3;
         int k = start;

         while (k < this.srcHeight) {
            ImageUtils.getPixelsBGR(srcImg, k, this.srcWidth, srcPixels, tempPixels);

            for (int i = this.dstWidth - 1; i >= 0; i--) {
               int sampleLocation = i * this.nrChannels;
               int max = this.horizontalSubsamplingData.arrN[i];
               float sample0 = 0.0F;
               float sample1 = 0.0F;
               float sample2 = 0.0F;
               float sample3 = 0.0F;
               int index = i * this.horizontalSubsamplingData.numContributors;

               for (int j = max - 1; j >= 0; j--) {
                  float arrWeight = this.horizontalSubsamplingData.arrWeight[index];
                  int pixelIndex = this.horizontalSubsamplingData.arrPixel[index] * this.nrChannels;
                  sample0 += (srcPixels[pixelIndex] & 0xFF) * arrWeight;
                  sample1 += (srcPixels[pixelIndex + 1] & 0xFF) * arrWeight;
                  sample2 += (srcPixels[pixelIndex + 2] & 0xFF) * arrWeight;
                  if (useChannel3) {
                     sample3 += (srcPixels[pixelIndex + 3] & 0xFF) * arrWeight;
                  }

                  index++;
               }

               workPixels[k][sampleLocation] = this.toByte(sample0);
               workPixels[k][sampleLocation + 1] = this.toByte(sample1);
               workPixels[k][sampleLocation + 2] = this.toByte(sample2);
               if (useChannel3) {
                  workPixels[k][sampleLocation + 3] = this.toByte(sample3);
               }
            }

            this.processedItems++;
            if (start == 0) {
               this.setProgress();
            }

            k += delta;
         }
      }
   }

   private void horizontallyFromSrcToWorkGray(BufferedImage srcImg, byte[][] workPixels, int start, int delta) {
      int[] tempPixels = new int[this.srcWidth];
      byte[] srcPixels = new byte[this.srcWidth];
      int k = start;

      while (k < this.srcHeight) {
         ImageUtils.getPixelsBGR(srcImg, k, this.srcWidth, srcPixels, tempPixels);

         for (int i = this.dstWidth - 1; i >= 0; i--) {
            int sampleLocation = i;
            int max = this.horizontalSubsamplingData.arrN[i];
            float sample0 = 0.0F;
            int index = i * this.horizontalSubsamplingData.numContributors;

            for (int j = max - 1; j >= 0; j--) {
               float arrWeight = this.horizontalSubsamplingData.arrWeight[index];
               int pixelIndex = this.horizontalSubsamplingData.arrPixel[index];
               sample0 += (srcPixels[pixelIndex] & 0xFF) * arrWeight;
               index++;
            }

            workPixels[k][sampleLocation] = this.toByte(sample0);
         }

         this.processedItems++;
         if (start == 0) {
            this.setProgress();
         }

         k += delta;
      }
   }

   private byte toByte(float f) {
      if (f < 0.0F) {
         return 0;
      } else {
         return f > 255.0F ? -1 : (byte)(f + 0.5F);
      }
   }

   private void setProgress() {
      this.fireProgressChanged(this.processedItems / this.totalItems);
   }

   protected int getResultBufferedImageType(BufferedImage srcImg) {
      return this.nrChannels == 3 ? 5 : (this.nrChannels == 4 ? 6 : (srcImg.getSampleModel().getDataType() == 1 ? 11 : 10));
   }

   static class SubSamplingData {
      private final int[] arrN;
      private final int[] arrPixel;
      private final float[] arrWeight;
      private final int numContributors;

      private SubSamplingData(int[] arrN, int[] arrPixel, float[] arrWeight, int numContributors) {
         this.arrN = arrN;
         this.arrPixel = arrPixel;
         this.arrWeight = arrWeight;
         this.numContributors = numContributors;
      }

      public int getNumContributors() {
         return this.numContributors;
      }

      public int[] getArrN() {
         return this.arrN;
      }

      public int[] getArrPixel() {
         return this.arrPixel;
      }

      public float[] getArrWeight() {
         return this.arrWeight;
      }
   }
}

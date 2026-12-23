package com.mortennobel.imagescaling;

import com.jhlabs.image.UnsharpFilter;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ColorModel;
import java.util.ArrayList;
import java.util.List;

public abstract class AdvancedResizeOp implements BufferedImageOp {
   private List<ProgressListener> listeners = new ArrayList<>();
   private final DimensionConstrain dimensionConstrain;
   private AdvancedResizeOp.UnsharpenMask unsharpenMask = AdvancedResizeOp.UnsharpenMask.None;

   public AdvancedResizeOp(DimensionConstrain dimensionConstrain) {
      this.dimensionConstrain = dimensionConstrain;
   }

   public AdvancedResizeOp.UnsharpenMask getUnsharpenMask() {
      return this.unsharpenMask;
   }

   public void setUnsharpenMask(AdvancedResizeOp.UnsharpenMask unsharpenMask) {
      this.unsharpenMask = unsharpenMask;
   }

   protected void fireProgressChanged(float fraction) {
      for (ProgressListener progressListener : this.listeners) {
         progressListener.notifyProgress(fraction);
      }
   }

   public final void addProgressListener(ProgressListener progressListener) {
      this.listeners.add(progressListener);
   }

   public final boolean removeProgressListener(ProgressListener progressListener) {
      return this.listeners.remove(progressListener);
   }

   @Override
   public final BufferedImage filter(BufferedImage src, BufferedImage dest) {
      Dimension dstDimension = this.dimensionConstrain.getDimension(new Dimension(src.getWidth(), src.getHeight()));
      int dstWidth = dstDimension.width;
      int dstHeight = dstDimension.height;
      BufferedImage bufferedImage = this.doFilter(src, dest, dstWidth, dstHeight);
      if (this.unsharpenMask != AdvancedResizeOp.UnsharpenMask.None) {
         UnsharpFilter unsharpFilter = new UnsharpFilter();
         unsharpFilter.setRadius(2.0F);
         unsharpFilter.setAmount(this.unsharpenMask.factor);
         unsharpFilter.setThreshold(10);
         return unsharpFilter.filter(bufferedImage, null);
      } else {
         return bufferedImage;
      }
   }

   protected abstract BufferedImage doFilter(BufferedImage var1, BufferedImage var2, int var3, int var4);

   @Override
   public final Rectangle2D getBounds2D(BufferedImage src) {
      return new Rectangle(0, 0, src.getWidth(), src.getHeight());
   }

   @Override
   public final BufferedImage createCompatibleDestImage(BufferedImage src, ColorModel destCM) {
      if (destCM == null) {
         destCM = src.getColorModel();
      }

      return new BufferedImage(destCM, destCM.createCompatibleWritableRaster(src.getWidth(), src.getHeight()), destCM.isAlphaPremultiplied(), null);
   }

   @Override
   public final Point2D getPoint2D(Point2D srcPt, Point2D dstPt) {
      return (Point2D)srcPt.clone();
   }

   @Override
   public final RenderingHints getRenderingHints() {
      return null;
   }

   public enum UnsharpenMask {
      None(0.0F),
      Soft(0.15F),
      Normal(0.3F),
      VerySharp(0.45F),
      Oversharpened(0.6F);

      private final float factor;

      UnsharpenMask(float factor) {
         this.factor = factor;
      }
   }
}

package com.sk89q.worldedit.util.asset.holder;

import com.google.common.annotations.Beta;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

@Beta
public class ImageHeightmap {
   private final BufferedImage image;
   private BufferedImage resizedImage;
   private int lastSize = -1;

   public ImageHeightmap(BufferedImage image) {
      this.image = image;
   }

   public double getHeightAt(int x, int y, int size) {
      if (size != this.lastSize || this.resizedImage == null) {
         this.resizedImage = new BufferedImage(size, size, 1);
         Graphics2D graphic = null;

         try {
            graphic = this.resizedImage.createGraphics();
            graphic.drawImage(this.image, 0, 0, size, size, null);
         } finally {
            if (graphic != null) {
               graphic.dispose();
            }
         }

         this.lastSize = size;
      }

      y = this.resizedImage.getHeight() - 1 - y;
      int rgb = this.resizedImage.getRGB(x, y);
      if (rgb == 0) {
         return 0.0;
      }

      int red = rgb >>> 16 & 0xFF;
      int green = rgb >>> 8 & 0xFF;
      int blue = rgb & 0xFF;
      return (red + blue + green) / 3.0 / 255.0;
   }
}

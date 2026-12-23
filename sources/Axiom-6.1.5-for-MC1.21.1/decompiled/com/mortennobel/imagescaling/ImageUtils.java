package com.mortennobel.imagescaling;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriter;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;
import javax.imageio.stream.MemoryCacheImageOutputStream;

public class ImageUtils {
   public static String imageTypeName(BufferedImage img) {
      switch (img.getType()) {
         case 0:
            return "TYPE_CUSTOM";
         case 1:
            return "TYPE_INT_RGB";
         case 2:
            return "TYPE_INT_ARGB";
         case 3:
            return "TYPE_INT_ARGB_PRE";
         case 4:
            return "TYPE_INT_BGR";
         case 5:
            return "TYPE_3BYTE_BGR";
         case 6:
            return "TYPE_4BYTE_ABGR";
         case 7:
            return "TYPE_4BYTE_ABGR_PRE";
         case 8:
            return "TYPE_USHORT_565_RGB";
         case 9:
            return "TYPE_USHORT_555_RGB";
         case 10:
            return "TYPE_BYTE_GRAY";
         case 11:
            return "TYPE_USHORT_GRAY";
         case 12:
            return "TYPE_BYTE_BINARY";
         case 13:
            return "TYPE_BYTE_INDEXED";
         default:
            return "unknown image type #" + img.getType();
      }
   }

   public static int nrChannels(BufferedImage img) {
      switch (img.getType()) {
         case 0:
            return 4;
         case 1:
            return 3;
         case 2:
            return 4;
         case 3:
            return 4;
         case 4:
            return 3;
         case 5:
            return 3;
         case 6:
            return 4;
         case 7:
            return 4;
         case 8:
            return 3;
         case 9:
            return 3;
         case 10:
            return 1;
         case 11:
            return 1;
         default:
            return 0;
      }
   }

   public static byte[] getPixelsBGR(BufferedImage img, int y, int w, byte[] array, int[] temp) {
      int x = 0;
      int h = 1;
      assert array.length == temp.length * nrChannels(img);
      assert temp.length == w;
      int imageType = img.getType();
      switch (imageType) {
         case 0:
            img.getRGB(0, y, w, 1, temp, 0, w);
            ints2bytes(temp, array, 2, 1, 0, 3);
            break;
         case 1:
            Raster var11 = img.getRaster();
            var11.getDataElements(0, y, w, 1, temp);
            ints2bytes(temp, array, 2, 1, 0);
            break;
         case 2:
         case 3:
            Raster var10 = img.getRaster();
            var10.getDataElements(0, y, w, 1, temp);
            ints2bytes(temp, array, 2, 1, 0, 3);
            break;
         case 4:
            Raster var9 = img.getRaster();
            var9.getDataElements(0, y, w, 1, temp);
            ints2bytes(temp, array, 0, 1, 2);
            break;
         case 5:
         case 6:
         case 7:
         case 10:
            Raster raster = img.getRaster();
            raster.getDataElements(0, y, w, 1, array);
            break;
         case 8:
         case 9:
         default:
            img.getRGB(0, y, w, 1, temp, 0, w);
            ints2bytes(temp, array, 2, 1, 0);
      }

      return array;
   }

   public static void setBGRPixels(byte[] bgrPixels, BufferedImage img, int x, int y, int w, int h) {
      int imageType = img.getType();
      WritableRaster raster = img.getRaster();
      if (imageType != 5 && imageType != 6 && imageType != 7 && imageType != 10) {
         int[] pixels;
         if (imageType == 4) {
            pixels = bytes2int(bgrPixels, 2, 1, 0);
         } else if (imageType != 2 && imageType != 3) {
            pixels = bytes2int(bgrPixels, 0, 1, 2);
         } else {
            pixels = bytes2int(bgrPixels, 3, 0, 1, 2);
         }

         if (w == 0 || h == 0) {
            return;
         }

         if (pixels.length < w * h) {
            throw new IllegalArgumentException("pixels array must have a length >= w*h");
         }

         if (imageType != 2 && imageType != 1 && imageType != 3 && imageType != 4) {
            img.setRGB(x, y, w, h, pixels, 0, w);
         } else {
            raster.setDataElements(x, y, w, h, pixels);
         }
      } else {
         raster.setDataElements(x, y, w, h, bgrPixels);
      }
   }

   public static void ints2bytes(int[] in, byte[] out, int index1, int index2, int index3) {
      for (int i = 0; i < in.length; i++) {
         int index = i * 3;
         int value = in[i];
         out[index + index1] = (byte)value;
         value >>= 8;
         out[index + index2] = (byte)value;
         value >>= 8;
         out[index + index3] = (byte)value;
      }
   }

   public static void ints2bytes(int[] in, byte[] out, int index1, int index2, int index3, int index4) {
      for (int i = 0; i < in.length; i++) {
         int index = i * 4;
         int value = in[i];
         out[index + index1] = (byte)value;
         value >>= 8;
         out[index + index2] = (byte)value;
         value >>= 8;
         out[index + index3] = (byte)value;
         value >>= 8;
         out[index + index4] = (byte)value;
      }
   }

   public static int[] bytes2int(byte[] in, int index1, int index2, int index3) {
      int[] out = new int[in.length / 3];

      for (int i = 0; i < out.length; i++) {
         int index = i * 3;
         int b1 = (in[index + index1] & 255) << 16;
         int b2 = (in[index + index2] & 255) << 8;
         int b3 = in[index + index3] & 255;
         out[i] = b1 | b2 | b3;
      }

      return out;
   }

   public static int[] bytes2int(byte[] in, int index1, int index2, int index3, int index4) {
      int[] out = new int[in.length / 4];

      for (int i = 0; i < out.length; i++) {
         int index = i * 4;
         int b1 = (in[index + index1] & 255) << 24;
         int b2 = (in[index + index2] & 255) << 16;
         int b3 = (in[index + index3] & 255) << 8;
         int b4 = in[index + index4] & 255;
         out[i] = b1 | b2 | b3 | b4;
      }

      return out;
   }

   public static BufferedImage convert(BufferedImage src, int bufImgType) {
      BufferedImage img = new BufferedImage(src.getWidth(), src.getHeight(), bufImgType);
      Graphics2D g2d = img.createGraphics();
      g2d.drawImage(src, 0, 0, null);
      g2d.dispose();
      return img;
   }

   public static byte[] copyJpegMetaData(byte[] source, byte[] dest) throws IOException {
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      ImageOutputStream out = new MemoryCacheImageOutputStream(baos);
      copyJpegMetaData(new ByteArrayInputStream(source), new ByteArrayInputStream(dest), out);
      return baos.toByteArray();
   }

   public static void copyJpegMetaData(InputStream source, InputStream dest, ImageOutputStream out) throws IOException {
      Iterator iter = ImageIO.getImageReadersByFormatName("jpeg");
      ImageReader reader = (ImageReader)iter.next();
      ImageInputStream iis = new MemoryCacheImageInputStream(source);
      reader.setInput(iis);
      IIOMetadata metadata = reader.getImageMetadata(0);
      iis.close();
      ImageInputStream outIis = new MemoryCacheImageInputStream(dest);
      reader.setInput(outIis);
      IIOImage image = reader.readAll(0, null);
      image.setMetadata(metadata);
      outIis.close();
      iter = ImageIO.getImageWritersByFormatName("jpeg");
      ImageWriter writer = (ImageWriter)iter.next();
      writer.setOutput(out);
      writer.write(image);
   }
}

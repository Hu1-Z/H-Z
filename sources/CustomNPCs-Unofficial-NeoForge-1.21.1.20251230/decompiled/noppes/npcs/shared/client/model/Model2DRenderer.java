package noppes.npcs.shared.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import noppes.npcs.shared.client.model.util.Polygon;
import noppes.npcs.shared.client.model.util.Vertex;
import noppes.npcs.shared.client.util.ImageDownloadAlt;
import noppes.npcs.shared.client.util.ResourceDownloader;
import noppes.npcs.shared.common.util.NopVector2i;
import noppes.npcs.shared.common.util.NopVector3f;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class Model2DRenderer extends NopModelPart {
   private final float x1;
   private final float x2;
   private final float y1;
   private final float y2;
   private final int width;
   private final int height;
   private final NopVector2i texPos;
   private float rotationOffsetX;
   private float rotationOffsetY;
   private float rotationOffsetZ;
   public static ResourceLocation textureOverride = null;
   private ResourceLocation location;
   private float scaleX = 1.0F;
   private float scaleY = 1.0F;
   private float thickness = 1.0F;
   private final Map<ResourceLocation, Polygon[]> compiled = new HashMap<>();

   public Model2DRenderer(int texWidth, int texHeight, int x, int y, int width, int height, ResourceLocation location) {
      super(texWidth, texHeight, 0, 0);
      this.width = width;
      this.height = height;
      this.texPos = new NopVector2i(x, y);
      this.setTexSize(texWidth, texHeight);
      this.location = location;
      this.x1 = (float)x / texWidth;
      this.y1 = (float)y / texHeight;
      this.x2 = ((float)x + width) / texWidth;
      this.y2 = ((float)y + height) / texHeight;
      this.init(location);
   }

   public Polygon[] init(ResourceLocation location) {
      Polygon[] polygons = this.compiled.get(location);
      if (polygons == null && location != null && !location.toString().isEmpty()) {
         if (ResourceDownloader.contains(location)) {
            return null;
         }

         BufferedImage image = null;
         Resource resource = (Resource)Minecraft.getInstance().getResourceManager().getResource(location).orElse(null);
         if (resource != null) {
            try {
               image = ImageIO.read(resource.open());
            } catch (Exception e) {
               AbstractTexture text = Minecraft.getInstance().getTextureManager().getTexture(location, null);
               if (text != null && text instanceof ImageDownloadAlt) {
                  try (FileInputStream input = new FileInputStream(((ImageDownloadAlt)text).cacheFile)) {
                     image = ImageIO.read(input);
                  } catch (Exception var22) {
                  }
               }
            }
         }

         int scaleW = 1;
         int scaleH = 1;
         if (image != null) {
            scaleW = Math.max(1, (int)(image.getWidth() / this.xTexSize));
            scaleH = Math.max(1, (int)(image.getHeight() / this.yTexSize));
         }

         int width = this.width * scaleW;
         int height = this.height * scaleH;
         NopVector2i texPos = this.texPos.mul(scaleW, scaleH);
         polygons = new Polygon[]{
            new Polygon(
               new Vector3f(0.0F, 0.0F, 1.0F),
               new Vertex(0.0F, 0.0F, 0.0F, this.x1, this.y2),
               new Vertex(1.0F, 0.0F, 0.0F, this.x2, this.y2),
               new Vertex(1.0F, 1.0F, 0.0F, this.x2, this.y1),
               new Vertex(0.0F, 1.0F, 0.0F, this.x1, this.y1)
            ),
            new Polygon(
               new Vector3f(0.0F, 0.0F, -1.0F),
               new Vertex(0.0F, 1.0F, -0.0625F, this.x1, this.y1),
               new Vertex(1.0F, 1.0F, -0.0625F, this.x2, this.y1),
               new Vertex(1.0F, 0.0F, -0.0625F, this.x2, this.y2),
               new Vertex(0.0F, 0.0F, -0.0625F, this.x1, this.y2)
            ),
            null,
            null,
            null,
            null
         };
         List<Vertex> list = new ArrayList<>();
         List<Vertex> list2 = new ArrayList<>();

         for (int k = 0; k < width; k++) {
            float f7 = (float)k / width;
            float f8 = this.x1 + (this.x2 - this.x1) * f7 - 0.5F * (this.x1 - this.x2) / width;
            float f9 = f7 + 1.0F / width;
            boolean left = false;
            boolean right = false;
            if (image == null) {
               left = true;
               right = true;
            } else {
               try {
                  for (int n = 0; n < height; n++) {
                     if ((image.getRGB(texPos.x + k, texPos.y + n) >> 24 & 0xFF) >= 128) {
                        if (k + 1 < width && (image.getRGB(texPos.x + k + 1, texPos.y + n) >> 24 & 0xFF) < 128) {
                           right = true;
                        } else if (k + 1 == width) {
                           right = true;
                        }

                        if (k > 0 && (image.getRGB(texPos.x + k - 1, texPos.y + n) >> 24 & 0xFF) < 128) {
                           left = true;
                        } else if (k == 0) {
                           left = true;
                        }
                     }
                  }
               } catch (Exception var24) {
               }
            }

            if (left) {
               list.add(new Vertex(f7, 0.0F, -0.0625F, f8, this.y2));
               list.add(new Vertex(f7, 0.0F, 0.0F, f8, this.y2));
               list.add(new Vertex(f7, 1.0F, 0.0F, f8, this.y1));
               list.add(new Vertex(f7, 1.0F, -0.0625F, f8, this.y1));
            }

            if (right) {
               list2.add(new Vertex(f9, 1.0F, -0.0625F, f8, this.y1));
               list2.add(new Vertex(f9, 1.0F, 0.0F, f8, this.y1));
               list2.add(new Vertex(f9, 0.0F, 0.0F, f8, this.y2));
               list2.add(new Vertex(f9, 0.0F, -0.0625F, f8, this.y2));
            }
         }

         polygons[2] = new Polygon(new Vector3f(-1.0F, 0.0F, 0.0F), list.toArray(new Vertex[0]));
         polygons[3] = new Polygon(new Vector3f(1.0F, 0.0F, 0.0F), list2.toArray(new Vertex[0]));
         list = new ArrayList<>();
         list2 = new ArrayList<>();

         for (int k = 0; k < height; k++) {
            float f7 = (float)k / height;
            float f8 = this.y2 + (this.y1 - this.y2) * f7 - 0.5F * (this.y2 - this.y1) / height;
            float f9 = f7 + 1.0F / height;
            boolean top = false;
            boolean bottom = false;
            if (image == null) {
               top = true;
               bottom = true;
            } else {
               try {
                  for (int n = 0; n < width; n++) {
                     int m = height - k - 1;
                     if ((image.getRGB(texPos.x + n, texPos.y + m) >> 24 & 0xFF) >= 128) {
                        if (m > 0 && (image.getRGB(texPos.x + n, texPos.y + m - 1) >> 24 & 0xFF) < 128) {
                           top = true;
                        } else if (m == 0) {
                           top = true;
                        }

                        if (m + 1 < height && (image.getRGB(texPos.x + n, texPos.y + m + 1) >> 24 & 0xFF) < 128) {
                           bottom = true;
                        } else if (m + 1 == height) {
                           bottom = true;
                        }
                     }
                  }
               } catch (Exception var23) {
               }
            }

            if (bottom) {
               list2.add(new Vertex(1.0F, f7, 0.0F, this.x2, f8));
               list2.add(new Vertex(0.0F, f7, 0.0F, this.x1, f8));
               list2.add(new Vertex(0.0F, f7, -0.0625F, this.x1, f8));
               list2.add(new Vertex(1.0F, f7, -0.0625F, this.x2, f8));
            }

            if (top) {
               list.add(new Vertex(0.0F, f9, 0.0F, this.x1, f8));
               list.add(new Vertex(1.0F, f9, 0.0F, this.x2, f8));
               list.add(new Vertex(1.0F, f9, -0.0625F, this.x2, f8));
               list.add(new Vertex(0.0F, f9, -0.0625F, this.x1, f8));
            }
         }

         polygons[4] = new Polygon(new Vector3f(0.0F, 1.0F, 0.0F), list.toArray(new Vertex[0]));
         polygons[5] = new Polygon(new Vector3f(0.0F, -1.0F, 0.0F), list2.toArray(new Vertex[0]));
         this.compiled.put(location, polygons);
         return polygons;
      } else {
         return polygons;
      }
   }

   @Override
   public void render(PoseStack mstack, VertexConsumer builder, int light, int overlay, float red, float green, float blue, float alpha) {
      this.render(textureOverride != null ? textureOverride : this.location, mstack, builder, light, overlay, red, green, blue, alpha);
   }

   public void render(
      ResourceLocation location, PoseStack mstack, VertexConsumer builder, int light, int overlay, float red, float green, float blue, float alpha
   ) {
      if (this.visible && location != null && !location.toString().isEmpty()) {
         mstack.pushPose();
         this.translateAndRotate(mstack);
         float f = 0.0625F;
         mstack.translate(this.rotationOffsetX * f, this.rotationOffsetY * f, this.rotationOffsetZ * f);
         mstack.scale(this.scaleX * this.width / this.height, this.scaleY, this.thickness);
         mstack.mulPose(Axis.XP.rotationDegrees(180.0F));
         if (this.mirror) {
            mstack.translate(0.0F, 0.0F, -1.0F * f);
            mstack.mulPose(Axis.YP.rotationDegrees(180.0F));
         }

         this.renderModel(location, mstack.last().normal(), mstack.last().pose(), builder, light, overlay, red, green, blue, alpha);
         mstack.popPose();
      }
   }

   public void renderModel(
      ResourceLocation resource,
      Matrix3f matrix3f,
      Matrix4f matrix4f,
      VertexConsumer builder,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      Polygon[] polygons = this.init(resource);
      if (polygons != null) {
         for (int i = 0; i < polygons.length; i++) {
            Polygon p = polygons[i];
            Vector3f vector3f = new Vector3f(p.normal.x, p.normal.y, p.normal.z);
            vector3f.mul(matrix3f);
            float nX = vector3f.x();
            float nY = vector3f.y();
            float nZ = vector3f.z();

            for (int j = 0; j < p.vertexes.length; j++) {
               Vertex vec = p.vertexes[j];
               Vector4f vector4f = new Vector4f(vec.pos.x, vec.pos.y, vec.pos.z, 1.0F);
               vector4f.mul(matrix4f);
               builder.addVertex(vector4f.x(), vector4f.y(), vector4f.z());
               builder.setColor(red, green, blue, alpha);
               builder.setUv(vec.texCoords.x, vec.texCoords.y);
               builder.setOverlay(overlay);
               builder.setLight(light);
               builder.setNormal(nX, nY, nZ);
            }
         }
      }
   }

   private void addVertex(
      VertexConsumer builder,
      Matrix4f matrix,
      float x,
      float y,
      float z,
      float red,
      float green,
      float blue,
      float alpha,
      float texU,
      float texV,
      int overlayUV,
      int lightmapUV,
      float normalX,
      float normalY,
      float normalZ
   ) {
      Vector4f v = new Vector4f(x, y, z, 1.0F);
      v.mul(matrix);
      builder.addVertex(v.x(), v.y(), v.z());
      builder.setColor(red, green, blue, alpha);
      builder.setUv(texU, texV);
      builder.setOverlay(overlayUV);
      builder.setLight(lightmapUV);
      builder.setNormal(normalX, normalY, normalZ);
   }

   public Model2DRenderer setRotationOffset(float x, float y, float z) {
      this.rotationOffsetX = x;
      this.rotationOffsetY = y;
      this.rotationOffsetZ = z;
      return this;
   }

   public Model2DRenderer setRotationOffset(NopVector3f scale) {
      this.rotationOffsetX = scale.x;
      this.rotationOffsetY = scale.y;
      this.rotationOffsetZ = scale.z;
      return this;
   }

   public void setScale(float scale) {
      this.scaleX = scale;
      this.scaleY = scale;
   }

   public void setScale(float x, float y) {
      this.scaleX = x;
      this.scaleY = y;
   }

   public Model2DRenderer setScale(NopVector3f scale) {
      this.scaleX = scale.x;
      this.scaleY = scale.y;
      this.thickness = scale.z;
      return this;
   }

   public void setThickness(float thickness) {
      this.thickness = thickness;
   }
}

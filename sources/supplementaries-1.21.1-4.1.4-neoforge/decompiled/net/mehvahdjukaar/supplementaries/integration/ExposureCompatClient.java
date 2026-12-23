package net.mehvahdjukaar.supplementaries.integration;

import io.github.mortuusars.exposure.ExposureClient;
import io.github.mortuusars.exposure.client.image.renderable.RenderableImage;
import io.github.mortuusars.exposure.client.render.image.ImageRenderer;
import io.github.mortuusars.exposure.client.render.image.RenderedImageInstance;
import io.github.mortuusars.exposure.client.render.photograph.PhotographStyle;
import io.github.mortuusars.exposure.world.camera.frame.Frame;
import io.github.mortuusars.exposure.world.item.AlbumItem;
import io.github.mortuusars.exposure.world.item.PhotographItem;
import io.github.mortuusars.exposure.world.item.StackedPhotographsItem;
import io.github.mortuusars.exposure.world.item.component.StackedPhotographs;
import io.github.mortuusars.exposure.world.item.component.album.AlbumPage;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.misc.TField;
import net.mehvahdjukaar.moonlight.api.misc.TMethod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ExposureCompatClient {
   private static final TMethod<ImageRenderer, RenderedImageInstance> GET_OR_CREATE_INSTANCE = TMethod.of(
      ImageRenderer.class, "getOrCreateInstance", new Class[]{RenderableImage.class}
   );
   private static final TField<RenderedImageInstance, Boolean> REQUIRES_UPLOAD = TField.of(RenderedImageInstance.class, "requiresUpload");
   private static final TField<RenderedImageInstance, ResourceLocation> TEXTURE_LOCATION = TField.of(RenderedImageInstance.class, "textureLocation");
   private static final TMethod<RenderedImageInstance, Void> UPDATE_TEXTURE = TMethod.of(RenderedImageInstance.class, "updateTexture", new Class[0]);

   private static ResourceLocation getFrameTexture(ItemStack stack, Frame frame) {
      PhotographStyle style = PhotographStyle.of(stack);
      RenderableImage image = style.process(ExposureClient.renderedExposures().getOrCreate(frame));
      ImageRenderer imageRenderer = ExposureClient.imageRenderer();
      RenderedImageInstance texture = (RenderedImageInstance)GET_OR_CREATE_INSTANCE.invoke(imageRenderer, new Object[]{image});
      ResourceLocation textureLocation = (ResourceLocation)TEXTURE_LOCATION.get(texture);
      if ((Boolean)REQUIRES_UPLOAD.get(texture)) {
         UPDATE_TEXTURE.invoke(texture, new Object[0]);
         REQUIRES_UPLOAD.set(texture, false);
      }

      return textureLocation;
   }

   public static ResourceLocation getPictureTextureForRenderer(ItemStack stack, int page) {
      Item item = stack.getItem();
      switch (item) {
         case PhotographItem photographItem:
            Frame frame = photographItem.getFrame(stack);
            return getFrameTexture(stack, frame);
         case StackedPhotographsItem stackedPhotographsItem:
            StackedPhotographs photosx = stackedPhotographsItem.getPhotographs(stack);
            int size = photosx.size();
            if (size > 0) {
               ItemStack s = photosx.getItemUnsafe(page % size);
               if (s.getItem() instanceof PhotographItem photographItem) {
                  Frame framex = photographItem.getFrame(s);
                  return getFrameTexture(s, framex);
               }
            }
            break;
         case AlbumItem album:
            List<AlbumPage> content = album.getContent(stack).pages();
            List<ItemStack> photos = content.stream().<ItemStack>map(AlbumPage::photograph).filter(p -> p.getItem() instanceof PhotographItem).toList();
            if (!photos.isEmpty()) {
               ItemStack s = photos.get(page % photos.size());
               PhotographItem photographItem = (PhotographItem)s.getItem();
               Frame framex = photographItem.getFrame(s);
               return getFrameTexture(s, framex);
            }
            break;
         default:
      }

      return null;
   }
}

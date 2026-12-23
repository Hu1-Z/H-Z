package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLPaths;

@OnlyIn(Dist.CLIENT)
public final class BulletHoleTextures {
   public static final ResourceLocation DYNAMIC_RL = ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "dynamic/bullet_hole");
   private static DynamicTexture current;
   private static boolean triedLoad;

   private BulletHoleTextures() {
   }

   private static Path savedPath() {
      return FMLPaths.CONFIGDIR.get().resolve("betterbloodoverlay_1_20_1").resolve("bullet_hole.png");
   }

   public static String importFromFile(Path file) {
      try {
         byte[] bytes = Files.readAllBytes(file);
         NativeImage img = NativeImage.read(new ByteArrayInputStream(bytes));
         upload(img);
         Path dst = savedPath();
         Files.createDirectories(dst.getParent());
         Files.copy(file, dst, StandardCopyOption.REPLACE_EXISTING);
         BloodConfig.CLIENT.bulletHoleTexture.set(DYNAMIC_RL.toString());
         return img.getWidth() + "×" + img.getHeight();
      } catch (IOException | RuntimeException e) {
         return null;
      }
   }

   public static boolean isReady(ResourceLocation rl) {
      if (!DYNAMIC_RL.equals(rl)) {
         return false;
      }

      if (current != null) {
         return true;
      }

      if (!triedLoad) {
         triedLoad = true;
         loadSaved();
      }

      return current != null;
   }

   private static void loadSaved() {
      Path src = savedPath();
      if (Files.exists(src)) {
         try {
            NativeImage img = NativeImage.read(new ByteArrayInputStream(Files.readAllBytes(src)));
            upload(img);
         } catch (IOException | RuntimeException var2) {
         }
      }
   }

   private static void upload(NativeImage img) {
      DynamicTexture tex = new DynamicTexture(img);
      Minecraft.getInstance().getTextureManager().register(DYNAMIC_RL, tex);
      current = tex;
   }
}

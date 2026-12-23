package pigcart.particlerain;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Color;
import java.io.IOException;
import java.net.URI;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.ResourceLocationException;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.server.packs.resources.ResourceMetadata.Builder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.MapColor.Brightness;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.fml.ModList;
import pigcart.particlerain.mixin.access.ParticleEngineAccessor;

public class VersionUtil {
   public static void hotbarMessage(Object o) {
      hotbarMessage(Component.literal(String.valueOf(o)));
   }

   public static void hotbarMessage(Component component) {
      Minecraft.getInstance().gui.setOverlayMessage(component, false);
   }

   public static boolean isModLoaded(String modid) {
      return ModList.get().isLoaded(modid);
   }

   public static ResourceLocation getId(String path) {
      return ResourceLocation.fromNamespaceAndPath("particlerain", path);
   }

   public static ResourceLocation getMcId(String path) {
      return ResourceLocation.withDefaultNamespace(path);
   }

   public static ResourceLocation getId(String namespace, String path) {
      return ResourceLocation.fromNamespaceAndPath(namespace, path);
   }

   public static ResourceLocation parseId(String string) {
      try {
         return ResourceLocation.parse(string);
      } catch (ResourceLocationException e) {
         return null;
      }
   }

   public static ClipContext getClipContext(Vec3 clipStart, Vec3 clipEnd) {
      return new ClipContext(clipStart, clipEnd, Block.COLLIDER, Fluid.ANY, CollisionContext.empty());
   }

   public static ResourceMetadata getEmptySpriteMetadata() {
      return new Builder().build();
   }

   public static SpriteContents loadSplashSprite(int i) throws IOException {
      ResourceLocation location = getMcId("textures/particle/splash_" + i + ".png");
      Resource resource = Minecraft.getInstance().getResourceManager().getResourceOrThrow(location);
      ResourceMetadata resourceMetadata = resource.metadata();
      NativeImage splashImage = TextureUtil.loadTexture(resource);
      TextureUtil.desaturate(splashImage);
      Optional<AnimationMetadataSection> animationMetadata = resourceMetadata.getSection(AnimationMetadataSection.SERIALIZER);
      FrameSize frameSize;
      if (animationMetadata.isPresent()) {
         frameSize = animationMetadata.get().calculateFrameSize(splashImage.getWidth(), splashImage.getHeight());
      } else {
         frameSize = new FrameSize(splashImage.getWidth(), splashImage.getHeight());
      }

      return new SpriteContents(getId("splash_" + i), frameSize, splashImage, resourceMetadata);
   }

   public static Precipitation getPrecipitationAt(Level level, Holder<Biome> biome, BlockPos blockPos) {
      return ((Biome)biome.value()).getPrecipitationAt(blockPos);
   }

   public static Color getMapColor(ClientLevel level, BlockPos blockPos) {
      Color color = new Color(
         level.getBlockState(level.getHeightmapPos(Types.MOTION_BLOCKING, blockPos).below()).getBlock().defaultMapColor().calculateRGBColor(Brightness.NORMAL)
      );
      return new Color(color.getBlue(), color.getGreen(), color.getRed());
   }

   public static void schedule(Runnable task) {
      Minecraft.getInstance().tell(task);
   }

   public static <T> Stream<TagKey<T>> getTagIds(Registry<T> registry) {
      return registry.getTagNames();
   }

   public static <T> Registry<T> getRegistry(ResourceKey<Registry<T>> key) {
      return Minecraft.getInstance().level.registryAccess().registryOrThrow(key);
   }

   public static int getCloudHeight(ClientLevel level, BlockPos pos) {
      return (int)level.effects().getCloudHeight();
   }

   public static int getMaxY(Level level) {
      return 255;
   }

   public static int getMinY(Level level) {
      return -64;
   }

   public static TextureAtlasSprite getSprite(ResourceLocation id) {
      return ((ParticleEngineAccessor)Minecraft.getInstance().particleEngine).getTextureAtlas().getSprite(id);
   }

   public static SpriteContents newNonAnimatedSpriteContents(String id, FrameSize frameSize, NativeImage sprite) {
      return new SpriteContents(getId(id), frameSize, sprite, getEmptySpriteMetadata());
   }

   public static float getFOV() {
      Options options = Minecraft.getInstance().options;
      float fov = ((Integer)options.fov().get()).intValue();
      return fov * Minecraft.getInstance().player.getFieldOfViewModifier();
   }

   public static void openUri(URI uri) {
      Util.getPlatform().openUri(uri);
   }

   public static Vec3 camPos(Camera cam) {
      return cam.getPosition();
   }

   public static ResourceLocation getKeyId(ResourceKey key) {
      return key.location();
   }

   public static Color getBiomeFogColor(Level level, BlockPos pos) {
      return new Color(((Biome)level.getBiome(pos).value()).getFogColor());
   }

   static void addChatMsg(String message) {
      Minecraft.getInstance().gui.getChat().addMessage(Component.literal(message));
   }
}

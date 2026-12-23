package ru.liko.warbornrenewed.content.armorset;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import ru.liko.warbornrenewed.Warbornrenewed;

public record ArmorVisualSpec(
   ResourceLocation model,
   ResourceLocation texture,
   @Nullable ResourceLocation animation,
   @Nullable ResourceLocation nvgShader,
   Map<String, ResourceLocation> variants
) {
   public ArmorVisualSpec {
      Objects.requireNonNull(model, "model");
      Objects.requireNonNull(texture, "texture");
      variants = Map.copyOf(variants);
   }

   public static ArmorVisualSpec.Builder builder() {
      return new ArmorVisualSpec.Builder();
   }

   public static final class Builder {
      private ResourceLocation model;
      private ResourceLocation texture;
      private ResourceLocation animation;
      private ResourceLocation nvgShader;
      private final Map<String, ResourceLocation> variants = new HashMap<>();

      private Builder() {
      }

      public ArmorVisualSpec.Builder model(ResourceLocation model) {
         this.model = Objects.requireNonNull(model, "model");
         return this;
      }

      public ArmorVisualSpec.Builder model(String path) {
         return this.model(resolve(path));
      }

      public ArmorVisualSpec.Builder texture(ResourceLocation texture) {
         this.texture = Objects.requireNonNull(texture, "texture");
         return this;
      }

      public ArmorVisualSpec.Builder texture(String path) {
         return this.texture(resolve(path));
      }

      public ArmorVisualSpec.Builder animation(@Nullable ResourceLocation animation) {
         this.animation = animation;
         return this;
      }

      public ArmorVisualSpec.Builder animation(String path) {
         return this.animation(resolve(path));
      }

      public ArmorVisualSpec.Builder nvgShader(@Nullable ResourceLocation shader) {
         this.nvgShader = shader;
         return this;
      }

      public ArmorVisualSpec.Builder nvgShader(String path) {
         return this.nvgShader(resolve(path));
      }

      public ArmorVisualSpec.Builder variant(String name, ResourceLocation texture) {
         this.variants.put(name, Objects.requireNonNull(texture, "texture"));
         return this;
      }

      public ArmorVisualSpec.Builder variant(String name, String path) {
         return this.variant(name, resolve(path));
      }

      public ArmorVisualSpec build() {
         Objects.requireNonNull(this.model, "model");
         Objects.requireNonNull(this.texture, "texture");
         return new ArmorVisualSpec(this.model, this.texture, this.animation, this.nvgShader, this.variants);
      }

      private static ResourceLocation resolve(String path) {
         if (path.contains(":")) {
            int idx = path.indexOf(58);
            String namespace = path.substring(0, idx);
            String resourcePath = path.substring(idx + 1);
            return ResourceLocation.fromNamespaceAndPath(namespace, resourcePath);
         } else {
            return Warbornrenewed.id(path);
         }
      }
   }
}

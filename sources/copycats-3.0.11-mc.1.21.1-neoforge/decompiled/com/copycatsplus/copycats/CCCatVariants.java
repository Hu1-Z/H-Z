package com.copycatsplus.copycats;

import com.copycatsplus.copycats.neoforge.CCCatVariantsImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.LinkedList;
import java.util.List;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.CatVariant;

public class CCCatVariants {
   protected static final List<Pair<Reference<CatVariant>, ResourceLocation>> ENTRIES = new LinkedList<>();
   public static final Reference<CatVariant> COPY_CAT = register("copy_cat", Copycats.asResource("textures/entity/cat/copy_cat.png"));

   private static Reference<CatVariant> register(String key, ResourceLocation texture) {
      Pair<Reference<CatVariant>, ResourceLocation> pair = Pair.of(
         Reference.createStandAlone(BuiltInRegistries.CAT_VARIANT.holderOwner(), ResourceKey.create(Registries.CAT_VARIANT, Copycats.asResource(key))), texture
      );
      ENTRIES.add(pair);
      return (Reference<CatVariant>)pair.getFirst();
   }

   @ExpectPlatform
   @Transformed
   public static void register() {
      CCCatVariantsImpl.register();
   }
}

package top.cnpcplus.craftingview;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe.Serializer;
import noppes.npcs.controllers.data.RecipeCarpentry;

public final class CarpentrySerializer implements RecipeSerializer<RecipeCarpentry> {
   private final MapCodec<RecipeCarpentry> codec = new Serializer()
      .codec()
      .xmap(
         shaped -> new RecipeCarpentry(shaped.getWidth(), shaped.getHeight(), shaped.getIngredients(), shaped.getResultItem(RegistryAccess.EMPTY)),
         recipe -> recipe
      );
   private final StreamCodec<RegistryFriendlyByteBuf, RecipeCarpentry> stream = StreamCodec.of(
      (buf, recipe) -> buf.writeNbt(recipe.writeNBT(buf.registryAccess())), buf -> RecipeCarpentry.load(buf.readNbt(), buf.registryAccess())
   );

   public MapCodec<RecipeCarpentry> codec() {
      return this.codec;
   }

   public StreamCodec<RegistryFriendlyByteBuf, RecipeCarpentry> streamCodec() {
      return this.stream;
   }
}

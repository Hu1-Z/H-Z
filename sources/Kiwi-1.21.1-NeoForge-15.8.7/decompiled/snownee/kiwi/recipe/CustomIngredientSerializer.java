package snownee.kiwi.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public interface CustomIngredientSerializer<T extends CustomIngredient> {
   static void register(CustomIngredientSerializer<?> serializer) {
      CustomIngredientImpl.registerSerializer(serializer);
   }

   @Nullable
   static CustomIngredientSerializer<?> get(ResourceLocation identifier) {
      return CustomIngredientImpl.getSerializer(identifier);
   }

   ResourceLocation getIdentifier();

   MapCodec<T> getCodec(boolean var1);

   StreamCodec<RegistryFriendlyByteBuf, T> getPacketCodec();
}

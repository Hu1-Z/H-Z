package com.tryken.trydeas_meleez.network;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.tryken.trydeas_meleez.recipe.GuiRecipeLoader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketSyncRecipesS2C(Map<ResourceLocation, PacketSyncRecipesS2C.RecipePayload> recipes) implements CustomPacketPayload {
   public static final Type<PacketSyncRecipesS2C> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "sync_recipes"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketSyncRecipesS2C> STREAM_CODEC = StreamCodec.of(
      PacketSyncRecipesS2C::encode, PacketSyncRecipesS2C::decode
   );

   public static PacketSyncRecipesS2C create() {
      Map<ResourceLocation, PacketSyncRecipesS2C.RecipePayload> recipes = new LinkedHashMap<>();

      for (GuiRecipeLoader.RecipeDefinition def : GuiRecipeLoader.getAllRecipes()) {
         List<PacketSyncRecipesS2C.RecipeData> ingredients = new ArrayList<>();

         for (GuiRecipeLoader.RecipeIngredient ing : def.ingredients()) {
            ingredients.add(new PacketSyncRecipesS2C.RecipeData(ing.ingredient(), ing.count(), ing.tagName()));
         }

         recipes.put(def.resultId(), new PacketSyncRecipesS2C.RecipePayload(def.resultCount(), ingredients));
      }

      return new PacketSyncRecipesS2C(recipes);
   }

   private static void encode(RegistryFriendlyByteBuf buf, PacketSyncRecipesS2C packet) {
      buf.writeInt(packet.recipes().size());

      for (Entry<ResourceLocation, PacketSyncRecipesS2C.RecipePayload> entry : packet.recipes().entrySet()) {
         buf.writeResourceLocation(entry.getKey());
         PacketSyncRecipesS2C.RecipePayload payload = entry.getValue();
         buf.writeInt(payload.resultCount());
         buf.writeInt(payload.ingredients().size());

         for (PacketSyncRecipesS2C.RecipeData data : payload.ingredients()) {
            JsonElement jsonElement = (JsonElement)Ingredient.CODEC.encodeStart(JsonOps.INSTANCE, data.ingredient()).getOrThrow();
            buf.writeUtf(jsonElement.toString());
            buf.writeInt(data.count());
            buf.writeBoolean(data.tagName() != null);
            if (data.tagName() != null) {
               buf.writeUtf(data.tagName());
            }
         }
      }
   }

   private static PacketSyncRecipesS2C decode(RegistryFriendlyByteBuf buf) {
      int recipeCount = buf.readInt();
      Map<ResourceLocation, PacketSyncRecipesS2C.RecipePayload> recipes = new LinkedHashMap<>();

      for (int i = 0; i < recipeCount; i++) {
         ResourceLocation resultId = buf.readResourceLocation();
         int resultCount = buf.readInt();
         int ingredientCount = buf.readInt();
         List<PacketSyncRecipesS2C.RecipeData> ingredients = new ArrayList<>();

         for (int j = 0; j < ingredientCount; j++) {
            String ingredientJson = buf.readUtf();
            Ingredient ingredient = (Ingredient)Ingredient.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(ingredientJson)).getOrThrow();
            int count = buf.readInt();
            boolean hasTag = buf.readBoolean();
            String tagName = hasTag ? buf.readUtf() : null;
            ingredients.add(new PacketSyncRecipesS2C.RecipeData(ingredient, count, tagName));
         }

         recipes.put(resultId, new PacketSyncRecipesS2C.RecipePayload(resultCount, ingredients));
      }

      return new PacketSyncRecipesS2C(recipes);
   }

   public static void handle(PacketSyncRecipesS2C msg, IPayloadContext context) {
      context.enqueueWork(() -> {
         Map<ResourceLocation, GuiRecipeLoader.RecipeDefinition> newRecipes = new LinkedHashMap<>();

         for (Entry<ResourceLocation, PacketSyncRecipesS2C.RecipePayload> entry : msg.recipes().entrySet()) {
            PacketSyncRecipesS2C.RecipePayload payload = entry.getValue();
            List<GuiRecipeLoader.RecipeIngredient> ingredients = new ArrayList<>();

            for (PacketSyncRecipesS2C.RecipeData data : payload.ingredients()) {
               ingredients.add(new GuiRecipeLoader.RecipeIngredient(data.ingredient(), data.count(), data.tagName()));
            }

            newRecipes.put(entry.getKey(), new GuiRecipeLoader.RecipeDefinition(entry.getKey(), payload.resultCount(), ingredients));
         }

         GuiRecipeLoader.syncFromServer(newRecipes);
      });
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public record RecipeData(Ingredient ingredient, int count, String tagName) {
   }

   public record RecipePayload(int resultCount, List<PacketSyncRecipesS2C.RecipeData> ingredients) {
   }
}

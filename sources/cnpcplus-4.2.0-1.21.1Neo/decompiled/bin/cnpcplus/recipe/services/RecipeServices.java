package bin.cnpcplus.recipe.services;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.craftingview.network.PacketCarpentryRecipe;
import bin.cnpcplus.recipe.CraftUtils;
import bin.cnpcplus.smelting.SmeltingRecipeData;
import bin.cnpcplus.smelting.SmeltingRecipeParser;
import bin.cnpcplus.smelting.SmeltingRecipeRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import noppes.npcs.CustomNpcs;
import noppes.npcs.controllers.RecipeController;
import noppes.npcs.controllers.data.RecipeCarpentry;
import top.cnpcplus.craftingview.RecipeDeltaPacket;
import top.cnpcplus.craftingview.RecipeIndexUpdates;

public final class RecipeServices {
   private RecipeServices() {
   }

   public static ResourceLocation itemKey(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? BuiltInRegistries.ITEM.getKey(stack.getItem()) : null;
   }

   public static boolean compareItems(ItemStack required, ItemStack actual, boolean ignoreDamage, boolean ignoreNBT) {
      return CraftUtils.matches(actual, required, ignoreDamage, ignoreNBT);
   }

   public static void reloadGlobalIntoRecipeManager(RecipeController controller) {
      MinecraftServer server = CustomNpcs.Server;
      if (server != null) {
         if (controller != null) {
            RecipeManager manager = server.getRecipeManager();
            if (manager != null) {
               List<RecipeHolder<?>> next = new ArrayList<>();

               for (RecipeHolder<?> holder : manager.getRecipes()) {
                  ResourceLocation id = holder.id();
                  if (id == null || !"customnpcs".equals(id.getNamespace()) || !id.getPath().startsWith("global/")) {
                     next.add(holder);
                  }
               }

               int added = 0;
               if (controller.globalRecipes != null) {
                  for (Entry<ResourceLocation, RecipeCarpentry> e : controller.globalRecipes.entrySet()) {
                     RecipeCarpentry recipe = e.getValue();
                     if (recipe != null
                        && recipe.isGlobal
                        && recipe.getResult() != null
                        && !recipe.getResult().isEmpty()
                        && recipe.getIngredients() != null
                        && !recipe.getIngredients().isEmpty()) {
                        String path = e.getKey() != null ? e.getKey().getPath() : "recipe_" + added;
                        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("customnpcs", "global/" + path.replace(':', '_'));
                        next.add(new RecipeHolder(id, recipe));
                        added++;
                     }
                  }
               }

               try {
                  manager.replaceRecipes(next);
               } catch (Exception ex) {
                  CnpcPlus.LOGGER.error("[RecipeServices] replaceRecipes failed", ex);
               }
            }
         }
      }
   }

   public static void reloadSmeltingRecipes(MinecraftServer server) {
      if (server != null && server.getRecipeManager() != null) {
         List<RecipeHolder<?>> next = new ArrayList<>();

         for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
            ResourceLocation id = holder.id();
            if (id == null
               || !"cnpcplus".equals(id.getNamespace())
               || !id.getPath().startsWith("smelting/") && !id.getPath().startsWith("blasting/") && !id.getPath().startsWith("smoking/")) {
               next.add(holder);
            }
         }

         for (SmeltingRecipeData data : SmeltingRecipeRegistry.list(server.registryAccess())) {
            for (AbstractCookingRecipe recipe : SmeltingRecipeParser.parse(data)) {
               String path = recipe.getType() == RecipeType.BLASTING ? "blasting/" : (recipe.getType() == RecipeType.SMOKING ? "smoking/" : "smelting/");
               next.add(new RecipeHolder(ResourceLocation.fromNamespaceAndPath("cnpcplus", path + data.id), recipe));
            }
         }

         server.getRecipeManager().replaceRecipes(next);
      }
   }

   public static void updateGlobalRecipe(ResourceLocation key, RecipeCarpentry recipe) {
      MinecraftServer server = CustomNpcs.Server;
      if (server != null) {
         PacketCarpentryRecipe packet = new PacketCarpentryRecipe(key, recipe == null ? new CompoundTag() : recipe.writeNBT(server.registryAccess()));

         for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (NetworkRegistry.hasChannel(player.connection, packet.type().id())) {
               PacketDistributor.sendToPlayer(player, packet, new CustomPacketPayload[0]);
            }
         }

         ResourceLocation id = ResourceLocation.fromNamespaceAndPath("customnpcs", "global/" + key.getPath());
         RecipeHolder<?> holder = recipe != null && recipe.isGlobal && !recipe.getResult().isEmpty() && !recipe.getIngredients().isEmpty()
            ? new RecipeHolder(id, recipe)
            : null;
         RecipeIndexUpdates.replace(server.getRecipeManager(), id, holder);
         RecipeDeltaPacket.broadcast(server, id, holder);
      }
   }

   public static void updateSmeltingRecipe(MinecraftServer server, int recipeId) {
      SmeltingRecipeData data = SmeltingRecipeRegistry.get(server.registryAccess(), recipeId);
      Map<String, RecipeHolder<?>> replacements = new HashMap<>();
      if (data != null) {
         for (AbstractCookingRecipe recipe : SmeltingRecipeParser.parse(data)) {
            String kind = recipe.getType() == RecipeType.BLASTING ? "blasting/" : (recipe.getType() == RecipeType.SMOKING ? "smoking/" : "smelting/");
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("cnpcplus", kind + recipeId);
            replacements.put(kind, new RecipeHolder(id, recipe));
         }
      }

      for (String kind : List.of("smelting/", "blasting/", "smoking/")) {
         ResourceLocation id = ResourceLocation.fromNamespaceAndPath("cnpcplus", kind + recipeId);
         RecipeHolder<?> holder = replacements.get(kind);
         RecipeIndexUpdates.replace(server.getRecipeManager(), id, holder);
         RecipeDeltaPacket.broadcast(server, id, holder);
      }
   }
}

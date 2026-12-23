package top.cnpcplus.smithing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.network.PacketDistributor;
import top.cnpcplus.craftingview.RecipeDeltaPacket;
import top.cnpcplus.craftingview.RecipeIndexUpdates;
import top.cnpcplus.smithing.network.PacketSmithingSync;

public final class SmithingRecipeManager {
   private static final String PREFIX = "smithing/";

   private SmithingRecipeManager() {
   }

   public static void updateRecipe(MinecraftServer server, int recipeId) {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("cnpcplus", "smithing/" + recipeId);
      SmithingRecipeData data = SmithingRecipeRegistry.get(recipeId);
      RecipeHolder<CustomSmithingRecipe> holder = data == null ? null : SmithingRecipeParser.parse(data);
      RecipeIndexUpdates.replace(server.getRecipeManager(), id, holder);
      RecipeDeltaPacket.broadcast(server, id, holder);
   }

   public static void injectAll(RecipeManager manager) {
      if (manager != null) {
         List<RecipeHolder<?>> recipes = new ArrayList<>(manager.getRecipes());
         recipes.removeIf(rx -> rx.id().getNamespace().equals("cnpcplus") && rx.id().getPath().startsWith("smithing/"));

         for (SmithingRecipeData data : SmithingRecipeRegistry.list()) {
            RecipeHolder<CustomSmithingRecipe> r = SmithingRecipeParser.parse(data);
            if (r != null) {
               recipes.add(r);
            }
         }

         manager.replaceRecipes(recipes);
      }
   }

   public static void syncToPlayers(MinecraftServer server) {
      if (server != null) {
         for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            syncToPlayers(server, p);
         }
      }
   }

   public static void syncToPlayers(MinecraftServer server, ServerPlayer target) {
      if (target != null && server != null) {
         List<SmithingRecipeData> list = SmithingRecipeRegistry.list();
         PacketDistributor.sendToPlayer(target, new PacketSmithingSync(list), new CustomPacketPayload[0]);
      }
   }

   public static void resendVanillaRecipes(MinecraftServer server) {
      if (server != null) {
         Collection<RecipeHolder<?>> all = server.getRecipeManager().getRecipes();

         for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p.containerMenu instanceof SmithingMenuAccess menu) {
               menu.cnpcplus$refreshRecipes();
               p.containerMenu.broadcastChanges();
            }

            p.connection.send(new ClientboundUpdateRecipesPacket(all));
         }
      }
   }
}

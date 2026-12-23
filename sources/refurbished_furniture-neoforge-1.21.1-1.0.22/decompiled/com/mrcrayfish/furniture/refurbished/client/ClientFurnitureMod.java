package com.mrcrayfish.furniture.refurbished.client;

import com.mrcrayfish.framework.api.client.FrameworkClientAPI;
import com.mrcrayfish.furniture.refurbished.client.registration.ParticleProviderRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.RecipeCategoryRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.ScreenRegister;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item;
import org.apache.commons.lang3.function.TriFunction;

@EventBusSubscriber(modid = "refurbished_furniture", value = Dist.CLIENT, bus = Bus.MOD)
public class ClientFurnitureMod {
   @SubscribeEvent
   private static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(ClientBootstrap::init);
   }

   @SubscribeEvent
   private static void onRegisterRenderers(RegisterRenderers event) {
      ClientBootstrap.registerBlockEntityRenderers(event::registerBlockEntityRenderer);
      ClientBootstrap.registerEntityRenderers(event::registerEntityRenderer);
      ClientBootstrap.registerRenderTypes(ItemBlockRenderTypes::setRenderLayer);
      ExtraModels.register(FrameworkClientAPI::registerStandaloneModel);
   }

   @SubscribeEvent
   private static void onRegisterMenuScreens(final RegisterMenuScreensEvent event) {
      ClientBootstrap.registerScreens(
         new ScreenRegister() {
            @Override
            public <T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> void apply(
               MenuType<T> type, TriFunction<T, Inventory, Component, U> factory
            ) {
               event.register(type, factory::apply);
            }
         }
      );
   }

   @SubscribeEvent
   private static void onRegisterParticleProviders(final RegisterParticleProvidersEvent event) {
      ClientBootstrap.registerParticleProviders(new ParticleProviderRegister() {
         @Override
         public <T extends ParticleOptions> void apply(ParticleType<T> type, ParticleProviderRegister.SpriteProvider<T> provider) {
            event.registerSpriteSet(type, provider::apply);
         }
      });
   }

   @SubscribeEvent
   private static void onRegisterBlockColors(Block event) {
      ClientBootstrap.registerBlockColors(event::register);
   }

   @SubscribeEvent
   private static void onRegisterItemColors(Item event) {
      ClientBootstrap.registerItemColors(event::register);
   }

   @SubscribeEvent
   private static void onRegisterGuiOverlays(RegisterGuiLayersEvent event) {
      ClientBootstrap.registerHudOverlays((id, overlay) -> event.registerAboveAll(id, overlay::draw));
   }

   @SubscribeEvent
   private static void onRegisterRecipeCategories(final RegisterRecipeBookCategoriesEvent event) {
      ClientBootstrap.registerRecipeBookCategories(new RecipeCategoryRegister() {
         @Override
         public void applyCategory(RecipeBookType recipeBookType, RecipeBookCategories... categories) {
            event.registerBookCategories(recipeBookType, List.of(categories));
         }

         @Override
         public void applyAggregate(RecipeBookCategories category, RecipeBookCategories... categories) {
            event.registerAggregateCategory(category, List.of(categories));
         }

         @Override
         public void applyFinder(RecipeType<?> type, Function<Recipe<?>, RecipeBookCategories> function) {
            event.registerRecipeCategoryFinder(type, holder -> function.apply(holder.value()));
         }
      });
   }
}

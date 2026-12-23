package com.duffopuffo.weatherglass.neoforge;

import com.duffopuffo.weatherglass.GlassBlocksScreen;
import com.duffopuffo.weatherglass.WeatherGlass;
import com.duffopuffo.weatherglass.WeatherGlassConfig;
import com.duffopuffo.weatherglass.WeatherGlassConfigScreen;
import com.duffopuffo.weatherglass.client.FilmLayout;
import com.duffopuffo.weatherglass.client.FilmSprites;
import com.duffopuffo.weatherglass.client.FogBlurRenderer;
import com.duffopuffo.weatherglass.client.GlassBlocks;
import com.duffopuffo.weatherglass.client.PlainGlass;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "weatherglass", dist = Dist.CLIENT)
public final class WeatherGlassNeoForge {
   public WeatherGlassNeoForge(IEventBus modBus, ModContainer container) {
      WeatherGlassConfig.get();
      GlassBlocks.modNames = id -> ModList.get().getModContainerById(id).map(c -> c.getModInfo().getDisplayName()).orElse(id);
      modBus.addListener(WeatherGlassNeoForge::wrapGlassModels);
      NeoForge.EVENT_BUS.addListener(event -> FilmSprites.tick(Minecraft.getInstance()));
      NeoForge.EVENT_BUS.addListener(event -> {
         if (event.getStage() == Stage.AFTER_LEVEL) {
            FogBlurRenderer.frame(event.getModelViewMatrix(), event.getFrustum(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
         }
      });
      FogBlurRenderer.registered();
      NeoForge.EVENT_BUS.addListener(WeatherGlassNeoForge::commands);
      NeoForge.EVENT_BUS.addListener(event -> {
         Component line = PlainGlass.tooltip(event.getItemStack());
         if (line != null) {
            event.getToolTip().add(Math.min(1, event.getToolTip().size()), line);
         }
      });
      container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory)(mod, parent) -> new WeatherGlassConfigScreen(parent));
      Consumer<Minecraft> autoTest = WeatherGlass.autoTest();
      if (autoTest != null) {
         NeoForge.EVENT_BUS.addListener(event -> autoTest.accept(Minecraft.getInstance()));
      }
   }

   private static void commands(RegisterClientCommandsEvent event) {
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)Commands.literal("weatherglass")
               .then(
                  ((LiteralArgumentBuilder)Commands.literal("glass").executes(c -> {
                        Minecraft mc = Minecraft.getInstance();
                        mc.execute(() -> mc.setScreen(new GlassBlocksScreen(null)));
                        return 1;
                     }))
                     .then(
                        Commands.literal("on")
                           .then(
                              Commands.argument("mod", StringArgumentType.word())
                                 .executes(
                                    c -> {
                                       String mod = StringArgumentType.getString(c, "mod");
                                       Minecraft mc = Minecraft.getInstance();
                                       GlassBlocks.setModState(mod, GlassBlocks.ModState.AUTO);
                                       ((CommandSourceStack)c.getSource())
                                          .sendSystemMessage(
                                             GlassBlocks.prefix()
                                                .append(
                                                   Component.translatable("weatherglass.glass.turned_on", new Object[]{GlassBlocks.modNames.apply(mod)})
                                                      .withStyle(ChatFormatting.WHITE)
                                                )
                                          );
                                       mc.execute(() -> GlassBlocks.applyChanges(mc));
                                       return 1;
                                    }
                                 )
                           )
                     )
               )
         );
   }

   private static void wrapGlassModels(ModifyBakingResult event) {
      if (!Boolean.getBoolean("weatherglass.dev.nowrap")) {
         Function<Material, TextureAtlasSprite> sprites = event.getTextureGetter();
         FilmLayout.Films films = FilmLayout.films(id -> sprites.apply(new Material(TextureAtlas.LOCATION_BLOCKS, id)));
         boolean fabricRenderer = fabricRenderer();
         GlassBlocks.startWrapping();
         event.getModels().replaceAll((id, model) -> {
            if (!"inventory".equals(id.variant()) && BuiltInRegistries.BLOCK.containsKey(id.id())) {
               Block block = (Block)BuiltInRegistries.BLOCK.get(id.id());
               if (block != Blocks.AIR && GlassBlocks.candidate(block.defaultBlockState())) {
                  GlassBlocks.wrapped(block);
                  return (BakedModel)(fabricRenderer ? new FrapiGlassModel(model, films) : new NeoGlassModel(model, films));
               } else {
                  return (BakedModel)model;
               }
            } else {
               return (BakedModel)model;
            }
         });
      }
   }

   private static boolean fabricRenderer() {
      if (!ModList.get().isLoaded("fabric_renderer_api_v1")) {
         return false;
      }

      try {
         return FrapiGlassModel.available();
      } catch (LinkageError e) {
         return false;
      }
   }
}

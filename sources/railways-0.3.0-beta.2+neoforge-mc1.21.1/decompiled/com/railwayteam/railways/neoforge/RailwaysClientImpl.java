package com.railwayteam.railways.neoforge;

import com.mojang.brigadier.CommandDispatcher;
import com.railwayteam.railways.RailwaysClient;
import com.railwayteam.railways.content.conductor.ConductorCapHumanoidLayer;
import com.railwayteam.railways.content.conductor.ConductorRenderer;
import com.railwayteam.railways.content.coupling.coupler.TrackCouplerRenderer;
import com.railwayteam.railways.content.fuel.psi.PortableFuelInterfaceBlockEntity;
import com.railwayteam.railways.content.fuel.tank.FuelTankRenderer;
import com.railwayteam.railways.content.semaphore.SemaphoreRenderer;
import com.railwayteam.railways.content.smokestack.block.renderer.DieselSmokeStackRenderer;
import com.railwayteam.railways.content.switches.TrackSwitchRenderer;
import com.railwayteam.railways.neoforge.client.track.FullShapeDestroyEffects;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CREntities;
import com.railwayteam.railways.registry.CRParticleTypes;
import com.railwayteam.railways.registry.neoforge.CRBlockEntitiesImpl;
import com.simibubi.create.content.contraptions.actors.psi.PSIVisual;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorRenderer;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlockEntity;
import com.simibubi.create.content.trains.bogey.BogeyBlockEntityRenderer;
import com.simibubi.create.content.trains.bogey.BogeyBlockEntityVisual;
import com.simibubi.create.content.trains.track.TrackBlock;
import dev.engine_room.flywheel.api.visualization.VisualizerRegistry;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@EventBusSubscriber(Dist.CLIENT)
public class RailwaysClientImpl {
   private static boolean clientGameEventsRegistered = false;
   private static final Set<Consumer<CommandDispatcher<SharedSuggestionProvider>>> clientCommandConsumers = new HashSet<>();
   private static final Map<ModelLayerLocation, Supplier<LayerDefinition>> modelLayers = new HashMap<>();
   private static final List<RailwaysClientImpl.PackInfo> packs = new ArrayList<>();

   public static void init() {
      RailwaysClient.init();
      RailwaysImpl.bus.addListener(RailwaysClientImpl::onModelLayerRegistration);
      RailwaysImpl.bus.addListener(RailwaysClientImpl::onModelAdditionalRegistration);
      RailwaysImpl.bus.addListener(RailwaysClientImpl::onBuiltinPackRegistration);
      RailwaysImpl.bus.addListener(RailwaysClientImpl::onParticleProviderRegistration);
      RailwaysImpl.bus.addListener(RailwaysClientImpl::onRendererRegistration);
      RailwaysImpl.bus.addListener(RailwaysClientImpl::onAddLayers);
      RailwaysImpl.bus.addListener(RailwaysClientImpl::onClientExtensionsRegistration);
      RailwaysImpl.bus.addListener(RailwaysClientImpl::onBlockColorHandlerRegistration);
      RailwaysImpl.bus.addListener(RailwaysClientImpl::onClientSetup);
   }

   private static void onModelAdditionalRegistration(RegisterAdditional event) {
      CRBlockPartials.registerAdditionalModels(rl -> event.register(ModelResourceLocation.standalone(rl)));
   }

   private static void onBlockColorHandlerRegistration(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event) {
      event.register(CopycatBlock.wrappedColor(), new Block[]{(Block)CRBlocks.COPYCAT_HEADSTOCK.get(), (Block)CRBlocks.COPYCAT_HEADSTOCK_BARS.get()});
   }

   private static void onAddLayers(AddLayers event) {
      for (Model skin : event.getSkins()) {
         if (event.getSkin(skin) instanceof PlayerRenderer playerRenderer) {
            playerRenderer.addLayer(new ConductorCapHumanoidLayer(playerRenderer));
         }
      }

      if (event.getRenderer(EntityType.ARMOR_STAND) instanceof ArmorStandRenderer armorStandRenderer) {
         armorStandRenderer.addLayer(new ConductorCapHumanoidLayer(armorStandRenderer));
      }
   }

   private static void onClientExtensionsRegistration(RegisterClientExtensionsEvent event) {
      List<Block> blocks = new ArrayList<>();
      BuiltInRegistries.BLOCK.entrySet().forEach(entry -> {
         ResourceLocation id = ((ResourceKey)entry.getKey()).location();
         Block block = (Block)entry.getValue();
         if ("railways".equals(id.getNamespace()) && block instanceof TrackBlock) {
            blocks.add(block);
         }
      });
      if (!blocks.isEmpty()) {
         event.registerBlock(FullShapeDestroyEffects.INSTANCE, blocks.toArray(Block[]::new));
      }
   }

   private static void onParticleProviderRegistration(RegisterParticleProvidersEvent event) {
      CRParticleTypes.registerFactories(event);
   }

   private static void onRendererRegistration(RegisterRenderers event) {
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntities.SEMAPHORE.get(), SemaphoreRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntities.ANDESITE_SWITCH.get(), TrackSwitchRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntities.BRASS_SWITCH.get(), TrackSwitchRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntities.PALETTES_SLIDING_DOOR.get(), SlidingDoorRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntities.DIESEL_SMOKE_STACK.get(), DieselSmokeStackRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntitiesImpl.FUEL_TANK.get(), FuelTankRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntities.TRACK_COUPLER.get(), TrackCouplerRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntities.BOGEY.get(), BogeyBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntities.MONO_BOGEY.get(), BogeyBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntities.INVISIBLE_BOGEY.get(), BogeyBlockEntityRenderer::new);
      event.registerBlockEntityRenderer((BlockEntityType)CRBlockEntities.INVISIBLE_MONO_BOGEY.get(), BogeyBlockEntityRenderer::new);
      event.registerEntityRenderer((EntityType)CREntities.CONDUCTOR.get(), ConductorRenderer::new);
      event.registerEntityRenderer((EntityType)CREntities.CART_BLOCK.get(), ctx -> new MinecartRenderer(ctx, ModelLayers.MINECART));
      event.registerEntityRenderer((EntityType)CREntities.CART_JUKEBOX.get(), ctx -> new MinecartRenderer(ctx, ModelLayers.MINECART));
   }

   private static void onClientSetup(FMLClientSetupEvent event) {
      if (!clientGameEventsRegistered) {
         clientGameEventsRegistered = true;
      }

      event.enqueueWork(
         () -> {
            SimpleBlockEntityVisualizer<AbstractBogeyBlockEntity> visualizer = new SimpleBlockEntityVisualizer(BogeyBlockEntityVisual::new, be -> true);
            VisualizerRegistry.setVisualizer((BlockEntityType)CRBlockEntities.BOGEY.get(), visualizer);
            VisualizerRegistry.setVisualizer((BlockEntityType)CRBlockEntities.MONO_BOGEY.get(), visualizer);
            VisualizerRegistry.setVisualizer((BlockEntityType)CRBlockEntities.INVISIBLE_BOGEY.get(), visualizer);
            VisualizerRegistry.setVisualizer((BlockEntityType)CRBlockEntities.INVISIBLE_MONO_BOGEY.get(), visualizer);
            SimpleBlockEntityVisualizer<PortableFuelInterfaceBlockEntity> psiVisualizer = new SimpleBlockEntityVisualizer(
               (visualizationContext, be, partialTick) -> new PSIVisual(visualizationContext, be, partialTick), be -> true
            );
            VisualizerRegistry.setVisualizer((BlockEntityType)CRBlockEntitiesImpl.PORTABLE_FUEL_INTERFACE.get(), psiVisualizer);
         }
      );
   }

   public static void registerClientCommands(Consumer<CommandDispatcher<SharedSuggestionProvider>> consumer) {
      clientCommandConsumers.add(consumer);
   }

   @SubscribeEvent
   public static void onClientCommandRegistration(RegisterClientCommandsEvent event) {
      CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
      CommandDispatcher<SharedSuggestionProvider> casted = dispatcher;
      clientCommandConsumers.forEach(consumer -> consumer.accept(casted));
   }

   public static void registerModelLayer(ModelLayerLocation layer, Supplier<LayerDefinition> definition) {
      modelLayers.put(layer, definition);
   }

   public static void onModelLayerRegistration(RegisterLayerDefinitions event) {
      modelLayers.forEach(event::registerLayerDefinition);
      modelLayers.clear();
   }

   public static void registerBuiltinPack(String id, String name) {
      packs.add(new RailwaysClientImpl.PackInfo(id, name));
   }

   public static void onBuiltinPackRegistration(AddPackFindersEvent event) {
      packs.clear();
   }

   private record PackInfo(String id, String name) {
   }
}

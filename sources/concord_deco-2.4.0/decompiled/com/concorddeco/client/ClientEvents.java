package com.concorddeco.client;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.HandheldDecoItem;
import com.concorddeco.block.PaintableBlock;
import com.concorddeco.block.WeaponBoxBlock;
import com.concorddeco.client.handheld.HandheldModel;
import com.concorddeco.client.model.SlicedBakedModel;
import com.concorddeco.client.model.TransformedBakedModel;
import com.concorddeco.client.model.WallHungModel;
import com.concorddeco.client.wire.WireClient;
import com.concorddeco.client.wire.WireRenderer;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlockEntities;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.menu.ModMenus;
import com.concorddeco.platform.Hud;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Map;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = "concord_deco", bus = Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(() -> {
         for (DecoBlock block : ModBlocks.all()) {
            RenderType type = switch (block.renderLayer()) {
               case SOLID -> null;
               case CUTOUT -> RenderType.cutout();
               case CUTOUT_MIPPED -> RenderType.cutoutMipped();
               case TRANSLUCENT -> RenderType.translucent();
            };
            if (type != null) {
               ItemBlockRenderTypes.setRenderLayer(block.get(), type);
            }
         }
      });
   }

   @SubscribeEvent
   public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
      event.register(ModMenus.WORKBENCH.get(), WorkbenchScreen::new);
      event.register(ModMenus.CRATE.get(), CrateScreen::new);
      event.register(ModMenus.PAINT_WORKBENCH.get(), PaintWorkbenchScreen::new);
      event.register(ModMenus.FIELD_KITCHEN.get(), FieldKitchenScreen::new);
   }

   @SubscribeEvent
   public static void onRegisterBlockColors(Block event) {
      for (DecoBlock block : ModBlocks.all()) {
         if (block.get() instanceof PaintableBlock) {
            event.register(
               (state, level, pos, tintIndex) -> PaintedBlocks.blockColor(state, tintIndex), new net.minecraft.world.level.block.Block[]{block.get()}
            );
         }
      }
   }

   @SubscribeEvent
   public static void onRegisterItemColors(Item event) {
      for (DecoBlock block : ModBlocks.all()) {
         if (block.get() instanceof PaintableBlock) {
            event.register(PaintedBlocks::itemColor, new ItemLike[]{block.asItem()});
         }
      }
   }

   @SubscribeEvent
   public static void onRegisterRenderers(RegisterRenderers event) {
      for (DecoBlock block : ModBlocks.all()) {
         if (block.isAnimated()) {
            event.registerBlockEntityRenderer(
               block.animatedType(),
               context -> (BlockEntityRenderer)(block.get() instanceof WeaponBoxBlock ? new WeaponBoxRenderer(block) : new AnimatedBlockRenderer(block))
            );
         }
      }

      event.registerBlockEntityRenderer(ModBlockEntities.WIRE_POST.get(), context -> new WireRenderer());
      event.registerBlockEntityRenderer(ModBlockEntities.PERISCOPE.get(), context -> new PeriscopeRenderer());
      event.registerBlockEntityRenderer(ModBlockEntities.PERISCOPE_PART.get(), context -> new PeriscopeRenderer());
   }

   @SubscribeEvent
   public static void onRegisterOverlays(RegisterGuiLayersEvent event) {
      event.registerAbove(VanillaGuiLayers.CROSSHAIR, Hud.id("wire_cutting"), Hud.overlay(WireClient::renderOverlay));
      event.registerAbove(VanillaGuiLayers.CROSSHAIR, Hud.id("wire_snag"), Hud.overlay(WireClient::renderSnagOverlay));
   }

   @SubscribeEvent
   public static void onModifyBakingResult(ModifyBakingResult event) {
      Map<ModelResourceLocation, BakedModel> models = event.getModels();

      for (DecoBlock definition : ModBlocks.all()) {
         if (definition.asItem() instanceof HandheldDecoItem) {
            ModelResourceLocation location = new ModelResourceLocation(BuiltInRegistries.ITEM.getKey(definition.asItem()), "inventory");
            BakedModel model = models.get(location);
            if (model != null) {
               models.put(location, new HandheldModel(model));
            }
         }
      }

      for (DecoBlock definition : ModBlocks.all()) {
         if (definition.get() instanceof DecoStructureBlock block && !definition.isAnimated()) {
            boolean sliced = definition.parts().isEmpty() && block.decoShape().cellCount() > 1;
            boolean transformed = block.transformsModel();
            UnmodifiableIterator var7 = block.getStateDefinition().getPossibleStates().iterator();

            while (var7.hasNext()) {
               BlockState state = (BlockState)var7.next();
               ModelResourceLocation location = BlockModelShaper.stateToModelLocation(state);
               BakedModel model = models.get(location);
               if (model != null) {
                  if (sliced) {
                     Direction facing = (Direction)state.getValue(DecoStructureBlock.FACING);
                     int cell = block.cellOf(state);
                     model = new SlicedBakedModel(model, state, block.decoShape().offset(facing, cell), block.decoShape().region(facing, cell));
                  }

                  if (transformed) {
                     model = new TransformedBakedModel(model, state, block.modelCopies(state));
                  }

                  BakedModel hung = WallHungModel.wrap(model, block, state);
                  if (hung != null) {
                     model = hung;
                  }

                  if (model != models.get(location)) {
                     models.put(location, model);
                  }
               }
            }
         }
      }
   }
}

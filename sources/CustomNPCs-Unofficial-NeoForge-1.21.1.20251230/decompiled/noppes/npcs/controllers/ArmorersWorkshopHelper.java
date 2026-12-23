package noppes.npcs.controllers;

import com.google.common.collect.Lists;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.neoforged.fml.ModList;
import noppes.npcs.client.renderer.RenderCustomNpc;

public class ArmorersWorkshopHelper {
   public static boolean Enabled = ModList.get().isLoaded("armourers_workshop");

   public static void onLayerAddEvent(LivingEntityRenderer<?, ?> renderer, RenderLayer<?, ?> layer) {
      if (renderer instanceof RenderCustomNpc<?, ?> renderCustomNpc) {
         if (renderCustomNpc.npclayers == null) {
            renderCustomNpc.npclayers = Lists.newArrayList();
         }

         renderCustomNpc.npclayers.add(layer);
      }
   }

   public static void onLayerRemoveEvent(LivingEntityRenderer<?, ?> renderer, RenderLayer<?, ?> layer) {
      if (renderer instanceof RenderCustomNpc<?, ?> renderCustomNpc) {
         List<? extends RenderLayer<?, ?>> layers = renderCustomNpc.npclayers;
         if (layers == null) {
            return;
         }

         for (int i = 0; i < layers.size(); i++) {
            if (layers.get(i) == layer) {
               layers.remove(i);
               i--;
            }
         }
      }
   }

   public static void register() {
      if (Enabled) {
         try {
            Class<?> addEvent = Class.forName("moe.plushie.armourers_workshop.api.event.client.AddRendererLayerEvent");
            Method addEventGetRenderer = addEvent.getMethod("getRenderer");
            Method addEventGetLayer = addEvent.getMethod("getLayer");
            Class<?> removeEvent = Class.forName("moe.plushie.armourers_workshop.api.event.client.RemoveRendererLayerEvent");
            Method removeEventGetRenderer = removeEvent.getMethod("getRenderer");
            Method removeEventGetLayer = removeEvent.getMethod("getLayer");
            Class<?> eventBus = Class.forName("moe.plushie.armourers_workshop.api.event.EventBus");
            Method eventBusRegister = eventBus.getMethod("register", Class.class, Consumer.class);
            eventBusRegister.invoke(eventBus, addEvent, (Consumer<Object>)event -> {
               try {
                  Object renderer = addEventGetRenderer.invoke(event);
                  Object layer = addEventGetLayer.invoke(event);
                  onLayerAddEvent((LivingEntityRenderer<?, ?>)renderer, (RenderLayer<?, ?>)layer);
               } catch (Exception var5x) {
               }
            });
            eventBusRegister.invoke(eventBus, removeEvent, (Consumer<Object>)event -> {
               try {
                  Object renderer = removeEventGetRenderer.invoke(event);
                  Object layer = removeEventGetLayer.invoke(event);
                  onLayerRemoveEvent((LivingEntityRenderer<?, ?>)renderer, (RenderLayer<?, ?>)layer);
               } catch (Exception var5x) {
               }
            });
         } catch (Exception var8) {
         }
      }
   }
}

package com.moulberry.axiom.mixin.world_properties;

import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.editor.EditorWarningType;
import com.moulberry.axiom.packets.AxiomClientboundEditorWarning;
import com.moulberry.axiom.packets.AxiomClientboundSetWorldProperty;
import com.moulberry.axiom.world_properties.DefaultServerWorldProperties;
import com.moulberry.axiom.world_properties.WorldPropertyDataType;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import net.minecraft.class_1928;
import net.minecraft.class_3222;
import net.minecraft.class_1928.class_4310;
import net.minecraft.class_1928.class_4312;
import net.minecraft.class_1928.class_4313;
import net.minecraft.class_1928.class_4314;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1928.class)
public class MixinGameRules {
   @Shadow
   @Final
   private static Map<class_4313<?>, class_4314<?>> field_9197;

   @Inject(method = "<clinit>", at = @At("RETURN"))
   private static void staticInitEnd(CallbackInfo ci) {
      for (Entry<class_4313<?>, class_4314<?>> entry : field_9197.entrySet()) {
         if (entry.getKey() == class_1928.field_19390) {
            class_4314<class_4310> type = (class_4314<class_4310>)entry.getValue();
            BiConsumer<MinecraftServer, class_4310> callback = type.field_19416;
            type.field_19416 = (server, booleanValue) -> {
               callback.accept(server, booleanValue);
               AxiomClientboundSetWorldProperty packet = new AxiomClientboundSetWorldProperty(
                  DefaultServerWorldProperties.MOB_SPAWNING,
                  WorldPropertyDataType.BOOLEAN.getTypeId(),
                  WorldPropertyDataType.BOOLEAN.serialize(booleanValue.method_20753())
               );

               for (class_3222 player : server.method_3760().method_14571()) {
                  if (AxiomServer.canUseAxiom(player)) {
                     packet.send(player);
                  }
               }
            };
         } else if (entry.getKey() == class_1928.field_19387) {
            class_4314<class_4310> type = (class_4314<class_4310>)entry.getValue();
            BiConsumer<MinecraftServer, class_4310> callback = type.field_19416;
            type.field_19416 = (server, booleanValue) -> {
               callback.accept(server, booleanValue);
               AxiomClientboundSetWorldProperty packet = new AxiomClientboundSetWorldProperty(
                  DefaultServerWorldProperties.FIRE_TICK,
                  WorldPropertyDataType.BOOLEAN.getTypeId(),
                  WorldPropertyDataType.BOOLEAN.serialize(booleanValue.method_20753())
               );

               for (class_3222 player : server.method_3760().method_14571()) {
                  if (AxiomServer.canUseAxiom(player)) {
                     packet.send(player);
                  }
               }
            };
         } else if (entry.getKey() == class_1928.field_19399) {
            class_4314<class_4312> type = (class_4314<class_4312>)entry.getValue();
            BiConsumer<MinecraftServer, class_4312> callback = type.field_19416;
            type.field_19416 = (server, integerValue) -> {
               callback.accept(server, integerValue);
               AxiomClientboundSetWorldProperty packet = new AxiomClientboundSetWorldProperty(
                  DefaultServerWorldProperties.RANDOM_TICK_SPEED,
                  WorldPropertyDataType.INTEGER.getTypeId(),
                  WorldPropertyDataType.INTEGER.serialize(integerValue.method_20763())
               );

               for (class_3222 player : server.method_3760().method_14571()) {
                  if (AxiomServer.canUseAxiom(player)) {
                     packet.send(player);
                  }
               }
            };
         } else if (entry.getKey() == class_1928.field_19406) {
            class_4314<class_4310> type = (class_4314<class_4310>)entry.getValue();
            BiConsumer<MinecraftServer, class_4310> callback = type.field_19416;
            type.field_19416 = (server, booleanValue) -> {
               callback.accept(server, booleanValue);
               AxiomClientboundSetWorldProperty packet = new AxiomClientboundSetWorldProperty(
                  DefaultServerWorldProperties.PAUSE_WEATHER,
                  WorldPropertyDataType.BOOLEAN.getTypeId(),
                  WorldPropertyDataType.BOOLEAN.serialize(!booleanValue.method_20753())
               );

               for (class_3222 player : server.method_3760().method_14571()) {
                  if (AxiomServer.canUseAxiom(player)) {
                     packet.send(player);
                  }
               }
            };
         } else if (entry.getKey() == class_1928.field_19402) {
            class_4314<class_4310> type = (class_4314<class_4310>)entry.getValue();
            BiConsumer<MinecraftServer, class_4310> callback = type.field_19416;
            type.field_19416 = (server, booleanValue) -> {
               callback.accept(server, booleanValue);
               AxiomClientboundEditorWarning packet = new AxiomClientboundEditorWarning(
                  EditorWarningType.SPECTATORS_GENERATE_CHUNKS, !booleanValue.method_20753()
               );

               for (class_3222 player : server.method_3760().method_14571()) {
                  if (AxiomServer.canUseAxiom(player)) {
                     packet.send(player);
                  }
               }
            };
         }
      }
   }
}

package com.moulberry.axiom.annotations;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.annotations.data.AnnotationData;
import com.moulberry.axiom.hooks.ServerLevelExt;
import com.moulberry.axiom.packets.AxiomClientboundAnnotationUpdate;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.class_18;
import net.minecraft.class_2487;
import net.minecraft.class_2540;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_18.class_8645;
import net.minecraft.class_7225.class_7874;

public class ServerAnnotations extends class_18 {
   private final LinkedHashMap<UUID, AnnotationData> annotations = new LinkedHashMap<>();
   private static final class_8645<ServerAnnotations> FACTORY = new class_8645(ServerAnnotations::new, ServerAnnotations::read, null);

   private static ServerAnnotations read(class_2487 tag, class_7874 provider) {
      ServerAnnotations serverAnnotations = new ServerAnnotations();

      for (String key : tag.method_10541()) {
         try {
            UUID uuid = UUID.fromString(key);
            byte[] bytes = VersionUtilsNbt.helperCompoundTagGetByteArray(tag, key).get();
            AnnotationData annotation = AnnotationData.read(new class_2540(Unpooled.wrappedBuffer(bytes)));
            serverAnnotations.annotations.put(uuid, annotation);
         } catch (Exception e) {
            Axiom.LOGGER.error("Error reading annotation", e);
         }
      }

      return serverAnnotations;
   }

   public class_2487 method_75(class_2487 compoundTag, class_7874 provider) {
      class_2540 friendlyByteBuf = new class_2540(Unpooled.buffer());

      for (Entry<UUID, AnnotationData> entry : this.annotations.entrySet()) {
         try {
            friendlyByteBuf.method_52990(0);
            entry.getValue().write(friendlyByteBuf);
            byte[] bytes = new byte[friendlyByteBuf.writerIndex()];
            friendlyByteBuf.method_52952(0, bytes);
            compoundTag.method_10570(entry.getKey().toString(), bytes);
         } catch (Exception e) {
            Axiom.LOGGER.error("Error writing annotation", e);
         }
      }

      return compoundTag;
   }

   public static void sendAll(class_3218 serverLevel, class_3222 player) {
      ServerAnnotations serverAnnotations = (ServerAnnotations)serverLevel.method_14178().method_17981().method_20786(FACTORY, "axiom_annotations");
      List<AnnotationUpdateAction> actions = new ArrayList<>();
      actions.add(new AnnotationUpdateAction.ClearAllAnnotations());
      if (serverAnnotations != null) {
         for (Entry<UUID, AnnotationData> entry : serverAnnotations.annotations.entrySet()) {
            actions.add(new AnnotationUpdateAction.CreateAnnotation(entry.getKey(), entry.getValue()));
         }
      }

      new AxiomClientboundAnnotationUpdate(actions).send(player);
   }

   public static void handleUpdates(class_3218 serverLevel, List<AnnotationUpdateAction> actions) {
      ServerAnnotations serverAnnotations = (ServerAnnotations)serverLevel.method_14178().method_17981().method_17924(FACTORY, "axiom_annotations");

      for (AnnotationUpdateAction action : actions) {
         if (action instanceof AnnotationUpdateAction.CreateAnnotation create) {
            serverAnnotations.annotations.put(create.uuid(), create.annotationData());
            serverAnnotations.method_80();
         } else if (action instanceof AnnotationUpdateAction.DeleteAnnotation delete) {
            AnnotationData removed = serverAnnotations.annotations.remove(delete.uuid());
            if (removed != null) {
               serverAnnotations.method_80();
            }
         } else if (action instanceof AnnotationUpdateAction.MoveAnnotation move) {
            AnnotationData annotation = serverAnnotations.annotations.get(move.uuid());
            if (annotation != null) {
               annotation.setPosition(move.to());
               serverAnnotations.method_80();
            }
         } else if (action instanceof AnnotationUpdateAction.ClearAllAnnotations) {
            if (!serverAnnotations.annotations.isEmpty()) {
               serverAnnotations.annotations.clear();
               serverAnnotations.method_80();
            }
         } else {
            if (!(action instanceof AnnotationUpdateAction.RotateAnnotation rotate)) {
               throw new UnsupportedOperationException("Unknown action: " + action.getClass());
            }

            AnnotationData annotation = serverAnnotations.annotations.get(rotate.uuid());
            if (annotation != null) {
               annotation.setRotation(rotate.to());
               serverAnnotations.method_80();
            }
         }
      }

      AxiomClientboundAnnotationUpdate packet = new AxiomClientboundAnnotationUpdate(actions);
      ((ServerLevelExt)serverLevel).axiom$sendToAxiomPlayers(packet);
   }
}

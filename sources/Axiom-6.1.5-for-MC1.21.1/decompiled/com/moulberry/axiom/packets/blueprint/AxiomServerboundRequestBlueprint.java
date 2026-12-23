package com.moulberry.axiom.packets.blueprint;

import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.blueprint.RawBlueprint;
import com.moulberry.axiom.blueprint.ServerBlueprintManager;
import com.moulberry.axiom.blueprint.ServerBlueprintRegistry;
import com.moulberry.axiom.packets.AxiomServerboundPacket;
import com.moulberry.axiom.restrictions.AxiomPermission;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundRequestBlueprint implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:request_blueprint");
   private final String path;

   public AxiomServerboundRequestBlueprint(String path) {
      this.path = path;
   }

   public AxiomServerboundRequestBlueprint(class_2540 friendlyByteBuf) {
      this.path = friendlyByteBuf.method_19772();
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10814(this.path);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (!AxiomServer.supportsServerBlueprints()) {
         if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.BLUEPRINT_REQUEST)) {
            ServerBlueprintRegistry registry = ServerBlueprintManager.getRegistry();
            if (registry != null) {
               RawBlueprint rawBlueprint = registry.blueprints().get(this.path);
               if (rawBlueprint != null) {
                  new AxiomClientboundResponseBlueprint(this.path, rawBlueprint).send(player);
               }
            }
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundRequestBlueprint::new);
   }
}

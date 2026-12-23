package com.moulberry.axiom.packets.blueprint;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.blueprint.BlueprintIo;
import com.moulberry.axiom.blueprint.RawBlueprint;
import com.moulberry.axiom.blueprint.ServerBlueprintManager;
import com.moulberry.axiom.blueprint.ServerBlueprintRegistry;
import com.moulberry.axiom.packets.AxiomServerboundPacket;
import com.moulberry.axiom.restrictions.AxiomPermission;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundUploadBlueprint implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:upload_blueprint");
   private final String path;
   private final RawBlueprint rawBlueprint;

   public AxiomServerboundUploadBlueprint(String path, RawBlueprint rawBlueprint) {
      this.path = path;
      this.rawBlueprint = rawBlueprint;
   }

   public AxiomServerboundUploadBlueprint(class_2540 friendlyByteBuf) {
      this.path = friendlyByteBuf.method_19772();
      this.rawBlueprint = RawBlueprint.read(friendlyByteBuf);
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10814(this.path);
      RawBlueprint.write(friendlyByteBuf, this.rawBlueprint);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServer.supportsServerBlueprints()) {
         if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.BLUEPRINT_UPLOAD)) {
            ServerBlueprintRegistry registry = ServerBlueprintManager.getRegistry();
            if (registry != null) {
               String pathStr = this.path;
               pathStr = pathStr.replace("\\", "/");
               if (pathStr.endsWith(".bp") && !pathStr.contains("..") && pathStr.startsWith("/")) {
                  pathStr = pathStr.substring(1);
                  Path relative = Path.of(pathStr).normalize();
                  if (!relative.isAbsolute()) {
                     Path path = Axiom.getInstance().getBlueprintDirectory().resolve(relative);

                     try {
                        Files.createDirectories(path.getParent());
                     } catch (IOException e) {
                        return;
                     }

                     try (OutputStream outputStream = new BufferedOutputStream(Files.newOutputStream(path))) {
                        BlueprintIo.writeRaw(outputStream, this.rawBlueprint);
                     } catch (IOException e) {
                        return;
                     }

                     registry.blueprints().put("/" + pathStr.substring(0, pathStr.length() - 3), this.rawBlueprint);
                     ServerBlueprintManager.sendManifest(server.method_3760().method_14571());
                  }
               }
            }
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundUploadBlueprint::new);
   }
}

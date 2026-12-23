package com.moulberry.axiom.packets.blueprint;

import com.moulberry.axiom.blueprint.BlueprintIo;
import com.moulberry.axiom.blueprint.RawBlueprint;
import com.moulberry.axiom.editor.windows.clipboard.BlueprintBrowserWindow;
import com.moulberry.axiom.packets.AxiomClientboundPacket;
import java.io.IOException;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundResponseBlueprint implements AxiomClientboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:response_blueprint");
   private final String path;
   private final RawBlueprint blueprint;

   public AxiomClientboundResponseBlueprint(String path, RawBlueprint blueprint) {
      this.path = path;
      this.blueprint = blueprint;
   }

   public AxiomClientboundResponseBlueprint(class_2540 friendlyByteBuf) {
      this.path = friendlyByteBuf.method_19772();
      this.blueprint = RawBlueprint.read(friendlyByteBuf);
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10814(this.path);
      RawBlueprint.write(friendlyByteBuf, this.blueprint);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      if (this.path.equals(BlueprintBrowserWindow.pendingServerBlueprintDownload)) {
         try {
            BlueprintBrowserWindow.pendingServerBlueprintResult = BlueprintIo.createFromRaw(this.blueprint);
         } catch (IOException ignored) {
            BlueprintBrowserWindow.pendingServerBlueprintDownload = null;
         }
      }
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundResponseBlueprint::new);
   }
}

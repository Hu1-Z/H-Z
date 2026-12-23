package com.moulberry.axiom.packets;

import com.moulberry.axiom.tools.ServerHeightmaps;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundAddServerHeightmap implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:add_server_heightmap");
   private final String name;
   private final BufferedImage bufferedImage;

   public AxiomClientboundAddServerHeightmap(String name, BufferedImage bufferedImage) {
      this.name = name;
      this.bufferedImage = bufferedImage;
   }

   public AxiomClientboundAddServerHeightmap(class_2540 friendlyByteBuf) {
      this.name = friendlyByteBuf.method_19772();
      byte[] pngData = friendlyByteBuf.method_10795();

      try {
         this.bufferedImage = ImageIO.read(new ByteArrayInputStream(pngData));
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10814(this.name);

      try {
         ByteArrayOutputStream baos = new ByteArrayOutputStream();
         ImageIO.write(this.bufferedImage, "PNG", baos);
         friendlyByteBuf.method_10813(baos.toByteArray());
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      ServerHeightmaps.add(this.name, this.bufferedImage);
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundAddServerHeightmap::new);
   }
}

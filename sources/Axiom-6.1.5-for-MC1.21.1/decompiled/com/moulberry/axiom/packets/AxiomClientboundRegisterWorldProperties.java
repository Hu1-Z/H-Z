package com.moulberry.axiom.packets;

import com.moulberry.axiom.utils.NetworkHelper;
import com.moulberry.axiom.world_properties.WorldPropertyCategory;
import com.moulberry.axiom.world_properties.client.ClientWorldPropertiesRegistry;
import com.moulberry.axiom.world_properties.client.ClientWorldProperty;
import com.moulberry.axiom.world_properties.server.ServerWorldProperty;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundRegisterWorldProperties implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:register_world_properties");
   private final LinkedHashMap<WorldPropertyCategory, List<ClientWorldProperty<?>>> clientProperties;
   private final LinkedHashMap<WorldPropertyCategory, List<ServerWorldProperty<?>>> serverProperties;

   public AxiomClientboundRegisterWorldProperties(LinkedHashMap<WorldPropertyCategory, List<ServerWorldProperty<?>>> properties) {
      this.serverProperties = new LinkedHashMap<>(properties);
      this.clientProperties = null;
   }

   public AxiomClientboundRegisterWorldProperties(class_2540 friendlyByteBuf) {
      int count = friendlyByteBuf.method_10816();
      this.clientProperties = new LinkedHashMap<>();

      for (int i = 0; i < count; i++) {
         WorldPropertyCategory category = WorldPropertyCategory.read(friendlyByteBuf);
         List<ClientWorldProperty<?>> properties = NetworkHelper.readList(friendlyByteBuf, ClientWorldProperty::read);
         this.clientProperties.put(category, properties);
      }

      this.serverProperties = null;
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10804(this.serverProperties.size());

      for (Entry<WorldPropertyCategory, List<ServerWorldProperty<?>>> entry : this.serverProperties.entrySet()) {
         entry.getKey().write(friendlyByteBuf);
         NetworkHelper.writeCollection(friendlyByteBuf, entry.getValue(), (buf, p) -> p.write(buf));
      }
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      ClientWorldPropertiesRegistry.loadAll(this.clientProperties);
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundRegisterWorldProperties::new);
   }
}

package com.moulberry.axiom.packets;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.utils.NetworkHelper;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundIgnoreDisplayEntities implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:ignore_display_entities");
   private final Set<UUID> ignoredEntities;

   public AxiomClientboundIgnoreDisplayEntities(Set<UUID> ignoredEntities) {
      this.ignoredEntities = Set.copyOf(ignoredEntities);
   }

   public AxiomClientboundIgnoreDisplayEntities(class_2540 friendlyByteBuf) {
      this.ignoredEntities = NetworkHelper.readLinkedHashSet(friendlyByteBuf, buf -> buf.method_10790());
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      NetworkHelper.writeCollection(friendlyByteBuf, this.ignoredEntities, (buf, uuid) -> buf.method_10797(uuid));
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      AxiomClient.ignoredDisplayEntities = this.ignoredEntities;
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundIgnoreDisplayEntities::new);
   }
}

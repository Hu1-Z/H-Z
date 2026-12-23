package com.moulberry.axiom.packets;

import com.moulberry.axiom.marker.MarkerData;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.utils.NetworkHelper;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundMarkerData implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:marker_data");
   public final List<MarkerData> entries;
   public final Set<UUID> removedMarkers;

   public AxiomClientboundMarkerData(List<MarkerData> entries, Set<UUID> removedMarkers) {
      this.entries = List.copyOf(entries);
      this.removedMarkers = Set.copyOf(removedMarkers);
   }

   public AxiomClientboundMarkerData(class_2540 friendlyByteBuf) {
      this.entries = NetworkHelper.readList(friendlyByteBuf, MarkerData::read);
      this.removedMarkers = NetworkHelper.readLinkedHashSet(friendlyByteBuf, buf -> buf.method_10790());
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      NetworkHelper.writeCollection(friendlyByteBuf, this.entries, MarkerData::write);
      NetworkHelper.writeCollection(friendlyByteBuf, this.removedMarkers, (buf, uuid) -> buf.method_10797(uuid));
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      MarkerEntityManipulator.update(this);
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundMarkerData::new);
   }
}

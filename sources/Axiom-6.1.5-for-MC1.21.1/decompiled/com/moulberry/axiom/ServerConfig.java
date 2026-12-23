package com.moulberry.axiom;

import com.moulberry.axiom.packets.AxiomServerboundPacket;
import com.moulberry.axiom.utils.NetworkHelper;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.class_2248;
import net.minecraft.class_2540;
import net.minecraft.class_2960;

public record ServerConfig(
   int blueprintVersion,
   int tunnelSplitSize,
   int maximumTunnelPacketSize,
   Set<class_2248> blocksWithCustomData,
   Set<class_2248> ignoreRotationSet,
   Set<class_2960> supportedServerboundAxiomPackets
) {
   public static final int TUNNEL_SPLIT_SIZE = 31000;
   public static final int MAXIMUM_TUNNEL_PACKET_SIZE = 2097152;

   public static ServerConfig createDefault() {
      return new ServerConfig(2, 31000, 2097152, Set.of(), Set.of(), AxiomServerboundPacket.REGISTERED.keySet());
   }

   public void write(class_2540 buf) {
      buf.method_52997(0);
      buf.method_10804(this.blueprintVersion);
      buf.method_53002(this.tunnelSplitSize);
      buf.method_53002(this.maximumTunnelPacketSize);
      NetworkHelper.writeCollection(buf, this.blocksWithCustomData, NetworkHelper::writeBlock);
      NetworkHelper.writeCollection(buf, this.ignoreRotationSet, NetworkHelper::writeBlock);
      NetworkHelper.writeCollection(buf, this.supportedServerboundAxiomPackets, class_2540::method_10812);
   }

   public static ServerConfig read(class_2540 buf) {
      byte version = buf.readByte();
      int blueprintVersion = buf.method_10816();
      int tunnelSplitSize = buf.readInt();
      int maximumTunnelPacketSize = buf.readInt();
      Set<class_2248> blockWithCustomData = NetworkHelper.readLinkedHashSet(buf, NetworkHelper::readBlock);
      Set<class_2248> ignoreRotationSet = NetworkHelper.readLinkedHashSet(buf, NetworkHelper::readBlock);
      LinkedHashSet<class_2960> supportedServerboundAxiomPackets = NetworkHelper.readLinkedHashSet(buf, class_2540::method_10810);
      return new ServerConfig(
         blueprintVersion, tunnelSplitSize, maximumTunnelPacketSize, blockWithCustomData, ignoreRotationSet, supportedServerboundAxiomPackets
      );
   }
}

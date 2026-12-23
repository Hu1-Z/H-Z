package org.admany.quantified.core.common.network;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

public final class PacketSerializer {
   public static byte[] serialize(PacketSerializer.Packet packet) throws IOException {
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      DataOutputStream dos = new DataOutputStream(baos);
      dos.writeInt(packet.getType().getId());
      packet.serialize(dos);
      return baos.toByteArray();
   }

   public static PacketSerializer.Packet deserialize(byte[] data) throws IOException {
      ByteArrayInputStream bais = new ByteArrayInputStream(data);
      DataInputStream dis = new DataInputStream(bais);
      int typeId = dis.readInt();
      PacketSerializer.PacketType type = PacketSerializer.PacketType.fromId(typeId);

      return switch (type) {
         case HANDSHAKE_INIT -> PacketSerializer.HandshakeInitPacket.deserialize(dis);
         case HANDSHAKE_RESPONSE -> PacketSerializer.HandshakeResponsePacket.deserialize(dis);
         case DATA_SYNC -> PacketSerializer.DataSyncPacket.deserialize(dis);
         case COMMAND_EXEC -> PacketSerializer.CommandExecPacket.deserialize(dis);
         case TELEMETRY_UPDATE -> PacketSerializer.TelemetryUpdatePacket.deserialize(dis);
         case CACHE_INVALIDATE -> PacketSerializer.CacheInvalidatePacket.deserialize(dis);
         case KEEPALIVE -> PacketSerializer.KeepAlivePacket.deserialize(dis);
         default -> throw new IllegalArgumentException("Unsupported packet type: " + type);
      };
   }

   public static final class CacheInvalidatePacket implements PacketSerializer.Packet {
      private final String cacheName;
      private final boolean allCaches;
      private final long timestamp;

      public CacheInvalidatePacket(String cacheName, boolean allCaches, long timestamp) {
         this.cacheName = cacheName == null ? "" : cacheName;
         this.allCaches = allCaches;
         this.timestamp = timestamp;
      }

      @Override
      public PacketSerializer.PacketType getType() {
         return PacketSerializer.PacketType.CACHE_INVALIDATE;
      }

      @Override
      public void serialize(DataOutputStream out) throws IOException {
         out.writeUTF(this.cacheName);
         out.writeBoolean(this.allCaches);
         out.writeLong(this.timestamp);
      }

      public static PacketSerializer.CacheInvalidatePacket deserialize(DataInputStream in) throws IOException {
         String cacheName = in.readUTF();
         boolean allCaches = in.readBoolean();
         long timestamp = in.readLong();
         return new PacketSerializer.CacheInvalidatePacket(cacheName, allCaches, timestamp);
      }

      public String getCacheName() {
         return this.cacheName;
      }

      public boolean isAllCaches() {
         return this.allCaches;
      }

      public long getTimestamp() {
         return this.timestamp;
      }
   }

   public static final class CommandExecPacket implements PacketSerializer.Packet {
      private final String command;
      private final byte[] payload;
      private final long timestamp;

      public CommandExecPacket(String command, byte[] payload, long timestamp) {
         this.command = command == null ? "" : command;
         this.payload = payload == null ? new byte[0] : (byte[])payload.clone();
         this.timestamp = timestamp;
      }

      @Override
      public PacketSerializer.PacketType getType() {
         return PacketSerializer.PacketType.COMMAND_EXEC;
      }

      @Override
      public void serialize(DataOutputStream out) throws IOException {
         out.writeUTF(this.command);
         out.writeLong(this.timestamp);
         out.writeInt(this.payload.length);
         out.write(this.payload);
      }

      public static PacketSerializer.CommandExecPacket deserialize(DataInputStream in) throws IOException {
         String command = in.readUTF();
         long timestamp = in.readLong();
         int len = in.readInt();
         if (len < 0) {
            throw new IllegalArgumentException("Invalid payload length");
         }

         byte[] payload = new byte[len];
         in.readFully(payload);
         return new PacketSerializer.CommandExecPacket(command, payload, timestamp);
      }

      public String getCommand() {
         return this.command;
      }

      public byte[] getPayload() {
         return (byte[])this.payload.clone();
      }

      public long getTimestamp() {
         return this.timestamp;
      }
   }

   public static final class DataSyncPacket implements PacketSerializer.Packet {
      private final String dataType;
      private final byte[] data;

      public DataSyncPacket(String dataType, byte[] data) {
         this.dataType = dataType;
         this.data = (byte[])data.clone();
      }

      @Override
      public PacketSerializer.PacketType getType() {
         return PacketSerializer.PacketType.DATA_SYNC;
      }

      @Override
      public void serialize(DataOutputStream out) throws IOException {
         out.writeUTF(this.dataType);
         out.writeInt(this.data.length);
         out.write(this.data);
      }

      public static PacketSerializer.DataSyncPacket deserialize(DataInputStream in) throws IOException {
         String dataType = in.readUTF();
         int dataLen = in.readInt();
         byte[] data = new byte[dataLen];
         in.readFully(data);
         return new PacketSerializer.DataSyncPacket(dataType, data);
      }

      public String getDataType() {
         return this.dataType;
      }

      public byte[] getData() {
         return (byte[])this.data.clone();
      }
   }

   public static final class HandshakeInitPacket implements PacketSerializer.Packet {
      private final UUID clientId;
      private final UUID channelId;
      private final byte[] publicKey;
      private final long timestamp;

      public HandshakeInitPacket(UUID clientId, UUID channelId, byte[] publicKey, long timestamp) {
         this.clientId = clientId;
         this.channelId = channelId;
         this.publicKey = (byte[])publicKey.clone();
         this.timestamp = timestamp;
      }

      @Override
      public PacketSerializer.PacketType getType() {
         return PacketSerializer.PacketType.HANDSHAKE_INIT;
      }

      @Override
      public void serialize(DataOutputStream out) throws IOException {
         out.writeLong(this.clientId.getMostSignificantBits());
         out.writeLong(this.clientId.getLeastSignificantBits());
         out.writeLong(this.channelId.getMostSignificantBits());
         out.writeLong(this.channelId.getLeastSignificantBits());
         out.writeInt(this.publicKey.length);
         out.write(this.publicKey);
         out.writeLong(this.timestamp);
      }

      public static PacketSerializer.HandshakeInitPacket deserialize(DataInputStream in) throws IOException {
         long msb = in.readLong();
         long lsb = in.readLong();
         long chMsb = in.readLong();
         long chLsb = in.readLong();
         int keyLen = in.readInt();
         byte[] pk = new byte[keyLen];
         in.readFully(pk);
         long timestamp = in.readLong();
         return new PacketSerializer.HandshakeInitPacket(new UUID(msb, lsb), new UUID(chMsb, chLsb), pk, timestamp);
      }

      public UUID getClientId() {
         return this.clientId;
      }

      public UUID getChannelId() {
         return this.channelId;
      }

      public byte[] getPublicKey() {
         return (byte[])this.publicKey.clone();
      }

      public long getTimestamp() {
         return this.timestamp;
      }
   }

   public static final class HandshakeResponsePacket implements PacketSerializer.Packet {
      private final UUID serverId;
      private final UUID channelId;
      private final byte[] publicKey;
      private final long timestamp;

      public HandshakeResponsePacket(UUID serverId, UUID channelId, byte[] publicKey, long timestamp) {
         this.serverId = serverId;
         this.channelId = channelId;
         this.publicKey = (byte[])publicKey.clone();
         this.timestamp = timestamp;
      }

      @Override
      public PacketSerializer.PacketType getType() {
         return PacketSerializer.PacketType.HANDSHAKE_RESPONSE;
      }

      @Override
      public void serialize(DataOutputStream out) throws IOException {
         out.writeLong(this.serverId.getMostSignificantBits());
         out.writeLong(this.serverId.getLeastSignificantBits());
         out.writeLong(this.channelId.getMostSignificantBits());
         out.writeLong(this.channelId.getLeastSignificantBits());
         out.writeInt(this.publicKey.length);
         out.write(this.publicKey);
         out.writeLong(this.timestamp);
      }

      public static PacketSerializer.HandshakeResponsePacket deserialize(DataInputStream in) throws IOException {
         long msb = in.readLong();
         long lsb = in.readLong();
         long chMsb = in.readLong();
         long chLsb = in.readLong();
         int keyLen = in.readInt();
         byte[] publicKey = new byte[keyLen];
         in.readFully(publicKey);
         long timestamp = in.readLong();
         return new PacketSerializer.HandshakeResponsePacket(new UUID(msb, lsb), new UUID(chMsb, chLsb), publicKey, timestamp);
      }

      public UUID getServerId() {
         return this.serverId;
      }

      public UUID getChannelId() {
         return this.channelId;
      }

      public byte[] getPublicKey() {
         return (byte[])this.publicKey.clone();
      }

      public long getTimestamp() {
         return this.timestamp;
      }
   }

   public static final class KeepAlivePacket implements PacketSerializer.Packet {
      private final long timestamp;

      public KeepAlivePacket(long timestamp) {
         this.timestamp = timestamp;
      }

      @Override
      public PacketSerializer.PacketType getType() {
         return PacketSerializer.PacketType.KEEPALIVE;
      }

      @Override
      public void serialize(DataOutputStream out) throws IOException {
         out.writeLong(this.timestamp);
      }

      public static PacketSerializer.KeepAlivePacket deserialize(DataInputStream in) throws IOException {
         long ts = in.readLong();
         return new PacketSerializer.KeepAlivePacket(ts);
      }

      public long getTimestamp() {
         return this.timestamp;
      }
   }

   public interface Packet {
      PacketSerializer.PacketType getType();

      void serialize(DataOutputStream var1) throws IOException;
   }

   public enum PacketType {
      HANDSHAKE_INIT(1),
      HANDSHAKE_RESPONSE(2),
      DATA_SYNC(3),
      COMMAND_EXEC(4),
      TELEMETRY_UPDATE(5),
      CACHE_INVALIDATE(6),
      KEEPALIVE(7);

      private final int id;

      PacketType(int id) {
         this.id = id;
      }

      public int getId() {
         return this.id;
      }

      public static PacketSerializer.PacketType fromId(int id) {
         for (PacketSerializer.PacketType type : values()) {
            if (type.id == id) {
               return type;
            }
         }

         throw new IllegalArgumentException("Unknown packet type: " + id);
      }
   }

   public static final class TelemetryUpdatePacket implements PacketSerializer.Packet {
      private final String metric;
      private final double value;
      private final long timestamp;

      public TelemetryUpdatePacket(String metric, double value, long timestamp) {
         this.metric = metric == null ? "" : metric;
         this.value = value;
         this.timestamp = timestamp;
      }

      @Override
      public PacketSerializer.PacketType getType() {
         return PacketSerializer.PacketType.TELEMETRY_UPDATE;
      }

      @Override
      public void serialize(DataOutputStream out) throws IOException {
         out.writeUTF(this.metric);
         out.writeDouble(this.value);
         out.writeLong(this.timestamp);
      }

      public static PacketSerializer.TelemetryUpdatePacket deserialize(DataInputStream in) throws IOException {
         String metric = in.readUTF();
         double value = in.readDouble();
         long timestamp = in.readLong();
         return new PacketSerializer.TelemetryUpdatePacket(metric, value, timestamp);
      }

      public String getMetric() {
         return this.metric;
      }

      public double getValue() {
         return this.value;
      }

      public long getTimestamp() {
         return this.timestamp;
      }
   }
}

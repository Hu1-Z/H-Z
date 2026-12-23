package org.admany.quantified.core.common.network;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MotherNode {
   private static final Logger LOGGER = Logger.getLogger(MotherNode.class.getName());
   private static final long MAX_HANDSHAKE_AGE_MS = 10000L;
   private final NetworkManager networkManager;
   private final ConcurrentHashMap<UUID, MotherNode.ChildProfile> childrenById;
   private final ConcurrentHashMap<UUID, MotherNode.ChildProfile> childrenByChannel;
   private final AtomicLong anomalyCounter;
   private final MotherNode.PacketValidator validator;
   private volatile boolean active;

   public MotherNode(NetworkManager networkManager) {
      this.networkManager = networkManager;
      this.childrenById = new ConcurrentHashMap<>();
      this.childrenByChannel = new ConcurrentHashMap<>();
      this.anomalyCounter = new AtomicLong();
      this.validator = new MotherNode.PacketValidator();
      this.active = false;
   }

   public void activate() {
      if (!this.active) {
         this.active = true;
         this.networkManager.wrapHandler(PacketSerializer.PacketType.HANDSHAKE_INIT, this::preHandleHandshake);
         this.networkManager.wrapHandler(PacketSerializer.PacketType.HANDSHAKE_RESPONSE, this::preHandlePacket);
         this.networkManager.wrapHandler(PacketSerializer.PacketType.DATA_SYNC, this::preHandlePacket);
         this.networkManager.wrapHandler(PacketSerializer.PacketType.COMMAND_EXEC, this::preHandlePacket);
         this.networkManager.wrapHandler(PacketSerializer.PacketType.TELEMETRY_UPDATE, this::preHandlePacket);
         this.networkManager.wrapHandler(PacketSerializer.PacketType.CACHE_INVALIDATE, this::preHandlePacket);
         this.networkManager.wrapHandler(PacketSerializer.PacketType.KEEPALIVE, this::preHandlePacket);
         LOGGER.fine("Mother node activated - monitoring child communications");
      }
   }

   public void deactivate() {
      this.active = false;
      this.childrenById.clear();
      this.childrenByChannel.clear();
      LOGGER.fine("Mother node deactivated");
   }

   public void registerChild(UUID childId, String clientInfo) {
      this.childrenById.computeIfAbsent(childId, id -> new MotherNode.ChildProfile(id, clientInfo, System.currentTimeMillis()));
      LOGGER.fine("Registered child: " + childId + " (" + clientInfo + ")");
   }

   public void unregisterChild(UUID childId) {
      MotherNode.ChildProfile removed = this.childrenById.remove(childId);
      if (removed != null && removed.getChannelId() != null) {
         this.childrenByChannel.remove(removed.getChannelId(), removed);
      }

      LOGGER.fine("Unregistered child: " + childId);
   }

   public MotherNode.SecurityStats getSecurityStats() {
      long totalPackets = this.childrenById.values().stream().mapToLong(MotherNode.ChildProfile::getPacketsProcessed).sum();
      long anomalies = this.anomalyCounter.get();
      return new MotherNode.SecurityStats(totalPackets, anomalies, this.childrenById.size());
   }

   private boolean preHandleHandshake(UUID channelId, PacketSerializer.Packet packet) {
      if (packet instanceof PacketSerializer.HandshakeInitPacket handshake) {
         if (!this.validator.validateHandshake(handshake)) {
            this.logAnomaly(channelId, "INVALID_HANDSHAKE", "Handshake validation failed");
            this.quarantineChannel(channelId, "invalid handshake");
            return false;
         } else {
            MotherNode.ChildProfile profile = this.childrenById
               .computeIfAbsent(handshake.getClientId(), id -> new MotherNode.ChildProfile(id, "channel:" + channelId, System.currentTimeMillis()));
            profile.setChannelId(channelId);
            this.childrenByChannel.put(channelId, profile);
            profile.onAcceptedPacket(handshake);
            return true;
         }
      } else {
         return true;
      }
   }

   private boolean preHandlePacket(UUID channelId, PacketSerializer.Packet packet) {
      MotherNode.ChildProfile profile = this.childrenByChannel.get(channelId);
      if (profile == null) {
         if (packet.getType() != PacketSerializer.PacketType.HANDSHAKE_INIT) {
            this.logAnomaly(channelId, "UNKNOWN_CHILD", "Packet from unregistered channel");
         }

         return packet.getType() == PacketSerializer.PacketType.HANDSHAKE_INIT;
      } else {
         if (profile.isQuarantined()) {
            return false;
         }

         if (profile.isRateLimited()) {
            this.logAnomaly(channelId, "RATE_LIMIT_EXCEEDED", "Too many packets in time window");
            profile.recordAnomaly();
            this.quarantineChannel(channelId, "rate limit");
            return false;
         }

         MotherNode.ValidationResult result = this.validator.validatePacket(packet, profile);
         if (!result.isValid()) {
            this.logAnomaly(channelId, result.getReason(), result.getDetails());
            profile.recordAnomaly();
            if (profile.shouldQuarantine()) {
               this.quarantineChannel(channelId, "validation: " + result.getReason());
            }

            return false;
         } else {
            profile.onAcceptedPacket(packet);
            return true;
         }
      }
   }

   private void logAnomaly(UUID channelId, String type, String details) {
      this.anomalyCounter.incrementAndGet();
      LOGGER.log(Level.WARNING, "SECURITY ANOMALY [{0}] Channel: {1} - {2}", new Object[]{type, channelId, details});
   }

   private void quarantineChannel(UUID channelId, String reason) {
      MotherNode.ChildProfile profile = this.childrenByChannel.get(channelId);
      if (profile != null) {
         profile.quarantine();
      }

      try {
         SecureChannel channel = this.networkManager.getChannel(channelId);
         if (channel != null) {
            channel.close();
         }
      } catch (Throwable var5) {
      }

      LOGGER.log(Level.SEVERE, "QUARANTINED CHANNEL: {0} ({1})", new Object[]{channelId, reason});
   }

   private static final class CacheInvalidateAnalyzer implements MotherNode.PatternAnalyzer {
      @Override
      public MotherNode.ValidationResult analyze(PacketSerializer.Packet packet, MotherNode.ChildProfile profile) {
         PacketSerializer.CacheInvalidatePacket c = (PacketSerializer.CacheInvalidatePacket)packet;
         if (c.getCacheName().length() > 256) {
            return MotherNode.ValidationResult.invalid("CACHE_NAME_TOO_LONG", "Cache name exceeds limit");
         }

         long now = System.currentTimeMillis();
         return Math.abs(now - c.getTimestamp()) > 60000L
            ? MotherNode.ValidationResult.invalid("STALE_TIMESTAMP", "Cache invalidate timestamp out of range")
            : MotherNode.ValidationResult.valid();
      }
   }

   public static final class ChildProfile {
      private final UUID childId;
      private final String clientInfo;
      private final long registeredAt;
      private final AtomicLong packetsProcessed;
      private final AtomicLong anomaliesDetected;
      private volatile UUID channelId;
      private volatile boolean quarantined;
      private volatile long lastActivity;
      private volatile long lastPacketTime;
      private volatile int packetsInWindow;

      public ChildProfile(UUID childId, String clientInfo, long registeredAt) {
         this.childId = childId;
         this.clientInfo = clientInfo;
         this.registeredAt = registeredAt;
         this.packetsProcessed = new AtomicLong();
         this.anomaliesDetected = new AtomicLong();
         this.lastActivity = registeredAt;
         this.lastPacketTime = registeredAt;
         this.packetsInWindow = 0;
      }

      public void onAcceptedPacket(PacketSerializer.Packet packet) {
         this.packetsProcessed.incrementAndGet();
         this.lastActivity = System.currentTimeMillis();
         this.updateRateLimit();
      }

      private void updateRateLimit() {
         long now = System.currentTimeMillis();
         if (now - this.lastPacketTime > 60000L) {
            this.packetsInWindow = 1;
            this.lastPacketTime = now;
         } else {
            this.packetsInWindow++;
         }
      }

      public boolean isRateLimited() {
         return this.packetsInWindow > 100;
      }

      public void recordAnomaly() {
         this.anomaliesDetected.incrementAndGet();
      }

      public boolean shouldQuarantine() {
         long packets = this.packetsProcessed.get();
         long anomalies = this.anomaliesDetected.get();
         return packets > 10L && anomalies * 100.0 / packets > 20.0 || this.isRateLimited();
      }

      public void quarantine() {
         this.quarantined = true;
      }

      public UUID getChildId() {
         return this.childId;
      }

      public String getClientInfo() {
         return this.clientInfo;
      }

      public long getRegisteredAt() {
         return this.registeredAt;
      }

      public long getPacketsProcessed() {
         return this.packetsProcessed.get();
      }

      public long getAnomaliesDetected() {
         return this.anomaliesDetected.get();
      }

      public boolean isQuarantined() {
         return this.quarantined;
      }

      public UUID getChannelId() {
         return this.channelId;
      }

      public long getLastActivity() {
         return this.lastActivity;
      }

      public void setChannelId(UUID channelId) {
         this.channelId = channelId;
      }
   }

   private static final class CommandExecAnalyzer implements MotherNode.PatternAnalyzer {
      @Override
      public MotherNode.ValidationResult analyze(PacketSerializer.Packet packet, MotherNode.ChildProfile profile) {
         PacketSerializer.CommandExecPacket cmd = (PacketSerializer.CommandExecPacket)packet;
         if (cmd.getCommand().length() > 256) {
            return MotherNode.ValidationResult.invalid("COMMAND_TOO_LONG", "Command exceeds limit");
         }

         if (cmd.getPayload().length > 262144) {
            return MotherNode.ValidationResult.invalid("OVERSIZED_PAYLOAD", "Command payload too large");
         }

         long now = System.currentTimeMillis();
         return Math.abs(now - cmd.getTimestamp()) > 60000L
            ? MotherNode.ValidationResult.invalid("STALE_TIMESTAMP", "Command timestamp out of range")
            : MotherNode.ValidationResult.valid();
      }
   }

   private static final class DataSyncAnalyzer implements MotherNode.PatternAnalyzer {
      @Override
      public MotherNode.ValidationResult analyze(PacketSerializer.Packet packet, MotherNode.ChildProfile profile) {
         PacketSerializer.DataSyncPacket dataPacket = (PacketSerializer.DataSyncPacket)packet;
         if (dataPacket.getData().length > 1048576) {
            return MotherNode.ValidationResult.invalid("OVERSIZED_PAYLOAD", "Data payload too large");
         } else {
            return this.containsSuspiciousPatterns(dataPacket.getDataType(), dataPacket.getData())
               ? MotherNode.ValidationResult.invalid("MALICIOUS_CONTENT", "Suspicious data patterns detected")
               : MotherNode.ValidationResult.valid();
         }
      }

      private boolean containsSuspiciousPatterns(String dataType, byte[] data) {
         if (data != null && data.length != 0) {
            String type = dataType == null ? "" : dataType.toLowerCase();
            boolean likelyText = type.contains("text")
               || type.contains("json")
               || type.contains("xml")
               || type.contains("html")
               || type.contains("cmd")
               || type.contains("script");
            if (!likelyText) {
               return false;
            }

            int scanLen = Math.min(data.length, 65536);

            String dataStr;
            try {
               dataStr = new String(data, 0, scanLen).toLowerCase();
            } catch (Throwable ignored) {
               return false;
            }

            return dataStr.contains("exploit") || dataStr.contains("hack") || dataStr.contains("<script") || dataStr.contains("javascript:");
         } else {
            return false;
         }
      }
   }

   private static final class HandshakeInitAnalyzer implements MotherNode.PatternAnalyzer {
      @Override
      public MotherNode.ValidationResult analyze(PacketSerializer.Packet packet, MotherNode.ChildProfile profile) {
         return MotherNode.ValidationResult.valid();
      }
   }

   private static final class HandshakeResponseAnalyzer implements MotherNode.PatternAnalyzer {
      @Override
      public MotherNode.ValidationResult analyze(PacketSerializer.Packet packet, MotherNode.ChildProfile profile) {
         return MotherNode.ValidationResult.valid();
      }
   }

   private static final class KeepAliveAnalyzer implements MotherNode.PatternAnalyzer {
      @Override
      public MotherNode.ValidationResult analyze(PacketSerializer.Packet packet, MotherNode.ChildProfile profile) {
         return MotherNode.ValidationResult.valid();
      }
   }

   private static final class PacketValidator {
      private final Map<String, MotherNode.PatternAnalyzer> analyzers = Map.of(
         PacketSerializer.PacketType.HANDSHAKE_INIT.name(),
         new MotherNode.HandshakeInitAnalyzer(),
         PacketSerializer.PacketType.HANDSHAKE_RESPONSE.name(),
         new MotherNode.HandshakeResponseAnalyzer(),
         PacketSerializer.PacketType.DATA_SYNC.name(),
         new MotherNode.DataSyncAnalyzer(),
         PacketSerializer.PacketType.COMMAND_EXEC.name(),
         new MotherNode.CommandExecAnalyzer(),
         PacketSerializer.PacketType.TELEMETRY_UPDATE.name(),
         new MotherNode.TelemetryUpdateAnalyzer(),
         PacketSerializer.PacketType.CACHE_INVALIDATE.name(),
         new MotherNode.CacheInvalidateAnalyzer(),
         PacketSerializer.PacketType.KEEPALIVE.name(),
         new MotherNode.KeepAliveAnalyzer()
      );

      PacketValidator() {
      }

      boolean validateHandshake(PacketSerializer.HandshakeInitPacket handshake) {
         long now = System.currentTimeMillis();
         long age = now - handshake.getTimestamp();
         if (Math.abs(age) > 10000L) {
            return false;
         }

         byte[] key = handshake.getPublicKey();
         if (key == null) {
            return false;
         }

         int len = key.length;
         return len >= 32 && len <= 4096;
      }

      MotherNode.ValidationResult validatePacket(PacketSerializer.Packet packet, MotherNode.ChildProfile profile) {
         String packetType = packet.getType().name();
         MotherNode.PatternAnalyzer analyzer = this.analyzers.get(packetType);
         return analyzer == null ? MotherNode.ValidationResult.invalid("UNKNOWN_TYPE", "Unsupported packet type") : analyzer.analyze(packet, profile);
      }
   }

   private interface PatternAnalyzer {
      MotherNode.ValidationResult analyze(PacketSerializer.Packet var1, MotherNode.ChildProfile var2);
   }

   public static final class SecurityStats {
      public final long totalPacketsProcessed;
      public final long totalAnomalies;
      public final int activeChildren;

      public SecurityStats(long totalPacketsProcessed, long totalAnomalies, int activeChildren) {
         this.totalPacketsProcessed = totalPacketsProcessed;
         this.totalAnomalies = totalAnomalies;
         this.activeChildren = activeChildren;
      }
   }

   private static final class TelemetryUpdateAnalyzer implements MotherNode.PatternAnalyzer {
      @Override
      public MotherNode.ValidationResult analyze(PacketSerializer.Packet packet, MotherNode.ChildProfile profile) {
         PacketSerializer.TelemetryUpdatePacket t = (PacketSerializer.TelemetryUpdatePacket)packet;
         if (t.getMetric().length() > 256) {
            return MotherNode.ValidationResult.invalid("METRIC_TOO_LONG", "Metric exceeds limit");
         }

         if (!Double.isFinite(t.getValue())) {
            return MotherNode.ValidationResult.invalid("INVALID_VALUE", "Telemetry value is not finite");
         }

         long now = System.currentTimeMillis();
         return Math.abs(now - t.getTimestamp()) > 300000L
            ? MotherNode.ValidationResult.invalid("STALE_TIMESTAMP", "Telemetry timestamp out of range")
            : MotherNode.ValidationResult.valid();
      }
   }

   private static final class ValidationResult {
      private final boolean valid;
      private final String reason;
      private final String details;

      private ValidationResult(boolean valid, String reason, String details) {
         this.valid = valid;
         this.reason = reason;
         this.details = details;
      }

      static MotherNode.ValidationResult valid() {
         return new MotherNode.ValidationResult(true, null, null);
      }

      static MotherNode.ValidationResult invalid(String reason, String details) {
         return new MotherNode.ValidationResult(false, reason, details);
      }

      boolean isValid() {
         return this.valid;
      }

      String getReason() {
         return this.reason;
      }

      String getDetails() {
         return this.details;
      }
   }
}

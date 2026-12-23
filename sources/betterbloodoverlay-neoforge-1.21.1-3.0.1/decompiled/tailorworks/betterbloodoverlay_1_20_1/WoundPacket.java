package tailorworks.betterbloodoverlay_1_20_1;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class WoundPacket implements CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<WoundPacket> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(
      ResourceLocation.fromNamespaceAndPath("betterbloodoverlay_1_20_1", "woundpacket")
   );
   public static final StreamCodec<FriendlyByteBuf, WoundPacket> STREAM_CODEC = StreamCodec.of((buf, m) -> encode(m, buf), WoundPacket::decode);
   final UUID playerUUID;
   final WoundPacket.Type type;
   final WoundRecord wound;
   final int woundId;
   final boolean regenActive;
   final float poisonAmount;
   final String preset;
   final String entityId;

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<WoundPacket> type() {
      return TYPE;
   }

   private WoundPacket(
      UUID uuid, WoundPacket.Type type, WoundRecord wound, int woundId, boolean regenActive, float poisonAmount, String preset, String entityId
   ) {
      this.playerUUID = uuid;
      this.type = type;
      this.wound = wound;
      this.woundId = woundId;
      this.regenActive = regenActive;
      this.poisonAmount = poisonAmount;
      this.preset = preset;
      this.entityId = entityId;
   }

   public static WoundPacket add(UUID uuid, WoundRecord w) {
      return new WoundPacket(uuid, WoundPacket.Type.ADD, w, 0, false, 0.0F, null, null);
   }

   public static WoundPacket remove(UUID uuid, int id) {
      return new WoundPacket(uuid, WoundPacket.Type.REMOVE, null, id, false, 0.0F, null, null);
   }

   public static WoundPacket wash(UUID uuid, int id) {
      return new WoundPacket(uuid, WoundPacket.Type.WASH, null, id, false, 0.0F, null, null);
   }

   public static WoundPacket clear(UUID uuid) {
      return new WoundPacket(uuid, WoundPacket.Type.CLEAR, null, 0, false, 0.0F, null, null);
   }

   public static WoundPacket regen(UUID uuid, boolean active) {
      return new WoundPacket(uuid, WoundPacket.Type.REGEN, null, 0, active, 0.0F, null, null);
   }

   public static WoundPacket poison(UUID uuid, float amount) {
      return new WoundPacket(uuid, WoundPacket.Type.POISON, null, 0, false, amount, null, null);
   }

   public static WoundPacket corpseAdd(UUID uuid, WoundRecord w) {
      return new WoundPacket(uuid, WoundPacket.Type.CORPSE_ADD, w, 0, false, 0.0F, null, null);
   }

   public static WoundPacket corpseClear(UUID uuid) {
      return new WoundPacket(uuid, WoundPacket.Type.CORPSE_CLEAR, null, 0, false, 0.0F, null, null);
   }

   public static WoundPacket bloodyWeapon(UUID attacker, int durationTicks, String victimId) {
      return new WoundPacket(attacker, WoundPacket.Type.BLOODY_WEAPON, null, durationTicks, false, 0.0F, null, victimId != null ? victimId : "");
   }

   public static WoundPacket preset(UUID uuid, String code) {
      return new WoundPacket(uuid, WoundPacket.Type.PRESET, null, 0, false, 0.0F, code, null);
   }

   private static int unitByte(float v) {
      int i = Math.round(v * 255.0F);
      return Math.max(0, Math.min(255, i));
   }

   public static void encode(WoundPacket msg, FriendlyByteBuf buf) {
      buf.writeUUID(msg.playerUUID);
      buf.writeByte(msg.type.ordinal());
      switch (msg.type) {
         case ADD:
         case CORPSE_ADD:
            WoundRecord w = msg.wound;
            buf.writeShort(w.woundId());
            buf.writeByte(w.limb().index);
            buf.writeByte(w.faceIndex());
            buf.writeByte(unitByte(w.normU()));
            buf.writeByte(unitByte(w.normV()));
            buf.writeByte(w.category().toByte());
            buf.writeByte(unitByte(w.severity()));
            buf.writeInt(w.seed());
            buf.writeByte(w.shape().toByte());
            break;
         case REMOVE:
         case WASH:
            buf.writeShort(msg.woundId);
         case CLEAR:
         case CORPSE_CLEAR:
         default:
            break;
         case REGEN:
            buf.writeBoolean(msg.regenActive);
            break;
         case POISON:
            buf.writeFloat(msg.poisonAmount);
            break;
         case BLOODY_WEAPON:
            buf.writeShort(msg.woundId);
            buf.writeUtf(msg.entityId != null ? msg.entityId : "", 128);
            break;
         case PRESET:
            buf.writeUtf(msg.preset, 64);
      }
   }

   public static WoundPacket decode(FriendlyByteBuf buf) {
      UUID uuid = buf.readUUID();
      WoundPacket.Type type = WoundPacket.Type.values()[buf.readByte() & 0xFF];

      return switch (type) {
         case ADD, CORPSE_ADD -> {
            int id = buf.readShort() & '\uffff';
            Limb limb = Limb.fromIndex(buf.readByte() & 255);
            int face = buf.readByte() & 255;
            float nu = (buf.readByte() & 0xFF) / 255.0F;
            float nv = (buf.readByte() & 0xFF) / 255.0F;
            DamageCategory cat = DamageCategory.fromByte(buf.readByte());
            float sev = (buf.readByte() & 0xFF) / 255.0F;
            int seed = buf.readInt();
            WoundShape shape = buf.isReadable() ? WoundShape.fromByte(buf.readByte()) : WoundShape.SLASH;
            WoundRecord wr = new WoundRecord(id, limb, face, nu, nv, cat, sev, seed, shape);
            yield type == WoundPacket.Type.CORPSE_ADD ? corpseAdd(uuid, wr) : add(uuid, wr);
         }
         case REMOVE -> remove(uuid, buf.readShort() & 65535);
         case WASH -> wash(uuid, buf.readShort() & 65535);
         case CLEAR -> clear(uuid);
         case REGEN -> regen(uuid, buf.readBoolean());
         case POISON -> poison(uuid, buf.readFloat());
         case CORPSE_CLEAR -> corpseClear(uuid);
         case BLOODY_WEAPON -> {
            int dur = buf.readShort() & '\uffff';
            String vid = buf.isReadable() ? buf.readUtf(128) : "";
            yield bloodyWeapon(uuid, dur, vid);
         }
         case PRESET -> preset(uuid, buf.readUtf(64));
      };
   }

   public static void handle(WoundPacket msg, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         Minecraft mc = Minecraft.getInstance();
         long gt = mc.level != null ? mc.level.getGameTime() : 0L;
         WoundStore.applyPacket(msg, gt);
      });
   }

   public enum Type {
      ADD,
      REMOVE,
      WASH,
      CLEAR,
      REGEN,
      POISON,
      CORPSE_ADD,
      CORPSE_CLEAR,
      BLOODY_WEAPON,
      PRESET;
   }
}

package top.cnpcplus.transport.network;

import java.util.LinkedHashMap;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import noppes.npcs.controllers.TransportController;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.PlayerTransportData;
import noppes.npcs.controllers.data.TransportLocation;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.RoleTransporter;
import top.cnpcplus.transport.TransportPanelMeta;
import top.cnpcplus.transport.TransportVisualMeta;

public class PacketTransportMetaRequest implements CustomPacketPayload {
   public static final Type<PacketTransportMetaRequest> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "transport_meta_request"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketTransportMetaRequest> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> packet.encode(buf), PacketTransportMetaRequest::decode
   );
   private final int npcId;
   private final boolean editor;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public PacketTransportMetaRequest(int npcId) {
      this(npcId, false);
   }

   public PacketTransportMetaRequest(int npcId, boolean editor) {
      this.npcId = npcId;
      this.editor = editor;
   }

   public void encode(FriendlyByteBuf buf) {
      buf.writeVarInt(this.npcId);
      buf.writeBoolean(this.editor);
   }

   public static PacketTransportMetaRequest decode(FriendlyByteBuf buf) {
      return new PacketTransportMetaRequest(buf.readVarInt(), buf.readBoolean());
   }

   public void handle(IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player) {
            if (player.server != null && player.server.overworld() != null) {
               EntityNPCInterface npc = TransportNpcLookup.find(player, this.npcId);
               if (npc != null) {
                  if (npc.role instanceof RoleTransporter) {
                     if (!this.editor || TransportNpcLookup.canEdit(player, npc)) {
                        RoleTransporter role = (RoleTransporter)npc.role;
                        TransportLocation own = role.getLocation();
                        if (own != null && own.category != null) {
                           CompoundTag out = new CompoundTag();
                           LinkedHashMap<String, TransportLocation> visible = new LinkedHashMap<>();
                           if (this.editor) {
                              for (TransportLocation loc : own.category.locations.values()) {
                                 visible.putIfAbsent(String.valueOf(loc.id), loc);
                              }
                           } else {
                              for (TransportLocation loc : own.category.getDefaultLocations()) {
                                 visible.putIfAbsent(loc.name, loc);
                              }

                              PlayerTransportData pd = PlayerData.get(player).transportData;

                              for (int id : pd.transports) {
                                 TransportLocation loc = TransportController.getInstance().getTransport(id);
                                 if (loc != null && own.category.locations.containsKey(loc.id)) {
                                    visible.putIfAbsent(loc.name, loc);
                                 }
                              }

                              visible.remove(own.name);
                           }

                           CompoundTag entries = new CompoundTag();

                           for (Entry<String, TransportLocation> en : visible.entrySet()) {
                              entries.put(en.getKey(), metaOf(en.getValue()));
                           }

                           out.put("Entries", entries);
                           out.putInt("NpcId", npc.getId());
                           out.putString("Current", own.name);
                           out.put("CurrentMeta", metaOf(own));
                           CompoundTag panel = new CompoundTag();
                           TransportPanelMeta style = (TransportPanelMeta)own.category;
                           if (style.cnpcplus$panel() != null) {
                              panel = style.cnpcplus$panel().copy();
                           }

                           out.put("Panel", panel);
                           PacketDistributor.sendToPlayer(player, new PacketTransportMetaResponse(out, this.editor), new CustomPacketPayload[0]);
                        }
                     }
                  }
               }
            }
         }
      });
   }

   public static CompoundTag metaOf(TransportLocation loc) {
      CompoundTag t = new CompoundTag();
      TransportVisualMeta m = (TransportVisualMeta)loc;
      t.putInt("Id", loc.id);
      t.put("CnpcPlusTransportFare", m.cnpcplus$getFare().copy());
      t.putString("Name", loc.name);
      t.putString("Icon", m.cnpcplus$getIcon());
      t.putString("IconSel", m.cnpcplus$getIconSel());
      t.putString("Image", m.cnpcplus$getImage());
      t.putInt("ImageMode", m.cnpcplus$getImageMode());
      t.putString("Desc", m.cnpcplus$getDesc());
      t.putInt("IconSize", m.cnpcplus$getIconSize());
      t.putInt("ImageZoom", m.cnpcplus$getImageZoom());
      t.putInt("TextColor", m.cnpcplus$getTextColor());
      t.putInt("TextSize", m.cnpcplus$getTextSize());
      t.putInt("ImgX", m.cnpcplus$getImgX());
      t.putInt("ImgY", m.cnpcplus$getImgY());
      t.putInt("ImgScale", m.cnpcplus$getImgScale());
      t.putInt("SrcW", m.cnpcplus$getSrcW());
      t.putInt("SrcH", m.cnpcplus$getSrcH());
      t.putString("DescSpans", m.cnpcplus$getDescSpans());
      t.putString("NameSpans", m.cnpcplus$getNameSpans());
      return t;
   }
}

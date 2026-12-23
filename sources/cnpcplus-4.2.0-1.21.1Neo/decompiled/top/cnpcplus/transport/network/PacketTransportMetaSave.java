package top.cnpcplus.transport.network;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import noppes.npcs.controllers.TransportController;
import noppes.npcs.controllers.data.TransportLocation;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.RoleTransporter;
import top.cnpcplus.transport.TransportFare;
import top.cnpcplus.transport.TransportKeys;
import top.cnpcplus.transport.TransportPanelMeta;
import top.cnpcplus.transport.TransportPanelStyle;
import top.cnpcplus.transport.TransportVisualMeta;

public class PacketTransportMetaSave implements CustomPacketPayload {
   public static final Type<PacketTransportMetaSave> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "transport_meta_save"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketTransportMetaSave> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> packet.encode(buf), PacketTransportMetaSave::decode
   );
   private final int npcId;
   private final CompoundTag panel;
   private final CompoundTag entries;
   private final boolean disk;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public PacketTransportMetaSave(int npcId, CompoundTag panel, CompoundTag entries) {
      this(npcId, panel, entries, true);
   }

   public PacketTransportMetaSave(int npcId, CompoundTag panel, CompoundTag entries, boolean disk) {
      this.npcId = npcId;
      this.panel = panel == null ? new CompoundTag() : panel;
      this.entries = entries == null ? new CompoundTag() : entries;
      this.disk = disk;
   }

   public static PacketTransportMetaSave fare(int npcId, String entry, CompoundTag fare) {
      CompoundTag change = new CompoundTag();
      change.put("CnpcPlusTransportFare", fare.copy());
      CompoundTag entries = new CompoundTag();
      entries.put(entry, change);
      return new PacketTransportMetaSave(npcId, new CompoundTag(), entries, true);
   }

   public void encode(FriendlyByteBuf buf) {
      buf.writeVarInt(this.npcId);
      buf.writeNbt(this.panel);
      buf.writeNbt(this.entries);
      buf.writeBoolean(this.disk);
   }

   public static PacketTransportMetaSave decode(FriendlyByteBuf buf) {
      int npcId = buf.readVarInt();
      CompoundTag panel = buf.readNbt();
      CompoundTag entries = buf.readNbt();
      boolean disk = buf.readBoolean();
      return new PacketTransportMetaSave(npcId, panel, entries, disk);
   }

   public void handle(IPayloadContext context) {
      context.enqueueWork(
         () -> {
            if (context.player() instanceof ServerPlayer player) {
               if (player.server != null && player.server.overworld() != null) {
                  EntityNPCInterface npc = TransportNpcLookup.find(player, this.npcId);
                  if (npc != null && npc.role instanceof RoleTransporter && TransportNpcLookup.canEdit(player, npc)) {
                     if (this.entries.getAllKeys().size() <= 4096) {
                        RoleTransporter role = (RoleTransporter)npc.role;
                        TransportLocation own = role.getLocation();
                        if (own != null && own.category != null) {
                           if (!this.panel.isEmpty()) {
                              TransportPanelMeta style = (TransportPanelMeta)own.category;
                              CompoundTag cur = style.cnpcplus$panel();
                              if (cur == null) {
                                 cur = new CompoundTag();
                                 style.cnpcplus$setPanel(cur);
                              }

                              CompoundTag incoming = this.panel.copy();
                              if (incoming.contains("EntryOrder")) {
                                 int[] ids = incoming.getIntArray("EntryOrder");
                                 if (ids.length > 4096) {
                                    incoming.remove("EntryOrder");
                                 } else {
                                    incoming.putIntArray("EntryOrder", Arrays.stream(ids).filter(own.category.locations::containsKey).distinct().toArray());
                                 }
                              }

                              TransportPanelStyle.merge(cur, incoming);
                           }

                           Set<Integer> liveIds = TransportNpcLookup.liveTransportIds(player);

                           for (String key : this.entries.getAllKeys()) {
                              CompoundTag t = this.entries.getCompound(key);
                              if (t != null) {
                                 TransportLocation target = null;
                                 int wantedId = parseInt(key);
                                 if (wantedId >= 0) {
                                    for (TransportLocation loc : own.category.locations.values()) {
                                       if (loc.id == wantedId) {
                                          target = loc;
                                          break;
                                       }
                                    }
                                 }

                                 if (target == null) {
                                    for (TransportLocation loc : own.category.locations.values()) {
                                       if (loc.name.equals(key)) {
                                          target = loc;
                                          break;
                                       }
                                    }
                                 }

                                 if (target != null) {
                                    if (t.getBoolean("Delete")) {
                                       if (target != own && !liveIds.contains(target.id)) {
                                          TransportController.getInstance().removeLocation(target.id);
                                       }
                                    } else {
                                       TransportVisualMeta m = (TransportVisualMeta)target;
                                       if (this.disk && t.size() == 1 && t.contains("CnpcPlusTransportFare", 10)) {
                                          CompoundTag fare = t.getCompound("CnpcPlusTransportFare");
                                          List<ItemStack> items = TransportFare.items(fare, player.registryAccess());
                                          items.stream()
                                             .filter(stack -> !stack.isEmpty())
                                             .forEach(stack -> stack.setCount(Math.min(stack.getCount(), stack.getMaxStackSize())));
                                          m.cnpcplus$setFare(TransportFare.save(fare.getBoolean("Enabled"), items, player.registryAccess()));
                                       } else {
                                          m.cnpcplus$setIcon(iconKey(t.getString("Icon")));
                                          m.cnpcplus$setIconSel(iconKey(t.getString("IconSel")));
                                          m.cnpcplus$setImage(iconKey(t.getString("Image")));
                                          int mode = t.getInt("ImageMode");
                                          m.cnpcplus$setImageMode(mode >= 0 && mode < 5 ? mode : 0);
                                          m.cnpcplus$setDesc(limit(t.getString("Desc"), 2048));
                                          m.cnpcplus$setIconSize(t.getInt("IconSize"));
                                          m.cnpcplus$setImageZoom(t.getInt("ImageZoom"));
                                          m.cnpcplus$setTextColor(t.getInt("TextColor"));
                                          m.cnpcplus$setTextSize(t.getInt("TextSize"));
                                          m.cnpcplus$setImgX(t.getInt("ImgX"));
                                          m.cnpcplus$setImgY(t.getInt("ImgY"));
                                          m.cnpcplus$setImgScale(t.getInt("ImgScale"));
                                          m.cnpcplus$setSrcW(t.getInt("SrcW"));
                                          m.cnpcplus$setSrcH(t.getInt("SrcH"));
                                          m.cnpcplus$setDescSpans(t.getString("DescSpans"));
                                          m.cnpcplus$setNameSpans(t.getString("NameSpans"));
                                          String newName = limit(t.getString("Name"), 64).trim();
                                          if (!newName.isEmpty() && !newName.equals(target.name)) {
                                             target.name = newName;
                                          }
                                       }
                                    }
                                 }
                              }
                           }

                           if (this.disk) {
                              TransportController.getInstance().saveCategories();
                           }

                           try {
                              CompoundTag out = new CompoundTag();
                              out.putBoolean("Saved", true);
                              PacketDistributor.sendToPlayer(player, new PacketTransportMetaResponse(out, true), new CustomPacketPayload[0]);
                           } catch (Throwable var15) {
                           }
                        }
                     }
                  }
               }
            }
         }
      );
   }

   private static String iconKey(String raw) {
      if (raw != null && !raw.isEmpty()) {
         if (raw.endsWith(".png")) {
            raw = raw.substring(0, raw.length() - 4);
         }

         return TransportKeys.sanitize(raw);
      } else {
         return "";
      }
   }

   private static String limit(String raw, int max) {
      if (raw == null) {
         return "";
      } else {
         return raw.length() > max ? raw.substring(0, max) : raw;
      }
   }

   private static int parseInt(String raw) {
      if (raw == null) {
         return -1;
      }

      try {
         return Integer.parseInt(raw.trim());
      } catch (NumberFormatException e) {
         return -1;
      }
   }
}

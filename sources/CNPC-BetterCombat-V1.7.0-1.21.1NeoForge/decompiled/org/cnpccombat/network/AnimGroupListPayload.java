package org.cnpccombat.network;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.cnpccombat.CnpcCombat;
import org.cnpccombat.client.ClientPayloadHandler;

public record AnimGroupListPayload(List<String> groupIds, Map<String, String> poses, Set<String> twoHanded) implements CustomPacketPayload {
   private static final int MAX_ENTRIES = 1024;
   private static final int MAX_ID_LENGTH = 256;
   public static final Type<AnimGroupListPayload> TYPE = new Type(CnpcCombat.id("anim_groups"));
   public static final StreamCodec<RegistryFriendlyByteBuf, AnimGroupListPayload> STREAM_CODEC = StreamCodec.ofMember(
      AnimGroupListPayload::write, AnimGroupListPayload::decode
   );

   private void write(RegistryFriendlyByteBuf buffer) {
      int count = Math.min(this.groupIds.size(), 1024);
      buffer.writeVarInt(count);

      for (int i = 0; i < count; i++) {
         buffer.writeUtf(this.groupIds.get(i), 256);
      }

      int poseCount = Math.min(this.poses.size(), 1024);
      buffer.writeVarInt(poseCount);
      int written = 0;

      for (Entry<String, String> entry : this.poses.entrySet()) {
         if (written++ >= poseCount) {
            break;
         }

         buffer.writeUtf(entry.getKey(), 256);
         buffer.writeUtf(entry.getValue(), 256);
         buffer.writeBoolean(this.twoHanded.contains(entry.getKey()));
      }
   }

   private static AnimGroupListPayload decode(RegistryFriendlyByteBuf buffer) {
      int count = buffer.readVarInt();
      if (count >= 0 && count <= 1024) {
         List<String> ids = new ArrayList<>(Math.min(count, 64));

         for (int i = 0; i < count; i++) {
            ids.add(buffer.readUtf(256));
         }

         int poseCount = buffer.readVarInt();
         if (poseCount >= 0 && poseCount <= 1024) {
            Map<String, String> poses = new LinkedHashMap<>();
            Set<String> twoHanded = new LinkedHashSet<>();

            for (int i = 0; i < poseCount; i++) {
               String id = buffer.readUtf(256);
               String pose = buffer.readUtf(256);
               boolean isTwoHanded = buffer.readBoolean();
               poses.put(id, pose);
               if (isTwoHanded) {
                  twoHanded.add(id);
               }
            }

            return new AnimGroupListPayload(ids, poses, twoHanded);
         } else {
            return new AnimGroupListPayload(ids, new LinkedHashMap<>(), new LinkedHashSet<>());
         }
      } else {
         return empty();
      }
   }

   private static AnimGroupListPayload empty() {
      return new AnimGroupListPayload(new ArrayList<>(), new LinkedHashMap<>(), new LinkedHashSet<>());
   }

   public static void handle(AnimGroupListPayload payload, IPayloadContext context) {
      context.enqueueWork(() -> ClientPayloadHandler.handleAnimGroups(payload));
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}

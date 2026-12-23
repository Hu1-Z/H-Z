package com.moulberry.axiom.packets;

import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.utils.BooleanWrapper;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.EntityDataUtils;
import com.moulberry.axiom.utils.NetworkHelper;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1530;
import net.minecraft.class_1533;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2470;
import net.minecraft.class_2487;
import net.minecraft.class_2540;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3730;
import net.minecraft.class_2350.class_2351;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

public class AxiomServerboundSpawnEntity implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:spawn_entity");
   private final List<AxiomServerboundSpawnEntity.SpawnEntry> entries;
   private static final class_2470[] ROTATION_VALUES = class_2470.values();
   private static final class_2561 UNSUPPORTED_MESSAGE = class_2561.method_43470("Server doesn't support (or doesn't allow) spawning entities")
      .method_27692(class_124.field_1061);

   public AxiomServerboundSpawnEntity(List<AxiomServerboundSpawnEntity.SpawnEntry> entries) {
      this.entries = entries;
   }

   public AxiomServerboundSpawnEntity(class_2540 friendlyByteBuf) {
      this.entries = NetworkHelper.readList(friendlyByteBuf, AxiomServerboundSpawnEntity.SpawnEntry::new);
   }

   @Override
   public boolean useTunnel() {
      return true;
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      NetworkHelper.writeCollection(friendlyByteBuf, this.entries, AxiomServerboundSpawnEntity.SpawnEntry::write);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.ENTITY_SPAWN)) {
         for (AxiomServerboundSpawnEntity.SpawnEntry entry : this.entries) {
            class_2338 blockPos = class_2338.method_49638(entry.position);
            if (class_1937.method_25953(blockPos)) {
               class_2487 tag = entry.tag == null ? new class_2487() : entry.tag;
               class_3218 serverLevel = player.method_51469();
               if (serverLevel.method_14190(entry.newUuid) == null) {
                  if (entry.copyFrom != null) {
                     class_1297 entityCopyFrom = serverLevel.method_14190(entry.copyFrom);
                     if (entityCopyFrom != null) {
                        class_2487 compoundTag = EntityDataUtils.saveAsPassenger(entityCopyFrom);
                        if (compoundTag != null) {
                           compoundTag.method_10551("Dimension");
                           tag = tag.method_10543(compoundTag);
                        }
                     }
                  }

                  if (tag.method_10545("id")) {
                     BooleanWrapper usedNewUuid = new BooleanWrapper(false);
                     class_1297 spawned = VersionUtils.genericLoadEntityRecursive(
                        tag, serverLevel, new VersionUtils.LegacyEntitySpawnRequest(class_3730.field_16462, true), entity -> {
                           if (usedNewUuid.value) {
                              entity.method_5826(UUID.randomUUID());
                           } else {
                              usedNewUuid.value = true;
                              entity.method_5826(entry.newUuid);
                           }

                           if (entity instanceof class_1530 hangingEntity) {
                              float changedYaw = entry.yaw - entity.method_36454();
                              int rotations = Math.round(changedYaw / 90.0F);
                              hangingEntity.method_5832(ROTATION_VALUES[rotations & 3]);
                              if (entity instanceof class_1533 itemFrame && itemFrame.method_5735().method_10166() == class_2351.field_11052) {
                                 itemFrame.method_6939(itemFrame.method_6934() - Math.round(changedYaw / 45.0F));
                              }
                           }

                           entity.method_5814(entry.position.field_1352, entry.position.field_1351, entry.position.field_1350);
                           entity.method_36456(entry.yaw);
                           entity.method_36457(entry.pitch);
                           entity.method_5847(entity.method_36454());
                           return entity;
                        }
                     );
                     if (spawned != null) {
                        serverLevel.method_30736(spawned);
                     }
                  }
               }
            }
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundSpawnEntity::new);
   }

   @Override
   public void send() {
      if (!ClientEvents.serverSupportsProtocol(SupportedProtocol.CREATE_ENTITY)) {
         ChatUtils.error(UNSUPPORTED_MESSAGE);
      } else {
         AxiomServerboundPacket.super.send();
      }
   }

   public record SpawnEntry(UUID newUuid, class_243 position, float yaw, float pitch, @Nullable UUID copyFrom, class_2487 tag) {
      public SpawnEntry(class_2540 friendlyByteBuf) {
         this(
            friendlyByteBuf.method_10790(),
            new class_243(friendlyByteBuf.readDouble(), friendlyByteBuf.readDouble(), friendlyByteBuf.readDouble()),
            friendlyByteBuf.readFloat(),
            friendlyByteBuf.readFloat(),
            (UUID)friendlyByteBuf.method_43827(buf -> buf.method_10790()),
            friendlyByteBuf.method_10798()
         );
      }

      public static void write(class_2540 friendlyByteBuf, AxiomServerboundSpawnEntity.SpawnEntry entry) {
         friendlyByteBuf.method_10797(entry.newUuid);
         friendlyByteBuf.method_52940(entry.position.field_1352);
         friendlyByteBuf.method_52940(entry.position.field_1351);
         friendlyByteBuf.method_52940(entry.position.field_1350);
         friendlyByteBuf.method_52941(entry.yaw);
         friendlyByteBuf.method_52941(entry.pitch);
         friendlyByteBuf.method_43826(entry.copyFrom, (buf, uuid) -> buf.method_10797(uuid));
         friendlyByteBuf.method_10794(entry.tag);
      }
   }
}

package com.mrcrayfish.furniture.refurbished.mail;

import com.google.common.collect.ImmutableList;
import com.mojang.authlib.GameProfile;
import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.Constants;
import com.mrcrayfish.furniture.refurbished.blockentity.MailboxBlockEntity;
import com.mrcrayfish.furniture.refurbished.client.ClientMailbox;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableObject;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

public class DeliveryService extends SavedData {
   private static final String STORAGE_ID = "refurbished_furniture_delivery_service";
   private final MinecraftServer server;
   private final Map<Pair<ResourceLocation, BlockPos>, Mailbox> locator = new HashMap<>();
   private final Map<UUID, Mailbox> mailboxes = new ConcurrentHashMap<>();
   private final Queue<Mailbox> removal = new ArrayDeque<>();
   private final Map<UUID, Pair<ResourceLocation, BlockPos>> pendingNames = new HashMap<>();

   public static Optional<DeliveryService> get(MinecraftServer server) {
      ServerLevel level = server.getLevel(Level.OVERWORLD);
      return level != null
         ? Optional.of((DeliveryService)level.getDataStorage().computeIfAbsent(createFactory(server), "refurbished_furniture_delivery_service"))
         : Optional.empty();
   }

   public static Factory<DeliveryService> createFactory(MinecraftServer server) {
      return new Factory(
         () -> new DeliveryService(server), (tag, provider) -> new DeliveryService(server, tag, provider), DataFixTypes.SAVED_DATA_FORCED_CHUNKS
      );
   }

   public DeliveryService(MinecraftServer server) {
      this.server = server;
   }

   public DeliveryService(MinecraftServer server, CompoundTag compound, Provider provider) {
      this.server = server;
      this.load(compound, provider);
   }

   public MinecraftServer getServer() {
      return this.server;
   }

   public void serverTick() {
      while (!this.removal.isEmpty()) {
         Mailbox mailbox = this.removal.poll();
         mailbox.spawnQueueIntoLevel();
         this.mailboxes.remove(mailbox.id());
         this.locator.remove(Pair.of(mailbox.levelKey().location(), mailbox.pos()));
         this.setDirty();
      }

      this.mailboxes.forEach((uuid, mailboxx) -> mailboxx.tick());
   }

   public DeliveryResult sendMail(UUID id, ItemStack stack) {
      Mailbox mailbox = this.mailboxes.get(id);
      if (mailbox == null) {
         return DeliveryResult.createFail(Utils.translationKey("gui", "delivery_service.unknown_mailbox"));
      }

      if (mailbox.queue().size() >= (Integer)Config.SERVER.mailing.deliveryQueueSize.get()) {
         return DeliveryResult.createFail(Utils.translationKey("gui", "delivery_service.mailbox_queue_full"));
      }

      if (!isDeliverableDimension(mailbox.levelKey())) {
         return DeliveryResult.createFail(Utils.translationKey("gui", "delivery_service.undeliverable_dimension"));
      }

      mailbox.queue().offer(stack);
      this.setDirty();
      return DeliveryResult.createSuccess(Utils.translationKey("gui", "delivery_service.package_sent"));
   }

   void removeMailbox(Mailbox mailbox) {
      this.removal.offer(mailbox);
   }

   public boolean canCreateMailbox(Player player) {
      long count = this.mailboxes.values().stream().filter(box -> player.getUUID().equals(box.owner().getValue())).count();
      return ((Integer)Config.SERVER.mailing.maxMailboxesPerPlayer.get()).intValue() > count;
   }

   public Mailbox getOrCreateMailBox(MailboxBlockEntity blockEntity) {
      this.duplicateIdCheck(blockEntity);
      return this.mailboxes.computeIfAbsent(blockEntity.getId(), uuid -> {
         ResourceKey<Level> levelKey = blockEntity.getLevel().dimension();
         BlockPos pos = blockEntity.getBlockPos();
         Mailbox mailbox = new Mailbox(uuid, levelKey, pos, new MutableObject(), new MutableObject(""), new ArrayDeque<>(), new MutableBoolean(), this);
         this.locator.put(Pair.of(levelKey.location(), pos), mailbox);
         this.setDirty();
         return mailbox;
      });
   }

   private void duplicateIdCheck(MailboxBlockEntity blockEntity) {
      Mailbox box = this.mailboxes.get(blockEntity.getId());
      if (box != null && !box.pos().equals(blockEntity.getBlockPos())) {
         blockEntity.regenerateId();
      }
   }

   public Optional<Mailbox> getMailboxAtPosition(Level level, BlockPos pos) {
      return Optional.ofNullable(this.locator.get(Pair.of(level.dimension().location(), pos)));
   }

   public void markMailboxAsPendingName(Player player, Level level, BlockPos pos) {
      this.pendingNames.put(player.getUUID(), Pair.of(level.dimension().location(), pos));
   }

   public boolean renameMailbox(Player player, Level level, BlockPos pos, String customName) {
      Pair<ResourceLocation, BlockPos> pendingLocation = this.pendingNames.remove(player.getUUID());
      return this.getMailboxAtPosition(level, pos).map(mailbox -> {
         if (!Objects.equals(mailbox.owner().getValue(), player.getUUID())) {
            return false;
         }

         Pair<ResourceLocation, BlockPos> location = Pair.of(level.dimension().location(), pos);
         return Objects.equals(location, pendingLocation) && mailbox.rename(customName);
      }).orElse(false);
   }

   public Collection<IMailbox> getMailboxes() {
      return Collections.unmodifiableCollection(this.mailboxes.values());
   }

   public void encodeMailboxes(FriendlyByteBuf buf) {
      buf.writeCollection(this.mailboxes.values(), (buf1, mailbox) -> {
         buf1.writeUUID(mailbox.getId());
         buf1.writeOptional(mailbox.getOwner(), (buf2, profile) -> {
            buf2.writeUUID(profile.getId());
            buf2.writeOptional(Optional.ofNullable(profile.getName()), FriendlyByteBuf::writeUtf);
         });
         buf1.writeOptional(mailbox.getCustomName(), FriendlyByteBuf::writeUtf);
      });
   }

   public static List<IMailbox> decodeMailboxes(FriendlyByteBuf buf) {
      List<IMailbox> list = buf.readList(buf1 -> {
         UUID mailboxId = buf1.readUUID();
         Optional<GameProfile> profile = buf1.readOptional(buf2 -> {
            UUID playerId = buf2.readUUID();
            Optional<String> name = buf2.readOptional(FriendlyByteBuf::readUtf);
            return new GameProfile(playerId, name.orElse("Unknown"));
         });
         Optional<String> mailboxName = buf1.readOptional(FriendlyByteBuf::readUtf);
         return new ClientMailbox(mailboxId, profile, mailboxName);
      });
      return ImmutableList.copyOf(list);
   }

   private void load(CompoundTag compound, Provider provider) {
      if (compound.contains("Mailboxes", 9)) {
         ListTag list = compound.getList("Mailboxes", 10);
         list.forEach(tag -> {
            try {
               CompoundTag mailboxTag = (CompoundTag)tag;
               ResourceKey<Level> levelKey = createLevelKey(mailboxTag.getString("Level"));
               if (levelKey == null) {
                  Constants.LOG.error("Failed to load a mailbox due to invalid dimension");
                  return;
               }

               UUID id = mailboxTag.getUUID("UUID");
               BlockPos pos = BlockPos.of(mailboxTag.getLong("BlockPosition"));
               MutableObject<UUID> owner = new MutableObject();
               if (mailboxTag.contains("Owner", 11)) {
                  owner.setValue(mailboxTag.getUUID("Owner"));
               }

               String customName = mailboxTag.getString("CustomName");
               customName = customName.substring(0, Math.min(customName.length(), 32));
               Queue<ItemStack> queue = Mailbox.readQueueListTag(mailboxTag, provider);
               Mailbox mailbox = new Mailbox(id, levelKey, pos, owner, new MutableObject(customName), queue, new MutableBoolean(), this);
               this.mailboxes.putIfAbsent(id, mailbox);
               this.locator.put(Pair.of(levelKey.location(), pos), mailbox);
            } catch (Exception e) {
               Constants.LOG.error("Failed to load a mailbox due to invalid data");
            }
         });
      }
   }

   public CompoundTag save(CompoundTag tag, Provider provider) {
      ListTag list = new ListTag();
      this.mailboxes.forEach((uuid, mailbox) -> {
         if (!mailbox.removed().booleanValue()) {
            CompoundTag mailboxTag = new CompoundTag();
            mailboxTag.putUUID("UUID", uuid);
            mailboxTag.putString("Level", mailbox.levelKey().location().toString());
            mailboxTag.putLong("BlockPosition", mailbox.pos().asLong());
            Optional.ofNullable((UUID)mailbox.owner().getValue()).ifPresent(id -> mailboxTag.putUUID("Owner", (UUID)id));
            Optional.ofNullable((String)mailbox.customName().getValue()).ifPresent(name -> mailboxTag.putString("CustomName", (String)name));
            mailbox.writeQueue(mailboxTag, provider);
            list.add(mailboxTag);
         }
      });
      tag.put("Mailboxes", list);
      return tag;
   }

   @Nullable
   private static ResourceKey<Level> createLevelKey(String levelKey) {
      ResourceKey var10000;
      if (levelKey.isBlank()) {
         var10000 = null;
      } else {
         switch (levelKey) {
            case "minecraft:overworld":
               var10000 = Level.OVERWORLD;
               break;
            case "minecraft:the_nether":
               var10000 = Level.NETHER;
               break;
            case "minecraft:the_end":
               var10000 = Level.END;
               break;
            default:
               var10000 = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(levelKey));
         }
      }

      return var10000;
   }

   public static boolean isBannedItem(ItemStack stack) {
      if ((Boolean)Config.SERVER.mailing.banSendingItemsWithInventories.get() && !stack.getItem().canFitInsideContainerItems()) {
         return true;
      }

      String name = stack.getItem().getDescriptionId();
      return ((List)Config.SERVER.mailing.bannedItems.get()).contains(name);
   }

   public static boolean isDeliverableDimension(Level level) {
      return isDeliverableDimension(level.dimension());
   }

   public static boolean isDeliverableDimension(ResourceKey<Level> key) {
      List<String> validDimensions = (List<String>)Config.SERVER.mailing.allowedDimensions.get();
      return !validDimensions.isEmpty() ? validDimensions.contains(key.location().toString()) : true;
   }
}

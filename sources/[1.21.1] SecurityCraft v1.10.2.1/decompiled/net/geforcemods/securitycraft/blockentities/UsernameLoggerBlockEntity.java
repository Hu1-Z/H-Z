package net.geforcemods.securitycraft.blockentities;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.network.client.UpdateLogger;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;

public class UsernameLoggerBlockEntity extends DisguisableBlockEntity implements ITickingBlockEntity, ILockable {
   public static final int LOGGER_LIST_SIZE = 128;
   private static final int TICKS_BETWEEN_ATTACKS = 80;
   private final Option.IntOption searchRadius = new Option.IntOption("searchRadius", 3, 1, 20, 1);
   private final Option.DisabledOption disabled = new Option.DisabledOption(false);
   private final Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private final Option.RespectInvisibilityOption respectInvisibility = new Option.RespectInvisibilityOption();
   private final Option.IntOption repeatedLogInterval = new Option.IntOption("repeatedLogInterval", 1, 1, 120, 1);
   private UsernameLoggerBlockEntity.UsernameLoggerEntry[] entries = new UsernameLoggerBlockEntity.UsernameLoggerEntry[128];
   private int nextEmptyIndex = -1;
   private int cooldown = 80;

   public UsernameLoggerBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.USERNAME_LOGGER_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (!this.isDisabled()) {
         if (this.cooldown > 0) {
            this.cooldown--;
         } else if (level.getBestNeighborSignal(pos) > 0) {
            long timestamp = System.currentTimeMillis();
            List<Player> nearbyPlayers = level.getEntitiesOfClass(
               Player.class,
               new AABB(pos).inflate(((Integer)this.searchRadius.get()).intValue()),
               e -> e.canBeSeenByAnyone()
                  && (!this.isOwnedBy(e) || !this.ignoresOwner())
                  && !this.isAllowed(e)
                  && !this.respectInvisibility.isConsideredInvisible(e)
                  && !this.wasPlayerRecentlyAdded(e.getName().getString(), timestamp)
            );
            if (!nearbyPlayers.isEmpty()) {
               boolean changed = false;

               for (Player nearbyPlayer : nearbyPlayers) {
                  String nearbyPlayerName = nearbyPlayer.getName().getString();
                  if (this.isModuleEnabled(ModuleType.SMART) && this.overrideLastEntry(nearbyPlayer, nearbyPlayerName, timestamp)) {
                     changed = true;
                  } else if (this.addEntry(nearbyPlayer, nearbyPlayerName, timestamp)) {
                     changed = true;
                  }
               }

               if (changed) {
                  this.setChanged();
                  this.syncLoggedPlayersToClient();
               }
            }

            this.cooldown = 80;
         }
      }
   }

   public boolean overrideLastEntry(Player nearbyPlayer, String nearbyPlayerName, long timestamp) {
      for (int i = 127; i >= 0; i--) {
         UsernameLoggerBlockEntity.UsernameLoggerEntry entry = this.getEntry(i);
         if (entry != null && entry.playerName.equals(nearbyPlayerName)) {
            this.getEntries()[i] = new UsernameLoggerBlockEntity.UsernameLoggerEntry(nearbyPlayerName, nearbyPlayer.getGameProfile().getId(), timestamp);
            return true;
         }
      }

      return false;
   }

   public boolean addEntry(Player nearbyPlayer, String nearbyPlayerName, long timestamp) {
      this.updateNextEmptyIndex();
      if (this.nextEmptyIndex >= 0 && this.nextEmptyIndex < 128) {
         this.getEntries()[this.nextEmptyIndex++] = new UsernameLoggerBlockEntity.UsernameLoggerEntry(
            nearbyPlayerName, nearbyPlayer.getGameProfile().getId(), timestamp
         );
         return true;
      } else {
         return false;
      }
   }

   private void updateNextEmptyIndex() {
      if (this.nextEmptyIndex < 0) {
         for (int i = 0; i < 128; i++) {
            if (this.getEntries()[i] == null) {
               this.nextEmptyIndex = i;
               break;
            }
         }
      }
   }

   private boolean wasPlayerRecentlyAdded(String username, long timestamp) {
      long timeout = ((Integer)this.repeatedLogInterval.get()).intValue() * 1000L;

      for (UsernameLoggerBlockEntity.UsernameLoggerEntry entry : this.getEntries()) {
         if (entry != null && entry.playerName.equals(username) && entry.timestamp + timeout > timestamp) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      ListTag players = new ListTag();

      for (UsernameLoggerBlockEntity.UsernameLoggerEntry entry : this.entries) {
         if (entry != null) {
            players.add(
               (Tag)UsernameLoggerBlockEntity.UsernameLoggerEntry.CODEC
                  .encodeStart(lookupProvider.createSerializationContext(NbtOps.INSTANCE), entry)
                  .getOrThrow()
            );
         }
      }

      tag.put("players", players);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.clearEntries();
      if (tag.contains("players")) {
         ListTag players = tag.getList("players", 10);
         int i = 0;

         for (Tag entry : players) {
            try {
               Optional<UsernameLoggerBlockEntity.UsernameLoggerEntry> optional = UsernameLoggerBlockEntity.UsernameLoggerEntry.CODEC
                  .decode(NbtOps.INSTANCE, entry)
                  .result()
                  .map(Pair::getFirst);
               if (optional.isPresent()) {
                  this.entries[i++] = optional.get();
               }
            } catch (Exception exception) {
               SecurityCraft.LOGGER
                  .error("Failed to load Username Logger list entry at position {}: {}\n{}", new Object[]{this.worldPosition, entry, exception});
            }

            if (i == 128) {
               break;
            }
         }
      } else {
         for (int i = 0; i < 128; i++) {
            String playerName = tag.getString("player" + i);
            if (!playerName.isEmpty()) {
               String uuidAsString = tag.getString("uuid" + i);
               UUID uuid = !uuidAsString.isEmpty() ? UUID.fromString(uuidAsString) : UUID.randomUUID();
               long timestamp = tag.getLong("timestamp" + i);
               this.entries[i] = new UsernameLoggerBlockEntity.UsernameLoggerEntry(playerName, uuid, timestamp);
            }
         }
      }
   }

   public void syncLoggedPlayersToClient() {
      for (int i = 0; i < 128; i++) {
         UsernameLoggerBlockEntity.UsernameLoggerEntry entry = this.getEntry(i);
         if (entry != null) {
            PacketDistributor.sendToPlayersTrackingChunk(
               (ServerLevel)this.level,
               new ChunkPos(this.worldPosition),
               new UpdateLogger(this.worldPosition, i, entry.playerName, entry.uuid, entry.timestamp),
               new CustomPacketPayload[0]
            );
         }
      }
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.DISGUISE, ModuleType.ALLOWLIST, ModuleType.SMART};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.searchRadius, this.disabled, this.ignoreOwner, this.respectInvisibility, this.repeatedLogInterval};
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }

   public UsernameLoggerBlockEntity.UsernameLoggerEntry[] getEntries() {
      return this.entries;
   }

   public UsernameLoggerBlockEntity.UsernameLoggerEntry getEntry(int index) {
      return index >= 128 ? null : this.getEntries()[index];
   }

   public void clearEntries() {
      this.entries = new UsernameLoggerBlockEntity.UsernameLoggerEntry[128];
      this.nextEmptyIndex = -1;
   }

   public record UsernameLoggerEntry(String playerName, UUID uuid, long timestamp) {
      public static final Codec<UsernameLoggerBlockEntity.UsernameLoggerEntry> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               Codec.STRING.fieldOf("player_name").forGetter(UsernameLoggerBlockEntity.UsernameLoggerEntry::playerName),
               UUIDUtil.CODEC.fieldOf("uuid").forGetter(UsernameLoggerBlockEntity.UsernameLoggerEntry::uuid),
               Codec.LONG.fieldOf("timestamp").forGetter(UsernameLoggerBlockEntity.UsernameLoggerEntry::timestamp)
            )
            .apply(i, UsernameLoggerBlockEntity.UsernameLoggerEntry::new)
      );
   }
}

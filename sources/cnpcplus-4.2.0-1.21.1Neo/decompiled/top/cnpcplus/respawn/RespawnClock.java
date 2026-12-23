package top.cnpcplus.respawn;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = "cnpcplus")
public final class RespawnClock extends SavedData {
   private static final ExecutorService DISK = Executors.newSingleThreadExecutor(task -> {
      Thread thread = new Thread(task, "cnpcplus-respawn-disk");
      thread.setDaemon(true);
      return thread;
   });
   private static final Factory<RespawnClock> FACTORY = new Factory(RespawnClock::new, (tag, lookup) -> load(tag));
   private final UUID id;
   private long ticks;
   private Future<Boolean> pending;

   public RespawnClock() {
      this(UUID.randomUUID(), 0L);
      this.setDirty();
   }

   private RespawnClock(UUID id, long ticks) {
      this.id = id;
      this.ticks = ticks;
   }

   public static RespawnClock get(ServerLevel level) {
      if (!level.getServer().isSameThread()) {
         throw new IllegalStateException("Respawn clock requires server thread");
      } else {
         return (RespawnClock)level.getDataStorage().computeIfAbsent(FACTORY, "cnpcplus_respawn_clock");
      }
   }

   public UUID id() {
      return this.id;
   }

   public long now() {
      this.checkWrite();
      return this.ticks;
   }

   public void advance(boolean timeFlows) {
      this.checkWrite();
      if (timeFlows && this.ticks < Long.MAX_VALUE) {
         this.ticks++;
         this.setDirty();
      }
   }

   public void restoreFloor(UUID clockId, long checkpoint) {
      if (this.id.equals(clockId) && checkpoint > this.ticks) {
         this.ticks = checkpoint;
         this.setDirty();
      }
   }

   public static RespawnClock load(CompoundTag tag) {
      RespawnClock.Snapshot snapshot = RespawnClock.Snapshot.read(tag);
      return new RespawnClock(snapshot.id(), snapshot.ticks());
   }

   public CompoundTag save(CompoundTag tag, Provider lookup) {
      return new RespawnClock.Snapshot(this.id, this.ticks).write(tag);
   }

   public void save(File file, Provider lookup) {
      this.checkWrite();
      if (this.isDirty() && this.pending == null) {
         RespawnClock.Snapshot snapshot = new RespawnClock.Snapshot(this.id, this.ticks);
         this.pending = DISK.submit(() -> writeSnapshot(file, snapshot));
         this.setDirty(false);
      }
   }

   private void checkWrite() {
      if (this.pending != null && this.pending.isDone()) {
         try {
            if (!this.pending.get()) {
               this.setDirty();
            }
         } catch (Exception e) {
            this.setDirty();
            LoggerFactory.getLogger("cnpcplus").error("[respawn] clock save failed", e);
         }

         this.pending = null;
      }
   }

   static boolean writeSnapshot(File file, RespawnClock.Snapshot snapshot) {
      Path temporary = null;

      try {
         Path destination = file.toPath().toAbsolutePath();
         if (Files.exists(destination)) {
            RespawnClock.Snapshot old = RespawnClock.Snapshot.read(NbtIo.readCompressed(destination, NbtAccounter.unlimitedHeap()).getCompound("data"));
            if (!old.id().equals(snapshot.id()) || old.ticks() > snapshot.ticks()) {
               throw new IOException("Refusing to replace another or newer clock");
            }
         }

         Files.createDirectories(destination.getParent());
         temporary = Files.createTempFile(destination.getParent(), "cnpcplus-respawn-", ".tmp");
         CompoundTag root = new CompoundTag();
         root.put("data", snapshot.write(new CompoundTag()));
         NbtUtils.addCurrentDataVersion(root);
         NbtIo.writeCompressed(root, temporary);
         if (!RespawnClock.Snapshot.read(NbtIo.readCompressed(temporary, NbtAccounter.unlimitedHeap()).getCompound("data")).equals(snapshot)) {
            throw new IOException("Clock verification failed");
         }

         try {
            Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
         }

         return true;
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("[respawn] clock write failed; original retained: {}", file, e);
         return false;
      } finally {
         if (temporary != null) {
            try {
               Files.deleteIfExists(temporary);
            } catch (IOException var15) {
            }
         }
      }
   }

   public static void awaitDiskPending() {
      try {
         DISK.submit(() -> {}).get(30L, TimeUnit.SECONDS);
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("[respawn] waiting for clock IO failed", e);
      }
   }

   @SubscribeEvent
   public static void tick(Post event) {
      if (event.getLevel() instanceof ServerLevel level) {
         get(level).advance(true);
      }
   }

   @SubscribeEvent
   public static void stopping(ServerStoppingEvent event) {
      awaitDiskPending();

      for (ServerLevel level : event.getServer().getAllLevels()) {
         RespawnClock clock = get(level);
         clock.checkWrite();
         level.getDataStorage().save();
      }
   }

   @SubscribeEvent
   public static void stopped(ServerStoppedEvent event) {
      awaitDiskPending();
   }

   public record Snapshot(UUID id, long ticks) {
      public Snapshot(UUID id, long ticks) {
         if (id != null && ticks >= 0L) {
            this.id = id;
            this.ticks = ticks;
         } else {
            throw new IllegalArgumentException("Invalid respawn clock snapshot");
         }
      }

      CompoundTag write(CompoundTag tag) {
         tag.putUUID("ClockId", this.id);
         tag.putLong("Ticks", this.ticks);
         return tag;
      }

      static RespawnClock.Snapshot read(CompoundTag tag) {
         if (tag.hasUUID("ClockId") && tag.contains("Ticks", 4)) {
            return new RespawnClock.Snapshot(tag.getUUID("ClockId"), tag.getLong("Ticks"));
         } else {
            throw new IllegalArgumentException("Missing respawn clock checkpoint");
         }
      }
   }
}

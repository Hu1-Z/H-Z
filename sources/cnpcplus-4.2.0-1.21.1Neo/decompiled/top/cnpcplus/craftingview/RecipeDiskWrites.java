package top.cnpcplus.craftingview;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = "cnpcplus")
public final class RecipeDiskWrites {
   private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(task -> {
      Thread thread = new Thread(task, "cnpcplus-recipe-disk");
      thread.setDaemon(true);
      return thread;
   });

   private RecipeDiskWrites() {
   }

   public static CompletableFuture<Void> save(Path target, CompoundTag root, boolean keepBackup) {
      CompoundTag snapshot = root.copy();
      return CompletableFuture.runAsync(() -> {
         try {
            Files.createDirectories(target.getParent());
            Path temporary = target.resolveSibling(target.getFileName() + ".tmp");

            try (OutputStream output = Files.newOutputStream(temporary)) {
               NbtIo.writeCompressed(snapshot, output);
            }

            if (keepBackup && Files.isRegularFile(target)) {
               Files.copy(target, target.resolveSibling(target.getFileName() + "_old"), StandardCopyOption.REPLACE_EXISTING);
            }

            try {
               Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
               Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
         } catch (IOException e) {
            throw new CompletionException(e);
         }
      }, WRITER).whenComplete((done, error) -> {
         if (error != null) {
            LoggerFactory.getLogger("cnpcplus").error("Cannot save recipes to {}", target, error);
         }
      });
   }

   @SubscribeEvent
   public static void stopped(ServerStoppedEvent event) {
      awaitPending();
   }

   public static void awaitPending() {
      try {
         WRITER.submit(() -> {}).get(10L, TimeUnit.SECONDS);
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
      } catch (ExecutionException | TimeoutException e) {
         LoggerFactory.getLogger("cnpcplus").error("Waiting for recipe saves failed", e);
      }
   }
}

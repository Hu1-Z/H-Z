package org.spongepowered.configurate.reference;

import java.nio.file.Path;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.spongepowered.configurate.reactive.Disposable;
import org.spongepowered.configurate.reactive.Processor;
import org.spongepowered.configurate.reactive.Subscriber;

class DirectoryListenerRegistration implements Subscriber<WatchEvent<?>> {
   private final Lock lock = new ReentrantLock();
   private final AtomicBoolean acceptingRegistrations = new AtomicBoolean(true);
   private final WatchKey key;
   private final ConcurrentHashMap<Path, Processor<WatchEvent<?>, WatchEvent<?>>> fileListeners = new ConcurrentHashMap<>();
   private final Executor executor;
   private final Processor<WatchEvent<?>, WatchEvent<?>> dirListeners;

   DirectoryListenerRegistration(final WatchKey key, final Executor executor) {
      this.key = Objects.requireNonNull(key, "key");
      this.executor = Objects.requireNonNull(executor, "executor");
      this.dirListeners = Processor.create(executor);
   }

   public WatchKey key() {
      return this.key;
   }

   public void submit(final WatchEvent<?> item) {
      if (this.acceptingRegistrations.get()) {
         Path file = (Path)item.context();
         Processor<WatchEvent<?>, WatchEvent<?>> fileListeners = this.fileListeners
            .computeIfPresent(file, (key, old) -> old.closeIfUnsubscribed() ? null : old);
         this.dirListeners.submit(item);
         if (fileListeners != null) {
            fileListeners.submit(item);
         }
      }
   }

   @Override
   public void onClose() {
      this.lock.lock();

      try {
         try {
            this.dirListeners.onClose();
         } catch (Exception t) {
            this.dirListeners.onError(t);
         }

         this.fileListeners.forEach((k, v) -> {
            try {
               v.onClose();
            } catch (Exception t) {
               v.onError(t);
            }
         });
         this.fileListeners.clear();
         this.key.cancel();
      } finally {
         this.lock.unlock();
      }
   }

   public Disposable subscribe(final Subscriber<WatchEvent<?>> subscriber) {
      if (!this.acceptingRegistrations.get()) {
         return () -> {};
      }

      this.lock.lock();

      try {
         return this.dirListeners.subscribe(subscriber);
      } finally {
         this.lock.unlock();
      }
   }

   public Disposable subscribe(final Path file, final Subscriber<WatchEvent<?>> subscriber) {
      if (!this.acceptingRegistrations.get()) {
         return () -> {};
      }

      this.lock.lock();

      try {
         return this.fileListeners.computeIfAbsent(file, f -> Processor.create(this.executor)).subscribe(subscriber);
      } finally {
         this.lock.unlock();
      }
   }

   public boolean hasSubscribers() {
      this.lock.lock();

      try {
         return this.dirListeners.hasSubscribers() || !this.fileListeners.isEmpty();
      } finally {
         this.lock.unlock();
      }
   }

   @Override
   public boolean equals(final Object o) {
      if (this == o) {
         return true;
      }

      if (!(o instanceof DirectoryListenerRegistration)) {
         return false;
      }

      DirectoryListenerRegistration that = (DirectoryListenerRegistration)o;
      return this.key().equals(that.key()) && this.fileListeners.equals(that.fileListeners) && this.dirListeners.equals(that.dirListeners);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.key(), this.fileListeners, this.dirListeners);
   }

   public boolean closeIfEmpty() {
      this.lock.lock();

      try {
         if (!this.hasSubscribers()) {
            this.onClose();
            return true;
         }
      } finally {
         this.lock.unlock();
      }

      return false;
   }
}

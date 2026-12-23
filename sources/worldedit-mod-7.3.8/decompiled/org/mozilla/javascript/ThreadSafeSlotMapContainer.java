package org.mozilla.javascript;

import java.util.Iterator;
import java.util.concurrent.locks.StampedLock;

class ThreadSafeSlotMapContainer extends SlotMapContainer {
   private final StampedLock lock = new StampedLock();

   ThreadSafeSlotMapContainer(int initialSize) {
      super(initialSize);
   }

   @Override
   public int size() {
      long stamp = this.lock.tryOptimisticRead();
      int s = this.map.size();
      if (this.lock.validate(stamp)) {
         return s;
      }

      stamp = this.lock.readLock();

      try {
         return this.map.size();
      } finally {
         this.lock.unlockRead(stamp);
      }
   }

   @Override
   public int dirtySize() {
      assert this.lock.isReadLocked();
      return this.map.size();
   }

   @Override
   public boolean isEmpty() {
      long stamp = this.lock.tryOptimisticRead();
      boolean e = this.map.isEmpty();
      if (this.lock.validate(stamp)) {
         return e;
      }

      stamp = this.lock.readLock();

      try {
         return this.map.isEmpty();
      } finally {
         this.lock.unlockRead(stamp);
      }
   }

   @Override
   public ScriptableObject.Slot get(Object key, int index, ScriptableObject.SlotAccess accessType) {
      long stamp = this.lock.writeLock();

      try {
         if (accessType != ScriptableObject.SlotAccess.QUERY) {
            this.checkMapSize();
         }

         return this.map.get(key, index, accessType);
      } finally {
         this.lock.unlockWrite(stamp);
      }
   }

   @Override
   public ScriptableObject.Slot query(Object key, int index) {
      long stamp = this.lock.tryOptimisticRead();
      ScriptableObject.Slot s = this.map.query(key, index);
      if (this.lock.validate(stamp)) {
         return s;
      }

      stamp = this.lock.readLock();

      try {
         return this.map.query(key, index);
      } finally {
         this.lock.unlockRead(stamp);
      }
   }

   @Override
   public void addSlot(ScriptableObject.Slot newSlot) {
      long stamp = this.lock.writeLock();

      try {
         this.checkMapSize();
         this.map.addSlot(newSlot);
      } finally {
         this.lock.unlockWrite(stamp);
      }
   }

   @Override
   public void remove(Object key, int index) {
      long stamp = this.lock.writeLock();

      try {
         this.map.remove(key, index);
      } finally {
         this.lock.unlockWrite(stamp);
      }
   }

   @Override
   public long readLock() {
      return this.lock.readLock();
   }

   @Override
   public void unlockRead(long stamp) {
      this.lock.unlockRead(stamp);
   }

   @Override
   public Iterator<ScriptableObject.Slot> iterator() {
      assert this.lock.isReadLocked();
      return this.map.iterator();
   }

   @Override
   protected void checkMapSize() {
      assert this.lock.isWriteLocked();
      super.checkMapSize();
   }
}

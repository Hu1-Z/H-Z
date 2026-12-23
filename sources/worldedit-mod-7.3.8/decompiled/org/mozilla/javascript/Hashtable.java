package org.mozilla.javascript;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class Hashtable implements Serializable, Iterable<Hashtable.Entry> {
   private static final long serialVersionUID = -7151554912419543747L;
   private final HashMap<Object, Hashtable.Entry> map = new HashMap<>();
   private Hashtable.Entry first = null;
   private Hashtable.Entry last = null;

   private static Hashtable.Entry makeDummy() {
      Hashtable.Entry d = new Hashtable.Entry();
      d.clear();
      return d;
   }

   public int size() {
      return this.map.size();
   }

   public void put(Object key, Object value) {
      Hashtable.Entry nv = new Hashtable.Entry(key, value);
      Hashtable.Entry ev = this.map.putIfAbsent(nv, nv);
      if (ev == null) {
         if (this.first == null) {
            this.first = this.last = nv;
         } else {
            this.last.next = nv;
            nv.prev = this.last;
            this.last = nv;
         }
      } else {
         ev.value = value;
      }
   }

   public Object get(Object key) {
      Hashtable.Entry e = new Hashtable.Entry(key, null);
      Hashtable.Entry v = this.map.get(e);
      return v == null ? null : v.value;
   }

   public boolean has(Object key) {
      Hashtable.Entry e = new Hashtable.Entry(key, null);
      return this.map.containsKey(e);
   }

   public Object delete(Object key) {
      Hashtable.Entry e = new Hashtable.Entry(key, null);
      Hashtable.Entry v = this.map.remove(e);
      if (v == null) {
         return null;
      }

      if (v == this.first) {
         if (v == this.last) {
            v.clear();
            v.prev = null;
         } else {
            this.first = v.next;
            this.first.prev = null;
            if (this.first.next != null) {
               this.first.next.prev = this.first;
            }
         }
      } else {
         Hashtable.Entry prev = v.prev;
         prev.next = v.next;
         v.prev = null;
         if (v.next != null) {
            v.next.prev = prev;
         } else {
            assert v == this.last;
            this.last = prev;
         }
      }

      return v.clear();
   }

   public void clear() {
      Iterator<Hashtable.Entry> it = this.iterator();
      it.forEachRemaining(Hashtable.Entry::clear);
      if (this.first != null) {
         Hashtable.Entry dummy = makeDummy();
         this.last.next = dummy;
         this.first = this.last = dummy;
      }

      this.map.clear();
   }

   @Override
   public Iterator<Hashtable.Entry> iterator() {
      return new Hashtable.Iter(this.first);
   }

   public static final class Entry implements Serializable {
      private static final long serialVersionUID = 4086572107122965503L;
      protected Object key;
      protected Object value;
      protected boolean deleted;
      protected Hashtable.Entry next;
      protected Hashtable.Entry prev;
      private final int hashCode;

      Entry() {
         this.hashCode = 0;
      }

      Entry(Object k, Object value) {
         if (k instanceof Number && !(k instanceof Double)) {
            this.key = ((Number)k).doubleValue();
         } else if (k instanceof ConsString) {
            this.key = k.toString();
         } else {
            this.key = k;
         }

         if (this.key == null) {
            this.hashCode = 0;
         } else if (k.equals(ScriptRuntime.negativeZeroObj)) {
            this.hashCode = 0;
         } else {
            this.hashCode = this.key.hashCode();
         }

         this.value = value;
      }

      public Object key() {
         return this.key;
      }

      public Object value() {
         return this.value;
      }

      Object clear() {
         Object ret = this.value;
         this.key = Undefined.instance;
         this.value = Undefined.instance;
         this.deleted = true;
         return ret;
      }

      @Override
      public int hashCode() {
         return this.hashCode;
      }

      @Override
      public boolean equals(Object o) {
         if (o == null) {
            return false;
         }

         try {
            return ScriptRuntime.sameZero(this.key, ((Hashtable.Entry)o).key);
         } catch (ClassCastException cce) {
            return false;
         }
      }
   }

   private static final class Iter implements Iterator<Hashtable.Entry> {
      private Hashtable.Entry pos;

      Iter(Hashtable.Entry start) {
         Hashtable.Entry dummy = Hashtable.makeDummy();
         dummy.next = start;
         this.pos = dummy;
      }

      private void skipDeleted() {
         while (this.pos.next != null && this.pos.next.deleted) {
            this.pos = this.pos.next;
         }
      }

      @Override
      public boolean hasNext() {
         this.skipDeleted();
         return this.pos != null && this.pos.next != null;
      }

      public Hashtable.Entry next() {
         this.skipDeleted();
         if (this.pos != null && this.pos.next != null) {
            Hashtable.Entry e = this.pos.next;
            this.pos = this.pos.next;
            return e;
         } else {
            throw new NoSuchElementException();
         }
      }
   }
}

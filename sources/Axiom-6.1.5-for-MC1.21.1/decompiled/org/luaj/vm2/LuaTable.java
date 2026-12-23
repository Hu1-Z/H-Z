package org.luaj.vm2;

import java.lang.ref.WeakReference;
import java.util.Vector;

public class LuaTable extends LuaValue implements Metatable {
   private static final int MIN_HASH_CAPACITY = 2;
   private static final LuaString N = valueOf("n");
   protected LuaValue[] array;
   protected LuaTable.Slot[] hash;
   protected int hashEntries;
   protected Metatable m_metatable;
   private static final LuaTable.Slot[] NOBUCKETS = new LuaTable.Slot[0];

   public LuaTable() {
      this.array = NOVALS;
      this.hash = NOBUCKETS;
   }

   public LuaTable(int narray, int nhash) {
      this.presize(narray, nhash);
   }

   public LuaTable(LuaValue[] named, LuaValue[] unnamed, Varargs lastarg) {
      int nn = named != null ? named.length : 0;
      int nu = unnamed != null ? unnamed.length : 0;
      int nl = lastarg != null ? lastarg.narg() : 0;
      this.presize(nu + nl, nn >> 1);

      for (int i = 0; i < nu; i++) {
         this.rawset(i + 1, unnamed[i]);
      }

      if (lastarg != null) {
         int i = 1;

         for (int n = lastarg.narg(); i <= n; i++) {
            this.rawset(nu + i, lastarg.arg(i));
         }
      }

      for (int i = 0; i < nn; i += 2) {
         if (!named[i + 1].isnil()) {
            this.rawset(named[i], named[i + 1]);
         }
      }
   }

   public LuaTable(Varargs varargs) {
      this(varargs, 1);
   }

   public LuaTable(Varargs varargs, int firstarg) {
      int nskip = firstarg - 1;
      int n = Math.max(varargs.narg() - nskip, 0);
      this.presize(n, 1);
      this.set(N, valueOf(n));

      for (int i = 1; i <= n; i++) {
         this.set(i, varargs.arg(i + nskip));
      }
   }

   @Override
   public int type() {
      return 5;
   }

   @Override
   public String typename() {
      return "table";
   }

   @Override
   public boolean istable() {
      return true;
   }

   @Override
   public LuaTable checktable() {
      return this;
   }

   @Override
   public LuaTable opttable(LuaTable defval) {
      return this;
   }

   @Override
   public void presize(int narray) {
      if (narray > this.array.length) {
         this.array = resize(this.array, 1 << log2(narray));
      }
   }

   public void presize(int narray, int nhash) {
      if (nhash > 0 && nhash < 2) {
         nhash = 2;
      }

      this.array = narray > 0 ? new LuaValue[1 << log2(narray)] : NOVALS;
      this.hash = nhash > 0 ? new LuaTable.Slot[1 << log2(nhash)] : NOBUCKETS;
      this.hashEntries = 0;
   }

   private static LuaValue[] resize(LuaValue[] old, int n) {
      LuaValue[] v = new LuaValue[n];
      System.arraycopy(old, 0, v, 0, old.length);
      return v;
   }

   protected int getArrayLength() {
      return this.array.length;
   }

   protected int getHashLength() {
      return this.hash.length;
   }

   @Override
   public LuaValue getmetatable() {
      return this.m_metatable != null ? this.m_metatable.toLuaValue() : null;
   }

   @Override
   public LuaValue setmetatable(LuaValue metatable) {
      boolean hadWeakKeys = this.m_metatable != null && this.m_metatable.useWeakKeys();
      boolean hadWeakValues = this.m_metatable != null && this.m_metatable.useWeakValues();
      this.m_metatable = metatableOf(metatable);
      if (hadWeakKeys != (this.m_metatable != null && this.m_metatable.useWeakKeys())
         || hadWeakValues != (this.m_metatable != null && this.m_metatable.useWeakValues())) {
         this.rehash(0);
      }

      return this;
   }

   @Override
   public LuaValue get(int key) {
      LuaValue v = this.rawget(key);
      return v.isnil() && this.m_metatable != null ? gettable(this, valueOf(key)) : v;
   }

   @Override
   public LuaValue get(LuaValue key) {
      LuaValue v = this.rawget(key);
      return v.isnil() && this.m_metatable != null ? gettable(this, key) : v;
   }

   @Override
   public LuaValue rawget(int key) {
      if (key > 0 && key <= this.array.length) {
         LuaValue v = this.m_metatable == null ? this.array[key - 1] : this.m_metatable.arrayget(this.array, key - 1);
         return v != null ? v : NIL;
      } else {
         return this.hashget(LuaInteger.valueOf(key));
      }
   }

   @Override
   public LuaValue rawget(LuaValue key) {
      if (key.isinttype()) {
         int ikey = key.toint();
         if (ikey > 0 && ikey <= this.array.length) {
            LuaValue v = this.m_metatable == null ? this.array[ikey - 1] : this.m_metatable.arrayget(this.array, ikey - 1);
            return v != null ? v : NIL;
         }
      }

      return this.hashget(key);
   }

   protected LuaValue hashget(LuaValue key) {
      if (this.hashEntries > 0) {
         for (LuaTable.Slot slot = this.hash[this.hashSlot(key)]; slot != null; slot = slot.rest()) {
            LuaTable.StrongSlot foundSlot;
            if ((foundSlot = slot.find(key)) != null) {
               return foundSlot.value();
            }
         }
      }

      return NIL;
   }

   @Override
   public void set(int key, LuaValue value) {
      if (this.m_metatable == null || !this.rawget(key).isnil() || !settable(this, LuaInteger.valueOf(key), value)) {
         this.rawset(key, value);
      }
   }

   @Override
   public void set(LuaValue key, LuaValue value) {
      if (key != null && (key.isvalidkey() || this.metatag(NEWINDEX).isfunction())) {
         if (this.m_metatable == null || !this.rawget(key).isnil() || !settable(this, key, value)) {
            this.rawset(key, value);
         }
      } else {
         throw new LuaError("value ('" + key + "') can not be used as a table index");
      }
   }

   @Override
   public void rawset(int key, LuaValue value) {
      if (!this.arrayset(key, value)) {
         this.hashset(LuaInteger.valueOf(key), value);
      }
   }

   @Override
   public void rawset(LuaValue key, LuaValue value) {
      if (!key.isinttype() || !this.arrayset(key.toint(), value)) {
         this.hashset(key, value);
      }
   }

   private boolean arrayset(int key, LuaValue value) {
      if (key > 0 && key <= this.array.length) {
         this.array[key - 1] = value.isnil() ? null : (this.m_metatable != null ? this.m_metatable.wrap(value) : value);
         return true;
      } else {
         return false;
      }
   }

   public LuaValue remove(int pos) {
      int n = this.length();
      if (pos == 0) {
         pos = n;
      } else if (pos > n) {
         return NONE;
      }

      LuaValue v = this.get(pos);
      LuaValue r = v;

      while (!r.isnil()) {
         r = this.get(pos + 1);
         this.set(pos++, r);
      }

      return v.isnil() ? NONE : v;
   }

   public void insert(int pos, LuaValue value) {
      if (pos == 0) {
         pos = this.length() + 1;
      }

      while (!value.isnil()) {
         LuaValue v = this.get(pos);
         this.set(pos++, value);
         value = v;
      }
   }

   public LuaValue concat(LuaString sep, int i, int j) {
      Buffer sb = new Buffer();
      if (i <= j) {
         sb.append(this.get(i).checkstring());

         while (++i <= j) {
            sb.append(sep);
            sb.append(this.get(i).checkstring());
         }
      }

      return sb.tostring();
   }

   @Override
   public int length() {
      if (this.m_metatable != null) {
         LuaValue len = this.len();
         if (!len.isint()) {
            throw new LuaError("table length is not an integer: " + len);
         } else {
            return len.toint();
         }
      } else {
         return this.rawlen();
      }
   }

   @Override
   public LuaValue len() {
      LuaValue h = this.metatag(LEN);
      return h.toboolean() ? h.call(this) : LuaInteger.valueOf(this.rawlen());
   }

   @Override
   public int rawlen() {
      int a = this.getArrayLength();
      int n = a + 1;
      int m = 0;

      while (!this.rawget(n).isnil()) {
         m = n;
         n += a + this.getHashLength() + 1;
      }

      while (n > m + 1) {
         int k = (n + m) / 2;
         if (!this.rawget(k).isnil()) {
            m = k;
         } else {
            n = k;
         }
      }

      return m;
   }

   @Override
   public Varargs next(LuaValue key) {
      int i;
      i = 0;
      label81:
      if (!key.isnil()) {
         if (key.isinttype()) {
            i = key.toint();
            if (i > 0 && i <= this.array.length) {
               break label81;
            }
         }

         if (this.hash.length == 0) {
            error("invalid key to 'next' 1: " + key);
         }

         i = this.hashSlot(key);
         boolean found = false;

         for (LuaTable.Slot slot = this.hash[i]; slot != null; slot = slot.rest()) {
            if (found) {
               LuaTable.StrongSlot nextEntry = slot.first();
               if (nextEntry != null) {
                  return nextEntry.toVarargs();
               }
            } else if (slot.keyeq(key)) {
               found = true;
            }
         }

         if (!found) {
            error("invalid key to 'next' 2: " + key);
         }

         i += 1 + this.array.length;
      }

      for (; i < this.array.length; i++) {
         if (this.array[i] != null) {
            LuaValue value = this.m_metatable == null ? this.array[i] : this.m_metatable.arrayget(this.array, i);
            if (value != null) {
               return varargsOf(LuaInteger.valueOf(i + 1), value);
            }
         }
      }

      for (int var7 = i - this.array.length; var7 < this.hash.length; var7++) {
         for (LuaTable.Slot slot = this.hash[var7]; slot != null; slot = slot.rest()) {
            LuaTable.StrongSlot first = slot.first();
            if (first != null) {
               return first.toVarargs();
            }
         }
      }

      return NIL;
   }

   @Override
   public Varargs inext(LuaValue key) {
      int k = key.checkint() + 1;
      LuaValue v = this.rawget(k);
      return v.isnil() ? NONE : varargsOf(LuaInteger.valueOf(k), v);
   }

   public void hashset(LuaValue key, LuaValue value) {
      if (value.isnil()) {
         this.hashRemove(key);
      } else {
         int index = 0;
         if (this.hash.length > 0) {
            index = this.hashSlot(key);

            for (LuaTable.Slot slot = this.hash[index]; slot != null; slot = slot.rest()) {
               LuaTable.StrongSlot foundSlot;
               if ((foundSlot = slot.find(key)) != null) {
                  this.hash[index] = this.hash[index].set(foundSlot, value);
                  return;
               }
            }
         }

         if (this.checkLoadFactor()) {
            if ((this.m_metatable == null || !this.m_metatable.useWeakValues()) && key.isinttype() && key.toint() > 0) {
               this.rehash(key.toint());
               if (this.arrayset(key.toint(), value)) {
                  return;
               }
            } else {
               this.rehash(-1);
            }

            index = this.hashSlot(key);
         }

         LuaTable.Slot entry = this.m_metatable != null ? this.m_metatable.entry(key, value) : defaultEntry(key, value);
         this.hash[index] = this.hash[index] != null ? this.hash[index].add(entry) : entry;
         this.hashEntries++;
      }
   }

   public static int hashpow2(int hashCode, int mask) {
      return hashCode & mask;
   }

   public static int hashmod(int hashCode, int mask) {
      return (hashCode & 2147483647) % mask;
   }

   public static int hashSlot(LuaValue key, int hashMask) {
      switch (key.type()) {
         case 2:
         case 3:
         case 5:
         case 7:
         case 8:
            return hashmod(key.hashCode(), hashMask);
         case 4:
         case 6:
         default:
            return hashpow2(key.hashCode(), hashMask);
      }
   }

   private int hashSlot(LuaValue key) {
      return hashSlot(key, this.hash.length - 1);
   }

   private void hashRemove(LuaValue key) {
      if (this.hash.length > 0) {
         int index = this.hashSlot(key);

         for (LuaTable.Slot slot = this.hash[index]; slot != null; slot = slot.rest()) {
            LuaTable.StrongSlot foundSlot;
            if ((foundSlot = slot.find(key)) != null) {
               this.hash[index] = this.hash[index].remove(foundSlot);
               this.hashEntries--;
               return;
            }
         }
      }
   }

   private boolean checkLoadFactor() {
      return this.hashEntries >= this.hash.length;
   }

   private int countHashKeys() {
      int keys = 0;

      for (LuaTable.Slot element : this.hash) {
         for (LuaTable.Slot slot = element; slot != null; slot = slot.rest()) {
            if (slot.first() != null) {
               keys++;
            }
         }
      }

      return keys;
   }

   private void dropWeakArrayValues() {
      for (int i = 0; i < this.array.length; i++) {
         this.m_metatable.arrayget(this.array, i);
      }
   }

   private int countIntKeys(int[] nums) {
      int total = 0;
      int i = 1;

      for (int bit = 0; bit < 31 && i <= this.array.length; bit++) {
         int j = Math.min(this.array.length, 1 << bit);
         int c = 0;

         while (i <= j) {
            if (this.array[i++ - 1] != null) {
               c++;
            }
         }

         nums[bit] = c;
         total += c;
      }

      for (int var7 = 0; var7 < this.hash.length; var7++) {
         for (LuaTable.Slot s = this.hash[var7]; s != null; s = s.rest()) {
            int k;
            if ((k = s.arraykey(Integer.MAX_VALUE)) > 0) {
               nums[log2(k)]++;
               total++;
            }
         }
      }

      return total;
   }

   static int log2(int x) {
      int lg = 0;
      if (--x < 0) {
         return Integer.MIN_VALUE;
      }

      if ((x & -65536) != 0) {
         lg = 16;
         x >>>= 16;
      }

      if ((x & 0xFF00) != 0) {
         lg += 8;
         x >>>= 8;
      }

      if ((x & 240) != 0) {
         lg += 4;
         x >>>= 4;
      }

      switch (x) {
         case 0:
            return 0;
         case 1:
            lg++;
            break;
         case 2:
            lg += 2;
            break;
         case 3:
            lg += 2;
            break;
         case 4:
            lg += 3;
            break;
         case 5:
            lg += 3;
            break;
         case 6:
            lg += 3;
            break;
         case 7:
            lg += 3;
            break;
         case 8:
            lg += 4;
            break;
         case 9:
            lg += 4;
            break;
         case 10:
            lg += 4;
            break;
         case 11:
            lg += 4;
            break;
         case 12:
            lg += 4;
            break;
         case 13:
            lg += 4;
            break;
         case 14:
            lg += 4;
            break;
         case 15:
            lg += 4;
      }

      return lg;
   }

   private void rehash(int newKey) {
      if (this.m_metatable != null && (this.m_metatable.useWeakKeys() || this.m_metatable.useWeakValues())) {
         this.hashEntries = this.countHashKeys();
         if (this.m_metatable.useWeakValues()) {
            this.dropWeakArrayValues();
         }
      }

      int[] nums = new int[32];
      int total = this.countIntKeys(nums);
      if (newKey > 0) {
         total++;
         nums[log2(newKey)]++;
      }

      int keys = nums[0];
      int newArraySize = 0;

      for (int log = 1; log < 32; log++) {
         keys += nums[log];
         if (total * 2 < 1 << log) {
            break;
         }

         if (keys >= 1 << log - 1) {
            newArraySize = 1 << log;
         }
      }

      LuaValue[] oldArray = this.array;
      LuaTable.Slot[] oldHash = this.hash;
      int movingToArray = 0;
      if (newKey > 0 && newKey <= newArraySize) {
         movingToArray--;
      }

      LuaValue[] newArray;
      if (newArraySize != oldArray.length) {
         newArray = new LuaValue[newArraySize];
         if (newArraySize > oldArray.length) {
            int i = log2(oldArray.length + 1);

            for (int j = log2(newArraySize) + 1; i < j; i++) {
               movingToArray += nums[i];
            }
         } else if (oldArray.length > newArraySize) {
            int i = log2(newArraySize + 1);

            for (int j = log2(oldArray.length) + 1; i < j; i++) {
               movingToArray -= nums[i];
            }
         }

         System.arraycopy(oldArray, 0, newArray, 0, Math.min(oldArray.length, newArraySize));
      } else {
         newArray = this.array;
      }

      int newHashSize = this.hashEntries - movingToArray + (newKey >= 0 && newKey <= newArraySize ? 0 : 1);
      int oldCapacity = oldHash.length;
      LuaTable.Slot[] newHash;
      int newHashMask;
      if (newHashSize > 0) {
         int newCapacity = newHashSize < 2 ? 2 : 1 << log2(newHashSize);
         newHashMask = newCapacity - 1;
         newHash = new LuaTable.Slot[newCapacity];
      } else {
         int newCapacity = 0;
         newHashMask = 0;
         newHash = NOBUCKETS;
      }

      for (int i = 0; i < oldCapacity; i++) {
         for (LuaTable.Slot slot = oldHash[i]; slot != null; slot = slot.rest()) {
            int k;
            if ((k = slot.arraykey(newArraySize)) > 0) {
               LuaTable.StrongSlot entry = slot.first();
               if (entry != null) {
                  newArray[k - 1] = entry.value();
               }
            } else if (!(slot instanceof LuaTable.DeadSlot)) {
               int j = slot.keyindex(newHashMask);
               newHash[j] = slot.relink(newHash[j]);
            }
         }
      }

      int i = newArraySize;

      while (i < oldArray.length) {
         LuaValue v;
         if ((v = oldArray[i++]) != null) {
            int slot = hashmod(LuaInteger.hashCode(i), newHashMask);
            LuaTable.Slot newEntry;
            if (this.m_metatable != null) {
               newEntry = this.m_metatable.entry(valueOf(i), v);
               if (newEntry == null) {
                  continue;
               }
            } else {
               newEntry = defaultEntry(valueOf(i), v);
            }

            newHash[slot] = newHash[slot] != null ? newHash[slot].add(newEntry) : newEntry;
         }
      }

      this.hash = newHash;
      this.array = newArray;
      this.hashEntries -= movingToArray;
   }

   @Override
   public LuaTable.Slot entry(LuaValue key, LuaValue value) {
      return defaultEntry(key, value);
   }

   protected static boolean isLargeKey(LuaValue key) {
      switch (key.type()) {
         case 1:
         case 3:
            return false;
         case 2:
         default:
            return true;
         case 4:
            return key.rawlen() > 32;
      }
   }

   protected static LuaTable.Entry defaultEntry(LuaValue key, LuaValue value) {
      if (key.isinttype()) {
         return new LuaTable.IntKeyEntry(key.toint(), value);
      } else {
         return value.type() == 3 ? new LuaTable.NumberValueEntry(key, value.todouble()) : new LuaTable.NormalEntry(key, value);
      }
   }

   public void sort(LuaValue comparator) {
      if (this.len().tolong() >= 2147483647L) {
         throw new LuaError("array too big: " + this.len().tolong());
      }

      if (this.m_metatable != null && this.m_metatable.useWeakValues()) {
         this.dropWeakArrayValues();
      }

      int n = this.length();
      if (n > 1) {
         this.heapSort(n, comparator.isnil() ? null : comparator);
      }
   }

   private void heapSort(int count, LuaValue cmpfunc) {
      this.heapify(count, cmpfunc);
      int end = count;

      while (end > 1) {
         LuaValue a = this.get(end);
         this.set(end, this.get(1));
         this.set(1, a);
         this.siftDown(1, --end, cmpfunc);
      }
   }

   private void heapify(int count, LuaValue cmpfunc) {
      for (int start = count / 2; start > 0; start--) {
         this.siftDown(start, count, cmpfunc);
      }
   }

   private void siftDown(int start, int end, LuaValue cmpfunc) {
      int root = start;

      while (root * 2 <= end) {
         int child = root * 2;
         if (child < end && this.compare(child, child + 1, cmpfunc)) {
            child++;
         }

         if (!this.compare(root, child, cmpfunc)) {
            return;
         }

         LuaValue a = this.get(root);
         this.set(root, this.get(child));
         this.set(child, a);
         root = child;
      }
   }

   private boolean compare(int i, int j, LuaValue cmpfunc) {
      LuaValue a = this.get(i);
      LuaValue b = this.get(j);
      if (a == null || b == null) {
         return false;
      } else {
         return cmpfunc != null ? cmpfunc.call(a, b).toboolean() : a.lt_b(b);
      }
   }

   public int keyCount() {
      LuaValue k = LuaValue.NIL;
      int i = 0;

      while (true) {
         Varargs n = this.next(k);
         if ((k = n.arg1()).isnil()) {
            return i;
         }

         i++;
      }
   }

   public LuaValue[] keys() {
      Vector l = new Vector();
      LuaValue k = LuaValue.NIL;

      while (true) {
         Varargs n = this.next(k);
         if ((k = n.arg1()).isnil()) {
            LuaValue[] a = new LuaValue[l.size()];
            l.copyInto(a);
            return a;
         }

         l.addElement(k);
      }
   }

   @Override
   public LuaValue eq(LuaValue val) {
      return this.eq_b(val) ? TRUE : FALSE;
   }

   @Override
   public boolean eq_b(LuaValue val) {
      if (this == val) {
         return true;
      } else if (this.m_metatable != null && val.istable()) {
         LuaValue valmt = val.getmetatable();
         return valmt != null && LuaValue.eqmtcall(this, this.m_metatable.toLuaValue(), val, valmt);
      } else {
         return false;
      }
   }

   public Varargs unpack() {
      return this.unpack(1, this.rawlen());
   }

   public Varargs unpack(int i) {
      return this.unpack(i, this.rawlen());
   }

   public Varargs unpack(int i, int j) {
      if (j < i) {
         return NONE;
      }

      int count = j - i;
      if (count < 0) {
         throw new LuaError("too many results to unpack: greater 2147483647");
      }

      int max = 16777215;
      if (count >= max) {
         throw new LuaError("too many results to unpack: " + count + " (max is " + max + ")");
      }

      int n = j + 1 - i;
      switch (n) {
         case 0:
            return NONE;
         case 1:
            return this.get(i);
         case 2:
            return varargsOf(this.get(i), this.get(i + 1));
         default:
            if (n < 0) {
               return NONE;
            } else {
               try {
                  LuaValue[] v = new LuaValue[n];

                  while (--n >= 0) {
                     v[n] = this.get(i + n);
                  }

                  return varargsOf(v);
               } catch (OutOfMemoryError e) {
                  throw new LuaError("too many results to unpack [out of memory]: " + n);
               }
            }
      }
   }

   @Override
   public boolean useWeakKeys() {
      return false;
   }

   @Override
   public boolean useWeakValues() {
      return false;
   }

   @Override
   public LuaValue toLuaValue() {
      return this;
   }

   @Override
   public LuaValue wrap(LuaValue value) {
      return value;
   }

   @Override
   public LuaValue arrayget(LuaValue[] array, int index) {
      return array[index];
   }

   private static class DeadSlot implements LuaTable.Slot {
      private final Object key;
      private LuaTable.Slot next;

      private DeadSlot(LuaValue key, LuaTable.Slot next) {
         this.key = LuaTable.isLargeKey(key) ? new WeakReference<>(key) : key;
         this.next = next;
      }

      private LuaValue key() {
         return (LuaValue)(this.key instanceof WeakReference ? ((WeakReference)this.key).get() : this.key);
      }

      @Override
      public int keyindex(int hashMask) {
         return 0;
      }

      @Override
      public LuaTable.StrongSlot first() {
         return null;
      }

      @Override
      public LuaTable.StrongSlot find(LuaValue key) {
         return null;
      }

      @Override
      public boolean keyeq(LuaValue key) {
         LuaValue k = this.key();
         return k != null && key.raweq(k);
      }

      @Override
      public LuaTable.Slot rest() {
         return this.next;
      }

      @Override
      public int arraykey(int max) {
         return -1;
      }

      @Override
      public LuaTable.Slot set(LuaTable.StrongSlot target, LuaValue value) {
         LuaTable.Slot next = this.next != null ? this.next.set(target, value) : null;
         if (this.key() != null) {
            this.next = next;
            return this;
         } else {
            return next;
         }
      }

      @Override
      public LuaTable.Slot add(LuaTable.Slot newEntry) {
         return this.next != null ? this.next.add(newEntry) : newEntry;
      }

      @Override
      public LuaTable.Slot remove(LuaTable.StrongSlot target) {
         if (this.key() != null) {
            this.next = this.next.remove(target);
            return this;
         } else {
            return this.next;
         }
      }

      @Override
      public LuaTable.Slot relink(LuaTable.Slot rest) {
         return rest;
      }

      @Override
      public String toString() {
         StringBuffer buf = new StringBuffer();
         buf.append("<dead");
         LuaValue k = this.key();
         if (k != null) {
            buf.append(": ");
            buf.append(k.toString());
         }

         buf.append('>');
         if (this.next != null) {
            buf.append("; ");
            buf.append(this.next.toString());
         }

         return buf.toString();
      }
   }

   abstract static class Entry extends Varargs implements LuaTable.StrongSlot {
      @Override
      public abstract LuaValue key();

      @Override
      public abstract LuaValue value();

      abstract LuaTable.Entry set(LuaValue var1);

      @Override
      public abstract boolean keyeq(LuaValue var1);

      @Override
      public abstract int keyindex(int var1);

      @Override
      public int arraykey(int max) {
         return 0;
      }

      @Override
      public LuaValue arg(int i) {
         switch (i) {
            case 1:
               return this.key();
            case 2:
               return this.value();
            default:
               return LuaValue.NIL;
         }
      }

      @Override
      public int narg() {
         return 2;
      }

      @Override
      public Varargs toVarargs() {
         return LuaValue.varargsOf(this.key(), this.value());
      }

      @Override
      public LuaValue arg1() {
         return this.key();
      }

      @Override
      public Varargs subargs(int start) {
         switch (start) {
            case 1:
               return this;
            case 2:
               return this.value();
            default:
               return LuaValue.NONE;
         }
      }

      @Override
      public LuaTable.StrongSlot first() {
         return this;
      }

      @Override
      public LuaTable.Slot rest() {
         return null;
      }

      @Override
      public LuaTable.StrongSlot find(LuaValue key) {
         return this.keyeq(key) ? this : null;
      }

      @Override
      public LuaTable.Slot set(LuaTable.StrongSlot target, LuaValue value) {
         return this.set(value);
      }

      @Override
      public LuaTable.Slot add(LuaTable.Slot entry) {
         return new LuaTable.LinkSlot(this, entry);
      }

      @Override
      public LuaTable.Slot remove(LuaTable.StrongSlot target) {
         return new LuaTable.DeadSlot(this.key(), null);
      }

      @Override
      public LuaTable.Slot relink(LuaTable.Slot rest) {
         return rest != null ? new LuaTable.LinkSlot(this, rest) : this;
      }
   }

   private static class IntKeyEntry extends LuaTable.Entry {
      private final int key;
      private LuaValue value;

      IntKeyEntry(int key, LuaValue value) {
         this.key = key;
         this.value = value;
      }

      @Override
      public LuaValue key() {
         return LuaValue.valueOf(this.key);
      }

      @Override
      public int arraykey(int max) {
         return this.key >= 1 && this.key <= max ? this.key : 0;
      }

      @Override
      public LuaValue value() {
         return this.value;
      }

      @Override
      public LuaTable.Entry set(LuaValue value) {
         this.value = value;
         return this;
      }

      @Override
      public int keyindex(int mask) {
         return LuaTable.hashmod(LuaInteger.hashCode(this.key), mask);
      }

      @Override
      public boolean keyeq(LuaValue key) {
         return key.raweq(this.key);
      }
   }

   private static class LinkSlot implements LuaTable.StrongSlot {
      private LuaTable.Entry entry;
      private LuaTable.Slot next;

      LinkSlot(LuaTable.Entry entry, LuaTable.Slot next) {
         this.entry = entry;
         this.next = next;
      }

      @Override
      public LuaValue key() {
         return this.entry.key();
      }

      @Override
      public int keyindex(int hashMask) {
         return this.entry.keyindex(hashMask);
      }

      @Override
      public LuaValue value() {
         return this.entry.value();
      }

      @Override
      public Varargs toVarargs() {
         return this.entry.toVarargs();
      }

      @Override
      public LuaTable.StrongSlot first() {
         return this.entry;
      }

      @Override
      public LuaTable.StrongSlot find(LuaValue key) {
         return this.entry.keyeq(key) ? this : null;
      }

      @Override
      public boolean keyeq(LuaValue key) {
         return this.entry.keyeq(key);
      }

      @Override
      public LuaTable.Slot rest() {
         return this.next;
      }

      @Override
      public int arraykey(int max) {
         return this.entry.arraykey(max);
      }

      @Override
      public LuaTable.Slot set(LuaTable.StrongSlot target, LuaValue value) {
         if (target == this) {
            this.entry = this.entry.set(value);
            return this;
         } else {
            return this.setnext(this.next.set(target, value));
         }
      }

      @Override
      public LuaTable.Slot add(LuaTable.Slot entry) {
         return this.setnext(this.next.add(entry));
      }

      @Override
      public LuaTable.Slot remove(LuaTable.StrongSlot target) {
         if (this == target) {
            return new LuaTable.DeadSlot(this.key(), this.next);
         }

         this.next = this.next.remove(target);
         return this;
      }

      @Override
      public LuaTable.Slot relink(LuaTable.Slot rest) {
         return rest != null ? new LuaTable.LinkSlot(this.entry, rest) : this.entry;
      }

      private LuaTable.Slot setnext(LuaTable.Slot next) {
         if (next != null) {
            this.next = next;
            return this;
         } else {
            return this.entry;
         }
      }

      @Override
      public String toString() {
         return this.entry + "; " + this.next;
      }
   }

   static class NormalEntry extends LuaTable.Entry {
      private final LuaValue key;
      private LuaValue value;

      NormalEntry(LuaValue key, LuaValue value) {
         this.key = key;
         this.value = value;
      }

      @Override
      public LuaValue key() {
         return this.key;
      }

      @Override
      public LuaValue value() {
         return this.value;
      }

      @Override
      public LuaTable.Entry set(LuaValue value) {
         this.value = value;
         return this;
      }

      @Override
      public Varargs toVarargs() {
         return this;
      }

      @Override
      public int keyindex(int hashMask) {
         return LuaTable.hashSlot(this.key, hashMask);
      }

      @Override
      public boolean keyeq(LuaValue key) {
         return key.raweq(this.key);
      }
   }

   private static class NumberValueEntry extends LuaTable.Entry {
      private double value;
      private final LuaValue key;

      NumberValueEntry(LuaValue key, double value) {
         this.key = key;
         this.value = value;
      }

      @Override
      public LuaValue key() {
         return this.key;
      }

      @Override
      public LuaValue value() {
         return LuaValue.valueOf(this.value);
      }

      @Override
      public LuaTable.Entry set(LuaValue value) {
         if (value.type() == 3) {
            LuaValue n = value.tonumber();
            if (!n.isnil()) {
               this.value = n.todouble();
               return this;
            }
         }

         return new LuaTable.NormalEntry(this.key, value);
      }

      @Override
      public int keyindex(int mask) {
         return LuaTable.hashSlot(this.key, mask);
      }

      @Override
      public boolean keyeq(LuaValue key) {
         return key.raweq(this.key);
      }
   }

   interface Slot {
      int keyindex(int var1);

      LuaTable.StrongSlot first();

      LuaTable.StrongSlot find(LuaValue var1);

      boolean keyeq(LuaValue var1);

      LuaTable.Slot rest();

      int arraykey(int var1);

      LuaTable.Slot set(LuaTable.StrongSlot var1, LuaValue var2);

      LuaTable.Slot add(LuaTable.Slot var1);

      LuaTable.Slot remove(LuaTable.StrongSlot var1);

      LuaTable.Slot relink(LuaTable.Slot var1);
   }

   interface StrongSlot extends LuaTable.Slot {
      LuaValue key();

      LuaValue value();

      Varargs toVarargs();
   }
}

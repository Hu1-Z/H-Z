package dev.kostromdan.mods.crash_assistant.common_config.utils.maven_version_cmp;

import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

public class ComparableVersion implements Comparable<ComparableVersion> {
   private static final int MAX_INTITEM_LENGTH = 9;
   private static final int MAX_LONGITEM_LENGTH = 18;
   private String value;
   private String canonical;
   private ComparableVersion.ListItem items;

   public ComparableVersion(String version) {
      this.parseVersion(version);
   }

   public final void parseVersion(String version) {
      this.value = version;
      this.items = new ComparableVersion.ListItem();
      version = version.toLowerCase(Locale.ENGLISH);
      ComparableVersion.ListItem list = this.items;
      Deque<ComparableVersion.Item> stack = new ArrayDeque<>();
      stack.push(list);
      boolean isDigit = false;
      int startIndex = 0;

      for (int i = 0; i < version.length(); i++) {
         char c = version.charAt(i);
         if (c == '.') {
            if (i == startIndex) {
               list.add(ComparableVersion.IntItem.ZERO);
            } else {
               list.add(parseItem(isDigit, version.substring(startIndex, i)));
            }

            startIndex = i + 1;
         } else if (c == '-') {
            if (i == startIndex) {
               list.add(ComparableVersion.IntItem.ZERO);
            } else {
               list.add(parseItem(isDigit, version.substring(startIndex, i)));
            }

            startIndex = i + 1;
            list.add(list = new ComparableVersion.ListItem());
            stack.push(list);
         } else if (Character.isDigit(c)) {
            if (!isDigit && i > startIndex) {
               if (!list.isEmpty()) {
                  list.add(list = new ComparableVersion.ListItem());
                  stack.push(list);
               }

               list.add(new ComparableVersion.StringItem(version.substring(startIndex, i), true));
               startIndex = i;
               list.add(list = new ComparableVersion.ListItem());
               stack.push(list);
            }

            isDigit = true;
         } else {
            if (isDigit && i > startIndex) {
               list.add(parseItem(true, version.substring(startIndex, i)));
               startIndex = i;
               list.add(list = new ComparableVersion.ListItem());
               stack.push(list);
            }

            isDigit = false;
         }
      }

      if (version.length() > startIndex) {
         if (!isDigit && !list.isEmpty()) {
            list.add(list = new ComparableVersion.ListItem());
            stack.push(list);
         }

         list.add(parseItem(isDigit, version.substring(startIndex)));
      }

      while (!stack.isEmpty()) {
         list = (ComparableVersion.ListItem)stack.pop();
         list.normalize();
      }
   }

   private static ComparableVersion.Item parseItem(boolean isDigit, String buf) {
      if (isDigit) {
         buf = stripLeadingZeroes(buf);
         if (buf.length() <= 9) {
            return new ComparableVersion.IntItem(buf);
         } else {
            return buf.length() <= 18 ? new ComparableVersion.LongItem(buf) : new ComparableVersion.BigIntegerItem(buf);
         }
      } else {
         return new ComparableVersion.StringItem(buf, false);
      }
   }

   private static String stripLeadingZeroes(String buf) {
      if (buf != null && !buf.isEmpty()) {
         for (int i = 0; i < buf.length(); i++) {
            char c = buf.charAt(i);
            if (c != '0') {
               return buf.substring(i);
            }
         }

         return buf;
      } else {
         return "0";
      }
   }

   public int compareTo(ComparableVersion o) {
      return this.items.compareTo(o.items);
   }

   @Override
   public String toString() {
      return this.value;
   }

   public String getCanonical() {
      if (this.canonical == null) {
         this.canonical = this.items.toString();
      }

      return this.canonical;
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof ComparableVersion && this.items.equals(((ComparableVersion)o).items);
   }

   @Override
   public int hashCode() {
      return this.items.hashCode();
   }

   public static void main(String... args) {
      System.out.println("Display parameters as parsed by Maven (in canonical form and as a list of tokens) and comparison result:");
      if (args.length != 0) {
         ComparableVersion prev = null;
         int i = 1;

         for (String version : args) {
            ComparableVersion c = new ComparableVersion(version);
            if (prev != null) {
               int compare = prev.compareTo(c);
               System.out.println("   " + prev.toString() + ' ' + (compare == 0 ? "==" : (compare < 0 ? "<" : ">")) + ' ' + version);
            }

            System.out.println(i++ + ". " + version + " -> " + c.getCanonical() + "; tokens: " + c.items.toListString());
            prev = c;
         }
      }
   }

   private static class BigIntegerItem implements ComparableVersion.Item {
      private final BigInteger value;

      BigIntegerItem(String str) {
         this.value = new BigInteger(str);
      }

      @Override
      public int getType() {
         return 0;
      }

      @Override
      public boolean isNull() {
         return BigInteger.ZERO.equals(this.value);
      }

      @Override
      public int compareTo(ComparableVersion.Item item) {
         if (item == null) {
            return BigInteger.ZERO.equals(this.value) ? 0 : 1;
         }

         switch (item.getType()) {
            case 0:
               return this.value.compareTo(((ComparableVersion.BigIntegerItem)item).value);
            case 1:
               return 1;
            case 2:
               return 1;
            case 3:
            case 4:
               return 1;
            default:
               throw new IllegalStateException("invalid item: " + item.getClass());
         }
      }

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            ComparableVersion.BigIntegerItem that = (ComparableVersion.BigIntegerItem)o;
            return this.value.equals(that.value);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return this.value.hashCode();
      }

      @Override
      public String toString() {
         return this.value.toString();
      }
   }

   private static class IntItem implements ComparableVersion.Item {
      private final int value;
      public static final ComparableVersion.IntItem ZERO = new ComparableVersion.IntItem();

      private IntItem() {
         this.value = 0;
      }

      IntItem(String str) {
         this.value = Integer.parseInt(str);
      }

      @Override
      public int getType() {
         return 3;
      }

      @Override
      public boolean isNull() {
         return this.value == 0;
      }

      @Override
      public int compareTo(ComparableVersion.Item item) {
         if (item == null) {
            return this.value == 0 ? 0 : 1;
         }

         switch (item.getType()) {
            case 0:
            case 4:
               return -1;
            case 1:
               return 1;
            case 2:
               return 1;
            case 3:
               int itemValue = ((ComparableVersion.IntItem)item).value;
               return this.value < itemValue ? -1 : (this.value == itemValue ? 0 : 1);
            default:
               throw new IllegalStateException("invalid item: " + item.getClass());
         }
      }

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            ComparableVersion.IntItem intItem = (ComparableVersion.IntItem)o;
            return this.value == intItem.value;
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return this.value;
      }

      @Override
      public String toString() {
         return Integer.toString(this.value);
      }
   }

   private interface Item {
      int INT_ITEM = 3;
      int LONG_ITEM = 4;
      int BIGINTEGER_ITEM = 0;
      int STRING_ITEM = 1;
      int LIST_ITEM = 2;

      int compareTo(ComparableVersion.Item var1);

      int getType();

      boolean isNull();
   }

   private static class ListItem extends ArrayList<ComparableVersion.Item> implements ComparableVersion.Item {
      private ListItem() {
      }

      @Override
      public int getType() {
         return 2;
      }

      @Override
      public boolean isNull() {
         return this.size() == 0;
      }

      void normalize() {
         for (int i = this.size() - 1; i >= 0; i--) {
            ComparableVersion.Item lastItem = this.get(i);
            if (lastItem.isNull()) {
               this.remove(i);
            } else if (!(lastItem instanceof ComparableVersion.ListItem)) {
               break;
            }
         }
      }

      @Override
      public int compareTo(ComparableVersion.Item item) {
         if (item == null) {
            if (this.size() == 0) {
               return 0;
            }

            for (ComparableVersion.Item i : this) {
               int result = i.compareTo(null);
               if (result != 0) {
                  return result;
               }
            }

            return 0;
         } else {
            switch (item.getType()) {
               case 0:
               case 3:
               case 4:
                  return -1;
               case 1:
                  return 1;
               case 2:
                  Iterator<ComparableVersion.Item> left = this.iterator();
                  Iterator<ComparableVersion.Item> right = ((ComparableVersion.ListItem)item).iterator();

                  while (left.hasNext() || right.hasNext()) {
                     ComparableVersion.Item l = left.hasNext() ? left.next() : null;
                     ComparableVersion.Item r = right.hasNext() ? right.next() : null;
                     int result = l == null ? (r == null ? 0 : -1 * r.compareTo(l)) : l.compareTo(r);
                     if (result != 0) {
                        return result;
                     }
                  }

                  return 0;
               default:
                  throw new IllegalStateException("invalid item: " + item.getClass());
            }
         }
      }

      @Override
      public String toString() {
         StringBuilder buffer = new StringBuilder();

         for (ComparableVersion.Item item : this) {
            if (buffer.length() > 0) {
               buffer.append((char)(item instanceof ComparableVersion.ListItem ? '-' : '.'));
            }

            buffer.append(item);
         }

         return buffer.toString();
      }

      private String toListString() {
         StringBuilder buffer = new StringBuilder();
         buffer.append("[");

         for (ComparableVersion.Item item : this) {
            if (buffer.length() > 1) {
               buffer.append(", ");
            }

            if (item instanceof ComparableVersion.ListItem) {
               buffer.append(((ComparableVersion.ListItem)item).toListString());
            } else {
               buffer.append(item);
            }
         }

         buffer.append("]");
         return buffer.toString();
      }
   }

   private static class LongItem implements ComparableVersion.Item {
      private final long value;

      LongItem(String str) {
         this.value = Long.parseLong(str);
      }

      @Override
      public int getType() {
         return 4;
      }

      @Override
      public boolean isNull() {
         return this.value == 0L;
      }

      @Override
      public int compareTo(ComparableVersion.Item item) {
         if (item == null) {
            return this.value == 0L ? 0 : 1;
         }

         switch (item.getType()) {
            case 0:
               return -1;
            case 1:
               return 1;
            case 2:
               return 1;
            case 3:
               return 1;
            case 4:
               long itemValue = ((ComparableVersion.LongItem)item).value;
               return this.value < itemValue ? -1 : (this.value == itemValue ? 0 : 1);
            default:
               throw new IllegalStateException("invalid item: " + item.getClass());
         }
      }

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            ComparableVersion.LongItem longItem = (ComparableVersion.LongItem)o;
            return this.value == longItem.value;
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return (int)(this.value ^ this.value >>> 32);
      }

      @Override
      public String toString() {
         return Long.toString(this.value);
      }
   }

   private static class StringItem implements ComparableVersion.Item {
      private static final List<String> QUALIFIERS = Arrays.asList("alpha", "beta", "milestone", "rc", "snapshot", "", "sp");
      private static final Properties ALIASES = new Properties();
      private static final String RELEASE_VERSION_INDEX = String.valueOf(QUALIFIERS.indexOf(""));
      private final String value;

      StringItem(String value, boolean followedByDigit) {
         if (followedByDigit && value.length() == 1) {
            switch (value.charAt(0)) {
               case 'a':
                  value = "alpha";
                  break;
               case 'b':
                  value = "beta";
                  break;
               case 'm':
                  value = "milestone";
            }
         }

         this.value = ALIASES.getProperty(value, value);
      }

      @Override
      public int getType() {
         return 1;
      }

      @Override
      public boolean isNull() {
         return comparableQualifier(this.value).compareTo(RELEASE_VERSION_INDEX) == 0;
      }

      public static String comparableQualifier(String qualifier) {
         int i = QUALIFIERS.indexOf(qualifier);
         return i == -1 ? QUALIFIERS.size() + "-" + qualifier : String.valueOf(i);
      }

      @Override
      public int compareTo(ComparableVersion.Item item) {
         if (item == null) {
            return comparableQualifier(this.value).compareTo(RELEASE_VERSION_INDEX);
         }

         switch (item.getType()) {
            case 0:
            case 3:
            case 4:
               return -1;
            case 1:
               return comparableQualifier(this.value).compareTo(comparableQualifier(((ComparableVersion.StringItem)item).value));
            case 2:
               return -1;
            default:
               throw new IllegalStateException("invalid item: " + item.getClass());
         }
      }

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            ComparableVersion.StringItem that = (ComparableVersion.StringItem)o;
            return this.value.equals(that.value);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return this.value.hashCode();
      }

      @Override
      public String toString() {
         return this.value;
      }

      static {
         ALIASES.put("ga", "");
         ALIASES.put("final", "");
         ALIASES.put("release", "");
         ALIASES.put("cr", "rc");
      }
   }
}

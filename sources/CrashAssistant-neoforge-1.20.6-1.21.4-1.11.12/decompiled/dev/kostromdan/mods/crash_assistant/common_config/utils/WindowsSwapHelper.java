package dev.kostromdan.mods.crash_assistant.common_config.utils;

import com.sun.jna.Library;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;

public final class WindowsSwapHelper {
   private static volatile long cachedTotalSwap = 0L;
   private static volatile long cachedUsedSwap = 0L;
   private static volatile long lastUpdate = 0L;
   private static volatile boolean jnaSupported = true;

   public static synchronized void update() {
      if (jnaSupported) {
         long now = System.currentTimeMillis();
         if (now - lastUpdate >= 1000L) {
            try {
               Memory sysInfo = new Memory(64L);
               WindowsSwapHelper.Kernel32.INSTANCE.GetSystemInfo(sysInfo);
               long pageSize = sysInfo.getInt(4L) & 4294967295L;
               Memory buffer = new Memory(8192L);
               IntByReference retLen = new IntByReference();
               int status = WindowsSwapHelper.Ntdll.INSTANCE.NtQuerySystemInformation(18, buffer, (int)buffer.size(), retLen);
               if (status == 0) {
                  long totalPages = 0L;
                  long usedPages = 0L;
                  int offset = 0;

                  while (offset + 12 <= buffer.size()) {
                     int nextOffset = buffer.getInt(offset);
                     int totalSize = buffer.getInt(offset + 4);
                     int totalInUse = buffer.getInt(offset + 8);
                     totalPages += totalSize & 4294967295L;
                     usedPages += totalInUse & 4294967295L;
                     if (nextOffset == 0) {
                        break;
                     }

                     offset += nextOffset;
                  }

                  cachedTotalSwap = totalPages * pageSize;
                  cachedUsedSwap = usedPages * pageSize;
               } else {
                  cachedTotalSwap = 0L;
                  cachedUsedSwap = 0L;
               }
            } catch (Throwable t) {
               jnaSupported = false;
            }

            lastUpdate = now;
         }
      }
   }

   public static boolean isSupported() {
      if (lastUpdate == 0L) {
         update();
      }

      return jnaSupported;
   }

   public static long getTotalSwap() {
      update();
      return cachedTotalSwap;
   }

   public static long getUsedSwap() {
      update();
      return cachedUsedSwap;
   }

   public interface Kernel32 extends Library {
      WindowsSwapHelper.Kernel32 INSTANCE = (WindowsSwapHelper.Kernel32)Native.loadLibrary("Kernel32", WindowsSwapHelper.Kernel32.class);

      void GetSystemInfo(Pointer var1);
   }

   public interface Ntdll extends Library {
      WindowsSwapHelper.Ntdll INSTANCE = (WindowsSwapHelper.Ntdll)Native.loadLibrary("Ntdll", WindowsSwapHelper.Ntdll.class);

      int NtQuerySystemInformation(int var1, Pointer var2, int var3, IntByReference var4);
   }
}

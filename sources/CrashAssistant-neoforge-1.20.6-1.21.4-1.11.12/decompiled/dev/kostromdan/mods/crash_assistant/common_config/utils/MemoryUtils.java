package dev.kostromdan.mods.crash_assistant.common_config.utils;

import com.sun.management.OperatingSystemMXBean;
import crash_assistant_relocated_libs.jexl3.annotations.NoJexl;
import dev.kostromdan.mods.crash_assistant.common_config.platform.PlatformHelp;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

public final class MemoryUtils {
   public static final long BYTES_IN_MEGABYTE = 1048576L;
   public static final long BYTES_IN_GIGABYTE = 1073741824L;
   private static final MemoryMXBean MEMORY_BEAN = ManagementFactory.getMemoryMXBean();
   private static final OperatingSystemMXBean OS_BEAN = (OperatingSystemMXBean)ManagementFactory.getOperatingSystemMXBean();

   private MemoryUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static long getJvmInitialHeapBytes() {
      return MEMORY_BEAN.getHeapMemoryUsage().getInit();
   }

   public static long getJvmMaxHeapBytes() {
      long max = MEMORY_BEAN.getHeapMemoryUsage().getMax();
      return max < 0L ? 0L : max;
   }

   public static long getJvmAllocatedMemoryBytes() {
      return MEMORY_BEAN.getHeapMemoryUsage().getCommitted();
   }

   public static long getSystemTotalMemoryBytes() {
      return OS_BEAN.getTotalPhysicalMemorySize();
   }

   public static long getSystemUsedMemoryBytes() {
      long totalMemory = OS_BEAN.getTotalPhysicalMemorySize();
      long freeMemory = OS_BEAN.getFreePhysicalMemorySize();
      return totalMemory - freeMemory;
   }

   public static long getSystemFreeMemoryBytes() {
      return OS_BEAN.getFreePhysicalMemorySize();
   }

   public static String getDiskName() {
      Path currentPath = Paths.get("").toAbsolutePath().normalize();
      Path rootPath = currentPath.getRoot();
      return rootPath != null ? rootPath.toString() : currentPath.toString();
   }

   public static String getMainClassName() {
      String command = System.getProperty("sun.java.command");
      if (command == null) {
         return "UNDEFINED";
      } else {
         command = command.trim();
         if (command.isEmpty()) {
            return "UNDEFINED";
         } else {
            int firstSpace = command.indexOf(32);
            if (firstSpace < 0) {
               return command;
            } else {
               return firstSpace == 0 ? "UNDEFINED" : command.substring(0, firstSpace);
            }
         }
      }
   }

   private static Path getCurrentDiskPath() {
      return Paths.get("").toAbsolutePath().normalize();
   }

   public static long getDiskTotalSpaceBytes() {
      return getCurrentDiskPath().toFile().getTotalSpace();
   }

   public static long getDiskFreeSpaceBytes() {
      return getCurrentDiskPath().toFile().getFreeSpace();
   }

   public static long getDiskUsableSpaceBytes() {
      return getCurrentDiskPath().toFile().getUsableSpace();
   }

   public static long getDiskUsedSpaceBytes() {
      return getDiskTotalSpaceBytes() - getDiskFreeSpaceBytes();
   }

   public static long getSystemTotalSwapBytes() {
      if (PlatformHelp.isWindows()) {
         if (WindowsSwapHelper.isSupported()) {
            return WindowsSwapHelper.getTotalSwap();
         }

         long rawSwap = OS_BEAN.getTotalSwapSpaceSize();
         long totalRam = OS_BEAN.getTotalPhysicalMemorySize();
         return Math.max(0L, rawSwap - totalRam);
      } else {
         return OS_BEAN.getTotalSwapSpaceSize();
      }
   }

   public static long getSystemUsedSwapBytes() {
      if (PlatformHelp.isWindows()) {
         if (WindowsSwapHelper.isSupported()) {
            return WindowsSwapHelper.getUsedSwap();
         }

         long rawTotalSwap = OS_BEAN.getTotalSwapSpaceSize();
         long rawFreeSwap = OS_BEAN.getFreeSwapSpaceSize();
         if (rawTotalSwap == 0L) {
            return 0L;
         }

         long usedCommitCharge = rawTotalSwap - rawFreeSwap;
         long totalRam = OS_BEAN.getTotalPhysicalMemorySize();
         long freeRam = OS_BEAN.getFreePhysicalMemorySize();
         long usedRam = totalRam - freeRam;
         long calculatedUsedSwap = Math.max(0L, usedCommitCharge - usedRam);
         long totalSwap = getSystemTotalSwapBytes();
         return Math.min(totalSwap, calculatedUsedSwap);
      } else {
         long rawTotalSwap = OS_BEAN.getTotalSwapSpaceSize();
         long rawFreeSwap = OS_BEAN.getFreeSwapSpaceSize();
         return rawTotalSwap == 0L ? 0L : rawTotalSwap - rawFreeSwap;
      }
   }

   public static long getSystemFreeSwapBytes() {
      return PlatformHelp.isWindows() ? Math.max(0L, getSystemTotalSwapBytes() - getSystemUsedSwapBytes()) : OS_BEAN.getFreeSwapSpaceSize();
   }

   public static double bytesToMegabytes(long bytes) {
      return bytes / 1048576.0;
   }

   public static double bytesToGigabytes(long bytes) {
      return bytes / 1.0737418E9F;
   }

   public static String formatMemorySize(long bytes) {
      if (bytes >= 1073741824L) {
         double value = bytesToGigabytes(bytes);
         return value == (long)value ? String.format(Locale.US, "%dg", (long)value) : String.format(Locale.US, "%.1fg", value);
      } else {
         double value = bytesToMegabytes(bytes);
         return value == (long)value ? String.format(Locale.US, "%dm", (long)value) : String.format(Locale.US, "%.1fm", value);
      }
   }

   public static long parseMemorySize(String formattedSize) {
      if (formattedSize != null && !formattedSize.trim().isEmpty()) {
         String normalized = formattedSize.trim().toLowerCase(Locale.US);
         char lastChar = normalized.charAt(normalized.length() - 1);

         try {
            if (Character.isDigit(lastChar)) {
               return Long.parseLong(normalized);
            }

            String numberPart = normalized.substring(0, normalized.length() - 1);
            double value = Double.parseDouble(numberPart);
            switch (lastChar) {
               case 'b':
                  return Math.round(value);
               case 'g':
                  return Math.round(value * 1.0737418E9F);
               case 'k':
                  return Math.round(value * 1024.0);
               case 'm':
                  return Math.round(value * 1048576.0);
               case 't':
                  return Math.round(value * 1.0737418E9F * 1024.0);
               default:
                  throw new IllegalArgumentException("Unknown memory unit: " + lastChar);
            }
         } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid memory size format: " + formattedSize, e);
         }
      } else {
         throw new IllegalArgumentException("Memory size string cannot be null or empty");
      }
   }

   @NoJexl
   public static void main(String[] args) {
      System.out.println("JNA Supported (Windows check): " + (PlatformHelp.isWindows() ? WindowsSwapHelper.isSupported() : "N/A (Not Windows)"));
      System.out.println("getMainClassName(): " + getMainClassName());
      System.out.println("--- JVM Memory ---");
      long jvmInit = getJvmInitialHeapBytes();
      System.out.println("getJvmInitialHeapBytes(): " + jvmInit + " bytes (" + formatMemorySize(jvmInit) + ")");
      long jvmMax = getJvmMaxHeapBytes();
      System.out.println("getJvmMaxHeapBytes(): " + jvmMax + " bytes (" + formatMemorySize(jvmMax) + ")");
      long jvmAllocated = getJvmAllocatedMemoryBytes();
      System.out.println("getJvmAllocatedMemoryBytes(): " + jvmAllocated + " bytes (" + formatMemorySize(jvmAllocated) + ")");
      System.out.println("--- System RAM ---");
      long sysTotalMem = getSystemTotalMemoryBytes();
      System.out.println("getSystemTotalMemoryBytes(): " + sysTotalMem + " bytes (" + formatMemorySize(sysTotalMem) + ")");
      long sysUsedMem = getSystemUsedMemoryBytes();
      System.out.println("getSystemUsedMemoryBytes(): " + sysUsedMem + " bytes (" + formatMemorySize(sysUsedMem) + ")");
      long sysFreeMem = getSystemFreeMemoryBytes();
      System.out.println("getSystemFreeMemoryBytes(): " + sysFreeMem + " bytes (" + formatMemorySize(sysFreeMem) + ")");
      System.out.println("--- Disk Space ---");
      String diskName = getDiskName();
      System.out.println("getDiskName(): " + diskName);
      long diskTotal = getDiskTotalSpaceBytes();
      System.out.println("getDiskTotalSpaceBytes(): " + diskTotal + " bytes (" + formatMemorySize(diskTotal) + ")");
      long diskFree = getDiskFreeSpaceBytes();
      System.out.println("getDiskFreeSpaceBytes(): " + diskFree + " bytes (" + formatMemorySize(diskFree) + ")");
      long diskUsable = getDiskUsableSpaceBytes();
      System.out.println("getDiskUsableSpaceBytes(): " + diskUsable + " bytes (" + formatMemorySize(diskUsable) + ")");
      long diskUsed = getDiskUsedSpaceBytes();
      System.out.println("getDiskUsedSpaceBytes(): " + diskUsed + " bytes (" + formatMemorySize(diskUsed) + ")");
      System.out.println("--- Swap/Pagefile ---");
      long sysTotalSwap = getSystemTotalSwapBytes();
      System.out.println("getSystemTotalSwapBytes(): " + sysTotalSwap + " bytes (" + formatMemorySize(sysTotalSwap) + ")");
      long sysUsedSwap = getSystemUsedSwapBytes();
      System.out.println("getSystemUsedSwapBytes(): " + sysUsedSwap + " bytes (" + formatMemorySize(sysUsedSwap) + ")");
      long sysFreeSwap = getSystemFreeSwapBytes();
      System.out.println("getSystemFreeSwapBytes(): " + sysFreeSwap + " bytes (" + formatMemorySize(sysFreeSwap) + ")");
      System.out.println("=== Check finished ===");
   }
}

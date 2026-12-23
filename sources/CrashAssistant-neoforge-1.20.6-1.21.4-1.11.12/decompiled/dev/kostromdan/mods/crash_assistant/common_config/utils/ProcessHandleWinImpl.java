package dev.kostromdan.mods.crash_assistant.common_config.utils;

import com.sun.jna.Native;
import com.sun.jna.Structure;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.Tlhelp32;
import com.sun.jna.platform.win32.WinBase;
import com.sun.jna.platform.win32.WinDef.DWORD;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.IntByReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ProcessHandleWinImpl extends ProcessHandleAbstractImpl {
   private static final int PROCESS_QUERY_LIMITED_INFORMATION = 4096;
   private static final int PROCESS_TERMINATE = 1;
   private static final int SYNCHRONIZE = 1048576;
   private static final int WAIT_TIMEOUT = 258;
   private static final ProcessHandleWinImpl.Kernel32Ext K32 = ProcessHandleWinImpl.Kernel32Ext.INSTANCE;

   private static HANDLE openProcess(long pid, int access) {
      return Kernel32.INSTANCE.OpenProcess(access, false, (int)pid);
   }

   private static void closeHandle(HANDLE h) {
      if (h != null && !WinBase.INVALID_HANDLE_VALUE.equals(h)) {
         Kernel32.INSTANCE.CloseHandle(h);
      }
   }

   private static long toEpochMillis(ProcessHandleWinImpl.FILETIMEX ft) {
      long v = (long)ft.dwHighDateTime << 32 | ft.dwLowDateTime & 4294967295L;
      return v / 10000L - 11644473600000L;
   }

   @Override
   public long getCurrentProcessId() {
      return Kernel32.INSTANCE.GetCurrentProcessId();
   }

   @Override
   public Optional<String> getCurrentProcessCommand() {
      HANDLE self = Kernel32.INSTANCE.GetCurrentProcess();
      char[] buf = new char[520];
      IntByReference len = new IntByReference(buf.length);
      return K32.QueryFullProcessImageNameW(self, 0, buf, len) ? Optional.of(Native.toString(buf)) : Optional.empty();
   }

   @Override
   public long getCurrentProcessStartTime() {
      return this.getProcessStartTime(this.getCurrentProcessId());
   }

   @Override
   public long getProcessStartTime(long pid) {
      HANDLE h = openProcess(pid, 1052672);
      if (h == null) {
         return -1L;
      }

      try {
         int wait = Kernel32.INSTANCE.WaitForSingleObject(h, 0);
         if (wait != 258) {
            return -1L;
         }

         ProcessHandleWinImpl.FILETIMEX create = new ProcessHandleWinImpl.FILETIMEX();
         boolean ok = K32.GetProcessTimes(
            h, create, new ProcessHandleWinImpl.FILETIMEX(), new ProcessHandleWinImpl.FILETIMEX(), new ProcessHandleWinImpl.FILETIMEX()
         );
         return ok ? toEpochMillis(create) : -1L;
      } finally {
         closeHandle(h);
      }
   }

   @Override
   public boolean isProcessAlive(long pid) {
      HANDLE h = openProcess(pid, 1048576);
      if (h == null) {
         return false;
      }

      try {
         return Kernel32.INSTANCE.WaitForSingleObject(h, 0) == 258;
      } finally {
         closeHandle(h);
      }
   }

   @Override
   public String getChildProcessesInfo() {
      long parent = this.getCurrentProcessId();
      HANDLE snap = Kernel32.INSTANCE.CreateToolhelp32Snapshot(Tlhelp32.TH32CS_SNAPPROCESS, new DWORD(0L));
      if (WinBase.INVALID_HANDLE_VALUE.equals(snap)) {
         return "";
      }

      List<String> rows = new ArrayList<>();

      try {
         ProcessHandleWinImpl.PROCESSENTRY32Fix e = new ProcessHandleWinImpl.PROCESSENTRY32Fix();
         if (Kernel32.INSTANCE.Process32First(snap, e)) {
            do {
               if (e.th32ParentProcessID.longValue() == parent) {
                  long child = e.th32ProcessID.longValue();
                  long start = this.getProcessStartTime(child);
                  if (start != -1L) {
                     rows.add(child + ": " + start);
                  }
               }
            } while (Kernel32.INSTANCE.Process32Next(snap, e));
         }
      } finally {
         closeHandle(snap);
      }

      return String.join("\n", rows);
   }

   @Override
   public boolean destroyProcess(long pid) {
      return terminate(pid);
   }

   @Override
   public boolean destroyProcessForcibly(long pid) {
      return terminate(pid);
   }

   private static boolean terminate(long pid) {
      HANDLE h = openProcess(pid, 1);
      if (h == null) {
         return false;
      }

      try {
         return Kernel32.INSTANCE.TerminateProcess(h, 1);
      } finally {
         closeHandle(h);
      }
   }

   public static class FILETIMEX extends Structure {
      public int dwLowDateTime;
      public int dwHighDateTime;

      protected List<String> getFieldOrder() {
         return Arrays.asList("dwLowDateTime", "dwHighDateTime");
      }

      boolean isZero() {
         return this.dwLowDateTime == 0 && this.dwHighDateTime == 0;
      }

      public static class ByReference extends ProcessHandleWinImpl.FILETIMEX implements com.sun.jna.Structure.ByReference {
      }
   }

   private interface Kernel32Ext extends Kernel32 {
      ProcessHandleWinImpl.Kernel32Ext INSTANCE = (ProcessHandleWinImpl.Kernel32Ext)Native.loadLibrary("kernel32", ProcessHandleWinImpl.Kernel32Ext.class);

      boolean QueryFullProcessImageNameW(HANDLE var1, int var2, char[] var3, IntByReference var4);

      boolean GetProcessTimes(
         HANDLE var1,
         ProcessHandleWinImpl.FILETIMEX var2,
         ProcessHandleWinImpl.FILETIMEX var3,
         ProcessHandleWinImpl.FILETIMEX var4,
         ProcessHandleWinImpl.FILETIMEX var5
      );
   }

   public static class PROCESSENTRY32Fix extends com.sun.jna.platform.win32.Tlhelp32.PROCESSENTRY32.ByReference {
      protected List<String> getFieldOrder() {
         return Arrays.asList(
            "dwSize",
            "cntUsage",
            "th32ProcessID",
            "th32DefaultHeapID",
            "th32ModuleID",
            "cntThreads",
            "th32ParentProcessID",
            "pcPriClassBase",
            "dwFlags",
            "szExeFile"
         );
      }

      public PROCESSENTRY32Fix() {
         this.dwSize = new DWORD(this.size());
      }
   }
}

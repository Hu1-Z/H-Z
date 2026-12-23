package dev.kostromdan.mods.crash_assistant.common_config.utils;

import com.sun.management.HotSpotDiagnosticMXBean;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.text.SimpleDateFormat;
import java.util.Date;

public class HeapDumper {
   public static String createHeapDump() throws IOException {
      String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss-SSS").format(new Date());
      String heapDumpFilePath = "heapdump_" + timestamp + ".hprof";
      HotSpotDiagnosticMXBean mxBean = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
      mxBean.dumpHeap(heapDumpFilePath, false);
      return heapDumpFilePath;
   }
}

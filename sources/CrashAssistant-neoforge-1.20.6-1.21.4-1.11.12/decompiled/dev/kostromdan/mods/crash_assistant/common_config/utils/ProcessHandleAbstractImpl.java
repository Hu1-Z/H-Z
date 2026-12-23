package dev.kostromdan.mods.crash_assistant.common_config.utils;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.Optional;

public abstract class ProcessHandleAbstractImpl implements ProcessHelperImpl {
   @Override
   public long getCurrentProcessId() {
      RuntimeMXBean mxBean = ManagementFactory.getRuntimeMXBean();
      String jvmName = mxBean.getName();
      int atPos = jvmName.indexOf(64);
      if (atPos > 0) {
         try {
            return Long.parseLong(jvmName.substring(0, atPos));
         } catch (NumberFormatException var5) {
         }
      }

      return -1L;
   }

   @Override
   public abstract Optional<String> getCurrentProcessCommand();

   @Override
   public abstract long getCurrentProcessStartTime();

   @Override
   public abstract long getProcessStartTime(long var1);

   @Override
   public abstract boolean isProcessAlive(long var1);

   @Override
   public abstract String getChildProcessesInfo();

   @Override
   public abstract boolean destroyProcess(long var1);

   @Override
   public abstract boolean destroyProcessForcibly(long var1);
}

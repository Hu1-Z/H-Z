package dev.kostromdan.mods.crash_assistant.common_config.utils;

import java.util.Optional;

public interface ProcessHelperImpl {
   long getCurrentProcessId();

   Optional<String> getCurrentProcessCommand();

   long getCurrentProcessStartTime();

   long getProcessStartTime(long var1);

   boolean isProcessAlive(long var1);

   String getChildProcessesInfo();

   boolean destroyProcess(long var1);

   boolean destroyProcessForcibly(long var1);
}

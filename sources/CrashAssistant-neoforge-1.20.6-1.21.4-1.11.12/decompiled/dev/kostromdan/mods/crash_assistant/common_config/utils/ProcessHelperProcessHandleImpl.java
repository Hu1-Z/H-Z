package dev.kostromdan.mods.crash_assistant.common_config.utils;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ProcessHelperProcessHandleImpl implements ProcessHelperImpl {
   private final MethodHandle mh_current;
   private final MethodHandle mh_of;
   private final MethodHandle mh_pid;
   private final MethodHandle mh_info;
   private final MethodHandle mh_command;
   private final MethodHandle mh_startInstant;
   private final MethodHandle mh_isAlive;
   private final MethodHandle mh_children;
   private final MethodHandle mh_destroy;
   private final MethodHandle mh_destroyForcibly;

   public ProcessHelperProcessHandleImpl() {
      try {
         Class<?> processHandleClass = Class.forName("java.lang.ProcessHandle");
         Class<?> processHandleInfoClass = Class.forName("java.lang.ProcessHandle$Info");
         Lookup lookup = MethodHandles.publicLookup();
         this.mh_current = lookup.findStatic(processHandleClass, "current", MethodType.methodType(processHandleClass));
         this.mh_of = lookup.findStatic(processHandleClass, "of", MethodType.methodType(Optional.class, long.class));
         this.mh_pid = lookup.findVirtual(processHandleClass, "pid", MethodType.methodType(long.class));
         this.mh_info = lookup.findVirtual(processHandleClass, "info", MethodType.methodType(processHandleInfoClass));
         this.mh_command = lookup.findVirtual(processHandleInfoClass, "command", MethodType.methodType(Optional.class));
         this.mh_startInstant = lookup.findVirtual(processHandleInfoClass, "startInstant", MethodType.methodType(Optional.class));
         this.mh_isAlive = lookup.findVirtual(processHandleClass, "isAlive", MethodType.methodType(boolean.class));
         this.mh_children = lookup.findVirtual(processHandleClass, "children", MethodType.methodType(Stream.class));
         this.mh_destroy = lookup.findVirtual(processHandleClass, "destroy", MethodType.methodType(boolean.class));
         this.mh_destroyForcibly = lookup.findVirtual(processHandleClass, "destroyForcibly", MethodType.methodType(boolean.class));
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("ProcessHandle API not found on a Java 9+ runtime", e);
      }
   }

   @Override
   public long getCurrentProcessId() {
      try {
         Object processHandle = (Object)this.mh_current.invoke();
         return (long)this.mh_pid.invoke((Object)processHandle);
      } catch (Throwable t) {
         throw rethrowUnchecked(t);
      }
   }

   @Override
   public Optional<String> getCurrentProcessCommand() {
      try {
         Object processHandle = (Object)this.mh_current.invoke();
         Object info = (Object)this.mh_info.invoke((Object)processHandle);
         return (Optional)this.mh_command.invoke((Object)info);
      } catch (Throwable t) {
         throw rethrowUnchecked(t);
      }
   }

   @Override
   public long getCurrentProcessStartTime() {
      try {
         Object processHandle = (Object)this.mh_current.invoke();
         Object info = (Object)this.mh_info.invoke((Object)processHandle);
         Optional<Instant> startInstant = (Optional)this.mh_startInstant.invoke((Object)info);
         return startInstant.map(Instant::toEpochMilli).orElse(-1L);
      } catch (Throwable t) {
         throw rethrowUnchecked(t);
      }
   }

   @Override
   public long getProcessStartTime(long pid) {
      try {
         Object processHandle = this.handleOf(pid);
         if (processHandle == null) {
            return -1L;
         }

         Object info = (Object)this.mh_info.invoke((Object)processHandle);
         Optional<Instant> startInstant = (Optional)this.mh_startInstant.invoke((Object)info);
         return startInstant.map(Instant::toEpochMilli).orElse(-1L);
      } catch (Throwable t) {
         throw rethrowUnchecked(t);
      }
   }

   @Override
   public boolean isProcessAlive(long pid) {
      try {
         Object processHandle = this.handleOf(pid);
         return processHandle != null && (boolean)this.mh_isAlive.invoke((Object)processHandle);
      } catch (Throwable t) {
         throw rethrowUnchecked(t);
      }
   }

   @Override
   public String getChildProcessesInfo() {
      try {
         Object currentProcessHandle = (Object)this.mh_current.invoke();
         Stream<?> children = (Stream)this.mh_children.invoke((Object)currentProcessHandle);

         try {
            return children.map(this::formatChildProcessInfo).collect(Collectors.joining("\n"));
         } finally {
            children.close();
         }
      } catch (Throwable t) {
         throw rethrowUnchecked(t);
      }
   }

   @Override
   public boolean destroyProcess(long pid) {
      try {
         Object processHandle = this.handleOf(pid);
         return processHandle == null ? false : (boolean)this.mh_destroy.invoke((Object)processHandle);
      } catch (Throwable t) {
         throw rethrowUnchecked(t);
      }
   }

   @Override
   public boolean destroyProcessForcibly(long pid) {
      try {
         Object processHandle = this.handleOf(pid);
         return processHandle == null ? false : (boolean)this.mh_destroyForcibly.invoke((Object)processHandle);
      } catch (Throwable t) {
         throw rethrowUnchecked(t);
      }
   }

   private Object handleOf(long pid) throws Throwable {
      Optional<?> optionalHandle = (Optional)this.mh_of.invoke((long)pid);
      return optionalHandle.orElse(null);
   }

   private String formatChildProcessInfo(Object processHandle) {
      try {
         long childPid = (long)this.mh_pid.invoke((Object)processHandle);
         Object info = (Object)this.mh_info.invoke((Object)processHandle);
         Optional<Instant> startInstant = (Optional)this.mh_startInstant.invoke((Object)info);
         return childPid + ": " + startInstant.get().toEpochMilli();
      } catch (Throwable t) {
         throw rethrowUnchecked(t);
      }
   }

   private static RuntimeException rethrowUnchecked(Throwable t) {
      if (t instanceof RuntimeException) {
         throw (RuntimeException)t;
      } else if (t instanceof Error) {
         throw (Error)t;
      } else {
         throw new AssertionError("Unexpected checked throwable from ProcessHandle MethodHandle invocation", t);
      }
   }
}

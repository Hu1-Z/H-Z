package dev.kostromdan.mods.crash_assistant.common_config.loading_utils;

import dev.kostromdan.mods.crash_assistant.common_config.utils.ProcessHelper;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class LauncherLogger {
   private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
   private static volatile Thread SHUTDOWN_HOOK;
   private static volatile LauncherLogger.AsyncLogWriter activeWorker;
   private static final BlockingQueue<LauncherLogger.LogEvent> LOG_QUEUE = new LinkedBlockingQueue<>();
   private static final String LOGS_DIR_NAME = "logs";
   private static final String LOG_FILE_NAME = "stderr_stream.log";

   private LauncherLogger() {
   }

   public static void redirectToFile() {
      if (INSTALLED.compareAndSet(false, true)) {
         PrintStream originalErr = System.err;

         try {
            File logsDir = new File("logs");
            if (logsDir.exists() && !logsDir.isDirectory()) {
               JarInJarHelper.LOGGER.error("Logs path exists but is not a directory: {}", new Object[]{logsDir.getAbsolutePath()});
               INSTALLED.set(false);
               return;
            }

            if (!logsDir.exists() && !logsDir.mkdirs()) {
               JarInJarHelper.LOGGER.error("Failed to create logs directory: {}", new Object[]{logsDir.getAbsolutePath()});
               INSTALLED.set(false);
               return;
            }

            File logFile = new File(logsDir, "stderr_stream.log");
            Charset consoleCs = detectConsoleCharset(originalErr);
            OutputStream directConsoleStream = null;

            try {
               directConsoleStream = new FileOutputStream(FileDescriptor.err);
            } catch (Throwable t) {
               JarInJarHelper.LOGGER.warn("FileDescriptor.err unavailable; console mirroring disabled.");
            }

            LauncherLogger.AsyncLogWriter worker = new LauncherLogger.AsyncLogWriter();
            worker.init(logFile, directConsoleStream, consoleCs);
            worker.start();
            activeWorker = worker;
            OutputStream queueStream = new LauncherLogger.AsyncQueueOutputStream();
            boolean injectionSuccess = injectAsyncStream(originalErr, queueStream);
            if (!injectionSuccess) {
            }

            try {
               PrintStream proxyStream = new PrintStream(queueStream, true, consoleCs.name());
               System.setErr(proxyStream);
            } catch (Throwable t) {
               JarInJarHelper.LOGGER.warn("Failed to update System.err proxy.");
            }

            try {
               SHUTDOWN_HOOK = new Thread(() -> {
                  LauncherLogger.AsyncLogWriter w = activeWorker;
                  if (w != null) {
                     w.signalShutdown();
                  }
               }, "LauncherLogger-ShutdownHook");
               Runtime.getRuntime().addShutdownHook(SHUTDOWN_HOOK);
            } catch (Throwable t) {
               JarInJarHelper.LOGGER.warn("Failed to register shutdown hook.");
            }
         } catch (Exception e) {
            try {
               System.setErr(originalErr);
            } catch (Exception var9) {
            }

            if (activeWorker != null) {
               activeWorker.signalShutdown();
               activeWorker = null;
            }

            INSTALLED.set(false);
            JarInJarHelper.LOGGER.error("Error while redirecting LauncherLogger to file: ", e);
         }
      }
   }

   private static boolean injectAsyncStream(PrintStream stream, OutputStream replacement) {
      if (!(stream instanceof FilterOutputStream)) {
         return false;
      }

      try {
         OutputStream current = stream;
         Field outField = FilterOutputStream.class.getDeclaredField("out");
         outField.setAccessible(true);

         while (true) {
            Object downstream = outField.get(current);
            if (!(downstream instanceof FilterOutputStream)) {
               outField.set(current, replacement);
               return true;
            }

            current = (OutputStream)downstream;
         }
      } catch (Throwable t) {
         return false;
      }
   }

   private static Charset detectConsoleCharset(PrintStream ps) {
      String[] props = new String[]{"sun.stderr.encoding", "sun.stdout.encoding", "native.encoding", "file.encoding"};

      for (String p : props) {
         try {
            String v = System.getProperty(p);
            if (v != null && !v.isEmpty()) {
               return Charset.forName(v);
            }
         } catch (Throwable var8) {
         }
      }

      try {
         Method m = PrintStream.class.getDeclaredMethod("charset");
         m.setAccessible(true);
         return (Charset)m.invoke(ps);
      } catch (Throwable var7) {
         return Charset.defaultCharset();
      }
   }

   private static class AsyncLogWriter extends Thread {
      private BufferedOutputStream fileOut;
      private OutputStream rawConsoleOut;
      private Charset charset;
      private volatile boolean running = true;
      private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss:SSS", Locale.ROOT);
      private final Date dateReuse = new Date();
      private boolean atLineStart = true;

      AsyncLogWriter() {
         super("LauncherLogger-Worker");
         this.setDaemon(true);
      }

      void init(File file, OutputStream rawConsole, Charset cs) throws FileNotFoundException {
         this.charset = cs;
         this.rawConsoleOut = rawConsole != null ? new BufferedOutputStream(rawConsole) : null;
         this.fileOut = new BufferedOutputStream(new FileOutputStream(file, false), 65536);

         try {
            this.writeHeader();
         } catch (IOException var5) {
         }
      }

      void signalShutdown() {
         this.running = false;
         this.interrupt();

         try {
            this.join(2000L);
         } catch (InterruptedException var2) {
         }
      }

      @Override
      public void run() {
         while (this.running || !LauncherLogger.LOG_QUEUE.isEmpty()) {
            try {
               LauncherLogger.LogEvent event = LauncherLogger.LOG_QUEUE.poll(500L, TimeUnit.MILLISECONDS);
               if (event != null) {
                  if (event.isFlush) {
                     this.performFlush();
                  } else {
                     this.processData(event);
                  }
               }
            } catch (InterruptedException var2) {
            } catch (Exception var3) {
            }
         }

         this.performFlush();
         this.closeStreams();
      }

      private void processData(LauncherLogger.LogEvent event) {
         byte[] b = event.data;
         int len = b.length;

         try {
            this.dateReuse.setTime(event.timestamp);
            String timeStr = this.timeFmt.format(this.dateReuse);
            byte[] prefixBytes = null;

            for (int i = 0; i < len; i++) {
               if (this.atLineStart) {
                  if (prefixBytes == null) {
                     prefixBytes = ("[" + timeStr + "] [STDERR]: ").getBytes(this.charset);
                  }

                  this.fileOut.write(prefixBytes);
                  this.atLineStart = false;
               }

               this.fileOut.write(b[i]);
               if (b[i] == 10) {
                  this.atLineStart = true;
               }
            }
         } catch (IOException var8) {
         }

         if (this.rawConsoleOut != null) {
            try {
               this.rawConsoleOut.write(b);
            } catch (IOException var7) {
            }
         }
      }

      private void performFlush() {
         try {
            if (this.fileOut != null) {
               this.fileOut.flush();
            }
         } catch (IOException var3) {
         }

         try {
            if (this.rawConsoleOut != null) {
               this.rawConsoleOut.flush();
            }
         } catch (IOException var2) {
         }
      }

      private void writeHeader() throws IOException {
         String ls = System.lineSeparator();
         SimpleDateFormat df = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss:SSS XXX", Locale.ROOT);
         df.setTimeZone(TimeZone.getDefault());
         StringBuilder sb = new StringBuilder();
         sb.append("-----------------------------------------------------------------------------------").append(ls);
         sb.append("DateTime: ").append(df.format(new Date())).append("; PID: ").append(ProcessHelper.getCurrentProcessId()).append(ls);
         sb.append("This file contains the stderr stream of the Minecraft process logged to a file.").append(ls);
         sb.append("It does not include stdout or log (log4j) messages to avoid performance impact.").append(ls);
         sb.append("-----------------------------------------------------------------------------------").append(ls);
         this.fileOut.write(sb.toString().getBytes(this.charset));
         this.fileOut.flush();
      }

      private void closeStreams() {
         try {
            if (this.fileOut != null) {
               this.fileOut.flush();
               this.fileOut.close();
            }
         } catch (IOException var3) {
         }

         try {
            if (this.rawConsoleOut != null) {
               this.rawConsoleOut.flush();
            }
         } catch (IOException var2) {
         }
      }
   }

   private static final class AsyncQueueOutputStream extends OutputStream {
      private AsyncQueueOutputStream() {
      }

      @Override
      public void write(int b) {
         LauncherLogger.LOG_QUEUE.offer(new LauncherLogger.LogEvent(b));
      }

      @Override
      public void write(byte[] b, int off, int len) {
         if (b == null) {
            throw new NullPointerException();
         }

         if (off >= 0 && len >= 0 && off + len <= b.length) {
            byte[] copy = new byte[len];
            System.arraycopy(b, off, copy, 0, len);
            LauncherLogger.LOG_QUEUE.offer(new LauncherLogger.LogEvent(copy));
         } else {
            throw new IndexOutOfBoundsException();
         }
      }

      @Override
      public void flush() {
         LauncherLogger.LOG_QUEUE.offer(new LauncherLogger.LogEvent(true));
      }

      @Override
      public void close() {
         this.flush();
      }
   }

   private static class LogEvent {
      final byte[] data;
      final long timestamp;
      final boolean isFlush;

      LogEvent(byte[] data) {
         this.data = data;
         this.timestamp = System.currentTimeMillis();
         this.isFlush = false;
      }

      LogEvent(int singleByte) {
         this.data = new byte[]{(byte)singleByte};
         this.timestamp = System.currentTimeMillis();
         this.isFlush = false;
      }

      LogEvent(boolean isFlush) {
         this.data = null;
         this.timestamp = 0L;
         this.isFlush = isFlush;
      }
   }
}

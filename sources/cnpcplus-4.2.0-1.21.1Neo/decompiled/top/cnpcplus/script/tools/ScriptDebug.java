package top.cnpcplus.script.tools;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = "cnpcplus")
public final class ScriptDebug {
   private static final Logger LOG = LoggerFactory.getLogger("cnpcplus.script");
   private static final ArrayDeque<OperationResult.Diagnostic> RECENT = new ArrayDeque<>();

   public void log(String level, String message) {
      String severity = level.toUpperCase(Locale.ROOT);
      String text = message.substring(0, Math.min(message.length(), 2048));
      switch (severity) {
         case "TRACE":
            LOG.trace("{}", text);
            break;
         case "DEBUG":
            LOG.debug("{}", text);
            break;
         case "INFO":
            LOG.info("{}", text);
            break;
         case "WARN":
            LOG.warn("{}", text);
            break;
         case "ERROR":
            LOG.error("{}", text);
            break;
         default:
            throw new IllegalArgumentException("Unknown log level");
      }

      if (severity.equals("WARN") || severity.equals("ERROR")) {
         record(
            new OperationResult.Diagnostic(
               "CNPCPLUS.DEBUG.SCRIPT_LOG",
               severity.equals("WARN") ? "WARNING" : severity,
               "Script logged a message. See the server log.",
               "Debug",
               Instant.now().toString(),
               Map.of(),
               ""
            )
         );
      }
   }

   public String inspect(Object value) {
      if (value == null) {
         return "null";
      } else if (value instanceof String text) {
         return "String[" + text.length() + "]";
      } else if (value instanceof Number || value instanceof Boolean || value instanceof Position) {
         return value.toString();
      } else if (value instanceof OperationResult<?> result) {
         return "OperationResult[" + result.getStatus() + "]";
      } else if (value instanceof ScriptRayTrace.Result ray) {
         return "RayTrace[" + ray.hitType() + ", distance=" + ray.hitDistance() + "]";
      } else {
         return value instanceof ScriptNavigation.PathSnapshot path
            ? "Navigation[" + path.status() + ", nodes=" + path.nodeCount() + "]"
            : value.getClass().getSimpleName();
      }
   }

   public ScriptDebug.Metrics getMetrics() {
      return new ScriptDebug.Metrics(ScriptScheduler.taskCount(), new ScriptAsync().getMetrics());
   }

   public ScriptDebug.Capture capture() {
      return new ScriptDebug.Capture(Instant.now().toString(), this.getMetrics(), this.getDiagnostics());
   }

   public List<OperationResult.Diagnostic> getDiagnostics() {
      synchronized (RECENT) {
         return List.copyOf(RECENT);
      }
   }

   static void record(OperationResult.Diagnostic diagnostic) {
      synchronized (RECENT) {
         if (RECENT.size() == 64) {
            RECENT.removeFirst();
         }

         RECENT.addLast(diagnostic);
      }
   }

   @SubscribeEvent
   public static void stop(ServerStoppedEvent event) {
      synchronized (RECENT) {
         RECENT.clear();
      }
   }

   public record Capture(String timestamp, ScriptDebug.Metrics metrics, List<OperationResult.Diagnostic> diagnostics) {
   }

   public record Metrics(int schedulerTasks, ScriptAsync.Metrics async) {
   }
}

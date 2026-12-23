package top.cnpcplus.transport;

import noppes.npcs.shared.common.util.LogWriter;
import org.slf4j.LoggerFactory;

public final class TransportLog {
   public static final String BUILD = "4.1.0";

   private TransportLog() {
   }

   public static void banner() {
      String msg = "[cnpcplus] transport panel build=4.1.0 loaded";

      try {
         LogWriter.info(msg);
      } catch (Throwable var3) {
      }

      try {
         LoggerFactory.getLogger("cnpcplus").info(msg);
      } catch (Throwable var2) {
      }
   }

   public static void error(String msg) {
      try {
         LogWriter.error(msg);
      } catch (Throwable var3) {
      }

      try {
         LoggerFactory.getLogger("cnpcplus").error(msg);
      } catch (Throwable var2) {
      }
   }
}

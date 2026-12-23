package com.euphoriapatches.euphoria_patcher.neoforge;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.level.GameRules;

public class GameRuleChecker {
   private static GameRuleChecker instance;
   private GameRuleChecker.Strategy strategy = GameRuleChecker.Strategy.UNKNOWN;
   private Object cachedRuleKey = null;
   private Method cachedMethod = null;
   private Class<?> modernMcClass = null;
   private Method modernGetInstance = null;
   private Method modernGetSingleplayerServer = null;
   private Method modernGetGameRules = null;

   public static GameRuleChecker getInstance() {
      if (instance == null) {
         instance = new GameRuleChecker();
      }

      return instance;
   }

   public boolean isTimeAdvancing() {
      if (this.strategy == GameRuleChecker.Strategy.UNKNOWN) {
         this.discover();
      }

      try {
         return this.query();
      } catch (Throwable t) {
         debugLog("Query failed mid-session: " + t.getMessage());
         this.strategy = GameRuleChecker.Strategy.UNKNOWN;
         this.cachedRuleKey = null;
         this.cachedMethod = null;
         return true;
      }
   }

   private boolean query() throws Throwable {
      if (this.strategy == GameRuleChecker.Strategy.CLIENT) {
         return this.Client();
      } else if (this.strategy == GameRuleChecker.Strategy.SERVER_OLD) {
         return this.ServerOld();
      } else if (this.strategy == GameRuleChecker.Strategy.SERVER_NEW) {
         return this.ServerNew();
      } else {
         return this.strategy == GameRuleChecker.Strategy.MODERN ? this.modern() : true;
      }
   }

   private void discover() {
      debugLog("Discovering gamerule strategy...");

      for (GameRuleChecker.Strategy s : new GameRuleChecker.Strategy[]{
         GameRuleChecker.Strategy.CLIENT, GameRuleChecker.Strategy.SERVER_OLD, GameRuleChecker.Strategy.SERVER_NEW, GameRuleChecker.Strategy.MODERN
      }) {
         this.strategy = s;

         try {
            this.query();
            debugLog("Strategy found: " + s);
            return;
         } catch (Throwable t) {
            debugLog(s + " failed: " + t.getMessage());
            this.cachedRuleKey = null;
            this.cachedMethod = null;
         }
      }

      debugLog("All strategies failed");
      this.strategy = GameRuleChecker.Strategy.FAILED;
   }

   private boolean Client() {
      Minecraft client = Minecraft.getInstance();
      return client.level == null ? true : client.level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT);
   }

   private boolean ServerOld() {
      Minecraft client = Minecraft.getInstance();
      return client.hasSingleplayerServer() && client.getSingleplayerServer() != null
         ? client.getSingleplayerServer().getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
         : true;
   }

   private boolean ServerNew() throws Exception {
      Minecraft client = Minecraft.getInstance();
      if (client.isLocalServer() && client.getSingleplayerServer() != null) {
         IntegratedServer server = client.getSingleplayerServer();
         if (server == null) {
            return true;
         }

         Object worldData = server.getWorldData();
         Object gameRules = worldData.getClass().getMethod("getGameRules").invoke(worldData);
         if (this.cachedRuleKey == null) {
            Class<?> gameRulesClass = Class.forName("net.minecraft.world.level.gamerules.GameRules");
            this.cachedRuleKey = ReflectionUtils.getFieldValue(gameRulesClass, "ADVANCE_TIME");
         }

         if (this.cachedMethod == null) {
            this.cachedMethod = ReflectionUtils.accessible(gameRules.getClass().getMethod("get", this.cachedRuleKey.getClass()));
         }

         return (Boolean)this.cachedMethod.invoke(gameRules, this.cachedRuleKey);
      } else {
         return true;
      }
   }

   private boolean modern() throws Exception {
      if (this.modernMcClass == null) {
         this.modernMcClass = Class.forName("net.minecraft.client.Minecraft");
         this.modernGetInstance = ReflectionUtils.accessible(this.modernMcClass.getMethod("getInstance"));
         this.modernGetSingleplayerServer = ReflectionUtils.accessible(this.modernMcClass.getMethod("getSingleplayerServer"));
         Class<?> gameRulesClass = Class.forName("net.minecraft.world.level.gamerules.GameRules");
         this.cachedRuleKey = ReflectionUtils.getFieldValue(gameRulesClass, "ADVANCE_TIME");
      }

      Object mcInstance = this.modernGetInstance.invoke(null);
      if (mcInstance == null) {
         return true;
      }

      Object server = this.modernGetSingleplayerServer.invoke(mcInstance);
      if (server == null) {
         return true;
      }

      Object gameRules = this.modernGetGameRules == null ? null : this.modernGetGameRules.invoke(server);
      if (this.modernGetGameRules == null) {
         this.modernGetGameRules = ReflectionUtils.accessible(server.getClass().getMethod("getGameRules"));
         gameRules = this.modernGetGameRules.invoke(server);
      }

      if (this.cachedMethod == null) {
         this.cachedMethod = ReflectionUtils.accessible(gameRules.getClass().getMethod("get", this.cachedRuleKey.getClass()));
      }

      return (Boolean)this.cachedMethod.invoke(gameRules, this.cachedRuleKey);
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[GameRuleChecker] " + message);
   }

   private enum Strategy {
      UNKNOWN,
      CLIENT,
      SERVER_OLD,
      SERVER_NEW,
      MODERN,
      FAILED;
   }
}

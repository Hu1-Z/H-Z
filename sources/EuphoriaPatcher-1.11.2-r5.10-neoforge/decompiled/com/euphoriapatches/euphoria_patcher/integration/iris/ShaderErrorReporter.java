package com.euphoriapatches.euphoria_patcher.integration.iris;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.services.ShaderDetector;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.Arrays;
import java.util.List;

public final class ShaderErrorReporter {
   private static final String DISCORD_URL = "https://euphoriapatches.com/discord";
   private static final String FAILED_KEY = "euphoria_patcher.shader_error.failed";
   private static final String REPORT_KEY = "euphoria_patcher.shader_error.report";
   private static final String LINK_KEY = "euphoria_patcher.shader_error.report.link";
   private static final String COPY_KEY = "euphoria_patcher.shader_error.copy";
   private static final String LINK_HOVER_KEY = "chat.link.open";
   private static final String COPY_HOVER_KEY = "chat.copy.click";
   private static final String[] MINECRAFT_CLASSES = new String[]{"net.minecraft.client.Minecraft", "net.minecraft.class_310"};
   private static final String[] COMPONENT_CLASSES = new String[]{"net.minecraft.network.chat.Component", "net.minecraft.class_2561"};
   private static final String[] TRANSLATABLE_CLASSES = new String[]{"net.minecraft.network.chat.TranslatableComponent", "net.minecraft.class_2588"};
   private static final String[] STYLE_CLASSES = new String[]{"net.minecraft.network.chat.Style", "net.minecraft.class_2583"};
   private static final String[] CLICK_EVENT_CLASSES = new String[]{"net.minecraft.network.chat.ClickEvent", "net.minecraft.class_2558"};
   private static final String[] HOVER_EVENT_CLASSES = new String[]{"net.minecraft.network.chat.HoverEvent", "net.minecraft.class_2568"};
   private static final String[] CHAT_FORMATTING_CLASSES = new String[]{"net.minecraft.ChatFormatting", "net.minecraft.class_124"};
   private static final String[] GET_INSTANCE = new String[]{"getInstance", "m_91087_", "method_1551"};
   private static final String[] PLAYER_FIELD = new String[]{"player", "f_91074_", "field_1724"};
   private static final String[] TRANSLATABLE = new String[]{"translatable", "m_237115_", "method_43471"};
   private static final String[] TRANSLATABLE_ARGS = new String[]{"translatable", "m_237110_", "method_43469"};
   private static final String[] DISPLAY_CLIENT_MESSAGE = new String[]{"displayClientMessage", "m_5661_", "method_7353"};
   private static final String[] SEND_SYSTEM_MESSAGE = new String[]{"sendSystemMessage", "m_213846_", "method_43496"};
   private static final String[] GET_STYLE = new String[]{"getStyle", "m_7383_", "method_10866"};
   private static final String[] SET_STYLE = new String[]{"setStyle", "m_6270_", "method_10862"};
   private static final String[] WITH_STYLE = new String[]{"withStyle", "m_130940_", "method_27692"};
   private static final String[] WITH_CLICK_EVENT = new String[]{"withClickEvent", "m_131142_", "method_10958"};
   private static final String[] WITH_HOVER_EVENT = new String[]{"withHoverEvent", "m_131144_", "method_10949"};
   private static final Class<?>[] NO_PARAMS = new Class[0];
   private static final List<String> FALLBACK_PIPELINES = Arrays.asList("VanillaRenderingPipeline", "FixedFunctionWorldRenderingPipeline");
   private static volatile boolean pending;
   private static volatile boolean pendingHeader;
   private static volatile String pendingError;
   private static volatile String lastError;
   private static Boolean handlesExceptions;
   private static Boolean reportsErrors;

   private ShaderErrorReporter() {
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[ShaderErrorReporter] " + message);
   }

   public static void captureError(Throwable error) {
      if (error != null) {
         lastError = error.getMessage() != null ? error.getMessage() : error.toString();
      }
   }

   public static void onShaderError(String irisClass) {
      try {
         if (!isEuphoriaShaderActive()) {
            return;
         }

         boolean loaderReports = loaderReportsErrors(irisClass);
         if (loaderReports && debugOptionsEnabled(irisClass)) {
            debugLog("Loader debug options are on, skipping chat report");
            return;
         }

         pendingHeader = !loaderReports;
         pendingError = loaderReports ? null : lastError;
         lastError = null;
         if (!trySend()) {
            pending = true;
            debugLog("No player yet, queued shader error report");
         }
      } catch (Throwable t) {
         debugLog("Shader error report failed: " + t);
      }
   }

   public static void onPipelineCreated(String irisClass, Object pipeline) {
      try {
         if (pipeline == null || handlesExceptions(irisClass) || !FALLBACK_PIPELINES.contains(pipeline.getClass().getSimpleName())) {
            return;
         }

         if (ReflectionUtils.getFieldValue(irisClass, "currentPack") == null) {
            return;
         }

         onShaderError(irisClass);
      } catch (Throwable t) {
         debugLog("Pipeline check failed: " + t);
      }
   }

   public static void checkPending() {
      if (pending) {
         try {
            if (trySend()) {
               pending = false;
            }
         } catch (Throwable t) {
            pending = false;
            debugLog("Queued shader error report failed: " + t);
         }
      }
   }

   private static boolean isEuphoriaShaderActive() {
      ShaderDetector detector = EuphoriaPatcher.getInstance().getShaderDetector();
      return detector != null && detector.isEuphoriaPatchesShader(ShaderLoader.getCurrentShaderpackPath());
   }

   private static boolean handlesExceptions(String irisClass) {
      if (handlesExceptions == null) {
         handlesExceptions = ReflectionUtils.hasDeclaredMethod(irisClass, "handleException");
      }

      return handlesExceptions;
   }

   private static boolean loaderReportsErrors(String irisClass) {
      if (reportsErrors == null) {
         reportsErrors = ReflectionUtils.hasDeclaredMethod(irisClass, "getStoredError");
      }

      return reportsErrors;
   }

   private static boolean debugOptionsEnabled(String irisClass) {
      Object config = ReflectionUtils.invokeMethod(irisClass, "getIrisConfig");
      return Boolean.TRUE.equals(ReflectionUtils.invokeMethod(config, "areDebugOptionsEnabled"));
   }

   private static boolean trySend() {
      Object player = currentPlayer();
      if (player == null) {
         return false;
      }

      Class<?> componentClass = ReflectionUtils.firstClass(COMPONENT_CLASSES);
      Method sender = componentClass == null ? null : findSender(player.getClass(), componentClass);
      if (sender == null) {
         debugLog("No way to send a chat message to " + player.getClass().getName());
         return true;
      }

      if (pendingHeader) {
         Object header = translatable(componentClass, "euphoria_patcher.shader_error.failed", copyLink(componentClass, pendingError));
         send(sender, player, format(header, "RED"));
      }

      send(sender, player, translatable(componentClass, "euphoria_patcher.shader_error.report", discordLink(componentClass)));
      return true;
   }

   private static Object currentPlayer() {
      Class<?> minecraftClass = ReflectionUtils.firstClass(MINECRAFT_CLASSES);
      Object minecraft = minecraftClass == null ? null : ReflectionUtils.invokeMethod(minecraftClass, GET_INSTANCE, NO_PARAMS);
      return ReflectionUtils.getFieldValue(minecraft, PLAYER_FIELD);
   }

   private static Method findSender(Class<?> playerClass, Class<?> componentClass) {
      try {
         return ReflectionUtils.tryMethods(playerClass, new Class[]{componentClass, boolean.class}, DISPLAY_CLIENT_MESSAGE);
      } catch (NoSuchMethodException var4) {
         try {
            return ReflectionUtils.tryMethods(playerClass, new Class[]{componentClass}, SEND_SYSTEM_MESSAGE);
         } catch (NoSuchMethodException e) {
            return null;
         }
      }
   }

   private static void send(Method sender, Object player, Object message) {
      if (message != null) {
         try {
            if (sender.getParameterCount() == 2) {
               sender.invoke(player, message, false);
            } else {
               sender.invoke(player, message);
            }
         } catch (Throwable t) {
            debugLog("Failed to send the shader error report: " + t);
         }
      }
   }

   private static Object discordLink(Class<?> componentClass) {
      return clickableLink(
         componentClass,
         "euphoria_patcher.shader_error.report.link",
         clickEvent("OPEN_URL", "https://euphoriapatches.com/discord"),
         "chat.link.open",
         "https://euphoriapatches.com/discord"
      );
   }

   private static Object copyLink(Class<?> componentClass, String error) {
      return error == null
         ? ""
         : clickableLink(componentClass, "euphoria_patcher.shader_error.copy", clickEvent("COPY_TO_CLIPBOARD", error), "chat.copy.click", "");
   }

   private static Object clickableLink(Class<?> componentClass, String textKey, Object clickEvent, String hoverKey, Object fallback) {
      Class<?> styleClass = ReflectionUtils.firstClass(STYLE_CLASSES);
      Class<?> clickEventClass = ReflectionUtils.firstClass(CLICK_EVENT_CLASSES);
      Object link = format(translatable(componentClass, textKey), "BLUE", "UNDERLINE");
      if (link != null && clickEvent != null && styleClass != null && clickEventClass != null) {
         Object style = ReflectionUtils.invokePublicMethod(link, GET_STYLE, NO_PARAMS);
         style = ReflectionUtils.invokePublicMethod(style, WITH_CLICK_EVENT, new Class[]{clickEventClass}, clickEvent);
         style = withHover(style, translatable(componentClass, hoverKey), componentClass);
         Object clickable = style == null ? null : ReflectionUtils.invokePublicMethod(link, SET_STYLE, new Class[]{styleClass}, style);
         if (clickable == null) {
            debugLog("Could not make the " + textKey + " text clickable");
            return fallback;
         } else {
            return clickable;
         }
      } else {
         return fallback;
      }
   }

   private static Object withHover(Object style, Object text, Class<?> componentClass) {
      Class<?> hoverEventClass = ReflectionUtils.firstClass(HOVER_EVENT_CLASSES);
      if (style != null && text != null && hoverEventClass != null) {
         try {
            Object hoverEvent = showTextEvent(hoverEventClass, text, componentClass);
            Object hovered = hoverEvent == null ? null : ReflectionUtils.invokePublicMethod(style, WITH_HOVER_EVENT, new Class[]{hoverEventClass}, hoverEvent);
            return hovered != null ? hovered : style;
         } catch (ReflectiveOperationException e) {
            debugLog("Could not add the link tooltip: " + e);
            return style;
         }
      } else {
         return style;
      }
   }

   private static Object showTextEvent(Class<?> hoverEventClass, Object text, Class<?> componentClass) throws ReflectiveOperationException {
      for (Class<?> nested : hoverEventClass.getDeclaredClasses()) {
         try {
            return nested.getConstructor(componentClass).newInstance(text);
         } catch (NoSuchMethodException var12) {
         }
      }

      for (Class<?> nested : hoverEventClass.getDeclaredClasses()) {
         for (Field field : nested.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == nested) {
               Object action = field.get(null);
               if (action != null && action.toString().contains("show_text")) {
                  return hoverEventClass.getConstructor(nested, Object.class).newInstance(action, text);
               }
            }
         }
      }

      return null;
   }

   private static Object clickEvent(String actionName, String value) {
      Class<?> clickEventClass = ReflectionUtils.firstClass(CLICK_EVENT_CLASSES);
      if (clickEventClass == null) {
         return null;
      }

      for (Class<?> nested : clickEventClass.getDeclaredClasses()) {
         Object action = ReflectionUtils.enumConstant(nested, actionName);
         if (action != null) {
            try {
               return clickEventClass.getConstructor(nested, String.class).newInstance(action, value);
            } catch (ReflectiveOperationException var10) {
            }
         }
      }

      if ("OPEN_URL".equals(actionName)) {
         for (Class<?> nested : clickEventClass.getDeclaredClasses()) {
            try {
               return nested.getConstructor(URI.class).newInstance(URI.create(value));
            } catch (ReflectiveOperationException var9) {
            }
         }
      }

      debugLog("No way to build a " + actionName + " click event on this version");
      return null;
   }

   private static Object format(Object component, String... formattings) {
      Class<?> formattingClass = ReflectionUtils.firstClass(CHAT_FORMATTING_CLASSES);
      if (component != null && formattingClass != null) {
         for (String name : formattings) {
            Object constant = ReflectionUtils.enumConstant(formattingClass, name);
            Object formatted = constant == null ? null : ReflectionUtils.invokePublicMethod(component, WITH_STYLE, new Class[]{formattingClass}, constant);
            if (formatted == null) {
               debugLog("Could not apply " + name);
            } else {
               component = formatted;
            }
         }

         return component;
      } else {
         return component;
      }
   }

   private static Object translatable(Class<?> componentClass, String key, Object... args) {
      try {
         try {
            return args.length == 0
               ? ReflectionUtils.tryMethods(componentClass, new Class[]{String.class}, TRANSLATABLE).invoke(null, key)
               : ReflectionUtils.tryMethods(componentClass, new Class[]{String.class, Object[].class}, TRANSLATABLE_ARGS).invoke(null, key, args);
         } catch (NoSuchMethodException e) {
            Class<?> legacy = ReflectionUtils.firstClass(TRANSLATABLE_CLASSES);
            return legacy == null ? null : legacy.getConstructor(String.class, Object[].class).newInstance(key, args);
         }
      } catch (ReflectiveOperationException e) {
         debugLog("Could not build translatable text for " + key + ": " + e);
         return null;
      }
   }
}

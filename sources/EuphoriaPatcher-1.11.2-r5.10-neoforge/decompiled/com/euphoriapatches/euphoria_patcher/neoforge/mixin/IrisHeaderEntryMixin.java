package com.euphoriapatches.euphoria_patcher.neoforge.mixin;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.services.ShaderDetector;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import com.euphoriapatches.euphoria_patcher.util.UpdateChecker;
import com.euphoriapatches.euphoria_patcher.util.UserPersistentData;
import com.euphoriapatches.euphoria_patcher.util.VersionComparator;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.nio.file.Path;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.gui.element.ShaderPackOptionList$HeaderEntry", remap = false)
public class IrisHeaderEntryMixin {
   @Unique
   private static String euphoriaPatcher$EuphoriaURL = "https://euphoriapatches.com/support";
   @Unique
   private long euphoriaPatcher$buttonHoverStartTime = 0L;
   @Unique
   private boolean euphoriaPatcher$isCurrentlyHovering = false;
   @Unique
   private static boolean euphoriaPatcher$hasShownExtendedTooltip = false;
   @Unique
   private static final String euphoriaPatcher$BUTTON_SUPPORT_KEY = "euphoria_patcher.button.support";
   @Unique
   private static final String euphoriaPatcher$BUTTON_UPDATE_KEY = "euphoria_patcher.button.update";
   @Unique
   private static final String euphoriaPatcher$TOOLTIP_SUPPORT_KEY = "euphoria_patcher.tooltip.support";
   @Unique
   private static final String euphoriaPatcher$TOOLTIP_UPDATE_KEY = "euphoria_patcher.tooltip.update";
   @Unique
   private static final String euphoriaPatcher$TOOLTIP_REMOVE_KEY = "euphoria_patcher.tooltip.remove";
   @Unique
   private static final String euphoriaPatcher$TOOLTIP_REMOVE_HINT_KEY = "euphoria_patcher.tooltip.remove.hint";
   @Unique
   private static final int euphoriaPatcher$MIN_SIDE_BUTTON_WIDTH = 42;

   @Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 0)
   private void onConstructor(CallbackInfo ci) {
      try {
         EuphoriaPatcher instance = EuphoriaPatcher.getInstance();
         ShaderDetector shaderDetector = instance.getShaderDetector();
         Path currentShaderPackPath = ShaderLoader.getCurrentShaderpackPath();
         String buttonTextKey = "euphoria_patcher.button.support";
         int buttonColor = 0;
         boolean isUpdateAvailable = this.euphoriaPatcher$isUpdateAvailable(shaderDetector, currentShaderPackPath);
         if (isUpdateAvailable) {
            buttonTextKey = "euphoria_patcher.button.update";
            buttonColor = 2;
            euphoriaPatcher$EuphoriaURL = "https://euphoriapatches.com/download";
         } else {
            euphoriaPatcher$EuphoriaURL = "https://euphoriapatches.com/support";
         }

         if (this.euphoriaPatcher$isShaderOptionsScreenOpen() && shaderDetector.isEuphoriaPatchesShader(currentShaderPackPath)) {
            UserPersistentData.recordFirstEPOptionsTimestampIfAbsent();
         }

         if (this.euphoriaPatcher$shouldShowEPButton()) {
            this.euphoriaPatcher$addEPIrisButton(buttonTextKey, buttonColor);
         }
      } catch (Exception e) {
         this.euphoriaPatcher$debugLog("Failed to add Iris EP button: " + e.getMessage());
         this.euphoriaPatcher$debugLog(EuphoriaLogger.getStackTrace(e));
      }
   }

   @Inject(method = "render", at = @At("TAIL"), remap = false, require = 0)
   private void onRenderContent10Params(
      @Coerce Object guiGraphics,
      int index,
      int y,
      int x,
      int entryWidth,
      int entryHeight,
      int mouseX,
      int mouseY,
      boolean hovered,
      float tickDelta,
      CallbackInfo ci
   ) {
      this.euphoriaPatcher$renderTooltipImpl(guiGraphics);
      this.euphoriaPatcher$recolorEPButtonWhileShift();
   }

   @Inject(method = {"renderContent(Lnet/minecraft/client/gui/GuiGraphics;IIZF)V", "extractContent"}, at = @At("TAIL"), remap = false, require = 0)
   private void onRenderContent5Params(@Coerce Object guiGraphics, int mouseX, int mouseY, boolean hovered, float tickDelta, CallbackInfo ci) {
      this.euphoriaPatcher$renderTooltipImpl(guiGraphics);
      this.euphoriaPatcher$recolorEPButtonWhileShift();
   }

   @Unique
   private void euphoriaPatcher$renderTooltipImpl(Object guiGraphics) {
      try {
         Object utilityButtons = ReflectionUtils.getFieldValue(this, "utilityButtons");
         Object resetButton = ReflectionUtils.getFieldValue(this, "resetButton");
         if (utilityButtons == null) {
            return;
         }

         this.euphoriaPatcher$renderTooltip(guiGraphics, utilityButtons, resetButton);
      } catch (Exception e) {
         this.euphoriaPatcher$debugLog("Error rendering tooltip: " + e.getMessage());
         this.euphoriaPatcher$debugLog(EuphoriaLogger.getStackTrace(e));
      }
   }

   @Unique
   private boolean euphoriaPatcher$shouldShowEPButton() {
      EuphoriaPatcher instance = EuphoriaPatcher.getInstance();
      ShaderDetector shaderDetector = instance.getShaderDetector();
      Path currentShaderPackPath = ShaderLoader.getCurrentShaderpackPath();
      boolean isUpdateAvailable = this.euphoriaPatcher$isUpdateAvailable(shaderDetector, currentShaderPackPath);
      UserPersistentData.PersistentShaderData data = UserPersistentData.load();
      boolean userAllowsSupportButton = false;
      if (data.supportEPButtonVisible != null && !data.supportEPButtonVisible) {
         this.euphoriaPatcher$debugLog("User has dismissed EP support button - not adding button");
      } else {
         this.euphoriaPatcher$debugLog("User has not dismissed EP support button");
         userAllowsSupportButton = true;
      }

      boolean shouldShowSupportButton = shaderDetector.noDevVersionsInstalled() && userAllowsSupportButton;
      boolean secondCondition = shouldShowSupportButton || isUpdateAvailable;
      return shaderDetector.isEuphoriaPatchesShader(currentShaderPackPath) && secondCondition;
   }

   @Unique
   private boolean euphoriaPatcher$isShaderOptionsScreenOpen() {
      try {
         Object screen = ReflectionUtils.getFieldValue(this, "screen");
         if (screen == null) {
            return false;
         } else {
            Object optionMenuOpen = ReflectionUtils.getFieldValue(screen, "optionMenuOpen");
            if (!(optionMenuOpen instanceof Boolean)) {
               this.euphoriaPatcher$debugLog("Could not read optionMenuOpen from ShaderPackScreen");
               return false;
            } else {
               return (Boolean)optionMenuOpen;
            }
         }
      } catch (Exception e) {
         this.euphoriaPatcher$debugLog("Error checking if shader options screen is open: " + e.getMessage());
         return false;
      }
   }

   @Unique
   private boolean euphoriaPatcher$isShiftDown() {
      try {
         Minecraft minecraft = Minecraft.getInstance();

         try {
            Method method = Minecraft.class.getMethod("hasShiftDown");
            return (Boolean)method.invoke(minecraft);
         } catch (Exception e) {
            Method method = Screen.class.getMethod("hasShiftDown");
            return (Boolean)method.invoke(null);
         }
      } catch (Exception e) {
         this.euphoriaPatcher$debugLog("Error detecting shift key: " + e.getMessage());
         return false;
      }
   }

   @Unique
   private void euphoriaPatcher$recolorEPButtonWhileShift() {
      try {
         Object utilityButtons = ReflectionUtils.getFieldValue(this, "utilityButtons");
         Object resetButton = ReflectionUtils.getFieldValue(this, "resetButton");
         if (utilityButtons == null) {
            return;
         }

         EuphoriaPatcher instance = EuphoriaPatcher.getInstance();
         ShaderDetector shaderDetector = instance.getShaderDetector();
         Path currentShaderPackPath = ShaderLoader.getCurrentShaderpackPath();
         boolean isUpdateAvailable = this.euphoriaPatcher$isUpdateAvailable(shaderDetector, currentShaderPackPath);
         boolean shiftDown = euphoriaPatcher$hasShownExtendedTooltip && this.euphoriaPatcher$isShiftDown();
         MutableComponent buttonText;
         if (isUpdateAvailable) {
            buttonText = Component.translatable("euphoria_patcher.button.update").withStyle(ChatFormatting.GREEN);
         } else if (shiftDown) {
            buttonText = Component.translatable("euphoria_patcher.button.support").withStyle(ChatFormatting.RED);
         } else {
            buttonText = Component.translatable("euphoria_patcher.button.support").withStyle(ChatFormatting.LIGHT_PURPLE);
         }

         Object children = utilityButtons.getClass().getMethod("children").invoke(utilityButtons);
         Iterable<?> childrenIterable = (Iterable<?>)children;
         Class<?> textButtonElementClass = Class.forName("net.irisshaders.iris.gui.element.IrisElementRow$TextButtonElement");

         for (Object child : childrenIterable) {
            if (textButtonElementClass.isInstance(child) && child != resetButton) {
               Field textField = child.getClass().getField("text");
               textField.setAccessible(true);
               textField.set(child, buttonText);
               break;
            }
         }
      } catch (Exception e) {
         this.euphoriaPatcher$debugLog("Error recoloring EP button: " + e.getMessage());
      }
   }

   @Unique
   private void euphoriaPatcher$addEPIrisButton(String buttonTextKey, int buttonColor) {
      try {
         Object utilityButtons = ReflectionUtils.getFieldValue(this, "utilityButtons");
         Object screen = ReflectionUtils.getFieldValue(this, "screen");
         if (utilityButtons == null) {
            this.euphoriaPatcher$debugLog("utilityButtons field not found");
            return;
         }
         MutableComponent buttonText = Component.translatable(buttonTextKey).withStyle(switch (buttonColor) {
            case 1 -> ChatFormatting.RED;
            case 2 -> ChatFormatting.GREEN;
            case 3 -> ChatFormatting.BLUE;
            default -> ChatFormatting.LIGHT_PURPLE;
         });
         Minecraft minecraft = Minecraft.getInstance();
         Object supportEPButton = this.euphoriaPatcher$createIrisButton(buttonText, () -> this.euphoriaPatcher$handleSupportEPButtonClick(minecraft, screen));
         int width = Math.max(42, minecraft.font.width(buttonText) + 8);
         this.euphoriaPatcher$addButtonToRow(utilityButtons, supportEPButton, width);
         this.euphoriaPatcher$debugLog("Successfully added Iris EP button");
      } catch (Exception e) {
         this.euphoriaPatcher$debugLog("Error in addEPIrisButton: " + e.getMessage());
         this.euphoriaPatcher$debugLog(EuphoriaLogger.getStackTrace(e));
      }
   }

   @Unique
   private Object euphoriaPatcher$createIrisButton(Object buttonText, Runnable action) throws Exception {
      Class<?> textButtonElementClass = Class.forName("net.irisshaders.iris.gui.element.IrisElementRow$TextButtonElement");

      for (Constructor<?> ctor : textButtonElementClass.getConstructors()) {
         Class<?>[] paramTypes = ctor.getParameterTypes();
         if (paramTypes.length == 2) {
            Class<?> actionClass = paramTypes[1];
            Object actionProxy = Proxy.newProxyInstance(actionClass.getClassLoader(), new Class[]{actionClass}, (proxy, method, args) -> {
               action.run();
               return true;
            });
            return ctor.newInstance(buttonText, actionProxy);
         }
      }

      throw new Exception("Could not find TextButtonElement constructor");
   }

   @Unique
   private void euphoriaPatcher$addButtonToRow(Object utilityButtons, Object button, int width) throws Exception {
      for (Method method : utilityButtons.getClass().getMethods()) {
         if (method.getName().equals("add") && method.getParameterCount() == 2) {
            Class<?>[] paramTypes = method.getParameterTypes();
            if (paramTypes[1] == int.class || paramTypes[1] == Integer.class) {
               method.invoke(utilityButtons, button, width);
               return;
            }
         }
      }

      throw new Exception("Could not find add method on utilityButtons");
   }

   @Unique
   private void euphoriaPatcher$handleSupportEPButtonClick(Minecraft minecraft, Object screen) {
      try {
         this.euphoriaPatcher$playButtonClickSound();
         if (euphoriaPatcher$hasShownExtendedTooltip && this.euphoriaPatcher$isShiftDown()) {
            this.euphoriaPatcher$debugLog("Pressed Shift while clicking EP button - removing button");
            UserPersistentData.save(UserPersistentData.SaveData.of(UserPersistentData.DataField.SUPPORT_EP_BUTTON, false));
            this.euphoriaPatcher$refreshOptionListAfterDismiss();
            return;
         }

         Class<?> confirmLinkScreenClass = Class.forName("net.minecraft.client.gui.screens.ConfirmLinkScreen");
         Constructor<?> constructor = null;
         Class<?> consumerClass = null;
         boolean useUri = false;

         for (Constructor<?> ctor : confirmLinkScreenClass.getConstructors()) {
            Class<?>[] paramTypes = ctor.getParameterTypes();
            if (paramTypes.length == 3 && paramTypes[2] == boolean.class) {
               if (paramTypes[1] == String.class) {
                  constructor = ctor;
                  consumerClass = paramTypes[0];
                  useUri = false;
                  break;
               }

               if (paramTypes[1] == URI.class) {
                  constructor = ctor;
                  consumerClass = paramTypes[0];
                  useUri = true;
                  break;
               }
            }
         }

         if (constructor == null || consumerClass == null) {
            this.euphoriaPatcher$debugLog("Could not find ConfirmLinkScreen constructor");
            return;
         }

         Object booleanConsumer = Proxy.newProxyInstance(consumerClass.getClassLoader(), new Class[]{consumerClass}, (proxy, method, args) -> {
            if (args != null && args.length > 0 && args[0] instanceof Boolean) {
               boolean confirmed = (Boolean)args[0];
               if (confirmed) {
                  this.euphoriaPatcher$openUrl();
               }

               try {
                  this.euphoriaPatcher$setScreen(minecraft, screen);
               } catch (Exception e) {
                  this.euphoriaPatcher$debugLog("Error returning to previous screen: " + ex.getMessage());
               }
            }

            return null;
         });
         Object urlArg = useUri ? URI.create(euphoriaPatcher$EuphoriaURL) : euphoriaPatcher$EuphoriaURL;
         Object confirmScreen = constructor.newInstance(booleanConsumer, urlArg, true);
         this.euphoriaPatcher$setScreen(minecraft, confirmScreen);
      } catch (Exception e) {
         this.euphoriaPatcher$debugLog("Error handling button click: " + e.getMessage());
         this.euphoriaPatcher$debugLog(EuphoriaLogger.getStackTrace(e));
      }
   }

   @Unique
   private void euphoriaPatcher$setScreen(Object minecraft, Object screen) throws Exception {
      Class<?> screenClass = Screen.class;

      try {
         Object gui = minecraft.getClass().getField("gui").get(minecraft);
         gui.getClass().getMethod("setScreen", screenClass).invoke(gui, screen);
         this.euphoriaPatcher$debugLog("setScreen succeeded via minecraft.gui.setScreen");
      } catch (NoSuchFieldException | NoSuchMethodException var6) {
         try {
            minecraft.getClass().getMethod("setScreen", screenClass).invoke(minecraft, screen);
            this.euphoriaPatcher$debugLog("setScreen succeeded via minecraft.setScreen");
         } catch (NoSuchMethodException var5) {
            throw new Exception("Could not find a working setScreen method on Minecraft or Minecraft.gui");
         }
      }
   }

   @Unique
   private void euphoriaPatcher$playButtonClickSound() {
      try {
         Class<?> guiUtilClass = Class.forName("net.irisshaders.iris.gui.GuiUtil");
         guiUtilClass.getMethod("playButtonClickSound").invoke(null);
      } catch (Exception var2) {
      }
   }

   @Unique
   private void euphoriaPatcher$openUrl() {
      try {
         try {
            Class<?> blaze3dClass = Class.forName("com.mojang.blaze3d.Blaze3D");
            blaze3dClass.getMethod("openUri", URI.class).invoke(null, URI.create(euphoriaPatcher$EuphoriaURL));
            this.euphoriaPatcher$debugLog("Successfully opened URL");
            return;
         } catch (ClassNotFoundException | NoSuchMethodException var4) {
            Class<?> utilClass;
            try {
               utilClass = Class.forName("net.minecraft.Util");
            } catch (ClassNotFoundException ex) {
               utilClass = Class.forName("net.minecraft.util.Util");
            }

            Object platform = utilClass.getMethod("getPlatform").invoke(null);
            platform.getClass().getMethod("openUri", String.class).invoke(platform, euphoriaPatcher$EuphoriaURL);
            this.euphoriaPatcher$debugLog("Successfully opened URL");
         }
      } catch (Exception e) {
         this.euphoriaPatcher$debugLog("Failed to open URL: " + e.getMessage());
      }
   }

   @Unique
   private void euphoriaPatcher$refreshOptionListAfterDismiss() {
      Object optionList = this.euphoriaPatcher$resolveOptionListFromScreen();
      if (optionList == null) {
         this.euphoriaPatcher$debugLog("Could not resolve ShaderPackOptionList from header entry");
      } else {
         boolean rebuilt = this.euphoriaPatcher$invokeIfPresent(optionList, "rebuild");
         boolean refreshed = this.euphoriaPatcher$invokeIfPresent(optionList, "refresh");
         if (!rebuilt && !refreshed) {
            this.euphoriaPatcher$debugLog("No rebuild/refresh method found on ShaderPackOptionList");
         }
      }
   }

   @Unique
   private Object euphoriaPatcher$resolveOptionListFromScreen() {
      try {
         Object screen = ReflectionUtils.getFieldValue(this, "screen");
         if (screen == null) {
            return null;
         }

         Class<?> optionListClass = Class.forName("net.irisshaders.iris.gui.element.ShaderPackOptionList");
         return this.euphoriaPatcher$findFieldValueByType(screen, optionListClass);
      } catch (Exception e) {
         this.euphoriaPatcher$debugLog("Error resolving ShaderPackOptionList from screen: " + e.getMessage());
         return null;
      }
   }

   @Unique
   private Object euphoriaPatcher$findFieldValueByType(Object owner, Class<?> targetType) {
      for (Class<?> clazz = owner.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
         for (Field field : clazz.getDeclaredFields()) {
            try {
               field.setAccessible(true);
               Object value = field.get(owner);
               if (value != null && targetType.isInstance(value)) {
                  return value;
               }
            } catch (Exception var9) {
            }
         }
      }

      return null;
   }

   @Unique
   private boolean euphoriaPatcher$invokeIfPresent(Object target, String methodName) {
      try {
         target.getClass().getMethod(methodName).invoke(target);
         return true;
      } catch (NoSuchMethodException ignored) {
         return false;
      } catch (Exception e) {
         this.euphoriaPatcher$debugLog("Failed to invoke " + methodName + " on ShaderPackOptionList: " + e.getMessage());
         return false;
      }
   }

   @Unique
   private void euphoriaPatcher$renderTooltip(Object guiGraphics, Object utilityButtons, Object resetButton) throws Exception {
      Minecraft minecraft = Minecraft.getInstance();
      Object children = utilityButtons.getClass().getMethod("children").invoke(utilityButtons);
      Iterable<?> childrenIterable = (Iterable<?>)children;
      Class<?> textButtonElementClass = Class.forName("net.irisshaders.iris.gui.element.IrisElementRow$TextButtonElement");

      for (Object child : childrenIterable) {
         if (textButtonElementClass.isInstance(child) && child != resetButton) {
            boolean isHovered = (Boolean)child.getClass().getMethod("isHovered").invoke(child);
            boolean isFocused = false;
            if (child instanceof Renderable) {
               try {
                  isFocused = (Boolean)child.getClass().getMethod("isFocused").invoke(child);
               } catch (Exception var34) {
               }
            }

            if (!isHovered && !isFocused) {
               this.euphoriaPatcher$isCurrentlyHovering = false;
               break;
            }

            if (!euphoriaPatcher$hasShownExtendedTooltip) {
               long currentTime = System.currentTimeMillis();
               if (!this.euphoriaPatcher$isCurrentlyHovering) {
                  this.euphoriaPatcher$buttonHoverStartTime = currentTime;
                  this.euphoriaPatcher$isCurrentlyHovering = true;
               }

               long hoverDuration = currentTime - this.euphoriaPatcher$buttonHoverStartTime;
               if (hoverDuration >= 1715L) {
                  euphoriaPatcher$hasShownExtendedTooltip = true;
               }
            }

            boolean shiftDown = euphoriaPatcher$hasShownExtendedTooltip && this.euphoriaPatcher$isShiftDown();
            EuphoriaPatcher instance = EuphoriaPatcher.getInstance();
            ShaderDetector shaderDetector = instance.getShaderDetector();
            Path currentShaderPackPath = ShaderLoader.getCurrentShaderpackPath();
            boolean isUpdateAvailable = this.euphoriaPatcher$isUpdateAvailable(shaderDetector, currentShaderPackPath);
            boolean appendRemoveHint = false;
            String tooltipKey;
            ChatFormatting colorFormatting;
            if (isUpdateAvailable) {
               tooltipKey = "euphoria_patcher.tooltip.update";
               colorFormatting = ChatFormatting.GREEN;
            } else if (shiftDown) {
               tooltipKey = "euphoria_patcher.tooltip.remove";
               colorFormatting = ChatFormatting.RED;
            } else {
               tooltipKey = "euphoria_patcher.tooltip.support";
               appendRemoveHint = euphoriaPatcher$hasShownExtendedTooltip;
               colorFormatting = ChatFormatting.LIGHT_PURPLE;
            }

            MutableComponent tooltipText = Component.translatable(tooltipKey).withStyle(colorFormatting);
            if (appendRemoveHint) {
               tooltipText.append(Component.literal(" "));
               tooltipText.append(Component.translatable("euphoria_patcher.tooltip.remove.hint").withStyle(colorFormatting));
            }

            Object rect = child.getClass().getMethod("getRectangle").invoke(child);
            int rightBound = (Integer)rect.getClass().getMethod("getBoundInDirection", ScreenDirection.class).invoke(rect, ScreenDirection.RIGHT);
            Object position = rect.getClass().getMethod("position").invoke(rect);
            int yPos = (Integer)position.getClass().getMethod("y").invoke(position);
            if (tooltipText == null) {
               return;
            }

            int textWidth = minecraft.font.width(tooltipText);
            int tooltipX = rightBound - (textWidth + 10);
            int tooltipY = yPos - 16;
            int finalTooltipX = tooltipX;
            int finalTooltipY = tooltipY;
            Class<?> shaderPackScreenClass = Class.forName("net.irisshaders.iris.gui.screen.ShaderPackScreen");
            Object renderQueue = shaderPackScreenClass.getField("TOP_LAYER_RENDER_QUEUE").get(null);
            Class<?> guiUtilClass = Class.forName("net.irisshaders.iris.gui.GuiUtil");
            Runnable renderTask = () -> {
               try {
                  guiUtilClass.getMethod("drawTextPanel", minecraft.font.getClass(), guiGraphics.getClass(), Component.class, int.class, int.class)
                     .invoke(null, minecraft.font, guiGraphics, tooltipText, finalTooltipX, finalTooltipY);
               } catch (Exception e) {
                  this.euphoriaPatcher$debugLog("Error in render task: " + e.getMessage());
               }
            };
            renderQueue.getClass().getMethod("add", Object.class).invoke(renderQueue, renderTask);
            break;
         }
      }
   }

   @Unique
   private boolean euphoriaPatcher$isUpdateAvailable(ShaderDetector shaderDetector, Path currentShaderPackPath) {
      return UpdateChecker.shouldUserUpdate()
         && VersionComparator.isNewerVersion(UpdateChecker.getNewModVersion(), shaderDetector.readVersionFromPackJson(currentShaderPackPath));
   }

   @Unique
   private void euphoriaPatcher$debugLog(String message) {
      EuphoriaLogger.debugLog("[IrisHeaderEntryMixin] " + message);
   }
}

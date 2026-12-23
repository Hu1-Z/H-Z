package fi.dy.masa.malilib.gui;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.gui.ButtonPressDirtyListenerSimple;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.gui.button.ConfigButtonKeybind;
import fi.dy.masa.malilib.gui.interfaces.IConfigInfoProvider;
import fi.dy.masa.malilib.gui.interfaces.IDialogHandler;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetDropDownList;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.data.ModInfo;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.screens.Screen;

public abstract class GuiConfigsBase
   extends GuiListBase<GuiConfigsBase.ConfigOptionWrapper, WidgetConfigOption, WidgetListConfigOptions>
   implements IKeybindConfigGui {
   protected WidgetDropDownList<ModInfo> modSwitchWidget;
   protected final List<Runnable> hotkeyChangeListeners = new ArrayList<>();
   protected final ButtonPressDirtyListenerSimple dirtyListener = new ButtonPressDirtyListenerSimple();
   protected final String modId;
   protected ConfigButtonKeybind activeKeybindButton;
   protected int configWidth = 204;
   @Nullable
   protected IConfigInfoProvider hoverInfoProvider;
   @Nullable
   protected IDialogHandler dialogHandler;

   public GuiConfigsBase(int listX, int listY, String modId, @Nullable Screen parent, String titleKey, Object... args) {
      super(listX, listY);
      this.modId = modId;
      this.title = StringUtils.translate(titleKey, args);
   }

   @Override
   public void initGui() {
      super.initGui();
      this.buildConfigSwitcher();
   }

   protected void buildConfigSwitcher() {
      final ModInfo thisMod = Registry.CONFIG_SCREEN.getModInfoFromConfigScreen((Class<? extends GuiBase>)this.getClass());
      if (thisMod == null) {
         try {
            MaLiLib.debugLog("GuiConfigsBase#initGui(): Attempting to register [{}] ...", this.getModId());
            Registry.CONFIG_SCREEN.registerConfigScreenFactory(new ModInfo(this.getModId(), StringUtils.splitCamelCase(this.getModId()), () -> this));
         } catch (Exception ignored) {
            MaLiLib.LOGGER.warn("GuiConfigsBase#initGui(): Failed to automatically register [{}]", this.getModId());
            return;
         }
      }

      if (thisMod != null && MaLiLibConfigs.Generic.ENABLE_CONFIG_SWITCHER.getBooleanValue()) {
         this.modSwitchWidget = new WidgetDropDownList<ModInfo>(
            GuiUtils.getScaledWindowWidth() - 155, 6, 130, 18, 200, 10, Registry.CONFIG_SCREEN.getAllModsWithConfigScreens()
         ) {
            {
               this.selectedEntry = thisMod;
            }

            @Override
            protected void setSelectedEntry(int index) {
               super.setSelectedEntry(index);
               if (this.selectedEntry != null && this.selectedEntry.getConfigScreenSupplier() != null) {
                  GuiConfigsBase.this.minecraft.setScreen(this.selectedEntry.getConfigScreenSupplier().get());
               }
            }

            protected String getDisplayString(ModInfo entry) {
               return entry.getModName();
            }
         };
         this.addWidget(this.modSwitchWidget);
      }
   }

   @Override
   protected int getBrowserWidth() {
      return this.width - 20;
   }

   @Override
   protected int getBrowserHeight() {
      return this.height - 80;
   }

   protected boolean useKeybindSearch() {
      return false;
   }

   protected int getConfigWidth() {
      return this.configWidth;
   }

   public GuiConfigsBase setConfigWidth(int configWidth) {
      this.configWidth = configWidth;
      return this;
   }

   public GuiConfigsBase setHoverInfoProvider(IConfigInfoProvider provider) {
      this.hoverInfoProvider = provider;
      return this;
   }

   @Nullable
   @Override
   public IDialogHandler getDialogHandler() {
      return this.dialogHandler;
   }

   public void setDialogHandler(@Nullable IDialogHandler handler) {
      this.dialogHandler = handler;
   }

   @Override
   public String getModId() {
      return this.modId;
   }

   @Nullable
   @Override
   public IConfigInfoProvider getHoverInfoProvider() {
      return this.hoverInfoProvider;
   }

   protected WidgetListConfigOptions createListWidget(int listX, int listY) {
      return new WidgetListConfigOptions(
         listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this.getConfigWidth(), 0.0F, this.useKeybindSearch(), this
      );
   }

   @Override
   public void removed() {
      if (this.getListWidget().wereConfigsModified()) {
         this.getListWidget().applyPendingModifications();
         this.onSettingsChanged();
         this.getListWidget().clearConfigsModifiedFlag();
      }
   }

   protected void onSettingsChanged() {
      ConfigManager.getInstance().onConfigsChanged(this.modId);
      if (this.hotkeyChangeListeners.size() > 0) {
         InputEventHandler.getKeybindManager().updateUsedKeys();
      }
   }

   @Override
   public boolean onKeyTyped(int keyCode, int scanCode, int modifiers) {
      if (this.activeKeybindButton != null) {
         this.activeKeybindButton.onKeyPressed(keyCode);
         return true;
      } else if (this.getListWidget().onKeyTyped(keyCode, scanCode, modifiers)) {
         return true;
      } else if (keyCode == 256 && this.getParent() != GuiUtils.getCurrentScreen()) {
         this.closeGui(true);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean onCharTyped(char charIn, int modifiers) {
      if (this.activeKeybindButton != null) {
         return true;
      } else {
         return this.getListWidget().onCharTyped(charIn, modifiers) ? true : super.onCharTyped(charIn, modifiers);
      }
   }

   @Override
   public boolean onMouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (super.onMouseClicked(mouseX, mouseY, mouseButton)) {
         return true;
      } else if (this.activeKeybindButton != null) {
         this.activeKeybindButton.onClearSelection();
         this.setActiveKeybindButton(null);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void clearOptions() {
      this.setActiveKeybindButton(null);
      this.hotkeyChangeListeners.clear();
   }

   @Override
   public void addKeybindChangeListener(Runnable listener) {
      this.hotkeyChangeListeners.add(listener);
   }

   @Override
   public ButtonPressDirtyListenerSimple getButtonPressListener() {
      return this.dirtyListener;
   }

   @Override
   public void setActiveKeybindButton(@Nullable ConfigButtonKeybind button) {
      if (this.activeKeybindButton != null) {
         this.activeKeybindButton.onClearSelection();
         this.updateKeybindButtons();
      }

      this.activeKeybindButton = button;
      if (this.activeKeybindButton != null) {
         this.activeKeybindButton.onSelected();
      }
   }

   protected void updateKeybindButtons() {
      for (Runnable listener : this.hotkeyChangeListeners) {
         listener.run();
      }
   }

   public static class ConfigOptionWrapper {
      private final GuiConfigsBase.ConfigOptionWrapper.Type type;
      @Nullable
      private final IConfigBase config;
      @Nullable
      private final String label;

      public ConfigOptionWrapper(IConfigBase config) {
         this.type = GuiConfigsBase.ConfigOptionWrapper.Type.CONFIG;
         this.config = config;
         this.label = null;
      }

      public ConfigOptionWrapper(String label) {
         this.type = GuiConfigsBase.ConfigOptionWrapper.Type.LABEL;
         this.config = null;
         this.label = label;
      }

      public GuiConfigsBase.ConfigOptionWrapper.Type getType() {
         return this.type;
      }

      @Nullable
      public IConfigBase getConfig() {
         return this.config;
      }

      @Nullable
      public String getLabel() {
         return this.label;
      }

      public static List<GuiConfigsBase.ConfigOptionWrapper> createFor(Collection<? extends IConfigBase> configs) {
         Builder<GuiConfigsBase.ConfigOptionWrapper> builder = ImmutableList.builder();

         for (IConfigBase config : configs) {
            builder.add(new GuiConfigsBase.ConfigOptionWrapper(config));
         }

         return builder.build();
      }

      public enum Type {
         CONFIG,
         LABEL;
      }
   }
}

package io.github.satxm.mcwifipnp.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.satxm.mcwifipnp.Config;
import io.github.satxm.mcwifipnp.MCWiFiPnPUnit;
import io.github.satxm.mcwifipnp.OnlineMode;
import io.github.satxm.mcwifipnp.commands.IpCommand;
import io.github.satxm.mcwifipnp.network.UPnPModule;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ShareToLanScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.commands.PublishCommand;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.util.HttpUtil;
import net.minecraft.world.level.GameType;

public class ShareToLanScreenNew extends Screen {
   private final Config cfg;
   private final Screen lastScreen;
   private final boolean serverPublished;
   private final TabManager tabManager = new TabManager(x$0 -> {
      AbstractWidget var10000 = (AbstractWidget)this.addRenderableWidget(x$0);
   }, x$0 -> this.removeWidget(x$0));
   @Nullable
   private TabNavigationBar tabNavigationBar;
   public final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   protected Button confirmButton;
   protected Checkbox removePlayerReportingButtonBox;
   @Nullable
   protected Button backToVanillaScreenButton;
   private boolean oldUPnPEnabled;
   private boolean oldCopyIP;
   private String oldMotd;

   public ShareToLanScreenNew(Screen screen, boolean serverPublished) {
      super(Component.translatable("lanServer.title"));
      this.lastScreen = screen;
      this.serverPublished = serverPublished;
      IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
      this.cfg = Config.read(server);
      if (serverPublished) {
         this.cfg.readFromRunningServer(server);
      } else if (this.cfg.usingDefaults) {
         this.cfg.readFromRunningServer(server);
         this.cfg.port = HttpUtil.getAvailablePort();
         this.cfg.allowHostCheat = server.getWorldData().isAllowCommands();
      }

      this.oldMotd = this.cfg.motd;
      this.oldUPnPEnabled = this.cfg.useUPnP;
      this.oldCopyIP = this.cfg.getPublicIP;
   }

   protected void onConfirmClicked() {
      IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
      this.cfg.save();
      if (this.serverPublished) {
         if (!this.oldMotd.equals(this.cfg.motd) || this.cfg.useUPnP ^ this.oldUPnPEnabled) {
            UPnPModule.stop(server);
            UPnPModule.startIfEnabled(server, this.cfg);
         }

         if (this.cfg.getPublicIP && this.cfg.getPublicIP ^ this.oldCopyIP) {
            new Thread(() -> this.minecraft.gui.getChat().addMessage(IpCommand.getBrief(server)), "MCWiFiPnP").start();
         }
      } else {
         MutableComponent component = server.publishServer(this.cfg.gameType, this.cfg.allowHostCheat, this.cfg.port)
            ? PublishCommand.getSuccessMessage(this.cfg.port)
            : Component.translatable("commands.publish.failed");
         this.minecraft.gui.getChat().addMessage(component);
         PlayerList playerList = server.getPlayerList();
         if (this.cfg.allowHostCheat) {
            playerList.getOps()
               .add(new ServerOpListEntry(server.getSingleplayerProfile(), 4, playerList.canBypassPlayerLimit(server.getSingleplayerProfile())));
         } else {
            playerList.getOps().remove(server.getSingleplayerProfile());
         }

         UPnPModule.startIfEnabled(server, this.cfg);
         if (this.cfg.getPublicIP) {
            new Thread(() -> this.minecraft.gui.getChat().addMessage(IpCommand.getBrief(server)), "MCWiFiPnP").start();
         }
      }

      this.cfg.applyTo(server);
      this.minecraft.updateTitle();
      this.minecraft.setScreen((Screen)null);
      if (MCWiFiPnPUnit.convertOldUsers(this.minecraft.getSingleplayerServer())) {
         this.minecraft.getSingleplayerServer().getProfileCache().save();
      }
   }

   protected void init() {
      this.tabNavigationBar = TabNavigationBar.builder(this.tabManager, this.width)
         .addTabs(new Tab[]{new ShareToLanScreenNew.DefaultTab1(), new ShareToLanScreenNew.DefaultTab2(), new ShareToLanScreenNew.DefaultTab3()})
         .build();
      this.addRenderableWidget(this.tabNavigationBar);
      LinearLayout footer = (LinearLayout)this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      this.confirmButton = Button.builder(
            (Component)(this.serverPublished ? CommonComponents.GUI_DONE : Component.translatable("lanServer.start")), button -> this.onConfirmClicked()
         )
         .width(150)
         .build();
      footer.addChild(this.confirmButton);
      footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).build());
      this.layout.visitWidgets(x$0 -> {
         AbstractWidget var10000 = (AbstractWidget)this.addRenderableWidget(x$0);
      });
      this.tabNavigationBar.selectTab(0, false);
      this.repositionElements();
   }

   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   protected void repositionElements() {
      if (this.tabNavigationBar != null) {
         this.tabNavigationBar.setWidth(this.width);
         this.tabNavigationBar.arrangeElements();
         int i = this.tabNavigationBar.getRectangle().bottom();
         ScreenRectangle screenrectangle = new ScreenRectangle(0, i, this.width, this.height - this.layout.getFooterHeight() - i);
         this.tabManager.setTabArea(screenrectangle);
         this.layout.setHeaderHeight(i);
         this.layout.arrangeElements();
      }
   }

   public void render(GuiGraphics guiGraphics, int i, int j, float f) {
      super.render(guiGraphics, i, j, f);
      RenderSystem.enableBlend();
      guiGraphics.blit(Screen.FOOTER_SEPARATOR, 0, this.height - this.layout.getFooterHeight() - 2, 0.0F, 0.0F, this.width, 2, 32, 2);
      RenderSystem.disableBlend();
   }

   private class DefaultTab1 extends GridLayoutTab {
      public DefaultTab1() {
         super(Component.translatable("mcwifipnp.gui.lanServerOptions"));
         RowHelper tabContents = this.layout.columnSpacing(8).rowSpacing(4).createRowHelper(4);
         EditBox portField;
         if (ShareToLanScreenNew.this.serverPublished) {
            portField = new EditBox(ShareToLanScreenNew.this.font, 0, 0, 70, 20, Component.translatable("lanServer.port"));
            portField.setEditable(false);
            portField.setValue(Integer.toString(ShareToLanScreenNew.this.cfg.port));
         } else {
            portField = EditBoxEx.numerical(ShareToLanScreenNew.this.font, 0, 0, 70, 20, Component.translatable("lanServer.port"))
               .defaults(ShareToLanScreenNew.this.cfg.port, 7368816, Tooltip.create(Component.translatable("mcwifipnp.gui.port.info")))
               .invalid(16733525, Tooltip.create(Component.translatable("mcwifipnp.gui.port.invalid")))
               .validator(
                  port -> {
                     if (port < 1024 || port > 65535) {
                        throw new NumberFormatException("Port out of range:" + port);
                     } else {
                        return !HttpUtil.isPortAvailable(port)
                           ? new EditBoxEx.ValidatorResult(16777045, Tooltip.create(Component.translatable("mcwifipnp.gui.port.unavailable")), false, true)
                           : null;
                     }
                  }
               )
               .responder((newState, newPort) -> {
                  ShareToLanScreenNew.this.confirmButton.active = newState.valid();
                  if (newState.updateBackendValue()) {
                     ShareToLanScreenNew.this.cfg.port = newPort;
                  }
               });
            portField.setMaxLength(5);
         }

         tabContents.addChild(
            new StringWidget(portField.getMessage(), ShareToLanScreenNew.this.font), 1, this.layout.newCellSettings().alignHorizontallyLeft().paddingTop(6)
         );
         tabContents.addChild(portField, 1, this.layout.newCellSettings().alignHorizontallyRight());
         EditBoxEx<Integer> maxPlayersField = EditBoxEx.numerical(ShareToLanScreenNew.this.font, 0, 0, 70, 20, Component.translatable("mcwifipnp.gui.players"))
            .bistate(
               ShareToLanScreenNew.this.cfg.maxPlayers, Tooltip.create(Component.translatable("mcwifipnp.gui.players.info")), maxPlayers -> maxPlayers > 0
            )
            .responder((newState, maxPlayers) -> {
               ShareToLanScreenNew.this.confirmButton.active = newState.valid();
               if (newState.updateBackendValue()) {
                  ShareToLanScreenNew.this.cfg.maxPlayers = maxPlayers;
               }
            });
         tabContents.addChild(
            new StringWidget(maxPlayersField.getMessage(), ShareToLanScreenNew.this.font),
            1,
            this.layout.newCellSettings().alignHorizontallyLeft().paddingTop(6)
         );
         tabContents.addChild(maxPlayersField, 1, this.layout.newCellSettings().alignHorizontallyRight());
         tabContents.addChild(
            CommonLayouts.labeledElement(
               ShareToLanScreenNew.this.font,
               EditBoxEx.text(ShareToLanScreenNew.this.font, 0, 0, 308, 20, Component.translatable("mcwifipnp.gui.motd"))
                  .bistate(ShareToLanScreenNew.this.cfg.motd, Tooltip.create(Component.translatable("mcwifipnp.gui.motd.info")), newMotd -> true)
                  .responder((newState, newMotd) -> {
                     ShareToLanScreenNew.this.confirmButton.active = newState.valid();
                     if (newState.updateBackendValue()) {
                        ShareToLanScreenNew.this.cfg.motd = newMotd;
                     }
                  })
                  .maxLength(32),
               Component.translatable("mcwifipnp.gui.motd")
            ),
            4
         );
         if (!ShareToLanScreenNew.this.serverPublished) {
            tabContents.addChild(
               CycleButton.onOffBuilder(ShareToLanScreenNew.this.cfg.allowHostCheat)
                  .create(
                     Component.translatable("selectWorld.allowCommands"),
                     (cycleButton, allowHostCheat) -> ShareToLanScreenNew.this.cfg.allowHostCheat = allowHostCheat
                  ),
               2
            );
         }

         tabContents.addChild(
            CycleButton.onOffBuilder(ShareToLanScreenNew.this.cfg.enforceWhitelist)
               .withTooltip(state -> Tooltip.create(Component.translatable("mcwifipnp.gui.Whitelist.info")))
               .create(
                  Component.translatable("mcwifipnp.gui.Whitelist"),
                  (cycleButton, enforceWhitelist) -> ShareToLanScreenNew.this.cfg.enforceWhitelist = enforceWhitelist
               ),
            2
         );
         tabContents.addChild(
            CycleButton.builder(OnlineMode::getDisplayName)
               .withValues(OnlineMode.values())
               .withInitialValue(OnlineMode.of(ShareToLanScreenNew.this.cfg.onlineMode, ShareToLanScreenNew.this.cfg.enableUUIDFixer))
               .withTooltip(OnlineMode -> Tooltip.create(OnlineMode.gettoolTip()))
               .create(Component.translatable("mcwifipnp.gui.OnlineMode"), (cycleButton, onlineMode) -> {
                  ShareToLanScreenNew.this.cfg.onlineMode = onlineMode.onlineMode;
                  ShareToLanScreenNew.this.cfg.enableUUIDFixer = onlineMode.fixUUID;
               }),
            2
         );
         tabContents.addChild(
            CycleButton.onOffBuilder(ShareToLanScreenNew.this.cfg.enablePvP)
               .withTooltip(state -> Tooltip.create(Component.translatable("mcwifipnp.gui.PvP.info")))
               .create(Component.translatable("mcwifipnp.gui.PvP"), (cycleButton, PvP) -> ShareToLanScreenNew.this.cfg.enablePvP = PvP),
            2
         );
      }
   }

   private class DefaultTab2 extends GridLayoutTab {
      public DefaultTab2() {
         super(Component.translatable("lanServer.otherPlayers"));
         RowHelper tabContents = this.layout.columnSpacing(8).rowSpacing(4).createRowHelper(4);
         tabContents.addChild(
            CycleButton.builder(GameType::getShortDisplayName)
               .withValues(GameType.values())
               .withInitialValue(ShareToLanScreenNew.this.cfg.gameType)
               .create(Component.translatable("selectWorld.gameMode"), (cycleButton, gameType) -> ShareToLanScreenNew.this.cfg.gameType = gameType),
            2
         );
         tabContents.addChild(
            CycleButton.onOffBuilder(ShareToLanScreenNew.this.cfg.allowEveryoneCheat)
               .withTooltip(state -> Tooltip.create(Component.translatable("mcwifipnp.gui.AllPlayersCheats.info")))
               .create(
                  Component.translatable("mcwifipnp.gui.AllPlayersCheats"),
                  (cycleButton, allowEveryoneCheat) -> ShareToLanScreenNew.this.cfg.allowEveryoneCheat = allowEveryoneCheat
               ),
            2
         );
      }
   }

   private class DefaultTab3 extends GridLayoutTab {
      public DefaultTab3() {
         super(Component.translatable("mcwifipnp.gui.otherOptions"));
         RowHelper tabContents = this.layout.columnSpacing(8).rowSpacing(4).createRowHelper(4);
         tabContents.addChild(
            CycleButton.onOffBuilder(ShareToLanScreenNew.this.cfg.useUPnP)
               .withTooltip(state -> Tooltip.create(Component.translatable("mcwifipnp.gui.UseUPnP.info")))
               .create(Component.translatable("mcwifipnp.gui.UseUPnP"), (cycleButton, useUPnP) -> ShareToLanScreenNew.this.cfg.useUPnP = useUPnP),
            2
         );
         tabContents.addChild(
            CycleButton.onOffBuilder(ShareToLanScreenNew.this.cfg.getPublicIP)
               .withTooltip(state -> Tooltip.create(Component.translatable("mcwifipnp.gui.CopyIP.info")))
               .create(Component.translatable("mcwifipnp.gui.CopyIP"), (cycleButton, getPublicIP) -> ShareToLanScreenNew.this.cfg.getPublicIP = getPublicIP),
            2
         );
         tabContents.addChild(
            CycleButton.onOffBuilder(ShareToLanScreenNew.this.cfg.removePlayerReportingButton)
               .create(
                  Component.translatable("mcwifipnp.gui.removePlayerReportingButton"),
                  (cycleButton, removePlayerReportingButton) -> ShareToLanScreenNew.this.cfg.removePlayerReportingButton = removePlayerReportingButton
               ),
            2
         );
         if (!ShareToLanScreenNew.this.serverPublished) {
            tabContents.addChild(
               Button.builder(
                     Component.translatable("mcwifipnp.gui.backToVanillaScreen"),
                     button -> ShareToLanScreenNew.this.minecraft.setScreen(new ShareToLanScreen(ShareToLanScreenNew.this.lastScreen))
                  )
                  .build(),
               2
            );
         }
      }
   }
}

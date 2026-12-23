package com.moulberry.axiom.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.ContextMenuManager;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.HotbarManager;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.capabilities.Capability;
import com.moulberry.axiom.configuration.FlightDirection;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.displayentity.DisplayEntityHelper;
import com.moulberry.axiom.integration.ServerIntegration;
import com.moulberry.axiom.packets.SupportedProtocol;
import com.moulberry.axiom.render.ShaderManager;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.versioning.input_events.LegacyMouseButtonEvent;
import java.net.URI;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1109;
import net.minecraft.class_124;
import net.minecraft.class_1304;
import net.minecraft.class_1306;
import net.minecraft.class_156;
import net.minecraft.class_1656;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1934;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_357;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5244;
import net.minecraft.class_5481;
import net.minecraft.class_5676;
import net.minecraft.class_746;
import net.minecraft.class_5676.class_5677;

public class SwitchHotbarScreen extends class_437 {
   private static final class_2960 HOTBAR_OFFHAND_LEFT_SPRITE = class_2960.method_60654("hud/hotbar_offhand_left");
   private static final class_2960 HOTBAR_OFFHAND_RIGHT_SPRITE = class_2960.method_60654("hud/hotbar_offhand_right");
   private static final class_2960 HOTBAR_SWAPPER_LOCATION = class_2960.method_60654("axiom:gui/hotbar_swapper.png");
   private static final int GRABBED_FROM_OFFHAND = 1000;
   private int selectedHotbarIndex;
   private double accumulatedScroll = 0.0;
   private int grabbedFrom = -1;
   private class_1799 grabbedItemStack = class_1799.field_8037;
   private int clickedElementType = -1;
   private long clickedElementTime = -1L;
   private int clickedButton = -1;
   private int lastMouseX = 0;
   private int lastMouseY = 0;
   private long lastMouseMoveTime = -1L;
   private int hoveredCapability = -1;
   private boolean preventHover = false;
   private boolean optionsOpen = false;
   private class_4185 updateButton = null;
   private final List<class_339> mainWidgets = new ArrayList<>();
   private final List<class_339> optionsWidgets = new ArrayList<>();
   private class_339 selectedHotbarPageDownButton = null;

   public SwitchHotbarScreen() {
      super(class_2561.method_43470("Switch Toolbar"));
      this.selectedHotbarIndex = HotbarManager.getActiveHotbarIndex();
   }

   public boolean method_25401(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (this.accumulatedScroll != 0.0 && Math.signum(scrollY) != Math.signum(this.accumulatedScroll)) {
         this.accumulatedScroll = 0.0;
      }

      this.accumulatedScroll += scrollY;
      int i = (int)this.accumulatedScroll;
      if (i == 0) {
         return true;
      }

      if (AxiomClient.hasPermission(AxiomPermission.PLAYER_HOTBAR)) {
         this.selectedHotbarIndex = (int)(this.selectedHotbarIndex + Math.signum(i));
         if (this.selectedHotbarIndex < 0) {
            this.selectedHotbarIndex = 0;
         }
      }

      return true;
   }

   protected void method_25426() {
      super.method_25426();
      class_4185 survivalWidget = (class_4185)this.method_37063(
         class_4185.method_46430(class_2561.method_43471("selectWorld.gameMode.survival"), button -> ServerIntegration.changeGameMode(class_1934.field_9215))
            .method_46434(this.field_22789 / 2 - 91, this.field_22790 - 182 - 21, 60, 20)
            .method_46431()
      );
      if (!AxiomClient.hasPermission(AxiomPermission.PLAYER_GAMEMODE_SURVIVAL)) {
         survivalWidget.field_22763 = false;
      }

      class_4185 spectatorWidget = (class_4185)this.method_37063(
         class_4185.method_46430(class_2561.method_43471("selectWorld.gameMode.spectator"), button -> ServerIntegration.changeGameMode(class_1934.field_9219))
            .method_46434(this.field_22789 / 2 - 30, this.field_22790 - 182 - 21, 60, 20)
            .method_46431()
      );
      if (!AxiomClient.hasPermission(AxiomPermission.PLAYER_GAMEMODE_SPECTATOR)) {
         spectatorWidget.field_22763 = false;
      }

      class_4185 adventureWidget = (class_4185)this.method_37063(
         class_4185.method_46430(class_2561.method_43471("selectWorld.gameMode.adventure"), button -> ServerIntegration.changeGameMode(class_1934.field_9216))
            .method_46434(this.field_22789 / 2 + 31, this.field_22790 - 182 - 21, 60, 20)
            .method_46431()
      );
      if (!AxiomClient.hasPermission(AxiomPermission.PLAYER_GAMEMODE_ADVENTURE)) {
         adventureWidget.field_22763 = false;
      }

      this.mainWidgets.add(survivalWidget);
      this.mainWidgets.add(spectatorWidget);
      this.mainWidgets.add(adventureWidget);
      this.mainWidgets.add((class_339)this.method_37063(class_4185.method_46430(class_2561.method_43471("axiom.contextmenu.edit_block_attributes"), button -> {
         ContextMenuManager.getInstance().close();
         class_310.method_1551().field_1705.field_2035.method_1507(new EditBlockAttributesScreen());
      }).method_46434(this.field_22789 / 2 - 91, this.field_22790 - 182 - 42, 182, 20).method_46431()));
      class_4185 createDisplayEntityWidget = (class_4185)this.method_37063(
         class_4185.method_46430(
               class_2561.method_43471("axiom.contextmenu.create_display_entity"),
               button -> {
                  ContextMenuManager.getInstance().close();
                  class_310.method_1551()
                     .field_1705
                     .field_2035
                     .method_1507(
                        new CreateDisplayEntityScreen(null, object -> DisplayEntityHelper.spawnAtPlayer(object, class_310.method_1551().field_1724), false)
                     );
               }
            )
            .method_46434(this.field_22789 / 2 - 91, this.field_22790 - 182 - 63, 182, 20)
            .method_46431()
      );
      if (!ClientEvents.serverSupportsProtocol(SupportedProtocol.CREATE_ENTITY)) {
         createDisplayEntityWidget.field_22763 = false;
      }

      this.mainWidgets.add(createDisplayEntityWidget);
      if (ClientEvents.updateMessage != null) {
         this.mainWidgets
            .add((class_339)this.method_37063(this.updateButton = class_4185.method_46430(class_2561.method_43470("Axiom Update Available!"), button -> {
               try {
                  class_156.method_668().method_673(new URI("https://axiom.moulberry.com/download"));
               } catch (Exception var2x) {
               }

               ClientEvents.updateMessage = null;
               Axiom.configuration.internal.nextUpdateNag = System.currentTimeMillis() + ChronoUnit.DAYS.getDuration().getSeconds() * 3000L;
            }).method_46434(this.field_22789 / 2 - 91, this.field_22790 - 182 - 84, 182, 20).method_46431()));
      }

      int hotbarPageX = this.field_22789 / 2 + 91 + 5;
      if (class_310.method_1551().field_1724 != null && class_310.method_1551().field_1724.method_6068() == class_1306.field_6182) {
         hotbarPageX = this.field_22789 / 2 - 91 - 5 - 26;
      }

      class_4185 selectedHotbarPageUpButton = (class_4185)this.method_37063(
         class_4185.method_46430(class_2561.method_43470("⬆"), button -> this.selectedHotbarIndex = (this.selectedHotbarIndex / 9 + 1) * 9)
            .method_46434(hotbarPageX, this.field_22790 - 182 + 14, 12, 12)
            .method_46431()
      );
      if (!AxiomClient.hasPermission(AxiomPermission.PLAYER_HOTBAR)) {
         selectedHotbarPageUpButton.field_22763 = false;
      }

      this.mainWidgets.add(selectedHotbarPageUpButton);
      this.selectedHotbarPageDownButton = class_4185.method_46430(
            class_2561.method_43470("⬇"), button -> this.selectedHotbarIndex = Math.max(0, this.selectedHotbarIndex / 9 - 1) * 9
         )
         .method_46434(hotbarPageX + 14, this.field_22790 - 182 + 14, 12, 12)
         .method_46431();
      if (!AxiomClient.hasPermission(AxiomPermission.PLAYER_HOTBAR)) {
         this.selectedHotbarPageDownButton.field_22763 = false;
      }

      this.mainWidgets.add((class_339)this.method_37063(this.selectedHotbarPageDownButton));
      float momentum = Axiom.configuration.movement.flightMomentum;
      this.optionsWidgets
         .add(
            (class_339)this.method_37063(
               new class_357(
                  this.field_22789 / 2 - 91,
                  this.field_22790 - 22,
                  182,
                  20,
                  class_2561.method_43469("axiom.contextmenu.flight_momentum", new Object[]{momentum}),
                  momentum / 100.0F
               ) {
                  protected void method_25346() {
                     float momentumx = Axiom.configuration.movement.flightMomentum;
                     this.method_25355(class_2561.method_43469("axiom.contextmenu.flight_momentum", new Object[]{momentumx}));
                  }

                  protected void method_25344() {
                     Axiom.configuration.movement.flightMomentum = (int)(class_3532.method_15350(this.field_22753, 0.0, 1.0) * 100.0);
                  }
               }
            )
         );
      class_5677<Object> flightDirectionButton = class_5676.method_32606(
            v -> (Boolean)v
               ? class_2561.method_43471("axiom.contextmenu.flight_direction.camera")
               : class_2561.method_43471("axiom.contextmenu.flight_direction.horizontal")
         )
         .method_32619(Axiom.configuration.movement.flightDirection == FlightDirection.CAMERA);
      this.optionsWidgets
         .add(
            (class_339)this.method_37063(
               flightDirectionButton.method_32624(new Object[]{true, false})
                  .method_32617(
                     this.field_22789 / 2 - 91,
                     this.field_22790 - 44,
                     182,
                     20,
                     class_2561.method_43471("axiom.contextmenu.flight_direction"),
                     (button, value) -> {
                        if ((Boolean)value) {
                           Axiom.configuration.movement.flightDirection = FlightDirection.CAMERA;
                        } else {
                           Axiom.configuration.movement.flightDirection = FlightDirection.HORIZONTAL;
                        }
                     }
                  )
            )
         );
      boolean typeReplace = Axiom.configuration.capabilities.typeReplace;
      class_2561 typeReplaceText = class_2561.method_43471("axiom.contextmenu.type_replace");
      this.optionsWidgets
         .add(
            (class_339)this.method_37063(
               class_5676.method_32613(typeReplace)
                  .method_32617(
                     this.field_22789 / 2 - 91,
                     this.field_22790 - 66,
                     182,
                     20,
                     typeReplaceText,
                     (button, bool) -> Axiom.configuration.capabilities.typeReplace = bool
                  )
            )
         );
      float minBrightness = Axiom.configuration.visuals.minBrightness;
      this.optionsWidgets
         .add(
            (class_339)this.method_37063(
               new class_357(
                  this.field_22789 / 2 - 91,
                  this.field_22790 - 88,
                  182,
                  20,
                  class_2561.method_43469("axiom.contextmenu.min_brightness", new Object[]{minBrightness}),
                  minBrightness / 100.0F
               ) {
                  protected void method_25346() {
                     float minBrightness = Axiom.configuration.visuals.minBrightness;
                     this.method_25355(class_2561.method_43469("axiom.contextmenu.min_brightness", new Object[]{minBrightness}));
                  }

                  protected void method_25344() {
                     Axiom.configuration.visuals.minBrightness = (int)(class_3532.method_15350(this.field_22753, 0.0, 1.0) * 100.0);
                  }
               }
            )
         );
      float liquidOpacity = Axiom.configuration.visuals.liquidOpacity;
      this.optionsWidgets
         .add(
            (class_339)this.method_37063(
               new class_357(
                  this.field_22789 / 2 - 91,
                  this.field_22790 - 110,
                  182,
                  20,
                  class_2561.method_43469("axiom.contextmenu.liquid_opacity", new Object[]{liquidOpacity}),
                  liquidOpacity / 100.0F
               ) {
                  protected void method_25346() {
                     float liquidOpacity = Axiom.configuration.visuals.liquidOpacity;
                     this.method_25355(class_2561.method_43469("axiom.contextmenu.liquid_opacity", new Object[]{liquidOpacity}));
                  }

                  protected void method_25344() {
                     Axiom.configuration.visuals.liquidOpacity = (int)(class_3532.method_15350(this.field_22753, 0.0, 1.0) * 100.0);
                  }
               }
            )
         );
      boolean keypressOverlay = Axiom.configuration.visuals.keypressOverlay;
      class_2561 showKeyPressesText = class_2561.method_43471("axiom.editorui.mainmenu.view.show_key_presses");
      this.optionsWidgets
         .add(
            (class_339)this.method_37063(
               class_5676.method_32613(keypressOverlay)
                  .method_32617(
                     this.field_22789 / 2 - 91,
                     this.field_22790 - 132,
                     182,
                     20,
                     showKeyPressesText,
                     (button, bool) -> Axiom.configuration.visuals.keypressOverlay = bool
                  )
            )
         );
      float infiniteReachLimit = Axiom.configuration.capabilities.infiniteReachLimit;
      if (infiniteReachLimit < 5.0F) {
         infiniteReachLimit = 1.0F;
      } else {
         infiniteReachLimit = (infiniteReachLimit - 5.0F) / 96.0F;
      }

      this.optionsWidgets
         .add(
            (class_339)this.method_37063(
               new class_357(this.field_22789 / 2 - 91, this.field_22790 - 154, 182, 20, class_5244.field_39003, infiniteReachLimit) {
                  {
                     this.method_25346();
                  }

                  protected void method_25346() {
                     int infiniteReachLimit = Axiom.configuration.capabilities.infiniteReachLimit;
                     if (infiniteReachLimit < 0) {
                        this.method_25355(class_2561.method_43471("axiom.contextmenu.infinite_reach_limit_none"));
                     } else {
                        this.method_25355(class_2561.method_43469("axiom.contextmenu.infinite_reach_limit", new Object[]{infiniteReachLimit}));
                     }
                  }

                  protected void method_25344() {
                     int value = (int)(this.field_22753 * 96.0 + 5.0);
                     if (value < 5) {
                        value = 5;
                     }

                     if (value > 100) {
                        Axiom.configuration.capabilities.infiniteReachLimit = -1;
                     } else {
                        Axiom.configuration.capabilities.infiniteReachLimit = value;
                     }
                  }
               }
            )
         );
      boolean showKeyHints = Axiom.configuration.visuals.showKeyHints;
      class_2561 showKeyHintsText = class_2561.method_43471("axiom.contextmenu.show_key_hints");
      this.optionsWidgets
         .add(
            (class_339)this.method_37063(
               class_5676.method_32613(showKeyHints)
                  .method_32617(
                     this.field_22789 / 2 - 91,
                     this.field_22790 - 176,
                     182,
                     20,
                     showKeyHintsText,
                     (button, bool) -> Axiom.configuration.visuals.showKeyHints = bool
                  )
            )
         );
      boolean showDisplayEntities = Axiom.configuration.entityManipulation.showDisplayEntities;
      class_2561 showDisplayEntitiesText = class_2561.method_43471("axiom.contextmenu.show_display_entity_gizmos");
      this.optionsWidgets
         .add(
            (class_339)this.method_37063(
               class_5676.method_32613(showDisplayEntities)
                  .method_32617(
                     this.field_22789 / 2 - 91,
                     this.field_22790 - 198,
                     182,
                     20,
                     showDisplayEntitiesText,
                     (button, bool) -> Axiom.configuration.entityManipulation.showDisplayEntities = bool
                  )
            )
         );
      boolean showMarkerEntities = Axiom.configuration.entityManipulation.showMarkerEntities;
      class_2561 showMarkerEntitiesText = class_2561.method_43471("axiom.contextmenu.show_marker_entity_gizmos");
      this.optionsWidgets
         .add(
            (class_339)this.method_37063(
               class_5676.method_32613(showMarkerEntities)
                  .method_32617(
                     this.field_22789 / 2 - 91,
                     this.field_22790 - 220,
                     182,
                     20,
                     showMarkerEntitiesText,
                     (button, bool) -> Axiom.configuration.entityManipulation.showMarkerEntities = bool
                  )
            )
         );
      this.mainWidgets.forEach(widget -> widget.field_22764 = !this.optionsOpen);
      this.optionsWidgets.forEach(widget -> widget.field_22764 = this.optionsOpen);
   }

   public void method_25419() {
      HotbarManager.setActiveHotbarIndex(this.selectedHotbarIndex);
      if (!this.grabbedItemStack.method_7960()) {
         if (this.grabbedFrom == 1000) {
            if (this.field_22787 != null && this.field_22787.field_1724 != null) {
               this.field_22787.field_1724.method_5673(class_1304.field_6171, this.grabbedItemStack);
            }
         } else if (this.grabbedFrom >= 0) {
            HotbarManager.setItemStack(this.grabbedFrom / 9 + this.selectedHotbarIndex / 9 * 9, this.grabbedFrom % 9, this.grabbedItemStack);
         }
      }

      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         HotbarManager.trySave(player, player.method_56673(), false);
      }
   }

   public void slotSelected(int index) {
      if (AxiomClient.hasPermission(AxiomPermission.PLAYER_HOTBAR)) {
         this.selectedHotbarIndex = this.selectedHotbarIndex / 9 * 9 + index;
      }
   }

   public void method_25420(class_332 guiGraphics, int i, int j, float f) {
   }

   public void method_25394(class_332 guiGraphics, int mouseX, int mouseY, float f) {
      super.method_25394(guiGraphics, mouseX, mouseY, f);
      if (this.selectedHotbarPageDownButton != null) {
         this.selectedHotbarPageDownButton.field_22763 = this.selectedHotbarIndex >= 9;
      }

      if (this.lastMouseX != mouseX || this.lastMouseY != mouseY) {
         this.lastMouseX = mouseX;
         this.lastMouseY = mouseY;
         this.lastMouseMoveTime = System.currentTimeMillis();
         this.preventHover = false;
      }

      if (this.field_22787 != null) {
         class_1657 player = this.field_22787.field_1724;
         if (player != null) {
            List<class_2561> tooltipToRender = null;
            AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
            class_1306 humanoidArm = player.method_6068();
            int centerX = this.field_22789 / 2;
            int mainX;
            int offX;
            if (humanoidArm == class_1306.field_6182) {
               mainX = centerX - 109;
               offX = centerX + 109;
            } else {
               mainX = centerX + 109;
               offX = centerX - 109;
            }

            int flySpeedControlLeft = mainX - 8;
            int flySpeedControlTop = this.field_22790 - 138;
            boolean canAdjustSpeed = ClientEvents.serverSupportsProtocol(SupportedProtocol.SET_FLY_SPEED);
            boolean flySpeedHoveredX = canAdjustSpeed && mouseX >= flySpeedControlLeft && mouseX <= flySpeedControlLeft + 16;
            boolean increaseHovered = flySpeedHoveredX && mouseY >= flySpeedControlTop && mouseY <= flySpeedControlTop + 14;
            boolean decreaseHovered = flySpeedHoveredX && mouseY >= flySpeedControlTop + 78 && mouseY <= flySpeedControlTop + 78 + 14;
            class_1656 abilities = player.method_31549();
            if (canAdjustSpeed) {
               if (increaseHovered && this.clickedElementType == 1 && System.currentTimeMillis() - this.clickedElementTime > 300L) {
                  if (abilities.method_7252() < 0.5F) {
                     ServerIntegration.changeFlySpeed(Math.min(0.5F, abilities.method_7252() + (this.clickedButton == 1 ? 0.005F : 5.0E-4F)));
                  }
               } else if (decreaseHovered && this.clickedElementType == 2 && System.currentTimeMillis() - this.clickedElementTime > 300L) {
                  if (abilities.method_7252() > 0.05F) {
                     ServerIntegration.changeFlySpeed(Math.max(0.05F, abilities.method_7252() - (this.clickedButton == 1 ? 0.005F : 5.0E-4F)));
                  }
               } else if (this.clickedElementType == 3) {
                  float mouseYF = (float)this.field_22787.field_1729.method_1604()
                     * this.field_22787.method_22683().method_4502()
                     / this.field_22787.method_22683().method_4507();
                  float barAmount = (flySpeedControlTop + 78 - mouseYF) / 64.0F;
                  barAmount = Math.max(0.0F, Math.min(1.0F, barAmount));
                  float flyingSpeed = 1.0F + 8.99F * barAmount * barAmount;
                  ServerIntegration.changeFlySpeed(flyingSpeed * 0.05F);
               }
            }

            float flySpeed = abilities.method_7252() / 0.05F;
            float flyAmount;
            if (flySpeed <= 1.0F) {
               flyAmount = 0.0F;
            } else {
               flyAmount = (float)Math.sqrt((flySpeed - 1.0F) / 8.99F);
               if (flyAmount > 1.0F) {
                  flyAmount = 1.0F;
               }
            }

            String textDisplay;
            if (flySpeed > 9.99999 && flySpeed < 10.00001) {
               textDisplay = "999%";
            } else {
               textDisplay = Math.round(flySpeed * 100.0F) + "%";
            }

            guiGraphics.method_25303(
               this.field_22787.field_1772,
               textDisplay,
               flySpeedControlLeft + 9 - this.field_22787.field_1772.method_1727(textDisplay) / 2,
               flySpeedControlTop - 10,
               -1
            );
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            int increaseOffset = this.clickedElementType == 3 ? 0 : (flyAmount >= 0.99999 ? 16 : (increaseHovered ? 32 : 0));
            VersionUtilsClient.blit256(guiGraphics, HOTBAR_SWAPPER_LOCATION, flySpeedControlLeft, flySpeedControlTop, increaseOffset, 164, 16, 14);
            int decreaseOffset = this.clickedElementType == 3 ? 16 : (flyAmount <= 1.0E-5 ? 0 : (decreaseHovered ? 32 : 16));
            VersionUtilsClient.blit256(guiGraphics, HOTBAR_SWAPPER_LOCATION, flySpeedControlLeft, flySpeedControlTop + 78, decreaseOffset, 242, 16, 14);
            int flyAmountI = 64 - (int)Math.floor(flyAmount * 64.0F);
            VersionUtilsClient.blit256(guiGraphics, HOTBAR_SWAPPER_LOCATION, flySpeedControlLeft, flySpeedControlTop + 14, 0, 177, 16, flyAmountI);
            VersionUtilsClient.blit256(
               guiGraphics, HOTBAR_SWAPPER_LOCATION, flySpeedControlLeft, flySpeedControlTop + 14 + flyAmountI, 16, 177 + flyAmountI, 16, 64 - flyAmountI
            );
            if (!canAdjustSpeed) {
               guiGraphics.method_25294(flySpeedControlLeft, flySpeedControlTop, flySpeedControlLeft + 16, flySpeedControlTop + 92, -1442840576);
            }

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            boolean toolboxHovered = mouseX >= mainX - 10 && mouseX <= mainX + 10 && mouseY >= this.field_22790 - 44 && mouseY <= this.field_22790 - 24;
            VersionUtilsClient.blit256(
               guiGraphics, HOTBAR_SWAPPER_LOCATION, mainX - 10, this.field_22790 - 44, this.optionsOpen ? 236 : 216, toolboxHovered ? 20 : 0, 20, 20
            );
            VersionUtilsClient.blit256(guiGraphics, HOTBAR_SWAPPER_LOCATION, mainX - 8, this.field_22790 - 42, 0, 104, 16, 16);
            int index = 0;

            for (Capability capability : Capability.values()) {
               boolean hovered = mouseX >= offX - 10
                  && mouseX <= offX + 10
                  && mouseY >= this.field_22790 - 44 - 22 * index
                  && mouseY <= this.field_22790 - 24 - 22 * index;
               boolean active = capability.isEnabled();
               if (this.hoveredCapability == index) {
                  if (!hovered || this.preventHover) {
                     this.hoveredCapability = -1;
                  } else if (!capability.allowedByServer()) {
                     tooltipToRender = List.of(class_2561.method_43470("This capability has been disabled by the server").method_27692(class_124.field_1061));
                  } else {
                     tooltipToRender = List.of(capability.title, capability.description);
                  }
               } else if (hovered && System.currentTimeMillis() - this.lastMouseMoveTime > 300L && !this.preventHover) {
                  this.hoveredCapability = index;
               }

               VersionUtilsClient.blit256(
                  guiGraphics, HOTBAR_SWAPPER_LOCATION, offX - 10, this.field_22790 - 44 - 22 * index, active ? 236 : 216, hovered ? 20 : 0, 20, 20
               );
               VersionUtilsClient.blit256(
                  guiGraphics, HOTBAR_SWAPPER_LOCATION, offX - 8, this.field_22790 - 42 - 22 * index, 16 * index, active ? 24 : 40, 16, 16
               );
               index++;
            }

            if (!this.optionsOpen) {
               guiGraphics.method_51448().method_22903();
               guiGraphics.method_51448().method_46416(0.0F, 0.0F, -90.0F);
               VersionUtilsClient.blit256(guiGraphics, HOTBAR_SWAPPER_LOCATION, centerX - 91, this.field_22790 - 182, 74, 74, 182, 182);
               guiGraphics.method_51448().method_22909();
               VersionUtilsClient.blit256(
                  guiGraphics, HOTBAR_SWAPPER_LOCATION, centerX - 91 - 1, this.field_22790 - 22 - 1 - 20 * (this.selectedHotbarIndex % 9), 0, 0, 184, 24
               );
               if (!AxiomClient.hasPermission(AxiomPermission.PLAYER_HOTBAR)) {
                  guiGraphics.method_25294(centerX - 91, this.field_22790 - 182, centerX + 91, this.field_22790 - 23, -1442840576);
               }
            }

            String pageString = "Page " + (this.selectedHotbarIndex / 9 + 1);
            if (humanoidArm == class_1306.field_6182) {
               int pageStringWidth = this.field_22787.field_1772.method_1727(pageString);
               guiGraphics.method_25303(
                  this.field_22787.field_1772, pageString, this.field_22789 / 2 - 91 - 2 - pageStringWidth, this.field_22790 - 182 + 4, -1
               );
            } else {
               guiGraphics.method_25303(this.field_22787.field_1772, pageString, this.field_22789 / 2 + 91 + 2, this.field_22790 - 182 + 4, -1);
            }

            if (!this.grabbedItemStack.method_7960()
               && mouseX >= mainX - 11
               && mouseX <= mainX + 13
               && mouseY >= this.field_22790 - 22
               && mouseY <= this.field_22790) {
               VersionUtilsClient.blit256(guiGraphics, HOTBAR_SWAPPER_LOCATION, mainX - 11, this.field_22790 - 22, 22, 142, 22, 22);
            } else {
               VersionUtilsClient.blit256(guiGraphics, HOTBAR_SWAPPER_LOCATION, mainX - 11, this.field_22790 - 22, 0, 142, 22, 22);
            }

            class_1799 offHandItem = player.method_6079();
            if (humanoidArm == class_1306.field_6182) {
               VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, HOTBAR_OFFHAND_LEFT_SPRITE, offX - 11, this.field_22790 - 23, 29, 24);
            } else {
               VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, HOTBAR_OFFHAND_RIGHT_SPRITE, offX - 18, this.field_22790 - 23, 29, 24);
            }

            if (this.grabbedItemStack.method_7960() || this.grabbedFrom != 1000) {
               this.renderSlot(guiGraphics, offX - 8, this.field_22790 - 19, player, offHandItem, 0);
            }

            if (mouseX >= offX - 8
               && mouseX <= offX + 8
               && mouseY >= this.field_22790 - 19
               && mouseY <= this.field_22790 - 3
               && (!this.grabbedItemStack.method_7960() || !offHandItem.method_7960())) {
               this.renderSlotHover(guiGraphics, offX - 8, this.field_22790 - 19);
            }

            if (!this.optionsOpen) {
               int hoveredHotbar = Math.floorDiv(this.field_22790 - mouseY, 20);
               int hoveredSlot = Math.floorDiv(mouseX - (centerX - 90), 20);
               if (!AxiomClient.hasPermission(AxiomPermission.PLAYER_HOTBAR) && hoveredHotbar != this.selectedHotbarIndex % 9) {
                  hoveredHotbar = -1;
               }

               for (int hotbar = 8; hotbar >= 0; hotbar--) {
                  for (int item = 0; item < 9; item++) {
                     int x = centerX - 90 + item * 20 + 2;
                     int y = this.field_22790 - 16 - 3 - 20 * hotbar;
                     class_1799 itemStack = HotbarManager.getItemStack(hotbar + this.selectedHotbarIndex / 9 * 9, item);
                     if (this.grabbedItemStack.method_7960() || this.grabbedFrom != hotbar * 9 + item) {
                        this.renderSlot(guiGraphics, x, y, player, itemStack, 0);
                     }

                     if (hotbar == hoveredHotbar && item == hoveredSlot && (!this.grabbedItemStack.method_7960() || !itemStack.method_7960())) {
                        this.renderSlotHover(guiGraphics, x, y);
                     }
                  }
               }
            }

            if (!this.grabbedItemStack.method_7960()) {
               this.renderSlot(guiGraphics, mouseX - 8, mouseY - 8, player, this.grabbedItemStack, 500);
            }

            if (mouseX >= mainX - 11 && mouseX <= mainX + 13 && mouseY >= this.field_22790 - 22 && mouseY <= this.field_22790) {
               tooltipToRender = List.of(class_2561.method_43471("inventory.binSlot"));
            }

            if (tooltipToRender != null) {
               List<class_5481> sequences = new ArrayList<>();

               for (class_2561 text : tooltipToRender) {
                  sequences.addAll(this.field_22787.field_1772.method_1728(text, Math.max(this.field_22789 / 2, 200)));
               }

               guiGraphics.method_51447(this.field_22793, sequences, mouseX, mouseY);
            } else if (ClientEvents.updateMessage != null && this.updateButton != null && this.updateButton.method_49606()) {
               List<class_5481> sequences = new ArrayList<>();

               for (String text : ClientEvents.updateMessage.split("\n")) {
                  sequences.addAll(this.field_22787.field_1772.method_1728(class_2561.method_43470(text), Math.max(this.field_22789 / 2, 200)));
               }

               guiGraphics.method_51447(this.field_22793, sequences, mouseX, mouseY);
            }

            RenderSystem.disableBlend();
         }
      }
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      return this.mouseClicked(new LegacyMouseButtonEvent(mouseX, mouseY, button), false);
   }

   public boolean mouseClicked(LegacyMouseButtonEvent mouseButtonEvent, boolean doubleClicked) {
      int mouseButton = mouseButtonEvent.button();
      double mouseX = mouseButtonEvent.x();
      double mouseY = mouseButtonEvent.y();
      this.clickedElementType = 0;
      this.clickedElementTime = System.currentTimeMillis();
      this.clickedButton = mouseButton;
      if (mouseButton == 0) {
         this.preventHover = true;
      }

      if (this.field_22787 == null) {
         return false;
      }

      class_1657 player = this.field_22787.field_1724;
      if (player == null) {
         return false;
      }

      int centerX = this.field_22789 / 2;
      int mainX;
      int offX;
      if (player.method_6068() == class_1306.field_6182) {
         mainX = centerX - 109;
         offX = centerX + 109;
      } else {
         mainX = centerX + 109;
         offX = centerX - 109;
      }

      int flySpeedControlLeft = mainX - 8;
      int flySpeedControlTop = this.field_22790 - 138;
      if (ClientEvents.serverSupportsProtocol(SupportedProtocol.SET_FLY_SPEED) && mouseX >= flySpeedControlLeft && mouseX <= flySpeedControlLeft + 16) {
         class_1656 abilities = class_310.method_1551().field_1724.method_31549();
         float flyingSpeed = abilities.method_7252();
         float amount = mouseButton == 1 ? 0.05F : 0.005F;
         if ((int)mouseY >= flySpeedControlTop && (int)mouseY <= flySpeedControlTop + 14) {
            if (flyingSpeed < 1.0F) {
               float adjustedAmount;
               if (flyingSpeed < 0.00499F) {
                  adjustedAmount = amount / 10.0F;
               } else if (flyingSpeed < 0.02499F) {
                  adjustedAmount = amount / 2.0F;
               } else {
                  adjustedAmount = amount;
               }

               class_310.method_1551().method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.0F));
               ServerIntegration.changeFlySpeed(Math.min(1.0F, Math.round(flyingSpeed / adjustedAmount + 1.0F) * adjustedAmount));
            }

            this.clickedElementType = 1;
            return true;
         }

         if ((int)mouseY >= flySpeedControlTop + 78 && (int)mouseY <= flySpeedControlTop + 78 + 14) {
            if (flyingSpeed > 5.0E-4F) {
               float adjustedAmount;
               if (flyingSpeed <= 0.00501F) {
                  adjustedAmount = amount / 10.0F;
               } else if (flyingSpeed <= 0.02501F) {
                  adjustedAmount = amount / 2.0F;
               } else {
                  adjustedAmount = amount;
               }

               class_310.method_1551().method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.0F));
               ServerIntegration.changeFlySpeed(Math.max(5.0E-4F, Math.round(flyingSpeed / adjustedAmount - 1.0F) * adjustedAmount));
            }

            this.clickedElementType = 2;
            return true;
         }

         if (mouseY > flySpeedControlTop + 14 && mouseY < flySpeedControlTop + 78) {
            this.clickedElementType = 3;
            return true;
         }
      }

      boolean toolboxHovered = mouseX >= mainX - 10 && mouseX <= mainX + 10 && mouseY >= this.field_22790 - 44 && mouseY <= this.field_22790 - 24;
      if (toolboxHovered) {
         this.optionsOpen = !this.optionsOpen;
         this.mainWidgets.forEach(widget -> widget.field_22764 = !this.optionsOpen);
         this.optionsWidgets.forEach(widget -> widget.field_22764 = this.optionsOpen);
      }

      if (mouseButton == 0) {
         int index = 0;

         for (Capability capability : Capability.values()) {
            boolean hovered = mouseX >= offX - 10
               && mouseX <= offX + 10
               && mouseY >= this.field_22790 - 44 - 22 * index
               && mouseY <= this.field_22790 - 24 - 22 * index;
            if (hovered) {
               capability.toggle();
               class_310.method_1551().method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.0F));
               return true;
            }

            index++;
         }
      }

      if (mouseX >= mainX - 11 && mouseX <= mainX + 13 && mouseY >= this.field_22790 - 22 && mouseY <= this.field_22790) {
         if (!this.grabbedItemStack.method_7960()) {
            if (this.grabbedFrom == 1000) {
               player.method_5673(class_1304.field_6171, class_1799.field_8037);
               class_310.method_1551().field_1761.method_2909(class_1799.field_8037, 45);
               player.field_7498.method_7623();
            } else {
               HotbarManager.setItemStack(this.grabbedFrom / 9 + this.selectedHotbarIndex / 9 * 9, this.grabbedFrom % 9, class_1799.field_8037);
            }

            this.grabbedFrom = -1;
            this.grabbedItemStack = class_1799.field_8037;
         } else if (VersionUtilsClient.wasteFirstBoolean(this.field_22787, class_437.method_25442())) {
            for (int i = 0; i < 9; i++) {
               player.method_31548().method_5447(i, class_1799.field_8037);
               class_310.method_1551().field_1761.method_2909(class_1799.field_8037, 36 + i);
            }

            player.field_7498.method_7623();
            HotbarManager.clearPage();
            this.selectedHotbarIndex = HotbarManager.getActiveHotbarIndex();
         }

         return true;
      } else if (mouseX >= offX - 8 && mouseX <= offX + 8 && mouseY >= this.field_22790 - 19 && mouseY <= this.field_22790 - 3) {
         class_1799 oldItemStack = player.method_6079();
         if (!this.grabbedItemStack.method_7960()) {
            player.method_5673(class_1304.field_6171, this.grabbedItemStack);
            class_310.method_1551().field_1761.method_2909(this.grabbedItemStack, 45);
            if (this.grabbedFrom == 1000) {
               this.grabbedFrom = -1;
               this.grabbedItemStack = class_1799.field_8037;
            } else {
               this.grabbedItemStack = oldItemStack;
            }
         } else if (!oldItemStack.method_7960()) {
            this.grabbedFrom = 1000;
            this.grabbedItemStack = oldItemStack;
            player.method_5673(class_1304.field_6171, class_1799.field_8037);
            class_310.method_1551().field_1761.method_2909(class_1799.field_8037, 45);
         }

         player.field_7498.method_7623();
         return true;
      } else {
         if (!this.optionsOpen) {
            int hoveredHotbar = Math.floorDiv(this.field_22790 - (int)mouseY, 20);
            int hoveredSlot = Math.floorDiv((int)mouseX - (centerX - 90), 20);
            if ((AxiomClient.hasPermission(AxiomPermission.PLAYER_HOTBAR) || hoveredHotbar == this.selectedHotbarIndex % 9)
               && hoveredHotbar >= 0
               && hoveredHotbar <= 8
               && hoveredSlot >= 0
               && hoveredSlot <= 8) {
               class_1799 oldItemStack = HotbarManager.getItemStack(hoveredHotbar + this.selectedHotbarIndex / 9 * 9, hoveredSlot);
               if (!this.grabbedItemStack.method_7960()) {
                  if (this.grabbedFrom == hoveredHotbar * 9 + hoveredSlot) {
                     this.grabbedFrom = -1;
                     HotbarManager.setItemStack(hoveredHotbar + this.selectedHotbarIndex / 9 * 9, hoveredSlot, this.grabbedItemStack);
                     this.grabbedItemStack = class_1799.field_8037;
                  } else {
                     HotbarManager.setItemStack(hoveredHotbar + this.selectedHotbarIndex / 9 * 9, hoveredSlot, this.grabbedItemStack);
                     this.grabbedItemStack = oldItemStack;
                  }
               } else if (!oldItemStack.method_7960()) {
                  this.grabbedFrom = hoveredHotbar * 9 + hoveredSlot;
                  this.grabbedItemStack = oldItemStack;
                  HotbarManager.setItemStack(hoveredHotbar + this.selectedHotbarIndex / 9 * 9, hoveredSlot, class_1799.field_8037);
               } else {
                  this.selectedHotbarIndex = this.selectedHotbarIndex / 9 * 9 + hoveredHotbar;
               }

               return true;
            }
         }

         return super.method_25402(mouseButtonEvent.x(), mouseButtonEvent.y(), mouseButtonEvent.button());
      }
   }

   public boolean method_25406(double x, double y, int button) {
      this.clickedElementType = -1;
      this.clickedButton = -1;
      this.mainWidgets.forEach(widget -> widget.method_25365(false));
      this.optionsWidgets.forEach(widget -> widget.method_25365(false));
      return super.method_25406(x, y, button);
   }

   private void renderSlotHover(class_332 guiGraphics, int x, int y) {
      RenderSystem.disableDepthTest();
      RenderSystem.colorMask(true, true, true, false);
      guiGraphics.method_25294(x, y, x + 16, y + 16, -2130706433);
      RenderSystem.colorMask(true, true, true, true);
      RenderSystem.enableDepthTest();
   }

   private void renderSlot(class_332 guiGraphics, int x, int y, class_1657 player, class_1799 itemStack, int offset) {
      if (!itemStack.method_7960() && this.field_22787 != null) {
         if (offset != 0) {
            guiGraphics.method_51448().method_22903();
            guiGraphics.method_51448().method_46416(0.0F, 0.0F, offset);
         }

         guiGraphics.method_51423(player, itemStack, x, y, offset);
         ShaderManager.enablePositionColorShader();
         guiGraphics.method_51431(this.field_22787.field_1772, itemStack, x, y);
         if (offset != 0) {
            guiGraphics.method_51448().method_22909();
         }
      }
   }
}

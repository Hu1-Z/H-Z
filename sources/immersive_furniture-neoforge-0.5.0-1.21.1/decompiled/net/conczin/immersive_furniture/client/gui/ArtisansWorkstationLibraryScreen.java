package net.conczin.immersive_furniture.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.client.gui.components.SettingsComponent;
import net.conczin.immersive_furniture.client.gui.widgets.LegacyImageButton;
import net.conczin.immersive_furniture.client.gui.widgets.StateImageButton;
import net.conczin.immersive_furniture.client.model.DynamicAtlas;
import net.conczin.immersive_furniture.client.model.FurnitureModelFactory;
import net.conczin.immersive_furniture.config.Config;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.FurnitureDataManager;
import net.conczin.immersive_furniture.data.api.API;
import net.conczin.immersive_furniture.data.api.Auth;
import net.conczin.immersive_furniture.data.api.responses.ContentIdResponse;
import net.conczin.immersive_furniture.data.api.responses.ContentListResponse;
import net.conczin.immersive_furniture.data.api.responses.ErrorResponse;
import net.conczin.immersive_furniture.data.api.responses.IsAuthResponse;
import net.conczin.immersive_furniture.data.api.responses.Response;
import net.conczin.immersive_furniture.data.api.responses.SuccessResponse;
import net.conczin.immersive_furniture.data.api.types.LiteContent;
import net.conczin.immersive_furniture.item.Items;
import net.conczin.immersive_furniture.network.Network;
import net.conczin.immersive_furniture.network.c2s.CraftRequest;
import net.conczin.immersive_furniture.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag.Default;
import net.minecraft.world.level.Level;

public class ArtisansWorkstationLibraryScreen extends ArtisansWorkstationScreen {
   static final Component SEARCH_TITLE = Component.translatable("itemGroup.search");
   static final Component SEARCH_HINT = Component.translatable("gui.recipebook.search_hint").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY);
   static final Component LIBRARY_SEARCH_HINT = Component.translatable("gui.immersive_furniture.search.hint")
      .withStyle(ChatFormatting.ITALIC)
      .withStyle(ChatFormatting.GRAY);
   static final int SEARCH_DEBOUNCE_MS = 300;
   static final int ENTRIES_PER_PAGE = 8;
   private boolean uploading = false;
   private boolean awaitingAuthentication = false;
   private boolean awaitingSearch = false;
   private boolean shouldSearch = true;
   private String lastSearch = "";
   private long searchDebounceUntil = 0L;
   private EditBox searchBox;
   private int similarTo = -1;
   private String similarToName = "";
   private boolean authenticating;
   private boolean isBrowserOpen = false;
   private boolean authenticated = false;
   private ArtisansWorkstationLibraryScreen.SortingMode order = ArtisansWorkstationLibraryScreen.SortingMode.RECOMMENDATIONS;
   private String tagFilter = "miscellaneous";
   ArtisansWorkstationLibraryScreen.Tab tab = ArtisansWorkstationLibraryScreen.Tab.GLOBAL;
   int page = 0;
   List<ResourceLocation> furniture = new LinkedList<>();
   List<ResourceLocation> localFiles;
   Map<ResourceLocation, LiteContent> libraryContents = new HashMap<>();
   ResourceLocation selected = null;
   int lastMouseX;
   int lastMouseY;
   float previewYaw = 0.0F;
   float previewPitch = 0.0F;

   public ArtisansWorkstationLibraryScreen() {
      this.localFiles = FurnitureDataManager.getLocalFiles();
      this.authenticating = Auth.loadToken() != null;
      FurnitureDataManager.REQUESTED_DATA.clear();
   }

   public boolean isPauseScreen() {
      return false;
   }

   @Override
   protected void init() {
      super.init();
      this.addWindowSizeButton();
      if (this.selected == null) {
         int w = (this.windowWidth - 4) / 4;
         int x = this.leftPos;

         for (ArtisansWorkstationLibraryScreen.Tab tab : ArtisansWorkstationLibraryScreen.Tab.values()) {
            String text = "gui.immersive_furniture.tab." + tab.name().toLowerCase(Locale.ROOT);
            this.addRenderableWidget(
                  Button.builder(Component.translatable(text), b -> this.setTab(tab))
                     .bounds(x + 2, this.topPos - 19, w, 20)
                     .tooltip(Tooltip.create(Component.translatable(text + ".hint")))
                     .build()
               )
               .active = tab != this.tab;
            x += w;
         }

         int searchWidth = this.windowWidth - 64 - 12 - (this.similarTo == -1 ? 0 : 14);
         this.searchBox = new EditBox(this.font, this.leftPos + 5, this.topPos + 5, searchWidth, 9 + 3, SEARCH_TITLE);
         this.searchBox.setMaxLength(50);
         this.searchBox.setVisible(true);
         this.searchBox.setValue(this.lastSearch);
         this.searchBox.setHint(this.getSearchHint());
         this.searchBox.setResponder(s -> {
            if (!s.equals(this.lastSearch)) {
               this.lastSearch = s;
               this.page = 0;
               this.shouldSearch = true;
               this.searchDebounceUntil = System.currentTimeMillis() + 300L;
            }
         });
         this.addRenderableWidget(this.searchBox);
         this.setInitialFocus(this.searchBox);
         if (this.similarTo != -1) {
            this.addRenderableWidget(
               Button.builder(Component.literal("×"), b -> {
                     this.similarTo = -1;
                     this.page = 0;
                     this.shouldSearch = true;
                     this.init();
                  })
                  .bounds(this.leftPos + 5 + searchWidth + 2, this.topPos + 5, 12, 12)
                  .tooltip(Tooltip.create(Component.translatable("gui.immersive_furniture.similar.clear")))
                  .build()
            );
         }

         int i = 0;
         int tx = this.leftPos + 4;

         for (String tag : SettingsComponent.TAGS) {
            this.addToggleButton(tx, this.topPos + 18, 16, i * 16, 224, "gui.immersive_furniture.tag." + tag.toLowerCase(Locale.ROOT), b -> {
               this.tagFilter = tag;
               this.shouldSearch = true;
               b.setEnabled(true);
            }).setEnabled(tag.equals(this.tagFilter));
            tx += 17;
            i++;
         }

         int y = this.topPos + this.windowHeight - 25;
         ArtisansWorkstationLibraryScreen.SortingMode[] modes = ArtisansWorkstationLibraryScreen.SortingMode.values();
         boolean showAllModes = this.leftPos + 3 + modes.length * 23 + 4 <= this.leftPos + this.windowWidth / 2 - 24 - 6;
         if (this.similarTo == -1 && showAllModes) {
            int sx = this.leftPos + 3;

            for (ArtisansWorkstationLibraryScreen.SortingMode mode : modes) {
               this.addToggleButton(sx, y, 22, mode.getU(), 114, "gui.immersive_furniture.sort." + mode.key(), b -> {
                  this.order = mode;
                  this.shouldSearch = true;
                  this.init();
               }).setEnabled(mode != this.order);
               sx += 23;
            }
         } else if (this.similarTo == -1) {
            ((LegacyImageButton)this.addRenderableWidget(
                  new LegacyImageButton(this.leftPos + 3, y, 22, 22, this.order.getU(), 114, 22, TEXTURE, 256, 256, b -> {
                     this.order = this.order.cycle();
                     this.shouldSearch = true;
                     this.init();
                  })
               ))
               .setTooltip(Tooltip.create(Component.translatable("gui.immersive_furniture.sort." + this.order.key())));
         }

         this.addRenderableWidget(new LegacyImageButton(this.leftPos + this.windowWidth / 2 - 24 - 6, y + 4, 12, 15, 193, 0, 15, TEXTURE, 256, 256, b -> {
            this.page = Math.max(0, this.page - 1);
            this.shouldSearch = true;
            this.init();
         }));
         this.addRenderableWidget(new LegacyImageButton(this.leftPos + this.windowWidth / 2 + 24 - 6, y + 4, 12, 15, 180, 0, 15, TEXTURE, 256, 256, b -> {
            this.page++;
            this.shouldSearch = true;
            this.init();
         }));
         this.addButton(this.leftPos + this.windowWidth - 104, this.topPos + this.windowHeight - 22, 16, 48, 160, "gui.immersive_furniture.website", () -> {
            try {
               Util.getPlatform().openUri(Config.getInstance().immersiveLibraryUrl + "/furniture");
            } catch (Exception e) {
               Common.logger.error(e);
            }
         });
         MutableComponent text = Component.translatable(
            !this.authenticated && !this.authenticating ? "gui.immersive_furniture.login" : "gui.immersive_furniture.logout"
         );
         this.addRenderableWidget(
            Button.builder(text, b -> {
                  if (!this.authenticated && !this.authenticating) {
                     String authUrl = Auth.authenticate(this.getPlayerName());
                     this.authenticating = true;
                     this.isBrowserOpen = true;
                     Minecraft.getInstance().setScreen(new ArtisansWorkstationLibraryScreen.AuthLinkScreen(authUrl));
                  } else {
                     Auth.clearToken();
                     this.authenticated = false;
                     this.authenticating = false;
                     this.init();
                  }
               })
               .bounds(this.leftPos + this.windowWidth - 64 - 4, this.topPos + 4, 64, 20)
               .tooltip(Tooltip.create(Component.translatable("gui.immersive_furniture.login.tooltip")))
               .build()
         );
         this.addRenderableWidget(
            Button.builder(Component.translatable("gui.immersive_furniture.create"), b -> {
                  if (this.minecraft != null) {
                     FurnitureData data = new FurnitureData();
                     data.name = "";
                     this.minecraft.setScreen(new ArtisansWorkstationEditorScreen(data));
                  }
               })
               .bounds(this.leftPos + this.windowWidth - 64 - 4, this.topPos + this.windowHeight - 24, 64, 20)
               .tooltip(Tooltip.create(Component.translatable("gui.immersive_furniture.create.hint")))
               .build()
         );
      } else {
         int y = this.topPos + this.windowHeight - 25;
         boolean local = this.selected.getNamespace().equals("local");
         boolean canDelete = this.tab == ArtisansWorkstationLibraryScreen.Tab.SUBMISSIONS || this.tab == ArtisansWorkstationLibraryScreen.Tab.LOCAL;
         boolean canReport = this.tab == ArtisansWorkstationLibraryScreen.Tab.GLOBAL;
         int buttons = 2 + (canDelete ? 1 : 0) + (local ? 0 : 1) + (canReport ? 1 : 0);
         int x = this.leftPos + this.windowWidth / 2 - (buttons * 25 - 3) / 2;
         LiteContent content = this.libraryContents.get(this.selected);
         if (!local) {
            this.addToggleButton(x, y, 22, 0, 114, "gui.immersive_furniture.favorite", b -> {
               if (this.authenticated) {
                  FurnitureData model = FurnitureDataManager.getData(this.selected);
                  if (model != null) {
                     boolean like = b.isEnabled();
                     API.request(like ? API.HttpMethod.POST : API.HttpMethod.DELETE, "v1/like/furniture/" + model.contentid);
                     if (content != null) {
                        this.libraryContents.put(this.selected, withLiked(content, like));
                     }

                     b.setEnabled(!like);
                  }
               } else {
                  this.setError("gui.immersive_furniture.login_required");
               }
            }).setEnabled(content != null ? !content.is_liked() : this.tab != ArtisansWorkstationLibraryScreen.Tab.FAVORITES);
         }

         if (local) {
            this.addButton(x, y, 22, 132, 114, "gui.immersive_furniture.publish", () -> {
               if (this.authenticated) {
                  FurnitureData model = FurnitureDataManager.getData(this.selected);
                  if (model != null) {
                     this.publish(model);
                  }
               } else {
                  this.setError("gui.immersive_furniture.login_required");
               }
            });
         }

         x += 25;
         if (canDelete) {
            this.addButton(x, y, 22, 44, 114, "gui.immersive_furniture.delete", this::delete);
            x += 25;
         }

         this.addButton(x, y, 22, 22, 114, "gui.immersive_furniture.modify", () -> {
            FurnitureData data = FurnitureDataManager.getData(this.selected);
            if (this.minecraft != null && data != null) {
               this.minecraft.setScreen(new ArtisansWorkstationEditorScreen(new FurnitureData(data)));
            }
         });
         x += 25;
         if (!local) {
            this.addButton(x, y, 22, 220, 114, "gui.immersive_furniture.similar", () -> {
               FurnitureData data = FurnitureDataManager.getData(this.selected);
               if (data != null) {
                  this.similarTo = data.contentid;
                  this.similarToName = data.name;
                  this.selected = null;
                  this.tab = ArtisansWorkstationLibraryScreen.Tab.GLOBAL;
                  this.page = 0;
                  this.shouldSearch = true;
                  this.init();
               }
            });
            x += 25;
         }

         if (canReport) {
            this.addToggleButton(x, y, 22, 110, 114, "gui.immersive_furniture.report", b -> {
               if (this.authenticated) {
                  FurnitureData model = FurnitureDataManager.getData(this.selected);
                  if (model != null) {
                     boolean report = !b.isEnabled();
                     API.request(report ? API.HttpMethod.POST : API.HttpMethod.DELETE, "v1/report/furniture/" + model.contentid + "/DEFAULT");
                     if (content != null) {
                        if (report) {
                           content.reports().add("DEFAULT");
                        } else {
                           content.reports().remove("DEFAULT");
                        }
                     }

                     b.setEnabled(report);
                  }
               } else {
                  this.setError("gui.immersive_furniture.login_required");
               }
            }).setEnabled(content != null && content.reports().contains("DEFAULT"));
         }

         this.addRenderableWidget(Button.builder(Component.translatable("gui.immersive_furniture.back"), b -> {
            this.selected = null;
            this.init();
         }).bounds(this.leftPos + 4, this.topPos + this.windowHeight - 24, 64, 20).build());
         this.addRenderableWidget(
            Button.builder(Component.translatable("gui.immersive_furniture.craft"), b -> {
                  FurnitureData data = FurnitureDataManager.getData(this.selected);
                  if (data != null) {
                     Network.sendToServer(new CraftRequest(data, this.holdingShift()));
                     if (!this.holdingCtrl() && !this.holdingShift()) {
                        Minecraft.getInstance().setScreen(null);
                     }
                  }
               })
               .bounds(this.leftPos + this.windowWidth - 68, this.topPos + this.windowHeight - 24, 64, 20)
               .tooltip(Tooltip.create(Component.translatable("gui.immersive_furniture.craft.hint")))
               .build()
         );
      }
   }

   private static LiteContent withLiked(LiteContent c, boolean liked) {
      return new LiteContent(
         c.content_id(),
         c.user_id(),
         c.username(),
         c.likes() + Boolean.compare(liked, c.is_liked()),
         c.tags(),
         c.title(),
         c.version(),
         c.created_at(),
         c.updated_at(),
         liked,
         c.reports()
      );
   }

   private static Component getLikes(LiteContent c) {
      return Component.literal("❤ %s".formatted(c.likes())).withStyle(ChatFormatting.GRAY);
   }

   private static String formatDate(long timestamp) {
      return DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withZone(ZoneId.systemDefault()).format(Instant.ofEpochSecond(timestamp));
   }

   private void addWindowSizeButton() {
      Component text = this.getWindowSizeTooltip();
      StateImageButton button = new StateImageButton(
         this.leftPos + this.windowWidth - 86, this.topPos + this.windowHeight - 22, 16, 16, 160 + windowSize.ordinal() * 16, 224, TEXTURE, 256, 256, b -> {
            this.cycleWindowSize();
            this.init();
         }, text
      );
      button.setEnabled(false);
      button.setTooltip(Tooltip.create(text));
      this.addRenderableWidget(button);
   }

   private void delete() {
      if (this.lastCriticalActionAttempt + 5000L > System.currentTimeMillis()) {
         this.clearError();
         if (this.tab == ArtisansWorkstationLibraryScreen.Tab.SUBMISSIONS) {
            FurnitureData model = FurnitureDataManager.getData(this.selected);
            if (model != null) {
               API.request(API.HttpMethod.DELETE, "v1/content/furniture/" + model.contentid);
            } else {
               this.setError("gui.immersive_furniture.delete_failed");
            }
         } else {
            FurnitureDataManager.deleteLocalFile(this.selected);
            this.localFiles = FurnitureDataManager.getLocalFiles();
            this.shouldSearch = true;
         }

         this.selected = null;
         this.init();
      } else {
         this.lastCriticalActionAttempt = System.currentTimeMillis();
         this.setError("gui.immersive_furniture.delete_confirm");
      }
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      super.renderBackground(graphics, mouseX, mouseY, delta);
      if (this.selected == null) {
         this.drawRectangle(graphics, this.leftPos, this.topPos, this.windowWidth, 38);
         this.drawRectangle(graphics, this.leftPos, this.topPos + this.windowHeight - 28, this.windowWidth, 28);
      } else {
         this.drawRectangle(graphics, this.leftPos, this.topPos, this.windowWidth, this.windowHeight - 28, 0, 48);
         this.drawRectangle(graphics, this.leftPos, this.topPos + this.windowHeight - 28, this.windowWidth, 28);
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      this.lastMouseX = mouseX;
      this.lastMouseY = mouseY;
      super.render(graphics, mouseX, mouseY, delta);
      List<Component> tooltip = null;
      if (this.selected == null) {
         this.search();

         for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 2; y++) {
               int i = x + y * 4;
               int tileLeft = this.getTileLeft(x);
               int tileTop = this.getTileTop(y);
               int tileWidth = this.getTileRight(x) - tileLeft;
               int tileHeight = this.getTileBottom(y) - tileTop;
               boolean hovered = this.isTileHovered(x, y) && i < this.furniture.size();
               this.drawRectangle(graphics, tileLeft, tileTop, tileWidth, tileHeight, 0, hovered ? 96 : 48);
               if (i < this.furniture.size()) {
                  FurnitureData data = FurnitureDataManager.getData(this.furniture.get(i));
                  if (data != null) {
                     float rot = (float)(hovered ? (float)(System.currentTimeMillis() % 10000L) / 10000.0F * Math.PI * 2.0 : -Math.PI * 3.0 / 4.0);
                     this.renderModel(
                        graphics,
                        data,
                        tileLeft + tileWidth / 2.0,
                        tileTop + tileHeight / 2.0,
                        tileWidth - 12,
                        tileHeight - 12,
                        rot,
                        (float) (-Math.PI / 4),
                        false
                     );
                     if (hovered) {
                        tooltip = data.getTooltip(Screen.hasShiftDown());
                        tooltip.add(0, Component.literal(data.name).withStyle(ChatFormatting.BOLD));
                        LiteContent content = this.libraryContents.get(this.furniture.get(i));
                        if (content != null) {
                           tooltip.add(2, getLikes(content));
                           if (Screen.hasShiftDown()) {
                              tooltip.add(
                                 Component.translatable("gui.immersive_furniture.published", new Object[]{formatDate(content.created_at())})
                                    .withStyle(ChatFormatting.DARK_GRAY)
                              );
                           }
                        }
                     }
                  }
               }
            }
         }

         graphics.drawCenteredString(
            this.font, String.valueOf(this.page + 1), this.leftPos + this.windowWidth / 2, this.topPos + this.windowHeight - 17, 16777215
         );
         if (this.similarTo != -1 && this.furniture.isEmpty() && !this.shouldSearch && !this.awaitingSearch) {
            graphics.drawCenteredString(
               this.font,
               Component.translatable("gui.immersive_furniture.similar.empty"),
               this.leftPos + this.windowWidth / 2,
               this.topPos + this.windowHeight / 2,
               11184810
            );
         }

         if (this.searchBox.isFocused() && this.searchBox.getValue().isEmpty()) {
            graphics.drawString(
               this.font, this.getSearchHint(), this.searchBox.getX() + 4, this.searchBox.getY() + (this.searchBox.getHeight() - 8) / 2, 16777215
            );
         }

         if (tooltip == null && this.tab != ArtisansWorkstationLibraryScreen.Tab.LOCAL && this.searchBox.isMouseOver(mouseX, mouseY)) {
            tooltip = Arrays.stream(Component.translatable("gui.immersive_furniture.search.tooltip").getString().split("\n"))
               .map(line -> Component.literal(line))
               .toList();
         }
      } else {
         FurnitureData data = FurnitureDataManager.getData(this.selected);
         if (data != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 1024.0F);
            graphics.enableScissor(this.leftPos + 6, this.topPos + 6, this.leftPos + this.windowWidth - 6, this.topPos + this.windowHeight - 28 - 6);
            this.renderModel(
               graphics,
               data,
               this.leftPos + this.windowWidth / 2.0,
               this.topPos + (this.windowHeight - 28) / 2.0,
               this.windowWidth - 12,
               this.windowHeight - 28 - 12,
               this.previewYaw,
               this.previewPitch,
               true
            );
            graphics.flush();
            graphics.disableScissor();
            graphics.drawString(this.font, data.name, this.leftPos + 8, this.topPos + 8, 16777215);
            graphics.drawString(
               this.font,
               Component.translatable("gui.immersive_furniture.author", new Object[]{data.author})
                  .withStyle(ChatFormatting.ITALIC)
                  .withStyle(ChatFormatting.GRAY),
               this.leftPos + 8,
               this.topPos + 18,
               16777215
            );
            LiteContent content = this.libraryContents.get(this.selected);
            if (content != null) {
               graphics.drawString(this.font, getLikes(content), this.leftPos + 8, this.topPos + 28, 16777215);
            }

            graphics.pose().translate(this.leftPos + this.windowWidth, this.topPos + this.windowHeight - 28, 0.0F);
            graphics.pose().scale(1.5F, 1.5F, 1.5F);
            MutableComponent cost = Component.literal(String.valueOf(data.getCost()));
            graphics.drawString(this.font, cost, -this.font.width(cost) - 26, -17, 16777215);
            graphics.renderFakeItem(Items.CRAFTING_MATERIAL.getDefaultInstance(), -22, -22);
            graphics.pose().popPose();
            if (this.lastMouseX >= this.leftPos + this.windowWidth - 32 - 6
               && this.lastMouseX < this.leftPos + this.windowWidth - 6
               && this.lastMouseY >= this.topPos + this.windowHeight - 32 - 32
               && this.lastMouseY < this.topPos + this.windowHeight - 32
               && data.getCost() > 0) {
               tooltip = Items.CRAFTING_MATERIAL.getDefaultInstance().getTooltipLines(TooltipContext.of((Level)null), null, Default.NORMAL);
            }
         }
      }

      graphics.pose().pushPose();
      graphics.pose().translate(0.0F, 0.0F, 1024.0F);
      if (this.authenticating) {
         this.tickAuthentication();
         if (this.isBrowserOpen) {
            this.drawTextBox(graphics, Component.translatable("gui.immersive_furniture.authenticating_browser"));
         } else {
            this.drawTextBox(
               graphics,
               Component.translatable("gui.immersive_furniture.authenticating")
                  .append(Component.literal(" " + ".".repeat((int)(System.currentTimeMillis() / 500L % 4L))))
            );
         }
      }

      if (tooltip != null) {
         graphics.renderTooltip(this.font, tooltip, Optional.empty(), this.lastMouseX, this.lastMouseY);
      }

      graphics.pose().popPose();
      this.renderError(graphics, this.selected == null ? this.height / 2 : this.topPos + 9);
      graphics.pose().translate(0.0F, 0.0F, 1024.0F);
   }

   private boolean isTileHovered(int x, int y) {
      return this.lastMouseX >= this.getTileLeft(x)
         && this.lastMouseX < this.getTileRight(x)
         && this.lastMouseY >= this.getTileTop(y)
         && this.lastMouseY < this.getTileBottom(y);
   }

   private int getTileLeft(int x) {
      return this.leftPos + x * this.windowWidth / 4;
   }

   private int getTileRight(int x) {
      return this.leftPos + (x + 1) * this.windowWidth / 4;
   }

   private int getTileTop(int y) {
      return this.topPos + 38 + y * this.getGridHeight() / 2;
   }

   private int getTileBottom(int y) {
      return this.topPos + 38 + (y + 1) * this.getGridHeight() / 2;
   }

   private int getGridHeight() {
      return this.windowHeight - 38 - 28;
   }

   private boolean holdingShift() {
      long window = Minecraft.getInstance().getWindow().getWindow();
      return InputConstants.isKeyDown(window, 340) || InputConstants.isKeyDown(window, 344);
   }

   private boolean holdingCtrl() {
      long window = Minecraft.getInstance().getWindow().getWindow();
      return InputConstants.isKeyDown(window, 341) || InputConstants.isKeyDown(window, 345);
   }

   protected ImageButton addButton(int x, int y, int size, int u, int v, String tooltip, Runnable clicked) {
      ImageButton button = this.addRenderableWidget(
         new LegacyImageButton(
            x, y, size, size, u, v, size, TEXTURE, 256, 256, b -> clicked.run(), tooltip == null ? Component.literal("") : Component.translatable(tooltip)
         )
      );
      if (tooltip != null) {
         button.setTooltip(Tooltip.create(Component.translatable(tooltip)));
      }

      return button;
   }

   protected StateImageButton addToggleButton(int x, int y, int size, int u, int v, String tooltip, Consumer<StateImageButton> clicked) {
      StateImageButton button = this.addRenderableWidget(
         new StateImageButton(
            x,
            y,
            size,
            size,
            u,
            v,
            TEXTURE,
            256,
            256,
            b -> clicked.accept((StateImageButton)b),
            tooltip == null ? Component.literal("") : Component.translatable(tooltip)
         )
      );
      if (tooltip != null) {
         button.setTooltip(Tooltip.create(Component.translatable(tooltip)));
      }

      return button;
   }

   private void tickAuthentication() {
      if (!this.awaitingAuthentication) {
         this.awaitingAuthentication = true;
         CompletableFuture.runAsync(() -> {
            try {
               Response response = Auth.hasToken() ? API.request(API.HttpMethod.GET, IsAuthResponse.class, "v1/auth") : null;
               if (response instanceof IsAuthResponse authResponse) {
                  if (authResponse.authenticated()) {
                     this.authenticated = true;
                     this.authenticating = false;
                     this.isBrowserOpen = false;
                     this.clearError();
                     Minecraft.getInstance().execute(this::init);
                     Auth.saveToken();
                  } else {
                     Auth.clearToken();
                     if (!this.isBrowserOpen) {
                        this.setError("gui.immersive_furniture.is_auth_failed");
                        this.authenticating = false;
                     }
                  }
               } else {
                  if (response instanceof ErrorResponse errorResponse) {
                     Common.logger.warn("Failed to check authentication: {} {}", errorResponse.code(), errorResponse.message());
                  } else {
                     Common.logger.warn("Failed to check authentication: unexpected response {}", response);
                  }

                  this.setError("gui.immersive_furniture.is_auth_failed");
                  this.authenticating = false;
                  this.isBrowserOpen = false;
               }

               Thread.sleep(2000L);
            } catch (Exception e) {
               Common.logger.error("Failed to authenticate!", e);
            } finally {
               this.awaitingAuthentication = false;
            }
         });
      }
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (Screen.isPaste(keyCode) && this.minecraft != null && this.openLink(this.minecraft.keyboardHandler.getClipboard())) {
         return true;
      }

      if (this.selected != null || !this.searchBox.isFocused() || keyCode != 257 && keyCode != 335) {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }

      this.searchDebounceUntil = 0L;
      return true;
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.selected == null) {
         for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 2; y++) {
               int index = x + y * 4;
               if (index < this.furniture.size() && this.isTileHovered(x, y)) {
                  this.setSelected(this.furniture.get(index));
                  this.init();
                  return true;
               }
            }
         }
      }

      boolean handled = super.mouseClicked(mouseX, mouseY, button);
      if (this.selected == null && this.getFocused() != null && !this.children().contains(this.getFocused())) {
         this.setFocused(this.searchBox);
      }

      return handled;
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (this.selected != null) {
         if (button == 0) {
            this.previewYaw += (float)(dragX * 0.015F);
            this.previewPitch -= (float)(dragY * 0.015F);
         }

         return true;
      } else {
         return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }
   }

   private boolean openLink(String text) {
      String host = Config.getInstance().immersiveLibraryUrl.replaceFirst("^\\w+://", "").replaceFirst("/+$", "");
      Matcher matcher = Pattern.compile(Pattern.quote(host) + "/furniture/(\\d{1,9})\\b").matcher(text);
      if (!matcher.find()) {
         return false;
      }

      this.tab = ArtisansWorkstationLibraryScreen.Tab.GLOBAL;
      this.page = 0;
      this.similarTo = -1;
      this.shouldSearch = true;
      this.setSelected(ResourceLocation.fromNamespaceAndPath("library", matcher.group(1)));
      this.init();
      return true;
   }

   public void setSelected(ResourceLocation location) {
      this.selected = location;
      this.previewYaw = (float) (-Math.PI * 3.0 / 4.0);
      this.previewPitch = (float) (-Math.PI / 4);
   }

   private Component getSearchHint() {
      if (this.similarTo != -1) {
         return Component.translatable("gui.immersive_furniture.similar_to", new Object[]{this.similarToName})
            .withStyle(ChatFormatting.ITALIC)
            .withStyle(ChatFormatting.GRAY);
      } else {
         return this.tab == ArtisansWorkstationLibraryScreen.Tab.LOCAL ? SEARCH_HINT : LIBRARY_SEARCH_HINT;
      }
   }

   public void setTab(ArtisansWorkstationLibraryScreen.Tab tab) {
      this.tab = tab;
      this.page = 0;
      this.similarTo = -1;
      this.shouldSearch = true;
      this.init();
   }

   private void drawTextBox(GuiGraphics graphics, Component text) {
      int y = this.height / 2 - 32;
      graphics.fill(this.width / 2 - 115, y - 5, this.width / 2 + 115, y + 12, 1342177280);
      graphics.drawCenteredString(this.font, text, this.width / 2, y, -1);
   }

   private String getPlayerName() {
      return Minecraft.getInstance().player == null ? "Unknown" : Minecraft.getInstance().player.getGameProfile().getName();
   }

   private void search() {
      if (this.shouldSearch) {
         if (this.tab == ArtisansWorkstationLibraryScreen.Tab.LOCAL) {
            this.shouldSearch = false;
            DynamicAtlas.SCRATCH.clear();
            this.furniture = this.localFiles.stream().filter(l -> Utils.search(this.lastSearch, l.toString())).filter(l -> {
               FurnitureData data = FurnitureDataManager.getData(l);
               return this.tagFilter.equals("miscellaneous") || data == null || data.tag.equals(this.tagFilter);
            }).skip(this.page * 8L).limit(8L).toList();
         } else {
            if (this.awaitingSearch || System.currentTimeMillis() < this.searchDebounceUntil) {
               return;
            }

            this.shouldSearch = false;
            this.awaitingSearch = true;
            ArtisansWorkstationLibraryScreen.Tab requestTab = this.tab;
            Map<String, String> params = new HashMap<>(
               Map.of("order", this.order.key(), "descending", "true", "offset", String.valueOf(this.page * 8), "limit", String.valueOf(8))
            );
            if (this.tab == ArtisansWorkstationLibraryScreen.Tab.FAVORITES) {
               params.put("liked_by", "me");
            }

            if (this.tab == ArtisansWorkstationLibraryScreen.Tab.SUBMISSIONS) {
               params.put("author_id", "me");
            }

            if (this.similarTo != -1) {
               params.put("similar_to", String.valueOf(this.similarTo));
               params.put("order", "relevance");
            }

            List<String> terms = new LinkedList<>();
            if (!this.lastSearch.isBlank()) {
               terms.add(this.lastSearch);
            }

            if (!this.tagFilter.equals("miscellaneous")) {
               terms.add("#" + this.tagFilter);
            }

            if (!terms.isEmpty()) {
               params.put("q", String.join(",", terms));
            }

            CompletableFuture.runAsync(() -> {
               Response response = API.request(API.HttpMethod.GET, ContentListResponse.class, "v3/content/furniture", params);
               if (response instanceof ContentListResponse contentListResponse) {
                  Map<ResourceLocation, LiteContent> found = new LinkedHashMap<>();

                  for (LiteContent c : contentListResponse.contents()) {
                     found.put(ResourceLocation.fromNamespaceAndPath("library", c.content_id() + "." + c.version()), c);
                  }

                  List<ResourceLocation> foundFurniture = new LinkedList<>(found.keySet());
                  Minecraft.getInstance().execute(() -> {
                     if (this.tab == requestTab) {
                        this.libraryContents.putAll(found);
                        DynamicAtlas.SCRATCH.clear();
                        this.furniture = foundFurniture;
                        this.init();
                     }
                  });
               } else if (response instanceof ErrorResponse e && e.code() == 401) {
                  this.setError("gui.immersive_furniture.login_required");
               } else {
                  this.setError("gui.immersive_furniture.list_fetch_failed");
               }

               this.awaitingSearch = false;
            });
         }
      }
   }

   private void publish(FurnitureData data) {
      if (!this.uploading) {
         this.uploading = true;
         CompletableFuture.runAsync(
               () -> {
                  if (Auth.hasToken()) {
                     FurnitureModelFactory.bakeMissingTextures(data);
                     Set<String> tags = new LinkedHashSet<>(data.tags);
                     if (data.hasCategory()) {
                        tags.add(data.tag);
                     }

                     if (data.hasParticles()) {
                        tags.add("has_particles");
                     }

                     if (data.hasSounds()) {
                        tags.add("has_sounds");
                     }

                     if (data.canSit()) {
                        tags.add("can_sit");
                     }

                     if (data.canSleep()) {
                        tags.add("can_sleep");
                     }

                     if (data.hasDisplayItems()) {
                        tags.add("has_display_items");
                     }

                     if (data.getUniqueSolidStates().size() > 1) {
                        tags.add("has_states");
                     }

                     if (!data.dependencies.isEmpty()) {
                        tags.add("has_dependencies");
                     }

                     if (!data.sources.isEmpty()) {
                        tags.add("has_modded_textures");
                     }

                     if (data.inventorySize > 0) {
                        tags.add("has_inventory");
                     }

                     if (data.lightLevel > 0) {
                        tags.add("is_light_source");
                     }

                     tags.addAll(
                        data.elements
                           .stream()
                           .filter(e -> e.type == FurnitureData.ElementType.ELEMENT)
                           .map(e -> e.material.source.getPath())
                           .distinct()
                           .toList()
                     );
                     Response request = API.request(
                        data.contentid == -1 ? API.HttpMethod.POST : API.HttpMethod.PUT,
                        data.contentid == -1 ? ContentIdResponse.class : SuccessResponse.class,
                        data.contentid == -1 ? "v1/content/furniture" : "v1/content/furniture/" + data.contentid,
                        Map.of(),
                        Map.of("title", data.name, "meta", "{}", "data", new String(Base64.getEncoder().encode(Utils.toBytes(data.toTag()))), "tags", tags)
                     );
                     if (request instanceof ContentIdResponse response) {
                        data.contentid = response.contentid();
                        FurnitureDataManager.saveLocalFile(data);
                        this.selected = null;
                        Minecraft.getInstance().execute(() -> this.setTab(ArtisansWorkstationLibraryScreen.Tab.SUBMISSIONS));
                     } else if (request instanceof SuccessResponse) {
                        this.selected = null;
                        this.init();
                     } else if (request instanceof ErrorResponse response) {
                        if (response.code() == 428) {
                           this.setError("gui.immersive_furniture.upload_duplicate");
                        } else {
                           this.setError("gui.immersive_furniture.upload_failed");
                        }
                     }
                  }
               }
            )
            .whenComplete((result, throwable) -> {
               if (throwable != null) {
                  Common.logger.error("Failed to publish furniture", throwable);
                  this.setError("gui.immersive_furniture.upload_failed");
               }

               this.uploading = false;
            });
      }
   }

   private class AuthLinkScreen extends ConfirmLinkScreen {
      private final String authUrl;

      private AuthLinkScreen(String authUrl) {
         super(
            confirmed -> {},
            Component.translatable("gui.immersive_furniture.auth_link.title"),
            Component.translatable("gui.immersive_furniture.auth_link.message"),
            authUrl,
            CommonComponents.GUI_CANCEL,
            true
         );
         this.authUrl = authUrl;
      }

      protected void addButtons(int y) {
         this.addRenderableWidget(Button.builder(Component.translatable("chat.link.open"), button -> {
            Util.getPlatform().openUri(this.authUrl);
            Minecraft.getInstance().setScreen(ArtisansWorkstationLibraryScreen.this);
         }).bounds(this.width / 2 - 50 - 105, y, 100, 20).build());
         this.addRenderableWidget(Button.builder(Component.translatable("chat.copy"), button -> {
            this.copyToClipboard();
            Minecraft.getInstance().setScreen(ArtisansWorkstationLibraryScreen.this);
         }).bounds(this.width / 2 - 50, y, 100, 20).build());
         this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_CANCEL, button -> this.cancelAuthentication()).bounds(this.width / 2 - 50 + 105, y, 100, 20).build()
         );
      }

      public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
         if (keyCode == 256) {
            this.cancelAuthentication();
            return true;
         } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
         }
      }

      private void cancelAuthentication() {
         Auth.clearToken();
         ArtisansWorkstationLibraryScreen.this.authenticated = false;
         ArtisansWorkstationLibraryScreen.this.authenticating = false;
         ArtisansWorkstationLibraryScreen.this.isBrowserOpen = false;
         Minecraft.getInstance().setScreen(ArtisansWorkstationLibraryScreen.this);
      }
   }

   public enum SortingMode {
      DATE(88),
      LIKES(66),
      RECOMMENDATIONS(154),
      HOT(176),
      POPULAR(198);

      private final int u;

      SortingMode(int u) {
         this.u = u;
      }

      public ArtisansWorkstationLibraryScreen.SortingMode cycle() {
         return switch (this) {
            case DATE -> LIKES;
            case LIKES -> RECOMMENDATIONS;
            case RECOMMENDATIONS -> HOT;
            case HOT -> POPULAR;
            case POPULAR -> DATE;
         };
      }

      public int getU() {
         return this.u;
      }

      public String key() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }

   public enum Tab {
      LOCAL,
      GLOBAL,
      FAVORITES,
      SUBMISSIONS;
   }
}

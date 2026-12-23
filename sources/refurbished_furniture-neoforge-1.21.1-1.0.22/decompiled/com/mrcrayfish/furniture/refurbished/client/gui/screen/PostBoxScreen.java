package com.mrcrayfish.furniture.refurbished.client.gui.screen;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.furniture.refurbished.client.gui.widget.IconButton;
import com.mrcrayfish.furniture.refurbished.client.util.ScreenHelper;
import com.mrcrayfish.furniture.refurbished.inventory.PostBoxMenu;
import com.mrcrayfish.furniture.refurbished.mail.DeliveryResult;
import com.mrcrayfish.furniture.refurbished.mail.IMailbox;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageSendPackage;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;

public class PostBoxScreen extends AbstractContainerScreen<PostBoxMenu> {
   private static final Component MAILBOXES_LABEL = Utils.translation("gui", "mailboxes");
   private static final MutableComponent DEFAULT_MAILBOX_NAME = Utils.translation("gui", "default_mailbox_name");
   private static final MutableComponent UNKNOWN_MAILBOX_OWNER = Utils.translation("gui", "unknown_mailbox_owner");
   private static final ResourceLocation POST_BOX_TEXTURE = Utils.resource("textures/gui/container/post_box.png");
   private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/scroller");
   private static final ResourceLocation SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/scroller_disabled");
   private static final Map<UUID, PlayerInfo> PLAYER_INFO_CACHE = new HashMap<>();
   private static final int SCROLL_SPEED = 5;
   private static final int SCROLL_BAR_WIDTH = 6;
   private static final int SCROLL_BAR_HEIGHT = 27;
   private static final int MAILBOX_ENTRY_WIDTH = 85;
   private static final int MAILBOX_ENTRY_HEIGHT = 14;
   private static final int CONTAINER_LEFT = 8;
   private static final int CONTAINER_TOP = 34;
   private static final int CONTAINER_HEIGHT = 130;
   private static final int CONTAINER_WIDTH = 85;
   private static final int MAX_VISIBLE_ITEMS = Mth.ceil(9.285714285714286) + 1;
   private static final int MAX_RESPONSE_DISPLAY_TIME = 100;
   protected List<IMailbox> mailboxes = new ArrayList<>();
   protected IMailbox selected;
   protected EditBox searchEditBox;
   protected String query = "";
   protected MultiLineEditBox messageEditBox;
   protected Button sendButton;
   protected String message = "";
   protected int scroll;
   protected int clickedY = -1;
   @Nullable
   protected String responseTranslationKey;
   protected boolean responseSuccess;
   protected int responseTimer;

   public PostBoxScreen(PostBoxMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, Component.empty());
      this.imageWidth = 283;
      this.imageHeight = 172;
      this.inventoryLabelX = 113;
      this.inventoryLabelY = this.imageHeight - 93;
      this.updateSearchFilter();
   }

   protected void init() {
      super.init();
      this.addRenderableWidget(
         this.searchEditBox = new EditBox(this.font, this.leftPos + 8, this.topPos + 18, 92, 12, Utils.translation("gui", "search_mailboxes"))
      );
      this.searchEditBox.setHint(Utils.translation("gui", "search"));
      this.searchEditBox.setResponder(s -> {
         this.query = s;
         this.updateSearchFilter();
         this.scroll(0);
      });
      if (!this.query.isBlank()) {
         this.searchEditBox.setValue(this.query);
      }

      this.addRenderableWidget(
         this.messageEditBox = new MultiLineEditBox(
            this.font, this.leftPos + 118, this.topPos + 13, 116, 54, Utils.translation("gui", "enter_message"), Utils.translation("gui", "package_message")
         ) {
            protected void renderBorder(GuiGraphics graphics, int x, int y, int width, int height) {
            }

            protected boolean scrollbarVisible() {
               return false;
            }
         }
      );
      this.messageEditBox.setCharacterLimit(1024);
      this.messageEditBox.setValueListener(s -> this.message = s);
      if (!this.message.isBlank()) {
         this.messageEditBox.setValue(this.message);
      }

      this.addRenderableWidget(this.sendButton = new IconButton(this.leftPos + 284, this.topPos + 22, 20, 0, 18, 18, CommonComponents.EMPTY, btn -> {
         if (this.selected != null) {
            Network.getPlay().sendToServer(new MessageSendPackage(this.selected.getId(), this.message));
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
         }
      }));
      this.sendButton.setTooltip(Tooltip.create(Utils.translation("gui", "send")));
   }

   protected void containerTick() {
      if (this.responseTranslationKey != null) {
         this.responseTimer++;
         if (this.responseTimer == 100) {
            this.responseTranslationKey = null;
         }
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.sendButton.active = this.selected != null && !((PostBoxMenu)this.menu).getContainer().isEmpty();
      this.searchEditBox.setTextColor(this.searchEditBox.getValue().isEmpty() && !this.searchEditBox.isFocused() ? 7368816 : 14737632);
      super.render(graphics, mouseX, mouseY, partialTick);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      super.renderLabels(graphics, mouseX, mouseY);
      graphics.drawString(this.font, MAILBOXES_LABEL, this.titleLabelX, this.titleLabelY, -2039584, false);
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      graphics.blit(POST_BOX_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth + 25, this.imageHeight, 512, 256);
      graphics.enableScissor(this.leftPos + 8, this.topPos + 34, this.leftPos + 8 + 85, this.topPos + 34 + 130);
      int scroll = this.clampScroll(this.scroll + this.getDeltaScroll(mouseY));
      int startIndex = Mth.clamp(scroll / 14, 0, Math.max(0, this.mailboxes.size() - MAX_VISIBLE_ITEMS));
      int maxItems = Math.min(MAX_VISIBLE_ITEMS, this.mailboxes.size());

      for (int i = 0; i < maxItems; i++) {
         int entryIndex = startIndex + i;
         int entryX = this.leftPos + 8;
         int entryY = this.topPos + 34 + entryIndex * 14 - scroll;
         IMailbox mailbox = this.mailboxes.get(entryIndex);
         boolean selected = this.selected == mailbox;
         graphics.blit(POST_BOX_TEXTURE, entryX, entryY, 0.0F, selected ? 172.0F : 186.0F, 85, 14, 512, 256);
         Optional<GameProfile> optional = mailbox.getOwner();
         if (optional.isPresent()) {
            PlayerInfo info = this.getPlayerInfo(optional.get());
            PlayerFaceRenderer.draw(graphics, info.getSkin(), entryX + 3, entryY + 3, 8);
         }

         Component mailboxName = mailbox.getCustomName().filter(s -> !s.isBlank()).<Component>map(Component::literal).orElse(DEFAULT_MAILBOX_NAME);
         graphics.drawString(this.font, mailboxName, entryX + 15, entryY + 3, selected ? -171 : -1);
         if (this.isHovering(entryX - this.leftPos + 3, entryY - this.topPos + 3, 8, 8, mouseX, mouseY)) {
            Component ownerName = mailbox.getOwner().map(GameProfile::getName).<Component>map(Component::literal).orElse(UNKNOWN_MAILBOX_OWNER);
            this.setTooltipForNextRenderPass(ownerName);
         }
      }

      graphics.disableScissor();
      graphics.blitSprite(
         this.canScroll() ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE, this.leftPos + 8 + 85 + 1, this.topPos + 34 + this.getScrollBarOffset(mouseY), 6, 27
      );

      for (int j = 0; j < 3; j++) {
         for (int i = 0; i < 2; i++) {
            if (((PostBoxMenu)this.menu).getContainer().getItem(j * 2 + i).isEmpty()) {
               graphics.blit(POST_BOX_TEXTURE, this.leftPos + 235 + i * 18, this.topPos + 14 + j * 18, 85.0F, 172.0F, 16, 16, 512, 256);
            }
         }
      }

      if (this.responseTranslationKey != null && this.responseTimer < 100) {
         Component responseMessage = Component.translatable(this.responseTranslationKey);
         int contentWidth = this.font.width(responseMessage) + 4;
         int responseToastWidth = 4 + contentWidth + 3;
         int responseToastLeft = this.leftPos + this.imageWidth / 2 - responseToastWidth / 2;
         int responseToastTop = this.topPos - 22;
         PoseStack poseStack = graphics.pose();
         poseStack.pushPose();
         if (this.responseTimer < 5) {
            float frameTime = this.minecraft.getTimer().getGameTimeDeltaPartialTick(false);
            poseStack.translate(0.0F, (5.0F - (this.responseTimer + frameTime)) * 5.0F, 0.0F);
         } else if (100 - this.responseTimer < 5) {
            float frameTime = this.minecraft.getTimer().getGameTimeDeltaPartialTick(false);
            float offset = 5.0F - (100.0F - (this.responseTimer + frameTime));
            poseStack.translate(0.0F, offset * 5.0F, 0.0F);
         }

         graphics.enableScissor(responseToastLeft, this.topPos - 22, responseToastLeft + responseToastWidth, this.topPos);
         int toastU = this.responseSuccess ? 8 : 0;
         graphics.blit(POST_BOX_TEXTURE, responseToastLeft, responseToastTop, toastU, 200.0F, 4, 18, 512, 256);
         graphics.blit(POST_BOX_TEXTURE, responseToastLeft + 4, responseToastTop, contentWidth, 18, toastU + 4, 200.0F, 1, 18, 512, 256);
         graphics.blit(POST_BOX_TEXTURE, responseToastLeft + 4 + contentWidth, responseToastTop, toastU + 5, 200.0F, 3, 18, 512, 256);
         graphics.drawString(this.font, responseMessage, responseToastLeft + 6, responseToastTop + 5, -1);
         graphics.disableScissor();
         poseStack.popPose();
      }

      if (this.isHovering(91, 5, 10, 10, mouseX, mouseY)) {
         this.setTooltipForNextRenderPass(
            ScreenHelper.createMultilineTooltip(
                  List.of(Utils.translation("gui", "how_to").withStyle(ChatFormatting.GOLD), Utils.translation("gui", "post_box_info"))
               )
               .toCharSequence(this.minecraft)
         );
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         this.setFocused(null);
         if (this.isHovering(8, 34, 85, 130, mouseX, mouseY)) {
            int relativeMouseY = (int)(mouseY - this.topPos - 34.0);
            int clickedIndex = (this.scroll + relativeMouseY) / 14;
            if (clickedIndex >= 0 && clickedIndex < this.mailboxes.size()) {
               IMailbox mailbox = this.mailboxes.get(clickedIndex);
               this.selected = this.selected != mailbox ? mailbox : null;
               this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PUT, 1.0F, 1.0F));
               this.sendButton.active = this.selected != null;
               return true;
            }
         }

         if (this.isHovering(94, 34 + this.getScrollBarOffset((int)mouseY), 6, 27, mouseX, mouseY)) {
            this.clickedY = (int)mouseY;
            return true;
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (button == 0 && this.clickedY >= 0) {
         this.scroll(this.getDeltaScroll((int)mouseY));
         this.clickedY = -1;
      }

      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean keyPressed(int key, int scanCode, int modifiers) {
      if (this.searchEditBox.isFocused()) {
         return this.searchEditBox.keyPressed(key, scanCode, modifiers);
      } else {
         return this.messageEditBox.isFocused() ? this.messageEditBox.keyPressed(key, scanCode, modifiers) : super.keyPressed(key, scanCode, modifiers);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
      if (this.isHovering(8, 34, 85, 130, mouseX, mouseY)) {
         this.scroll((int)(-5.0 * deltaY));
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
      }
   }

   private void scroll(int amount) {
      this.scroll = this.clampScroll(this.scroll + amount);
   }

   private int clampScroll(int scroll) {
      return Mth.clamp(scroll, 0, this.getMaxScroll());
   }

   private int getMaxScroll() {
      return Math.max(this.mailboxes.size() * 14 - 130, 0);
   }

   private boolean canScroll() {
      return this.getMaxScroll() > 0;
   }

   private int getScrollBarOffset(int mouseY) {
      int scroll = this.clampScroll(this.scroll + this.getDeltaScroll(mouseY));
      return (int)(103.0 * ((double)scroll / this.getMaxScroll()));
   }

   private int getDeltaScroll(int mouseY) {
      if (this.clickedY != -1) {
         double pixelsPerScroll = 103.0 / this.getMaxScroll();
         return (int)((mouseY - this.clickedY) / pixelsPerScroll);
      } else {
         return 0;
      }
   }

   private void updateSearchFilter() {
      List<IMailbox> filteredMailboxes = ((PostBoxMenu)this.menu)
         .getMailboxes()
         .stream()
         .filter(mailbox -> {
            if (this.query.startsWith("@")) {
               String ownerName = mailbox.getOwner().<String>map(GameProfile::getName).orElse("Unknown");
               return StringUtils.containsIgnoreCase(ownerName, this.query.substring(1));
            } else {
               String mailboxName = mailbox.getCustomName().orElse("Mailbox");
               return StringUtils.containsIgnoreCase(mailboxName, this.query);
            }
         })
         .sorted(
            Comparator.<IMailbox, String>comparing(mailbox -> mailbox.getOwner().map(GameProfile::getName).orElse("Unknown"))
               .thenComparing(mailbox -> mailbox.getCustomName().orElse("Mailbox"))
         )
         .toList();
      this.mailboxes.clear();
      this.mailboxes.addAll(filteredMailboxes);
   }

   private PlayerInfo getPlayerInfo(GameProfile profile) {
      if (this.minecraft != null) {
         ClientPacketListener listener = this.minecraft.getConnection();
         if (listener != null) {
            PlayerInfo info = listener.getPlayerInfo(profile.getId());
            if (info != null) {
               return info;
            }
         }
      }

      return PLAYER_INFO_CACHE.computeIfAbsent(profile.getId(), uuid -> new PlayerInfo(profile, false));
   }

   public void showResponse(DeliveryResult result) {
      result.message().ifPresent(key -> {
         this.responseSuccess = result.success();
         this.responseTranslationKey = key;
         this.responseTimer = 0;
      });
   }

   public void clearMessage() {
      this.messageEditBox.setValue("");
   }
}

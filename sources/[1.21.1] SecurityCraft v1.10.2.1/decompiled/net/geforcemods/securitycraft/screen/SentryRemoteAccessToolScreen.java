package net.geforcemods.securitycraft.screen;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.components.NamedPositions;
import net.geforcemods.securitycraft.entity.sentry.Sentry;
import net.geforcemods.securitycraft.items.SentryRemoteAccessToolItem;
import net.geforcemods.securitycraft.network.server.RemoveSentryFromSRAT;
import net.geforcemods.securitycraft.network.server.SetSentryMode;
import net.geforcemods.securitycraft.screen.components.IToggleableButton;
import net.geforcemods.securitycraft.screen.components.TextHoverChecker;
import net.geforcemods.securitycraft.screen.components.TogglePictureButton;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;

public class SentryRemoteAccessToolScreen extends Screen {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/gui/container/srat.png");
   private static final ResourceLocation CAMOUFLAGE_SPRITE = SecurityCraft.resLoc("sentry/camouflage");
   private static final ResourceLocation AGGRESSIVE_SPRITE = SecurityCraft.resLoc("sentry/aggressive");
   private static final ResourceLocation IDLE_SPRITE = SecurityCraft.resLoc("sentry/idle");
   private static final ResourceLocation ATTACK_HOSTILE_AND_PLAYERS_SPRITE = SecurityCraft.resLoc("sentry/attack_hostile_and_players");
   private static final ResourceLocation ATTACK_HOSTILE_SPRITE = SecurityCraft.resLoc("sentry/attack_hostile");
   private static final ResourceLocation ATTACK_PLAYERS_SPRITE = SecurityCraft.resLoc("sentry/attack_players");
   private final Component modifyAll = Utils.localize("gui.securitycraft:srat.modifyAll");
   private ItemStack srat;
   private Button[][] guiButtons = new Button[12][3];
   private Button[] guiButtonsGlobal = new Button[3];
   private static final int MODE = 0;
   private static final int TARGETS = 1;
   private static final int UNBIND = 2;
   private int xSize = 440;
   private int ySize = 215;
   private int leftPos;
   private int topPos;
   private List<TextHoverChecker> hoverCheckers = new ArrayList<>();
   private final Component notBound = Utils.localize("gui.securitycraft:srat.notBound");
   private final Component[] lines = new Component[12];
   private final int[] lengths = new int[12];

   public SentryRemoteAccessToolScreen(ItemStack item) {
      super(item.getHoverName());
      this.srat = item;
   }

   public void init() {
      super.init();
      this.leftPos = (this.width - this.xSize) / 2;
      this.topPos = (this.height - this.ySize) / 2;
      int startX = (this.width - this.xSize) / 2;
      int startY = (this.height - this.ySize) / 2;
      int paddingX = 22;
      int paddingY = 50;
      int id = 0;
      boolean foundSentry = false;
      this.hoverCheckers.clear();

      for (int i = 0; i < 12; i++) {
         int x = i / 6 * this.xSize / 2;
         int y = (i % 6 + 1) * 25 + paddingY;
         int btnY = startY + y - 48;

         for (int j = 0; j < 3; j++) {
            int btnX = startX + j * paddingX + 147 + x;
            int sentry = id / 3;
            int type = id % 3;
            int index = id++;
            switch (j) {
               case 0:
                  this.guiButtons[i][j] = new TogglePictureButton(
                     btnX, btnY, 20, 20, 2, 16, 16, 3, b -> this.buttonClicked(b, sentry, type), CAMOUFLAGE_SPRITE, AGGRESSIVE_SPRITE, IDLE_SPRITE
                  );
                  this.guiButtons[i][j].active = false;
                  break;
               case 1:
                  this.guiButtons[i][j] = new TogglePictureButton(
                     btnX,
                     btnY,
                     20,
                     20,
                     2,
                     16,
                     16,
                     3,
                     b -> this.buttonClicked(b, sentry, type),
                     ATTACK_HOSTILE_AND_PLAYERS_SPRITE,
                     ATTACK_HOSTILE_SPRITE,
                     ATTACK_PLAYERS_SPRITE
                  );
                  this.guiButtons[i][j].active = false;
                  break;
               case 2:
                  this.guiButtons[i][j] = new Button(btnX, btnY, 20, 20, Component.literal("X"), b -> this.unbindButtonClicked(index), Button.DEFAULT_NARRATION);
                  this.guiButtons[i][j].active = false;
                  break;
               default:
                  throw new IllegalArgumentException("Sentry actions can only range from 0-2 (inclusive)");
            }

            this.addRenderableWidget(this.guiButtons[i][j]);
         }

         NamedPositions.Entry entry = this.getSentryEntry(i);
         if (entry == null) {
            this.lines[i] = this.notBound;
         } else {
            GlobalPos globalPos = entry.globalPos();
            BlockPos sentryPos = globalPos.pos();
            Level level = this.minecraft.level;
            Component sentryName = null;
            if (entry.name().isPresent()) {
               sentryName = Component.literal(entry.name().get());
            }

            this.lines[i] = Utils.getFormattedCoordinates(sentryPos);
            this.guiButtons[i][2].active = true;
            if (globalPos.dimension().equals(level.dimension()) && level.isLoaded(sentryPos)) {
               List<Sentry> sentries = level.getEntitiesOfClass(Sentry.class, new AABB(sentryPos));
               if (!sentries.isEmpty()) {
                  Sentry sentry = sentries.get(0);
                  if (sentry.isOwnedBy(this.minecraft.player)) {
                     Sentry.SentryMode mode = sentry.getMode();
                     if (sentryName == null && sentry.hasCustomName()) {
                        sentryName = sentry.getCustomName();
                     }

                     this.guiButtons[i][0].active = true;
                     this.guiButtons[i][1].active = mode != Sentry.SentryMode.IDLE;
                     this.guiButtons[i][2].active = true;
                     ((TogglePictureButton)this.guiButtons[i][0]).setCurrentIndex(mode.ordinal() / 3);
                     ((TogglePictureButton)this.guiButtons[i][1]).setCurrentIndex(mode.ordinal() % 3);
                     this.updateModeButtonTooltip(this.guiButtons[i][0]);
                     this.updateTargetsButtonTooltip(this.guiButtons[i][1]);
                     this.guiButtons[i][2].setTooltip(Tooltip.create(Utils.localize("gui.securitycraft:srat.unbind")));
                     foundSentry = true;
                  }
               }
            }

            if (sentryName != null) {
               int nameWidth = this.font.width(sentryName);
               int nameX = startX + this.xSize / 4 - nameWidth + 33 + i / 6 * this.xSize / 2;
               TextHoverChecker posTooltipText = new TextHoverChecker(btnY, btnY + 20, nameX, nameX + nameWidth + 2, this.lines[i]);
               this.lines[i] = sentryName;
               this.hoverCheckers.add(posTooltipText);
            }

            if (!foundSentry) {
               for (int j = 0; j < 2; j++) {
                  this.guiButtons[i][j].setTooltip(Tooltip.create(Utils.localize("gui.securitycraft:srat.outOfRange")));
               }

               this.guiButtons[i][2].setTooltip(Tooltip.create(Utils.localize("gui.securitycraft:srat.unbind")));
            }
         }

         this.lengths[i] = this.font.width(this.lines[i]);
      }

      this.guiButtonsGlobal[0] = new TogglePictureButton(
         startX + 260, startY + 188, 20, 20, 2, 16, 16, 3, this::globalModeButtonClicked, CAMOUFLAGE_SPRITE, AGGRESSIVE_SPRITE, IDLE_SPRITE
      );
      this.guiButtonsGlobal[1] = new TogglePictureButton(
         startX + 22 + 260,
         startY + 188,
         20,
         20,
         2,
         16,
         16,
         3,
         this::globalTargetsButtonClicked,
         ATTACK_HOSTILE_AND_PLAYERS_SPRITE,
         ATTACK_HOSTILE_SPRITE,
         ATTACK_PLAYERS_SPRITE
      );
      this.guiButtonsGlobal[2] = new Button(
         startX + 44 + 260, startY + 188, 20, 20, Component.literal("X"), this::globalUnbindButtonClicked, Button.DEFAULT_NARRATION
      );

      for (int j = 0; j < 3; j++) {
         this.guiButtonsGlobal[j].active = foundSentry;
         this.addRenderableWidget(this.guiButtonsGlobal[j]);
      }

      this.updateModeButtonTooltip(this.guiButtonsGlobal[0]);
      this.updateTargetsButtonTooltip(this.guiButtonsGlobal[1]);
      this.guiButtonsGlobal[2].setTooltip(Tooltip.create(Utils.localize("gui.securitycraft:srat.unbind")));
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      guiGraphics.drawString(this.font, this.title, this.leftPos + this.xSize / 2 - this.font.width(this.title) / 2, this.topPos + 6, 4210752, false);

      for (int i = 0; i < 12; i++) {
         guiGraphics.drawString(
            this.font,
            this.lines[i],
            this.leftPos + this.xSize / 4 - this.lengths[i] + 35 + i / 6 * this.xSize / 2,
            this.topPos + i % 6 * 25 + 33,
            4210752,
            false
         );
      }

      guiGraphics.drawString(this.font, this.modifyAll, this.leftPos + this.xSize / 2 - this.font.width(this.modifyAll) + 25, this.topPos + 194, 4210752, false);

      for (TextHoverChecker chc : this.hoverCheckers) {
         if (chc != null && chc.checkHover(mouseX, mouseY)) {
            guiGraphics.renderTooltip(this.font, chc.getName(), mouseX, mouseY);
            break;
         }
      }
   }

   public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderTransparentBackground(guiGraphics);
      guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.xSize, this.ySize, 512, 256);
   }

   protected SetSentryMode.Info performSingleAction(int sentry, int mode, int targets) {
      NamedPositions.Entry entry = this.getSentryEntry(sentry);
      if (entry != null && entry.globalPos() != null) {
         List<Sentry> sentries = Minecraft.getInstance().player.level().getEntitiesOfClass(Sentry.class, new AABB(entry.globalPos().pos()));
         if (!sentries.isEmpty()) {
            int resultingMode = Math.clamp(targets + mode * 3, 0, 6);
            this.guiButtons[sentry][1].active = Sentry.SentryMode.values()[resultingMode] != Sentry.SentryMode.IDLE;
            sentries.get(0).toggleMode(Minecraft.getInstance().player, resultingMode, false);
            this.updateModeButtonTooltip(this.guiButtons[sentry][0]);
            this.updateTargetsButtonTooltip(this.guiButtons[sentry][1]);
            return new SetSentryMode.Info(sentries.get(0).blockPosition(), resultingMode);
         }
      }

      return null;
   }

   private void unbindButtonClicked(int id) {
      this.unbindSentry(id / 3);
   }

   private void globalUnbindButtonClicked(Button button) {
      for (int i = 0; i < 12; i++) {
         this.unbindSentry(i);
      }
   }

   private void unbindSentry(int sentry) {
      NamedPositions.Entry entry = this.getSentryEntry(sentry);
      if (entry != null && entry.globalPos() != null) {
         this.removeTagFromToolAndUpdate(this.srat, entry.globalPos());
      }

      for (int i = 0; i < 3; i++) {
         this.guiButtons[sentry][i].active = false;
         this.guiButtons[sentry][i].setTooltip(null);
      }

      for (int i = 0; i < this.guiButtons.length; i++) {
         if (this.guiButtons[i][2].active) {
            return;
         }
      }

      for (int i = 0; i < 3; i++) {
         this.guiButtonsGlobal[i].active = false;
         this.guiButtonsGlobal[i].setTooltip(null);
      }
   }

   private void buttonClicked(Button button, int sentry, int type) {
      int mode = ((TogglePictureButton)button).getCurrentIndex();
      int targets = mode;
      if (type == 0) {
         targets = ((TogglePictureButton)this.guiButtons[sentry][1]).getCurrentIndex();
      } else if (type == 1) {
         mode = ((TogglePictureButton)this.guiButtons[sentry][0]).getCurrentIndex();
      }

      this.sendUpdates(Arrays.asList(this.performSingleAction(sentry, mode, targets)));
   }

   protected void globalModeButtonClicked(Button button) {
      List<SetSentryMode.Info> sentriesToUpdate = new ArrayList<>();

      for (int i = 0; i < this.guiButtons.length; i++) {
         TogglePictureButton modeButton = (TogglePictureButton)this.guiButtons[i][0];
         if (this.getSentryEntry(i) != null) {
            int sentry = i;
            int mode = ((TogglePictureButton)button).getCurrentIndex();
            int targets = ((TogglePictureButton)this.guiButtons[sentry][1]).getCurrentIndex();
            modeButton.setCurrentIndex(mode);
            sentriesToUpdate.add(this.performSingleAction(sentry, mode, targets));
         }
      }

      this.sendUpdates(sentriesToUpdate);
      this.updateModeButtonTooltip(this.guiButtonsGlobal[0]);
   }

   protected void globalTargetsButtonClicked(Button button) {
      List<SetSentryMode.Info> sentriesToUpdate = new ArrayList<>();

      for (int i = 0; i < this.guiButtons.length; i++) {
         TogglePictureButton targetsButton = (TogglePictureButton)this.guiButtons[i][1];
         if (this.getSentryEntry(i) != null) {
            int sentry = i;
            int mode = ((TogglePictureButton)this.guiButtons[sentry][0]).getCurrentIndex();
            int targets = ((TogglePictureButton)button).getCurrentIndex();
            targetsButton.setCurrentIndex(targets);
            sentriesToUpdate.add(this.performSingleAction(sentry, mode, targets));
         }
      }

      this.sendUpdates(sentriesToUpdate);
      this.updateTargetsButtonTooltip(this.guiButtonsGlobal[1]);
   }

   private void sendUpdates(List<SetSentryMode.Info> sentriesToUpdate) {
      PacketDistributor.sendToServer(new SetSentryMode(sentriesToUpdate), new CustomPacketPayload[0]);
   }

   private NamedPositions.Entry getSentryEntry(int sentry) {
      if (this.srat.getItem() == SCContent.SENTRY_REMOTE_ACCESS_TOOL.get()) {
         NamedPositions positions = (NamedPositions)this.srat.get(SCContent.BOUND_SENTRIES);
         if (positions != null && sentry >= 0 && sentry < 12) {
            return positions.positions().get(sentry);
         }
      }

      return null;
   }

   private void removeTagFromToolAndUpdate(ItemStack stack, GlobalPos pos) {
      ((NamedPositions)stack.getOrDefault(SCContent.BOUND_SENTRIES, SentryRemoteAccessToolItem.DEFAULT_NAMED_POSITIONS))
         .remove(SCContent.BOUND_SENTRIES, stack, pos);
      PacketDistributor.sendToServer(new RemoveSentryFromSRAT(pos), new CustomPacketPayload[0]);
   }

   private void updateModeButtonTooltip(Button button) {
      button.setTooltip(Tooltip.create(switch (((IToggleableButton)button).getCurrentIndex()) {
         case 0 -> Utils.localize("gui.securitycraft:srat.mode2");
         case 1 -> Utils.localize("gui.securitycraft:srat.mode1");
         case 2 -> Utils.localize("gui.securitycraft:srat.mode3");
         default -> Utils.localize("gui.securitycraft:srat.mode2");
      }));
   }

   private void updateTargetsButtonTooltip(Button button) {
      button.setTooltip(Tooltip.create(switch (((IToggleableButton)button).getCurrentIndex()) {
         case 0 -> Utils.localize("gui.securitycraft:srat.targets1");
         case 1 -> Utils.localize("gui.securitycraft:srat.targets2");
         case 2 -> Utils.localize("gui.securitycraft:srat.targets3");
         default -> Utils.localize("gui.securitycraft:srat.targets1");
      }));
   }

   public boolean isPauseScreen() {
      return false;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }
}

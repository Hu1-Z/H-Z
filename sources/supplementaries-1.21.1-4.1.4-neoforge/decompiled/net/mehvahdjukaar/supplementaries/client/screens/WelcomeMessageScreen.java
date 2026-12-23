package net.mehvahdjukaar.supplementaries.client.screens;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList.Entry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

public class WelcomeMessageScreen extends Screen {
   private static final Component OF_TEXT = Component.translatable("gui.supplementaries.optifine.message");
   private static final Component OF_URL = Component.translatable("gui.supplementaries.optifine.suggestions")
      .withStyle(
         Style.EMPTY
            .withColor(ChatFormatting.GOLD)
            .applyFormat(ChatFormatting.UNDERLINE)
            .withClickEvent(new ClickEvent(Action.OPEN_URL, "https://optifine.alternatives.lambdaurora.dev/"))
      );
   private static final Component OF_TITLE = Component.translatable("gui.supplementaries.optifine.title")
      .withStyle(ChatFormatting.RED)
      .withStyle(ChatFormatting.BOLD);
   private static final Component AM_TEXT = Component.translatable("gui.supplementaries.amendments.message");
   private static final Component AM_URL = Component.translatable("gui.supplementaries.amendments.suggestions")
      .withStyle(
         Style.EMPTY
            .withColor(ChatFormatting.GREEN)
            .applyFormat(ChatFormatting.UNDERLINE)
            .withClickEvent(new ClickEvent(Action.OPEN_URL, "https://legacy.curseforge.com/minecraft/mc-mods/amendments"))
      );
   private static final Component IM_TITLE = Component.translatable("gui.supplementaries.incompatible_mods.title")
      .withStyle(ChatFormatting.GOLD)
      .withStyle(ChatFormatting.BOLD);
   private static final Component VOXY_URL = Component.literal("Voxy: see the issue HERE")
      .withStyle(
         Style.EMPTY
            .withColor(ChatFormatting.GOLD)
            .applyFormat(ChatFormatting.UNDERLINE)
            .withClickEvent(new ClickEvent(Action.OPEN_URL, "https://github.com/MCRcortex/voxy/issues/727"))
      );
   public static final ArrayList<String> MODS_WITH_KNOWN_ISSUES = new ArrayList<>(PlatHelper.getPlatform().isFabric() ? List.of("voxy") : List.of());
   private static final String IM_LIST_TEXT = MODS_WITH_KNOWN_ISSUES.stream().filter(PlatHelper::isModLoaded).collect(Collectors.joining(", "));
   private final Screen lastScreen;
   private final Component text;
   @Nullable
   private final Component url;
   private final Runnable onTurnOff;
   private int ticksUntilEnable;
   private MultiLineLabel message = MultiLineLabel.EMPTY;
   private MultiLineLabel suggestions = MultiLineLabel.EMPTY;
   private Button exitButton;
   private Button disaleButton;

   public WelcomeMessageScreen(Screen screen, int ticksUntilEnable, Component title, Component text, @Nullable Component url, Runnable onTurnOff) {
      super(title);
      this.lastScreen = screen;
      this.ticksUntilEnable = ticksUntilEnable;
      this.text = text;
      this.url = url;
      this.onTurnOff = onTurnOff;
   }

   public static WelcomeMessageScreen createOptifine(Screen screen) {
      return new WelcomeMessageScreen(screen, 200, OF_TITLE, OF_TEXT, OF_URL, ClientConfigs::disableOfWarn);
   }

   public static WelcomeMessageScreen createIncompatibleMods(Screen screen) {
      return new WelcomeMessageScreen(
         screen,
         60,
         IM_TITLE,
         Component.translatable("gui.supplementaries.incompatible_mods.message", new Object[]{Component.literal(IM_LIST_TEXT).withStyle(ChatFormatting.RED)}),
         PlatHelper.isModLoaded("voxy") ? VOXY_URL : null,
         ClientConfigs::disableIncompatWarn
      );
   }

   public static boolean hasIncompat() {
      for (String s : MODS_WITH_KNOWN_ISSUES) {
         if (PlatHelper.isModLoaded(s)) {
            return true;
         }
      }

      return false;
   }

   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(new Component[]{super.getNarrationMessage(), this.text});
   }

   protected void init() {
      super.init();
      this.exitButton = (Button)this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_PROCEED, pressed -> Minecraft.getInstance().setScreen(this.lastScreen))
            .bounds(this.width / 2 + 5, this.height * 5 / 6, 150, 20)
            .build()
      );
      this.exitButton.active = false;
      this.disaleButton = (Button)this.addRenderableWidget(Button.builder(Component.translatable("gui.supplementaries.welcome_screen.turn_off"), pressed -> {
         Minecraft.getInstance().setScreen(this.lastScreen);
         this.onTurnOff.run();
      }).bounds(this.width / 2 - 155, this.height * 5 / 6, 150, 20).build());
      this.disaleButton.active = false;
      this.message = MultiLineLabel.create(this.font, this.text, this.width - 50);
      this.suggestions = this.url == null ? MultiLineLabel.EMPTY : MultiLineLabel.create(this.font, this.url, this.width - 50);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      super.render(graphics, mouseX, mouseY, partialTicks);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 30, -1);
      this.message.renderCentered(graphics, this.width / 2, 55);
      this.suggestions.renderCentered(graphics, this.width / 2, 180);
   }

   public void tick() {
      super.tick();
      if (--this.ticksUntilEnable <= 0) {
         this.exitButton.active = true;
         this.disaleButton.active = true;
      }
   }

   public boolean shouldCloseOnEsc() {
      return this.ticksUntilEnable <= 0;
   }

   public void onClose() {
      Minecraft.getInstance().setScreen(this.lastScreen);
   }

   public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
      if (pMouseY > 180.0 && pMouseY < 190.0 && this.url != null) {
         Style style = this.getClickedComponentStyleAt((int)pMouseX);
         if (this.url != null && style != null && style.getClickEvent() != null && style.getClickEvent().getAction() == Action.OPEN_URL) {
            this.handleComponentClicked(style);
            return false;
         }
      }

      return super.mouseClicked(pMouseX, pMouseY, pButton);
   }

   @Nullable
   private Style getClickedComponentStyleAt(int xPos) {
      int wid = Minecraft.getInstance().font.width(this.url);
      int left = this.width / 2 - wid / 2;
      int right = this.width / 2 + wid / 2;
      return xPos >= left && xPos <= right ? Minecraft.getInstance().font.getSplitter().componentStyleAtWidth(this.url, xPos - left) : null;
   }

   public static Screen setup(Screen newScreen) {
      boolean unfunny = ClientConfigs.General.UNFUNNY.get();
      if (MiscUtils.Festivity.compute().isAprilsFool()) {
         newScreen = new WelcomeMessageScreen.HiScreen(newScreen, unfunny);
      }

      return newScreen;
   }

   private static class HiScreen extends Screen {
      private final Screen parent;
      private final boolean isEvenFunnier;
      private Component errorHeader;

      public HiScreen(Screen parent, boolean isEvenFunnier) {
         super(Component.literal("Loading Error"));
         this.parent = parent;
         this.isEvenFunnier = isEvenFunnier;
      }

      public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
         guiGraphics.fillGradient(0, 0, this.width, this.height, -12574688, -11530224);
      }

      public boolean shouldCloseOnEsc() {
         return false;
      }

      public void init() {
         super.init();
         this.clearWidgets();
         List<Component> modLoadErrors = List.of(
            Component.literal(
               "Supplementaries (suslementaries) has done messed up :(\n"
                  + ChatFormatting.GRAY
                  + (
                     this.isEvenFunnier
                        ? "net.mehvahdjukaar.supplementaries.code_that_makes_the_game_crash.GameIsKilException"
                        : "net.mehvahdjukaar.supplementaries.code_that_purposefully_crashes_modpack.GameIsKillException"
                  )
                  + ": Something went wrong! Too bad!"
            )
         );
         this.errorHeader = Component.literal(ChatFormatting.RED + "Error loading mods\n0 errors have occurred during mod loading!" + ChatFormatting.RESET);
         int yOffset = 46;
         this.addRenderableWidget(
            new WelcomeMessageScreen.HiScreen.FakeButton(50, this.height - yOffset, this.width / 2 - 55, 20, Component.literal("Open Mods Folder"))
         );
         this.addRenderableWidget(
            new WelcomeMessageScreen.HiScreen.FakeButton(this.width / 2 + 5, this.height - yOffset, this.width / 2 - 55, 20, Component.literal("Open log file"))
         );
         this.addRenderableWidget(
            new WelcomeMessageScreen.HiScreen.FakeButton(50, this.height - 24, this.width / 2 - 55, 20, Component.literal("Open crash report"))
         );
         this.addRenderableWidget(
            new WelcomeMessageScreen.HiScreen.FakeButton(this.width / 2 + 5, this.height - 24, this.width / 2 - 55, 20, Component.literal("Quit Game"))
         );
         WelcomeMessageScreen.HiScreen.LoadingEntryList entryList = new WelcomeMessageScreen.HiScreen.LoadingEntryList(modLoadErrors);
         this.addRenderableWidget(entryList);
         this.setFocused(entryList);
      }

      public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
         super.render(guiGraphics, mouseX, mouseY, partialTick);
         this.drawMultiLineCenteredString(guiGraphics, this.font, this.errorHeader, this.width / 2, 10);
      }

      private void drawMultiLineCenteredString(GuiGraphics guiGraphics, Font fr, Component str, int x, int y) {
         for (FormattedCharSequence s : fr.split(str, this.width)) {
            guiGraphics.drawString(fr, s, (int)(x - fr.width(s) / 2.0), y, -1, true);
            y += 9;
         }
      }

      private class FakeButton extends Button {
         public FakeButton(int i, int i1, int i2, int i3, MutableComponent translatable) {
            super(i, i1, i2, i3, translatable, b -> Minecraft.getInstance().setScreen(HiScreen.this.parent), DEFAULT_NARRATION);
         }
      }

      public class LoadingEntryList extends ObjectSelectionList<WelcomeMessageScreen.HiScreen.LoadingEntryList.LoadingMessageEntry> {
         LoadingEntryList(final List<Component> errors) {
            super(
               HiScreen.this.minecraft,
               HiScreen.this.parent.width,
               HiScreen.this.parent.height - 85,
               35,
               errors.stream().mapToInt(error -> HiScreen.this.font.split(error, HiScreen.this.parent.width - 20).size()).max().orElse(0) * 9 + 8
            );
            errors.forEach(e -> this.addEntry(new WelcomeMessageScreen.HiScreen.LoadingEntryList.LoadingMessageEntry(e)));
         }

         protected int getScrollbarPosition() {
            return this.getRight() - 6;
         }

         public int getRowWidth() {
            return this.width - 15;
         }

         public class LoadingMessageEntry extends Entry<WelcomeMessageScreen.HiScreen.LoadingEntryList.LoadingMessageEntry> {
            private final Component message;
            private final boolean center;

            LoadingMessageEntry(final Component message) {
               this(message, false);
            }

            LoadingMessageEntry(final Component message, final boolean center) {
               this.message = Objects.requireNonNull(message);
               this.center = center;
            }

            public Component getNarration() {
               return Component.translatable("narrator.select", new Object[]{this.message});
            }

            public void render(
               GuiGraphics guiGraphics,
               int entryIdx,
               int top,
               int left,
               int entryWidth,
               int entryHeight,
               int mouseX,
               int mouseY,
               boolean p_194999_5_,
               float partialTick
            ) {
               Font font = Minecraft.getInstance().font;
               List<FormattedCharSequence> strings = font.split(this.message, LoadingEntryList.this.width - 20);
               int y = top + 2;

               for (FormattedCharSequence string : strings) {
                  if (this.center) {
                     guiGraphics.drawString(font, string, (int)(left + (LoadingEntryList.this.width - font.width(string)) / 2.0F), y, -1, false);
                  } else {
                     guiGraphics.drawString(font, string, left + 5, y, -1, false);
                  }

                  y += 9;
               }
            }
         }
      }
   }
}

package frontline.combat.fcp.client.screen;

import com.mojang.logging.LogUtils;
import frontline.combat.fcp.FCPConfig;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT, bus = Bus.GAME)
public class DisclaimerScreen extends Screen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String TERMS_VERSION = "v1";
   private static final long PROCEED_DELAY_MS = 3000L;
   private static final int LINE_HEIGHT = 11;
   private static final int BOX_PAD = 4;
   private static final float TITLE_SCALE = 1.75F;
   private static final int TITLE_GAP = 12;
   private static final int CHECK_GAP = 10;
   private static final int BUTTON_GAP = 6;
   private static final Component TITLE = Component.translatable("gui.fcp.disclaimer.title").withStyle(ChatFormatting.BOLD);
   private static final Component MESSAGE = Component.translatable("gui.fcp.disclaimer.message");
   private static final Component CHECK = Component.translatable("gui.fcp.disclaimer.check");
   private static boolean accepted;
   private final Screen next;
   private long checkedAt = -1L;
   private MultiLineLabel message = MultiLineLabel.EMPTY;
   private float titleScale = 1.75F;
   private int titleY;
   private int textTop;
   private Checkbox agree;
   private Button proceed;

   public DisclaimerScreen(Screen next) {
      super(TITLE);
      this.next = next;
   }

   @SubscribeEvent
   public static void onScreenOpening(Opening event) {
      Screen screen = event.getNewScreen();
      if (screen != null && !(screen instanceof DisclaimerScreen) && !accepted) {
         if (FCPConfig.noticeEnabled() && !hasAccepted()) {
            event.setNewScreen(new DisclaimerScreen(screen));
         } else {
            accepted = true;
         }
      }
   }

   protected void init() {
      int textWidth = Math.min(this.width - 50, 460);
      this.message = MultiLineLabel.create(this.font, MESSAGE, textWidth);
      this.titleScale = Math.min(1.75F, (float)(this.width - 20) / this.font.width(this.title));
      int titleHeight = Math.round(9.0F * this.titleScale);
      int boxHeight = this.message.getLineCount() * 11 + 8;
      int total = titleHeight + 12 + boxHeight + 10 + 20 + 6 + 20;
      this.titleY = Math.max(6, (this.height - total) / 2);
      this.textTop = this.titleY + titleHeight + 12 + 4;
      int checkY = this.textTop - 4 + boxHeight + 10;
      int buttonY = checkY + 20 + 6;
      boolean wasChecked = this.agree != null && this.agree.selected();
      int checkWidth = this.font.width(CHECK) + 24;
      this.agree = (Checkbox)this.addRenderableWidget(
         Checkbox.builder(CHECK, this.font).pos(this.width / 2 - checkWidth / 2, checkY).selected(wasChecked).build()
      );
      this.proceed = (Button)this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_PROCEED, b -> this.accept()).bounds(this.width / 2 - 155, buttonY, 150, 20).build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("menu.quit"), b -> this.minecraft.stop()).bounds(this.width / 2 + 5, buttonY, 150, 20).build()
      );
      this.updateProceed();
   }

   public void tick() {
      this.updateProceed();
   }

   private void updateProceed() {
      if (!this.agree.selected()) {
         this.checkedAt = -1L;
         this.proceed.setMessage(CommonComponents.GUI_PROCEED);
         this.proceed.active = false;
      } else {
         if (this.checkedAt < 0L) {
            this.checkedAt = Util.getMillis();
         }

         long remaining = 3000L - (Util.getMillis() - this.checkedAt);
         if (remaining > 0L) {
            this.proceed.setMessage(Component.translatable("gui.fcp.disclaimer.proceed_wait", new Object[]{(remaining + 999L) / 1000L}));
            this.proceed.active = false;
         } else {
            this.proceed.setMessage(CommonComponents.GUI_PROCEED);
            this.proceed.active = true;
         }
      }
   }

   private void accept() {
      if (this.agree.selected() && this.checkedAt >= 0L && Util.getMillis() - this.checkedAt >= 3000L) {
         recordAcceptance();
         accepted = true;
         this.minecraft.setScreen(this.next);
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      graphics.pose().pushPose();
      graphics.pose().translate(this.width / 2.0F, this.titleY, 0.0F);
      graphics.pose().scale(this.titleScale, this.titleScale, 1.0F);
      graphics.drawCenteredString(this.font, this.title, 0, 0, 16777215);
      graphics.pose().popPose();
      int textWidth = this.message.getWidth();
      int left = this.width / 2 - textWidth / 2;
      int top = this.textTop;
      int bottom = top + this.message.getLineCount() * 11;
      graphics.fill(left - 4 - 1, top - 4 - 1, left + textWidth + 4 + 1, bottom + 4, -6250336);
      graphics.fill(left - 4, top - 4, left + textWidth + 4, bottom + 4 - 1, -16777216);
      this.message.renderLeftAligned(graphics, left, top, 11, 16777215);
   }

   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(new Component[]{TITLE, MESSAGE});
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   private static Path recordFile() {
      return FMLPaths.CONFIGDIR.get().resolve(".fcp_terms");
   }

   private static String fingerprint() {
      String host = System.getenv("COMPUTERNAME");
      if (host == null) {
         host = System.getenv("HOSTNAME");
      }

      String raw = String.join(
         "|",
         "fcp-terms",
         "v1",
         String.valueOf(Minecraft.getInstance().getUser().getProfileId()),
         String.valueOf(System.getProperty("user.name")),
         String.valueOf(host)
      );

      try {
         byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
         return HexFormat.of().formatHex(digest);
      } catch (Exception e) {
         return Integer.toHexString(raw.hashCode());
      }
   }

   private static boolean hasAccepted() {
      try {
         Path file = recordFile();
         return Files.exists(file) && Files.readAllLines(file).contains(fingerprint());
      } catch (Exception e) {
         return false;
      }
   }

   private static void recordAcceptance() {
      try {
         Path file = recordFile();
         Files.createDirectories(file.getParent());
         Files.writeString(file, fingerprint() + System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      } catch (Exception e) {
         LOGGER.warn("Couldn't save FCP terms acceptance", e);
      }
   }
}

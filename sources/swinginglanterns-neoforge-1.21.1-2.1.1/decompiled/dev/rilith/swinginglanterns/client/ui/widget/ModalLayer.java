package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiKeys;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.ui.input.FocusChain;
import dev.rilith.swinginglanterns.client.ui.theme.Paint;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import java.util.List;
import java.util.Objects;

public class ModalLayer extends Widget {
   public static final int CARD_W = 220;
   public static final String KEY_CANCEL = "gui.swinginglanterns.cancel";
   public static final String KEY_RESET_CONFIRM = "gui.swinginglanterns.reset.confirm";
   private static final int SCREEN_MARGIN = 8;
   private static final int PAD = 10;
   private static final int TITLE_GAP = 6;
   private static final int BUTTON_GAP = 6;
   private static final int BODY_GAP = 10;
   private static final int MIN_BUTTON_W = 56;
   private static final int RISE_PX = 4;
   private static final float APPEAR_MS = 120.0F;
   private final UiButton cancel;
   private final UiButton confirm;
   private UiContext ctx;
   private boolean open;
   private String title = "";
   private String body = "";
   private Runnable onConfirm;
   private float appear;
   private int layoutEpoch = Integer.MIN_VALUE;
   private int layoutW = -1;
   private int layoutH = -1;
   private int cardX;
   private int cardY;
   private int cardWidth;
   private int cardH;
   private List<String> titleLines = List.of();
   private List<String> bodyLines = List.of();

   public ModalLayer() {
      this.cancel = UiButton.of(UiButton.Variant.SECONDARY, "gui.swinginglanterns.cancel", this::close);
      this.confirm = UiButton.of(UiButton.Variant.DANGER_CONFIRM, "gui.swinginglanterns.reset.confirm", this::confirmed).sound(UiSound.RESET_CONFIRMED);
      this.setVisible(false);
   }

   public void open(UiContext ctx, String title, String body, Runnable onConfirm) {
      this.open(ctx, title, body, "gui.swinginglanterns.reset.confirm", onConfirm);
   }

   public void open(UiContext ctx, String title, String body, String confirmKey, Runnable onConfirm) {
      this.ctx = Objects.requireNonNull(ctx, "ctx");
      this.title = title == null ? "" : title;
      this.body = body == null ? "" : body;
      this.onConfirm = onConfirm;
      this.confirm.labelKey(confirmKey);
      this.layoutEpoch = Integer.MIN_VALUE;
      if (!this.open) {
         this.open = true;
         this.appear = 0.0F;
         this.setVisible(true);
         ctx.narrate(this.title);
         FocusChain focus = ctx.focus();
         boolean keyboard = focus.ringVisible();
         focus.trap();
         focus.add(this.cancel);
         focus.add(this.confirm);
         focus.focus(this.cancel, keyboard);
      }

      if (ctx.canvas() != null) {
         this.layoutCard(ctx);
      }
   }

   public void close() {
      if (this.open) {
         this.open = false;
         this.setVisible(false);
         this.onConfirm = null;
         if (this.ctx != null) {
            if (this.ctx.pointer().isOwner(this.cancel) || this.ctx.pointer().isOwner(this.confirm)) {
               this.ctx.pointer().end();
            }

            this.ctx.focus().release();
         }
      }
   }

   public boolean isOpen() {
      return this.open;
   }

   public String title() {
      return this.title;
   }

   public String body() {
      return this.body;
   }

   public UiButton cancelButton() {
      return this.cancel;
   }

   public UiButton confirmButton() {
      return this.confirm;
   }

   private void confirmed() {
      Runnable action = this.onConfirm;
      this.close();
      if (action != null) {
         action.run();
      }
   }

   @Override
   public void tick(float dtMs) {
      if (this.appear < 1.0F) {
         this.appear = Math.min(1.0F, this.appear + dtMs / 120.0F);
      }
   }

   @Override
   protected void render(UiCanvas c, UiContext ctx) {
      this.layoutCard(ctx);
      if (this.appear > 0.0F) {
         c.fill(this.x, this.y, this.x + this.w, this.y + this.h, Theme.mulAlpha(-1610087165, this.appear));
      }

      int rise = Math.round((1.0F - this.appear) * 4.0F);
      c.pushAlpha(this.appear);
      c.push();
      c.translate(0.0F, rise);
      ctx.pushOrigin(0, rise);
      Paint.dropShadow(c, this.cardX, this.cardY, this.cardWidth, this.cardH, 3, 1610612736);
      Paint.roundPanel(c, this.cardX, this.cardY, this.cardWidth, this.cardH, 3, -300083695, -10730187);
      int ty = this.cardY + 10;

      for (int i = 0; i < this.titleLines.size(); i++) {
         c.text(this.titleLines.get(i), this.cardX + 10, ty, -529187, false);
         ty += 10;
      }

      ty += 6;

      for (int i = 0; i < this.bodyLines.size(); i++) {
         c.text(this.bodyLines.get(i), this.cardX + 10, ty, -4018534, false);
         ty += 10;
      }

      this.cancel.draw(c, ctx);
      this.confirm.draw(c, ctx);
      ctx.popOrigin();
      c.pop();
      c.popAlpha();
   }

   private void layoutCard(UiContext ctx) {
      if (this.layoutEpoch != ctx.textEpoch() || this.layoutW != this.w || this.layoutH != this.h) {
         this.layoutEpoch = ctx.textEpoch();
         this.layoutW = this.w;
         this.layoutH = this.h;
         this.cardWidth = Math.max(0, Math.min(220, this.w - 16));
         int inner = Math.max(1, this.cardWidth - 20);
         this.titleLines = this.title.isEmpty() ? List.of() : ctx.wrap(this.title, inner);
         this.bodyLines = this.body.isEmpty() ? List.of() : ctx.wrap(this.body, inner);
         int buttonH = this.h < 270 ? 16 : 20;
         this.cardH = 10 + textHeight(this.titleLines) + 6 + textHeight(this.bodyLines) + 10 + buttonH + 10;
         this.cardX = this.x + (this.w - this.cardWidth) / 2;
         this.cardY = this.y + Math.max(0, (this.h - this.cardH) / 2);
         int confirmW = Math.max(56, this.confirm.preferredWidth(ctx));
         int cancelW = Math.max(56, this.cancel.preferredWidth(ctx));
         int buttonY = this.cardY + this.cardH - 10 - buttonH;
         int confirmX = this.cardX + this.cardWidth - 10 - confirmW;
         this.confirm.setBounds(confirmX, buttonY, confirmW, buttonH);
         this.cancel.setBounds(Math.max(this.cardX + 10, confirmX - 6 - cancelW), buttonY, cancelW, buttonH);
      }
   }

   private static int textHeight(List<String> lines) {
      return lines.isEmpty() ? 0 : lines.size() * 10 - 1;
   }

   private boolean onCard(double mx, double my) {
      return mx >= this.cardX && my >= this.cardY && mx < this.cardX + this.cardWidth && my < this.cardY + this.cardH;
   }

   @Override
   public boolean mouseDown(double mx, double my, int button, UiContext ctx) {
      if (!this.open) {
         return false;
      }

      if (!this.onCard(mx, my)) {
         if (button == 0) {
            this.close();
         }

         return true;
      } else {
         if (!this.cancel.mouseDown(mx, my, button, ctx)) {
            this.confirm.mouseDown(mx, my, button, ctx);
         }

         return true;
      }
   }

   @Override
   public boolean mouseUp(double mx, double my, int button, UiContext ctx) {
      if (!this.open) {
         return false;
      }

      if (!this.cancel.mouseUp(mx, my, button, ctx)) {
         this.confirm.mouseUp(mx, my, button, ctx);
      }

      return true;
   }

   @Override
   public boolean mouseDrag(double mx, double my, int button, double dx, double dy, UiContext ctx) {
      return this.open;
   }

   @Override
   public boolean scroll(double mx, double my, double dx, double dy, UiContext ctx) {
      return this.open;
   }

   @Override
   public boolean key(int key, int mods, UiContext ctx) {
      if (!this.open) {
         return false;
      }

      if (key == 256) {
         this.close();
         return true;
      }

      if (ctx.focus().handleKey(key, mods)) {
         return true;
      }

      Widget focused = ctx.focus().focused();
      if ((focused == this.cancel || focused == this.confirm) && focused.key(key, mods, ctx)) {
         return true;
      }

      if (UiKeys.enter(key) && !UiKeys.ctrl(mods)) {
         this.cancel.activate(ctx);
      }

      return true;
   }

   @Override
   public boolean charTyped(int codepoint, UiContext ctx) {
      return this.open;
   }

   @Override
   public String narration(UiContext ctx) {
      return this.title;
   }
}

package com.concorddeco.client.bussol;

import com.concorddeco.network.NotebookNetwork;
import com.concorddeco.platform.Ids;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;

public class NotebookScreen extends Screen {
   private static final ResourceLocation BOOK = Ids.parse("textures/gui/book.png");
   private static final int BOOK_SIZE = 192;
   private static final int BUTTONS = 24;
   private static final int PAGE_LEFT = 36;
   private static final int PAGE_WIDTH = 114;
   private static final int INK = 0;
   private static final int PENCIL = 7035460;
   private static final int TEXT = 14737632;
   private static final int INVALID = 16733525;
   private static final double LOOK_RANGE = 512.0;
   private final InteractionHand hand;
   private final Optional<BlockPos> written;
   private final EditBox[] boxes = new EditBox[3];

   private NotebookScreen(InteractionHand hand, Optional<BlockPos> written) {
      super(Component.translatable("screen.concord_deco.notebook.title"));
      this.hand = hand;
      this.written = written;
   }

   public static void open(InteractionHand hand, Optional<BlockPos> written) {
      Minecraft.getInstance().setScreen(new NotebookScreen(hand, written));
   }

   private int left() {
      return (this.width - 192) / 2 + 36;
   }

   private int top() {
      return Math.max(2, (this.height - 192 - 24) / 2);
   }

   protected void init() {
      int left = this.left();
      int top = this.top();
      String[] values = this.written
         .<String[]>map(pos -> new String[]{Integer.toString(pos.getX()), Integer.toString(pos.getY()), Integer.toString(pos.getZ())})
         .orElse(new String[]{"", "", ""});

      for (int axis = 0; axis < 3; axis++) {
         EditBox box = new EditBox(this.font, left + 12, top + 42 + axis * 18, 102, 14, Component.translatable("screen.concord_deco.notebook.axis." + axis));
         box.setMaxLength(9);
         box.setFilter(text -> text.matches("-?\\d*"));
         box.setValue(values[axis]);
         box.setResponder(text -> box.setTextColor(14737632));
         this.boxes[axis] = (EditBox)this.addRenderableWidget(box);
      }

      int half = 56;
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.concord_deco.notebook.here"), button -> this.fillIn(this.minecraft.player.blockPosition()))
            .bounds(left, top + 98, half, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.concord_deco.notebook.look"), button -> this.fillFromLook())
            .bounds(left + 114 - half, top + 98, half, 20)
            .build()
      );
      int centre = this.width / 2;
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.concord_deco.notebook.write"), button -> this.write())
            .bounds(centre - 100, top + 192 + 4, 98, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.concord_deco.notebook.clear"), button -> this.clear()).bounds(centre + 2, top + 192 + 4, 98, 20).build()
      );
      this.setInitialFocus(this.boxes[0]);
   }

   private void fillIn(BlockPos pos) {
      int[] values = new int[]{pos.getX(), pos.getY(), pos.getZ()};

      for (int axis = 0; axis < 3; axis++) {
         this.boxes[axis].setValue(Integer.toString(values[axis]));
      }
   }

   private void fillFromLook() {
      HitResult hit = this.minecraft.player.pick(512.0, 1.0F, false);
      if (hit instanceof BlockHitResult block && hit.getType() == Type.BLOCK) {
         this.fillIn(block.getBlockPos());
      }
   }

   private void write() {
      int[] values = new int[3];
      boolean valid = true;

      for (int axis = 0; axis < 3; axis++) {
         try {
            values[axis] = Integer.parseInt(this.boxes[axis].getValue());
         } catch (NumberFormatException e) {
            this.boxes[axis].setTextColor(16733525);
            valid = false;
         }
      }

      if (valid) {
         NotebookNetwork.write(this.hand, Optional.of(new BlockPos(values[0], values[1], values[2])));
         this.onClose();
      }
   }

   private void clear() {
      NotebookNetwork.write(this.hand, Optional.empty());
      this.onClose();
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderBackground(graphics, mouseX, mouseY, partialTick);
      int top = this.top();
      graphics.blit(BOOK, (this.width - 192) / 2, top, 0, 0, 192, 192);
      int left = this.left();
      int centre = left + 57;
      graphics.drawString(this.font, this.title, centre - this.font.width(this.title) / 2, top + 14, 0, false);
      Component heading = Component.translatable("screen.concord_deco.notebook.heading");
      graphics.drawString(this.font, heading, centre - this.font.width(heading) / 2, top + 27, 7035460, false);

      for (int axis = 0; axis < 3; axis++) {
         graphics.drawString(this.font, Component.translatable("screen.concord_deco.notebook.axis." + axis), left + 2, top + 45 + axis * 18, 0, false);
      }

      List<Component> entry = this.written
         .<List<Component>>map(
            pos -> List.of(
               Component.translatable("screen.concord_deco.notebook.written"),
               Component.translatable("screen.concord_deco.notebook.coordinates", new Object[]{pos.getX(), pos.getY(), pos.getZ()})
            )
         )
         .orElse(List.of(Component.translatable("screen.concord_deco.notebook.blank")));

      for (int line = 0; line < entry.size(); line++) {
         Component text = entry.get(line);
         graphics.drawString(this.font, text, centre - this.font.width(text) / 2, top + 130 + line * 11, line == 0 ? 7035460 : 0, false);
      }

      super.render(graphics, mouseX, mouseY, partialTick);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode != 257 && keyCode != 335) {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }

      this.write();
      return true;
   }

   public boolean isPauseScreen() {
      return false;
   }
}

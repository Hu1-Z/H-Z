package top.cnpcplus.mixin;

import bin.cnpcplus.script.client.NativeSearchField;
import java.math.BigDecimal;
import java.util.regex.Pattern;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import noppes.npcs.client.gui.custom.GuiCreationNewParts;
import noppes.npcs.client.gui.custom.GuiCustom;
import noppes.npcs.client.gui.custom.interfaces.IGuiComponent;
import noppes.npcs.client.parts.MpmPartData;
import noppes.npcs.containers.ContainerCustomGui;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.model.PartTransform;

@Mixin(targets = "noppes.npcs.client.gui.custom.GuiCreationNewParts$TexturePart", remap = false)
public abstract class MixinGuiPartTransform extends GuiCustom {
   @Shadow
   private MpmPartData data;
   @Shadow
   @Final
   private GuiCreationNewParts this$0;
   @Unique
   private static final Pattern cnpcplus$decimal = Pattern.compile("-?[0-9]*(?:\\.[0-9]*)?");
   @Unique
   private final NativeSearchField[] cnpcplus$fields = new NativeSearchField[6];
   @Unique
   private boolean cnpcplus$labelsAdded;
   @Unique
   private boolean cnpcplus$changed;

   protected MixinGuiPartTransform(ContainerCustomGui menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
   }

   @Inject(method = "init", at = @At("HEAD"), require = 1)
   private void cnpcplus$addLabels(CallbackInfo ci) {
      if (!this.cnpcplus$labelsAdded) {
         this.cnpcplus$labelsAdded = true;
         this.guiWrapper.addLabel(191, "cnpcplus.parts.scale", 84, 28, 130, 10);
         this.guiWrapper.addLabel(192, "cnpcplus.parts.offset", 84, 63, 130, 10);

         for (int i = 0; i < 6; i++) {
            int x = 84 + i % 3 * 70;
            int y = i < 3 ? 39 : 74;
            this.guiWrapper.addLabel(193 + i, "XYZ".substring(i % 3, i % 3 + 1), x, y + 5, 10, 10);
         }
      }
   }

   @Inject(method = "init", at = @At("TAIL"), require = 1)
   private void cnpcplus$addTransformFields(CallbackInfo ci) {
      for (IGuiComponent component : this.components.components.values()) {
         if (component instanceof GuiPartPreviewAccess preview) {
            preview.cnpcplus$partData(this.data);
         }
      }

      PartTransform transform = ((PartTransform.Access)this.data).cnpcplus$partTransform();

      for (int i = 0; i < 6; i++) {
         int axis = i;
         int x = this.getGuiLeft() + 96 + i % 3 * 70;
         int y = this.getGuiTop() + (i < 3 ? 39 : 74);
         if (this.cnpcplus$fields[i] != null) {
            this.removeWidget(this.cnpcplus$fields[i]);
         }

         String initial = new BigDecimal(Float.toString(transform.get(i))).stripTrailingZeros().toPlainString();
         NativeSearchField field = new NativeSearchField(199 + i, this, x, y, 48, initial);
         field.setMaxLength(20);
         field.setFilter(value -> cnpcplus$decimal.matcher(value).matches());
         field.setResponder(value -> {
            if (value.chars().anyMatch(Character::isDigit)) {
               transform.set(axis, Float.parseFloat(value));
               this.cnpcplus$changed = true;
               this.cnpcplus$applyTransform();
            }
         });
         this.cnpcplus$fields[i] = (NativeSearchField)this.addRenderableWidget(field);
      }
   }

   @Unique
   private void cnpcplus$applyTransform() {
      if (this.cnpcplus$changed) {
         PartTransform edited = ((PartTransform.Access)this.data).cnpcplus$partTransform();

         for (MpmPartData part : ((GuiCreationPartsAccess)this.this$0).cnpcplus$modelData().mpmParts) {
            if (part.partId.equals(this.data.partId)) {
               PartTransform current = ((PartTransform.Access)part).cnpcplus$partTransform();

               for (int axis = 0; axis < 6; axis++) {
                  current.set(axis, edited.get(axis));
               }
               break;
            }
         }
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.cnpcplus$applyTransform();
      super.render(graphics, mouseX, mouseY, partialTick);
   }

   @Inject(method = "onClose", at = @At("HEAD"), require = 1)
   private void cnpcplus$flushTransform(CallbackInfo ci) {
      this.cnpcplus$applyTransform();
   }

   public boolean mouseClicked(double x, double y, int button) {
      if (this.getFocused() instanceof NativeSearchField field && !field.isMouseOver(x, y)) {
         this.setFocused((GuiEventListener)null);
      }

      return super.mouseClicked(x, y, button);
   }

   public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
      return this.isDragging() && this.getFocused() instanceof NativeSearchField field && field.mouseDragged(x, y, button, dx, dy)
         ? true
         : super.mouseDragged(x, y, button, dx, dy);
   }
}

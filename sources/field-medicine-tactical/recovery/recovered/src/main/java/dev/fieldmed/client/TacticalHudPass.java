package dev.fieldmed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import dev.fieldmed.BodyPart;
import dev.fieldmed.PlateStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class TacticalHudPass {
   private static long lastSignature = Long.MIN_VALUE;
   private static int checkedTick = Integer.MIN_VALUE;
   private static Object lastPlayer;

   private TacticalHudPass() {
   }

   public static void render(GuiGraphics previous) {
      Minecraft mc = Minecraft.getInstance();
      if (!(mc.screen instanceof KitScreen)) {
         renderPass(previous, false, 1.0F);
      }
   }

   static void renderInventory(GuiGraphics previous, float kitScale) {
      renderPass(previous, true, kitScale);
   }

   private static int plateBand(float value) {
      return value < 0.0F ? 0 : (value == 0.0F ? 1 : (value <= 0.25F ? 2 : 3));
   }

   private static void renderPass(GuiGraphics previous, boolean inventory, float kitScale) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null
         && mc.level != null
         && !mc.options.hideGui
         && !mc.player.isSpectator()
         && mc.getOverlay() == null
         && !(mc.screen instanceof HealthScreen)) {
         previous.flush();
         GuiGraphics g = new GuiGraphics(mc, previous.bufferSource());
         RenderSystem.disableScissor();
         RenderSystem.colorMask(true, true, true, true);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.resetTextureMatrix();
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         TacticalUi.hudPass = true;

         try {
            CompoundTag state = FieldMedicineClient.condition();
            if (inventory) {
               HudPlacement.Position p = HudPlacement.inventory(g.guiWidth(), g.guiHeight(), kitScale);
               g.pose().pushPose();

               try {
                  g.pose().translate(p.x(), p.y(), 0.0F);
                  g.pose().scale(p.scale(), p.scale(), 1.0F);
                  TacticalUi.vitalsAt(g, mc.player, state, 0, 0);
                  g.flush();
               } finally {
                  g.pose().popPose();
               }

               TacticalGear.plateHudInventory(g, mc.player, kitScale);
               g.flush();
            } else {
               if (mc.screen == null && KitClient.enabled()) {
                  int x = g.guiWidth() / 2 - 90;
                  int y = g.guiHeight() - 20;

                  for (int i = 0; i < 3; i++) {
                     if (mc.player.getInventory().getItem(i).isEmpty()) {
                        TacticalUi.hotbarGhost(g, i, x + i * 20, y);
                     }
                  }
               }

               TacticalUi.vitals(g, mc.player, state);
               TacticalGear.plateHud(g, mc.player);
               g.flush();
            }

            if (lastPlayer != mc.player) {
               lastPlayer = mc.player;
               lastSignature = Long.MIN_VALUE;
               checkedTick = Integer.MIN_VALUE;
            }

            if (checkedTick != mc.player.tickCount) {
               checkedTick = mc.player.tickCount;
               long signature = mc.gameMode == null ? -1L : (long)mc.gameMode.getPlayerMode().ordinal();
               signature = signature * 4L + (long)(state.getInt("blood") <= 1000 ? 0 : (state.getInt("blood") <= 2000 ? 1 : 2));
               signature = signature * 4L + (long)Math.clamp((long)state.getInt("bleed"), 0, 3);

               for (BodyPart part : BodyPart.ALL) {
                  if (!part.extra()) {
                     signature = signature * 4L + (long)Math.clamp((long)state.getByte(part.name() + "_grade"), 0, 3);
                  }
               }

               ItemStack chest = mc.player.getItemBySlot(EquipmentSlot.CHEST);
               float f = PlateStatus.resolve(state, chest, true);
               float b = PlateStatus.resolve(state, chest, false);
               signature = signature * 4L + (long)plateBand(f);
               signature = signature * 4L + (long)plateBand(b);
               if (signature != lastSignature) {
                  lastSignature = signature;
                  LogUtils.getLogger()
                     .info(
                        "Field Medicine HUD: rendered, signature={}, snapshot={}, blood={}, bleed={}, F={}, B={}, chest={}",
                        new Object[]{signature, state.contains("blood", 99), state.getInt("blood"), state.getInt("bleed"), f, b, chest.getItem()}
                     );
               }
            }
         } finally {
            TacticalUi.hudPass = false;
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableDepthTest();
            RenderSystem.disableBlend();
         }
      }
   }
}

package com.raiiiden.fracturepoint.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.client.Keys;
import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.gear.GearMenus;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.HelmetAccessories;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.item.FsbShieldItem;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.pack.VisionDefinition;
import com.raiiiden.fracturepoint.plate.PlateCarrier;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public final class GearRadialScreen extends Screen {
   private static final ResourceLocation ICONS = FracturePoint.id("textures/gui/radial_icons.png");
   private static final int ICON_COUNT = 13;
   private static final int ICON_CELL = 16;
   private static final float INNER = 38.0F;
   private static final float OUTER = 92.0F;
   private static final float LIFT = 0.0F;
   private static final float DEAD = 18.0F;
   private static final float GAP = 4.0F;
   private static final long TAP = 250L;
   private static final long GROW = 110L;
   private static final int SLICE = -936366032;
   private static final int SLICE_HOVER = -666351544;
   private static final int MIDDLE = -534765536;
   private static final int DIM = -5592406;
   private List<GearRadialScreen.Action> actions = List.of();
   @Nullable
   private String hovered;
   private boolean sticky;
   private long opened;
   @Nullable
   private String forced;

   private GearRadialScreen() {
      super(Component.translatable("radial.fracturepoint.title"));
   }

   public static void open() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         if (actions(minecraft.player).isEmpty()) {
            minecraft.player.displayClientMessage(tr("none").copy().withStyle(ChatFormatting.GRAY), true);
         } else {
            minecraft.setScreen(new GearRadialScreen());
         }
      }
   }

   public static void openForTest(String hover) {
      GearRadialScreen screen = new GearRadialScreen();
      screen.sticky = true;
      screen.forced = hover;
      Minecraft.getInstance().setScreen(screen);
   }

   static List<GearRadialScreen.Action> actions(LocalPlayer player) {
      List<GearRadialScreen.Action> out = new ArrayList<>();
      ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
      ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
      GoggleDefinition goggles = GoggleMount.canMount(helmet) ? GoggleMount.gogglesDefinition(helmet) : null;
      if (goggles != null) {
         VisionDefinition vision = PackContent.vision(goggles.vision());
         boolean on = VisionClient.active() != null;
         out.add(
            new GearRadialScreen.Action(
               "vision", GearRadialScreen.Icon.VISION, vision != null ? vision.name() : tr("goggles"), onOff(on), on, VisionClient::toggle
            )
         );
      }

      ArmorDefinition.Toggle toggle = Visor.toggle(helmet);
      if (toggle != null) {
         boolean open = Visor.isOpen(helmet);
         boolean flips = toggle.disablesVisionWhenOpen() && goggles != null;
         out.add(
            new GearRadialScreen.Action(
               "visor",
               flips
                  ? (open ? GearRadialScreen.Icon.GOGGLES_UP : GearRadialScreen.Icon.GOGGLES_DOWN)
                  : (open ? GearRadialScreen.Icon.VISOR_UP : GearRadialScreen.Icon.VISOR_DOWN),
               tr(flips ? "flip_goggles" : "visor"),
               tr(open ? "up" : "down"),
               false,
               () -> FPNetwork.sendToServer(new FPNetwork.ToggleVisor())
            )
         );
      }

      if (HelmetAccessories.lampSlot(helmet) != null) {
         boolean on = HelmetAccessories.lightOn(helmet);
         out.add(
            new GearRadialScreen.Action("light", on ? GearRadialScreen.Icon.LIGHT_ON : GearRadialScreen.Icon.LIGHT_OFF, tr("light"), onOff(on), on, () -> {
               if (HelmetAccessories.toggleLight(player.getItemBySlot(EquipmentSlot.HEAD))) {
                  FPNetwork.sendToServer(new FPNetwork.ToggleHelmetLight());
               }
            })
         );
      }

      ItemStack shield = FsbShieldItem.carried(player);
      if (!shield.isEmpty()) {
         boolean on = FsbShieldItem.lightOn(shield);
         out.add(
            new GearRadialScreen.Action(
               "shield_light", on ? GearRadialScreen.Icon.SHIELD_LIGHT_ON : GearRadialScreen.Icon.SHIELD_LIGHT_OFF, tr("shield_light"), onOff(on), on, () -> {
                  if (FsbShieldItem.toggleLight(FsbShieldItem.carried(player))) {
                     FPNetwork.sendToServer(new FPNetwork.ToggleShieldLight());
                  }
               }
            )
         );
      }

      if (VisorWeather.wearingGlass()) {
         out.add(new GearRadialScreen.Action("wipe", GearRadialScreen.Icon.WIPE, tr("wipe"), null, false, VisorWeather::wipe));
      }

      ItemStack storage = GearMenus.wornStorage(player);
      if (!storage.isEmpty()) {
         ArmorDefinition armor = Gear.of(storage);
         boolean backpack = armor != null && armor.storage() != null && armor.storage().style() == ArmorDefinition.StorageStyle.BACKPACK;
         out.add(
            new GearRadialScreen.Action(
               "storage",
               backpack ? GearRadialScreen.Icon.BACKPACK : GearRadialScreen.Icon.POUCH,
               storage.getHoverName(),
               tr("open"),
               false,
               () -> FPNetwork.sendToServer(new FPNetwork.OpenStorage())
            )
         );
      }

      if (PlateCarrier.isCarrier(chest)) {
         out.add(
            new GearRadialScreen.Action(
               "plates", GearRadialScreen.Icon.PLATE, tr("plates"), null, false, () -> Minecraft.getInstance().setScreen(new PlateRemovalScreen())
            )
         );
      }

      return out;
   }

   private static Component tr(String key) {
      return Component.translatable("radial.fracturepoint." + key);
   }

   private static Component onOff(boolean on) {
      return tr(on ? "on" : "off");
   }

   protected void init() {
      this.opened = Util.getMillis();
      this.refresh();
   }

   public void tick() {
      this.refresh();
      if (this.actions.isEmpty()) {
         this.onClose();
      }
   }

   private void refresh() {
      if (this.minecraft != null && this.minecraft.player != null) {
         this.actions = actions(this.minecraft.player);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (!this.sticky && !this.held()) {
         this.release();
         if (this.minecraft == null || this.minecraft.screen != this) {
            return;
         }
      }

      int n = this.actions.size();
      if (n != 0) {
         float cx = this.width / 2.0F;
         float cy = this.height / 2.0F;
         int pick = pick(mouseX - cx, mouseY - cy, n);
         if (this.forced != null) {
            pick = -1;

            for (int i = 0; i < n; i++) {
               if (this.actions.get(i).id().equals(this.forced)) {
                  pick = i;
               }
            }
         }

         String now = pick < 0 ? null : this.actions.get(pick).id();
         if (now != null && !now.equals(this.hovered) && this.minecraft != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 1.9F, 0.12F));
         }

         this.hovered = now;
         float grow = Mth.clamp((float)(Util.getMillis() - this.opened) / 110.0F, 0.0F, 1.0F);
         float scale = 0.75F + 0.25F * (1.0F - (1.0F - grow) * (1.0F - grow) * (1.0F - grow));
         graphics.pose().pushPose();
         graphics.pose().translate(cx, cy, 0.0F);
         graphics.pose().scale(scale, scale, 1.0F);
         graphics.pose().translate(-cx, -cy, 0.0F);
         float slice = (float) (Math.PI * 2) / n;
         ring(graphics, cx, cy, 0.0F, 34.0F, 0.0F, (float) (Math.PI * 2), -534765536);

         for (int i = 0; i < n; i++) {
            GearRadialScreen.Action action = this.actions.get(i);
            boolean hover = i == pick;
            float outer = 92.0F + (hover ? 0.0F : 0.0F);
            float mid = i * slice;
            float half = n == 1 ? (float) Math.PI : slice / 2.0F - 0.02173913F;
            float halfIn = n == 1 ? (float) Math.PI : slice / 2.0F - 0.05263158F;
            ringSlice(graphics, cx, cy, 38.0F, outer, mid, halfIn, half, hover ? -666351544 : -936366032);
         }

         graphics.flush();
         if (this.minecraft != null) {
            this.minecraft.getTextureManager().getTexture(ICONS).setFilter(false, false);
         }

         for (int i = 0; i < n; i++) {
            GearRadialScreen.Action action = this.actions.get(i);
            boolean hover = i == pick;
            float r = 65.0F + (hover ? 0.0F : 0.0F);
            float angle = i * slice;
            int x = Math.round(cx + Mth.sin(angle) * r - 16.0F);
            int y = Math.round(cy - Mth.cos(angle) * r - 16.0F);
            RenderSystem.enableBlend();
            graphics.blit(ICONS, x, y, 32, 32, action.icon().ordinal() * 16, 0.0F, 16, 16, 208, 16);
            RenderSystem.disableBlend();
         }

         int tx = Math.round(cx);
         int ty = Math.round(cy);
         if (pick >= 0) {
            GearRadialScreen.Action action = this.actions.get(pick);
            graphics.drawCenteredString(this.font, action.name(), tx, action.state() != null ? ty - 9 : ty - 4, -1);
            if (action.state() != null) {
               graphics.drawCenteredString(this.font, action.state(), tx, ty + 2, -5592406);
            }
         } else {
            graphics.drawCenteredString(this.font, this.title, tx, ty - 4, -5592406);
         }

         graphics.pose().popPose();
         graphics.drawCenteredString(this.font, tr(this.sticky ? "click" : "hold"), tx, Math.round(cy + 92.0F + 0.0F + 8.0F), -1599427926);
      }
   }

   private static int pick(float dx, float dy, int n) {
      if (dx * dx + dy * dy < 324.0F) {
         return -1;
      }

      float angle = (float)Math.atan2(dx, -dy);
      if (angle < 0.0F) {
         angle += (float) (Math.PI * 2);
      }

      float slice = (float) (Math.PI * 2) / n;
      return Mth.floor((angle + slice / 2.0F) / slice) % n;
   }

   private boolean held() {
      if (this.minecraft == null) {
         return false;
      } else {
         Key key = Keys.GEAR_MENU.getKey();
         long window = this.minecraft.getWindow().getWindow();
         if (key.getValue() == InputConstants.UNKNOWN.getValue()) {
            return false;
         } else {
            return key.getType() == Type.MOUSE ? GLFW.glfwGetMouseButton(window, key.getValue()) == 1 : InputConstants.isKeyDown(window, key.getValue());
         }
      }
   }

   private void release() {
      GearRadialScreen.Action action = this.hoveredAction();
      if (action != null) {
         this.choose(action);
      } else if (Util.getMillis() - this.opened < 250L) {
         this.sticky = true;
      } else {
         this.onClose();
      }
   }

   @Nullable
   private GearRadialScreen.Action hoveredAction() {
      for (GearRadialScreen.Action action : this.actions) {
         if (action.id().equals(this.hovered)) {
            return action;
         }
      }

      return null;
   }

   private void choose(GearRadialScreen.Action action) {
      this.onClose();
      action.run().run();
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      GearRadialScreen.Action action = this.hoveredAction();
      if (button == 0 && action != null) {
         this.choose(action);
      } else {
         this.onClose();
      }

      return true;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!Keys.GEAR_MENU.matches(keyCode, scanCode)) {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }

      GearRadialScreen.Action action = this.hoveredAction();
      if (this.sticky && action != null) {
         this.choose(action);
      } else if (this.sticky) {
         this.onClose();
      }

      return true;
   }

   private static void ringSlice(GuiGraphics graphics, float cx, float cy, float r0, float r1, float mid, float halfIn, float halfOut, int color) {
      VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
      Matrix4f pose = graphics.pose().last().pose();
      int steps = Math.max(2, Mth.ceil(halfOut * 2.0F / 0.06981317F));

      for (int i = 0; i < steps; i++) {
         float t0 = (float)i / steps * 2.0F - 1.0F;
         float t1 = (float)(i + 1) / steps * 2.0F - 1.0F;
         quad(buffer, pose, cx, cy, r0, r1, mid + t0 * halfIn, mid + t0 * halfOut, mid + t1 * halfIn, mid + t1 * halfOut, color);
      }
   }

   private static void ring(GuiGraphics graphics, float cx, float cy, float r0, float r1, float a0, float a1, int color) {
      VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
      Matrix4f pose = graphics.pose().last().pose();
      int steps = Math.max(2, Mth.ceil((a1 - a0) / 0.06981317F));

      for (int i = 0; i < steps; i++) {
         float s = a0 + (a1 - a0) * i / steps;
         float e = a0 + (a1 - a0) * (i + 1) / steps;
         quad(buffer, pose, cx, cy, r0, r1, s, s, e, e, color);
      }
   }

   private static void quad(
      VertexConsumer buffer, Matrix4f pose, float cx, float cy, float r0, float r1, float in0, float out0, float in1, float out1, int color
   ) {
      vertex(buffer, pose, cx + Mth.sin(out0) * r1, cy - Mth.cos(out0) * r1, color);
      vertex(buffer, pose, cx + Mth.sin(in0) * r0, cy - Mth.cos(in0) * r0, color);
      vertex(buffer, pose, cx + Mth.sin(in1) * r0, cy - Mth.cos(in1) * r0, color);
      vertex(buffer, pose, cx + Mth.sin(out1) * r1, cy - Mth.cos(out1) * r1, color);
   }

   private static void vertex(VertexConsumer buffer, Matrix4f pose, float x, float y, int color) {
      buffer.addVertex(pose, x, y, 0.0F).setColor(color);
   }

   record Action(String id, GearRadialScreen.Icon icon, Component name, @Nullable Component state, boolean on, Runnable run) {
   }

   enum Icon {
      VISION,
      VISOR_DOWN,
      VISOR_UP,
      LIGHT_OFF,
      LIGHT_ON,
      WIPE,
      BACKPACK,
      POUCH,
      PLATE,
      SHIELD_LIGHT_OFF,
      SHIELD_LIGHT_ON,
      GOGGLES_DOWN,
      GOGGLES_UP;
   }
}

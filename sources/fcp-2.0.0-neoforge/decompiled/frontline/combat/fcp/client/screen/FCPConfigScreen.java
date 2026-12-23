package frontline.combat.fcp.client.screen;

import frontline.combat.fcp.FCPConfig;
import frontline.combat.fcp.FcpWorldSettings;
import frontline.combat.fcp.network.FCPNetwork;
import frontline.combat.fcp.network.RequestFcpConfigStatePacket;
import frontline.combat.fcp.network.SetMulticrewPacket;
import frontline.combat.fcp.network.SetWorldSettingPacket;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public class FCPConfigScreen extends Screen {
   private final Screen parent;
   @Nullable
   private Boolean serverMulticrew;
   private boolean canEdit;
   private boolean awaitingServer;
   private static int selectedArtillery;

   public FCPConfigScreen(Screen parent) {
      super(Component.translatable("gui.fcp.config.title"));
      this.parent = parent;
   }

   public static void registerConfigScreen() {
      ModLoadingContext.get()
         .getActiveContainer()
         .registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory)(container, parent) -> new FCPConfigScreen(parent));
   }

   public static void acceptServerState(boolean multicrew, boolean canEdit) {
      if (Minecraft.getInstance().screen instanceof FCPConfigScreen screen) {
         screen.serverMulticrew = multicrew;
         screen.canEdit = canEdit;
         screen.awaitingServer = false;
         screen.rebuildWidgets();
      }
   }

   private boolean inWorld() {
      return Minecraft.getInstance().getConnection() != null;
   }

   protected void init() {
      boolean local = !this.inWorld();
      if (!local && this.serverMulticrew == null && !this.awaitingServer) {
         this.awaitingServer = true;
         FCPNetwork.FCP_HANDLER.sendToServer(new RequestFcpConfigStatePacket());
      }

      boolean value = local ? FCPConfig.multicrewEnabled() : this.serverMulticrew != null && this.serverMulticrew;
      boolean editable = local || this.serverMulticrew != null && this.canEdit;
      boolean worldEditable = !local && this.serverMulticrew != null && this.canEdit;
      FcpWorldSettings.Snapshot world = FcpWorldSettings.current();
      int cx = this.width / 2;
      int y = this.top();
      CycleButton<Boolean> toggle = CycleButton.onOffBuilder(value)
         .create(cx - 100, y, 200, 20, Component.translatable("gui.fcp.config.multicrew"), (button, newValue) -> this.onToggle(newValue));
      toggle.active = editable;
      this.addRenderableWidget(toggle);
      CycleButton<Boolean> lock = CycleButton.onOffBuilder(world.lockInventories())
         .create(
            cx - 100,
            y + 24,
            200,
            20,
            Component.translatable("gui.fcp.config.lock_inventories"),
            (button, newValue) -> this.sendWorld(SetWorldSettingPacket.Kind.LOCK_INVENTORIES, "", newValue ? 1.0F : 0.0F)
         );
      lock.active = worldEditable;
      this.addRenderableWidget(lock);
      CycleButton<Boolean> fill = CycleButton.onOffBuilder(world.fillNewVehicles())
         .create(
            cx - 100,
            y + 48,
            200,
            20,
            Component.translatable("gui.fcp.config.fill_new_vehicles"),
            (button, newValue) -> this.sendWorld(SetWorldSettingPacket.Kind.FILL_NEW_VEHICLES, "", newValue ? 1.0F : 0.0F)
         );
      fill.active = worldEditable;
      this.addRenderableWidget(fill);
      CycleButton<Boolean> armor = CycleButton.onOffBuilder(world.armorModel())
         .create(
            cx - 100,
            y + 72,
            200,
            20,
            Component.translatable("gui.fcp.config.armor_model"),
            (button, newValue) -> this.sendWorld(SetWorldSettingPacket.Kind.ARMOR_MODEL, "", newValue ? 1.0F : 0.0F)
         );
      armor.active = worldEditable;
      armor.setTooltip(Tooltip.create(Component.translatable("gui.fcp.config.armor_model.tooltip")));
      this.addRenderableWidget(armor);
      EditBox worldBox = this.multiplierBox(cx + 10, y + 96, world.artilleryWorld(), worldEditable);
      this.addRenderableWidget(
         this.setButton(cx + 64, y + 96, worldEditable, () -> this.sendMultiplier(SetWorldSettingPacket.Kind.ARTILLERY_WORLD, "", worldBox))
      );
      List<String> artillery = FcpWorldSettings.ARTILLERY;
      String vehicle = artillery.get(Math.floorMod(selectedArtillery, artillery.size()));
      CycleButton<String> picker = CycleButton.builder(id -> EntityType.byString(id).<Component>map(EntityType::getDescription).orElse(Component.literal(id)))
         .withValues(artillery)
         .withInitialValue(vehicle)
         .displayOnlyValue()
         .create(cx - 100, y + 120, 106, 20, Component.empty(), (button, picked) -> {
            selectedArtillery = artillery.indexOf(picked);
            this.rebuildWidgets();
         });
      picker.active = !local;
      this.addRenderableWidget(picker);
      EditBox vehicleBox = this.multiplierBox(cx + 10, y + 120, world.artillery(vehicle), worldEditable);
      this.addRenderableWidget(
         this.setButton(cx + 64, y + 120, worldEditable, () -> this.sendMultiplier(SetWorldSettingPacket.Kind.ARTILLERY_VEHICLE, vehicle, vehicleBox))
      );
      this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose()).bounds(cx - 100, y + 170, 200, 20).build());
   }

   private int top() {
      return this.height / 2 - 92;
   }

   private EditBox multiplierBox(int x, int y, float value, boolean active) {
      EditBox box = new EditBox(this.font, x, y, 50, 20, Component.translatable("gui.fcp.config.artillery_vehicle"));
      box.setValue(trim(value));
      box.setFilter(s -> s.matches("[0-9]*[.]?[0-9]*"));
      box.setEditable(active);
      this.addRenderableWidget(box);
      return box;
   }

   private Button setButton(int x, int y, boolean active, Runnable onPress) {
      Button button = Button.builder(Component.translatable("gui.fcp.config.set"), b -> onPress.run()).bounds(x, y, 36, 20).build();
      button.active = active;
      return button;
   }

   private static String trim(float value) {
      return value == Math.rint(value) ? String.valueOf((int)value) : String.valueOf(value);
   }

   private void sendMultiplier(SetWorldSettingPacket.Kind kind, String vehicle, EditBox box) {
      try {
         this.sendWorld(kind, vehicle, Float.parseFloat(box.getValue()));
      } catch (NumberFormatException var5) {
      }
   }

   private void sendWorld(SetWorldSettingPacket.Kind kind, String vehicle, float value) {
      this.awaitingServer = true;
      FCPNetwork.FCP_HANDLER.sendToServer(new SetWorldSettingPacket(kind, vehicle, value));
   }

   private void onToggle(boolean newValue) {
      if (this.inWorld()) {
         this.awaitingServer = true;
         FCPNetwork.FCP_HANDLER.sendToServer(new SetMulticrewPacket(newValue));
      } else {
         FCPConfig.setMulticrew(newValue);
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      int cx = this.width / 2;
      int y = this.top();
      graphics.drawCenteredString(this.font, this.title, cx, y - 20, 16777215);
      Component worldLabel = Component.translatable("gui.fcp.config.artillery_world");
      graphics.drawString(this.font, worldLabel, cx + 4 - this.font.width(worldLabel), y + 102, 14737632);
      Component status = this.statusLine();
      if (status != null) {
         graphics.drawCenteredString(this.font, status, cx, y + 146, 10526880);
      }

      Component hint = this.inWorld() ? Component.translatable("gui.fcp.config.artillery_hint") : Component.translatable("gui.fcp.config.world_only");
      graphics.drawCenteredString(this.font, hint, cx, y + 156, 8421504);
   }

   @Nullable
   private Component statusLine() {
      if (!this.inWorld()) {
         return Component.translatable("gui.fcp.config.local_hint");
      } else if (this.serverMulticrew == null) {
         return Component.translatable("gui.fcp.config.loading");
      } else {
         return !this.canEdit ? Component.translatable("gui.fcp.config.requires_op") : Component.translatable("gui.fcp.config.server_hint");
      }
   }

   public void onClose() {
      Minecraft.getInstance().setScreen(this.parent);
   }
}

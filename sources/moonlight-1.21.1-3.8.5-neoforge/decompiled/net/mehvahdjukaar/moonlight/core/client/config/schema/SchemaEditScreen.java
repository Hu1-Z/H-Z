package net.mehvahdjukaar.moonlight.core.client.config.schema;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.DataResult.Error;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.mehvahdjukaar.codecui.SchemaCodec;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigEditSession;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.mehvahdjukaar.moonlight.api.client.gui.misc.ConfigGuiColors;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigCategory;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigNode;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigOption;
import net.mehvahdjukaar.moonlight.core.client.config.CategoryRow;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigPageScreen;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigRow;
import net.mehvahdjukaar.moonlight.core.client.config.ConfigRowList;
import net.mehvahdjukaar.moonlight.core.client.config.OptionRow;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class SchemaEditScreen extends ConfigPageScreen {
   private static final int ADD_ENTRY_STRIP = 24;
   private final SchemaEditScreen.FormEdit edit;
   private final ConfigCategory category;
   @Nullable
   private final SchemaCategory.Entries<?> entries;
   private final int extraFooter;
   @Nullable
   private final SchemaEditScreen parentPage;
   @Nullable
   private Button addButton;
   @Nullable
   private Component error;

   public static <T> Screen create(ConfigOption.SchemaOption<T> option, ConfigEditSession outerSession, Runnable onChange) {
      SchemaCodec<T> codec = option.codec;
      T current = outerSession.valueOrPendingValue(option);
      JsonElement currentJson = encode(codec, current);
      JsonElement defaultJson = encode(codec, option.defaultValue());
      SchemaForm form = SchemaForm.build(option.title(), codec.schema(), currentJson, defaultJson);
      SchemaEditScreen.FormEdit edit = new SchemaEditScreen.FormEdit(
         ConfigEditSession.scratch(Minecraft.getInstance().screen), form.editedValue(), codec, putInto(outerSession, option, onChange)
      );
      return new SchemaEditScreen(form.rootPage(), null, edit);
   }

   public static Screen create(ConfigOption.ListOption option, ConfigEditSession outerSession, Runnable onChange) {
      SchemaCategory.ListEntries page = SchemaForm.listOptionEntries(option, outerSession.valueOrPendingValue(option));
      SchemaEditScreen.FormEdit edit = new SchemaEditScreen.FormEdit(
         ConfigEditSession.scratch(Minecraft.getInstance().screen), page, Codec.STRING.listOf(), putInto(outerSession, option, onChange)
      );
      return new SchemaEditScreen(page, null, edit);
   }

   private static Consumer<Object> putInto(ConfigEditSession outerSession, ConfigOption<?> option, Runnable onChange) {
      return decoded -> {
         outerSession.put(option, decoded);
         onChange.run();
      };
   }

   private SchemaEditScreen(ConfigCategory category, @Nullable SchemaEditScreen parentPage, SchemaEditScreen.FormEdit edit) {
      super(category.title());
      this.category = category;
      this.entries = category instanceof SchemaCategory.Entries<?> e ? e : null;
      this.extraFooter = this.entries != null ? 24 : 0;
      this.parentPage = parentPage;
      this.edit = edit;
   }

   private static <T> JsonElement encode(Codec<T> codec, @Nullable T value) {
      return (JsonElement)(value == null ? new JsonObject() : (JsonElement)codec.encodeStart(JsonOps.INSTANCE, value).result().orElseGet(JsonObject::new));
   }

   private boolean isRoot() {
      return this.parentPage == null;
   }

   @Override
   public ConfigEditSession session() {
      return this.edit.session;
   }

   @Override
   public void openCategory(ConfigCategory cat) {
      this.minecraft.setScreen(new SchemaEditScreen(cat, this, this.edit));
   }

   @Override
   public void onValueEdited() {
      this.error = null;
      if (this.category instanceof SchemaCategory page && page.rebuildRowsIfSchemaChanged(this.edit.session)) {
         this.refreshRows();
      }
   }

   protected void init() {
      this.overlay.clear();
      this.list = new ConfigRowList(this.minecraft, this.width, this.height - 44 - 36 - this.extraFooter, 44, 24);
      this.populate();
      this.addRenderableWidget(this.list);
      int y = this.height - 28;
      int cx = this.width / 2;
      if (this.entries != null) {
         Component label = Component.literal("+ ")
            .withStyle(ChatFormatting.AQUA)
            .append(Component.translatable("gui.moonlight.config.list_add").withStyle(ChatFormatting.RESET));
         this.addButton = Button.builder(label, b -> this.addEntry(this.entries)).bounds(cx - 100, y - 24, 200, 20).build();
         this.addButton.active = this.entries.canAdd();
         this.addRenderableWidget(this.addButton);
      }

      if (this.isRoot()) {
         this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.commit()).bounds(cx - 100, y, 96, 20).build());
         this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose()).bounds(cx + 4, y, 96, 20).build());
      } else {
         this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, b -> this.onClose()).bounds(cx - 50, y, 100, 20).build());
      }
   }

   @Override
   protected void populate() {
      List<ConfigRow> rows = new ArrayList<>();
      List<ConfigNode> nodes = this.category.entries();
      boolean plainList = this.entries instanceof SchemaCategory.ListEntries;

      for (int i = 0; i < nodes.size(); i++) {
         ConfigRow row;
         if (nodes.get(i) instanceof ConfigCategory cat) {
            row = new CategoryRow(this, cat);
         } else if (plainList) {
            row = new WideOptionRow(this, (ConfigOption<?>)nodes.get(i), 256);
         } else {
            row = new OptionRow(this, (ConfigOption<?>)nodes.get(i));
         }

         rows.add(this.entries == null ? row : this.removableEntryRow(this.entries, row, i));
      }

      this.list.setRows(rows);
   }

   private ConfigRow removableEntryRow(SchemaCategory.Entries<?> entries, ConfigRow row, int index) {
      if (entries instanceof SchemaCategory.MapEntries map) {
         row = new KeyValueRow(this, map.keyOption(index), row, () -> map.isDuplicateKey(this.edit.session, index));
      }

      return new ListEntryRow(row, entries.canRemove(), () -> this.removeEntry(entries, index));
   }

   private void addEntry(SchemaCategory.Entries<?> entries) {
      entries.addEntry(this.edit.session);
      this.refreshRows();
      this.list.setScrollAmount(this.list.getMaxScroll());
   }

   private void removeEntry(SchemaCategory.Entries<?> entries, int index) {
      entries.removeEntry(this.edit.session, index);
      this.refreshRows();
   }

   private void refreshRows() {
      double scroll = this.list.getScrollAmount();
      this.overlay.clear();
      this.populate();
      this.list.setScrollAmount(scroll);
      if (this.addButton != null && this.entries != null) {
         this.addButton.active = this.entries.canAdd();
      }

      this.error = null;
   }

   private void commit() {
      JsonElement json = this.edit.editedValue.toJson(this.edit.session);
      DataResult<?> result = this.edit.codec.parse(JsonOps.INSTANCE, json);
      Optional<?> value = result.result();
      if (value.isPresent()) {
         this.edit.onDone.accept(value.get());
         this.minecraft.setScreen(this.edit.session.returnScreen());
      } else {
         this.error = Component.translatable("gui.moonlight.config.schema_invalid", new Object[]{result.error().<String>map(Error::message).orElse("")});
      }
   }

   public void onClose() {
      this.minecraft.setScreen(this.isRoot() ? this.edit.session.returnScreen() : this.parentPage);
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderBackground(graphics, mouseX, mouseY, partialTick);
      GuiHelper.renderHeaderBar(graphics, this.font, this.title, this.width, 44);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      if (!this.renderOverlayOrTooltip(graphics, mouseX, mouseY)) {
         if (this.error != null) {
            graphics.drawCenteredString(this.font, this.error, this.width / 2, this.height - 42 - this.extraFooter, ConfigGuiColors.ERROR);
         }
      }
   }

   private record FormEdit(ConfigEditSession session, SchemaForm.FormPart editedValue, Codec<?> codec, Consumer<Object> onDone) {
   }
}

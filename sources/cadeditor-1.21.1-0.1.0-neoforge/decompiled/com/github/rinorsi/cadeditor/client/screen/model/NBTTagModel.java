package com.github.rinorsi.cadeditor.client.screen.model;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableList;
import com.github.franckyi.databindings.api.StringProperty;
import com.github.franckyi.guapi.api.mvc.Model;
import com.github.franckyi.guapi.api.node.TreeView;
import com.github.rinorsi.cadeditor.client.context.EditorContext;
import com.github.rinorsi.cadeditor.mixin.CompoundTagMixin;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.apache.commons.lang3.ArrayUtils;

public class NBTTagModel implements TreeView.TreeItem<NBTTagModel>, Model {
   private final ObservableList<NBTTagModel> children = ObservableList.create();
   private final BooleanProperty expandedProperty = BooleanProperty.create();
   private final ObjectProperty<NBTTagModel> parentProperty;
   private final BooleanProperty childrenChangedProperty = BooleanProperty.create();
   private final StringProperty nameProperty;
   private final StringProperty valueProperty;
   private final BooleanProperty validProperty = BooleanProperty.create();
   protected final Tag tag;
   protected byte forcedTagType;
   private final EditorContext<?> context;

   public NBTTagModel(EditorContext<?> context, Tag tag) {
      this(context, tag, null, null, null);
      this.setExpanded(true);
   }

   public NBTTagModel(EditorContext<?> context, byte forcedTagType, NBTTagModel parent, String value) {
      this(context, null, parent, null, value);
      this.forcedTagType = forcedTagType;
   }

   public NBTTagModel(EditorContext<?> context, Tag tag, NBTTagModel parent, String name, String value) {
      this.tag = tag;
      this.context = context != null ? context : (parent != null ? parent.getContext() : null);
      this.parentProperty = ObjectProperty.create(parent);
      this.nameProperty = StringProperty.create(name);
      this.valueProperty = StringProperty.create(value);
      if (tag != null) {
         switch (tag.getId()) {
            case 1:
               this.setValue(Byte.toString(((ByteTag)tag).getAsByte()));
               break;
            case 2:
               this.setValue(Short.toString(((ShortTag)tag).getAsShort()));
               break;
            case 3:
               this.setValue(Integer.toString(((IntTag)tag).getAsInt()));
               break;
            case 4:
               this.setValue(Long.toString(((LongTag)tag).getAsLong()));
               break;
            case 5:
               this.setValue(Float.toString(((FloatTag)tag).getAsFloat()));
               break;
            case 6:
               this.setValue(Double.toString(((DoubleTag)tag).getAsDouble()));
               break;
            case 7:
               this.children
                  .setAll(
                     Stream.of(ArrayUtils.toObject(((ByteArrayTag)tag).getAsByteArray()))
                        .map(b -> new NBTTagModel(this.getContext(), (byte)1, this, Byte.toString(b)))
                        .toList()
                  );
               break;
            case 8:
            default:
               this.setValue(tag.getAsString());
               break;
            case 9:
               this.children.setAll(((ListTag)tag).stream().map(tag1 -> new NBTTagModel(this.getContext(), tag1, this, null, null)).toList());
               break;
            case 10:
               this.children
                  .setAll(
                     ((CompoundTagMixin)tag)
                        .getEntries()
                        .stream()
                        .map(entry -> new NBTTagModel(this.getContext(), entry.getValue(), this, entry.getKey(), null))
                        .toList()
                  );
               break;
            case 11:
               this.children
                  .setAll(
                     Stream.of(ArrayUtils.toObject(((IntArrayTag)tag).getAsIntArray()))
                        .map(i -> new NBTTagModel(this.getContext(), (byte)3, this, Integer.toString(i)))
                        .toList()
                  );
               break;
            case 12:
               this.children
                  .setAll(
                     Stream.of(ArrayUtils.toObject(((LongArrayTag)tag).getAsLongArray()))
                        .map(l -> new NBTTagModel(this.getContext(), (byte)4, this, Long.toString(l)))
                        .toList()
                  );
         }
      }

      this.getChildren().addListener(() -> this.getRoot().setChildrenChanged(true));
      this.validProperty().bind(this.getChildren().allMatch(NBTTagModel::isValid, NBTTagModel::validProperty));
   }

   @Override
   public ObservableList<NBTTagModel> getChildren() {
      return this.children;
   }

   @Override
   public BooleanProperty expandedProperty() {
      return this.expandedProperty;
   }

   @Override
   public ObjectProperty<NBTTagModel> parentProperty() {
      return this.parentProperty;
   }

   @Override
   public BooleanProperty childrenChangedProperty() {
      return this.childrenChangedProperty;
   }

   public EditorContext<?> getContext() {
      return this.context;
   }

   public String getName() {
      return this.nameProperty().getValue();
   }

   public StringProperty nameProperty() {
      return this.nameProperty;
   }

   public void setName(String value) {
      this.nameProperty().setValue(value);
   }

   public String getValue() {
      return this.valueProperty().getValue();
   }

   public StringProperty valueProperty() {
      return this.valueProperty;
   }

   public void setValue(String value) {
      this.valueProperty().setValue(value);
   }

   public boolean isValid() {
      return this.validProperty().getValue();
   }

   public BooleanProperty validProperty() {
      return this.validProperty;
   }

   public void setValid(boolean value) {
      this.validProperty().setValue(value);
   }

   public NBTTagModel getParent() {
      return this.parentProperty().getValue();
   }

   public byte getTagType() {
      return this.tag != null ? this.tag.getId() : this.forcedTagType;
   }

   public boolean canBuild() {
      return this.tag != null;
   }

   public Tag build() {
      if (this.canBuild()) {
         switch (this.tag.getId()) {
            case 1:
               return ByteTag.valueOf(Byte.parseByte(this.getValue()));
            case 2:
               return ShortTag.valueOf(Short.parseShort(this.getValue()));
            case 3:
               return IntTag.valueOf(Integer.parseInt(this.getValue()));
            case 4:
               return LongTag.valueOf(Long.parseLong(this.getValue()));
            case 5:
               return FloatTag.valueOf(Float.parseFloat(this.getValue()));
            case 6:
               return DoubleTag.valueOf(Double.parseDouble(this.getValue()));
            case 7:
               return new ByteArrayTag(this.getChildren().stream().map(NBTTagModel::getValue).map(Byte::parseByte).toList());
            case 8:
               return StringTag.valueOf(this.getValue());
            case 9:
               ListTag listTag = new ListTag();
               listTag.addAll(this.getChildren().stream().map(NBTTagModel::build).toList());
               return listTag;
            case 10:
               CompoundTag compoundTag = new CompoundTag();
               this.getChildren().forEach(childTag -> compoundTag.put(childTag.getName(), childTag.build()));
               return compoundTag;
            case 11:
               return new IntArrayTag(this.getChildren().stream().map(NBTTagModel::getValue).map(Integer::parseInt).toList());
            case 12:
               return new LongArrayTag(this.getChildren().stream().map(NBTTagModel::getValue).map(Long::parseLong).toList());
         }
      }

      return null;
   }

   public NBTTagModel createClipboardTag() {
      return this.canBuild()
         ? new NBTTagModel(this.getContext(), this.build(), null, this.getName(), this.getValue())
         : new NBTTagModel(this.getContext(), this.getTagType(), null, this.getValue());
   }

   public List<String> getPath() {
      LinkedList<String> path = new LinkedList<>();

      for (NBTTagModel current = this; current != null; current = current.getParent()) {
         String name = current.getName();
         if (name != null) {
            path.addFirst(name);
         } else if (current.getParent() != null && current.getParent().getTagType() == 9) {
            int index = current.getParent().getChildren().indexOf(current);
            path.addFirst("[" + index + "]");
         }
      }

      return List.copyOf(path);
   }

   public List<String> getStringSuggestions() {
      EditorContext<?> ctx = this.getContext();
      return ctx == null ? List.of() : ctx.getStringSuggestions(this.getPath());
   }
}

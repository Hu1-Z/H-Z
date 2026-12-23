package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.HideFlagEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;

public class ItemHideFlagsCategoryModel extends ItemEditorCategoryModel {
   private final EnumSet<ItemHideFlagsCategoryModel.HideFlag> selectedFlags = EnumSet.noneOf(ItemHideFlagsCategoryModel.HideFlag.class);

   public ItemHideFlagsCategoryModel(ItemEditorModel editor) {
      super(ModTexts.HIDE_FLAGS, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      EnumSet<ItemHideFlagsCategoryModel.HideFlag> initial = EnumSet.noneOf(ItemHideFlagsCategoryModel.HideFlag.class);
      this.selectedFlags.clear();
      initial.addAll(ItemHideFlagsCategoryModel.TooltipDisplaySupport.INSTANCE.read(stack));
      initial.addAll(this.readLegacyFlags(stack));
      if (initial.isEmpty()) {
         initial.addAll(this.readComponentVisibilityFallback(stack));
      }

      for (ItemHideFlagsCategoryModel.HideFlag flag : ItemHideFlagsCategoryModel.HideFlag.values()) {
         boolean selected = initial.contains(flag);
         if (selected) {
            this.selectedFlags.add(flag);
         }

         this.getEntries().add(new HideFlagEntryModel(this, flag, selected, value -> this.setFlag(flag, value)));
      }
   }

   private EnumSet<ItemHideFlagsCategoryModel.HideFlag> readLegacyFlags(ItemStack stack) {
      EnumSet<ItemHideFlagsCategoryModel.HideFlag> flags = EnumSet.noneOf(ItemHideFlagsCategoryModel.HideFlag.class);
      if (stack.has(DataComponents.HIDE_TOOLTIP)) {
         flags.add(ItemHideFlagsCategoryModel.HideFlag.OTHER);
      } else if (stack.has(DataComponents.HIDE_ADDITIONAL_TOOLTIP)) {
         for (ItemHideFlagsCategoryModel.HideFlag flag : ItemHideFlagsCategoryModel.HideFlag.values()) {
            if (flag != ItemHideFlagsCategoryModel.HideFlag.OTHER) {
               flags.add(flag);
            }
         }
      } else {
         int mask = this.getTag() != null ? this.getTag().getInt("HideFlags") : 0;
         if (mask != 0) {
            for (ItemHideFlagsCategoryModel.HideFlag flag : ItemHideFlagsCategoryModel.HideFlag.values()) {
               if ((mask & flag.getValue()) != 0) {
                  flags.add(flag);
               }
            }
         }
      }

      return flags;
   }

   @Override
   public void apply() {
      super.apply();
      this.refreshSelectedFlags();
      ItemStack stack = this.getParent().getContext().getItemStack();
      ItemHideFlagsCategoryModel.TooltipDisplaySupport.INSTANCE.clear(stack);
      stack.remove(DataComponents.HIDE_TOOLTIP);
      stack.remove(DataComponents.HIDE_ADDITIONAL_TOOLTIP);
      EnumSet<ItemHideFlagsCategoryModel.HideFlag> storedFlags = EnumSet.copyOf(this.selectedFlags);
      EnumSet<ItemHideFlagsCategoryModel.HideFlag> componentFlags = EnumSet.copyOf(storedFlags);
      boolean hideTooltip = componentFlags.remove(ItemHideFlagsCategoryModel.HideFlag.OTHER);
      Set<DataComponentType<?>> hiddenComponents = new LinkedHashSet<>();

      for (ItemHideFlagsCategoryModel.HideFlag flag : componentFlags) {
         hiddenComponents.addAll(flag.hiddenComponents());
      }

      boolean tooltipApplied = ItemHideFlagsCategoryModel.TooltipDisplaySupport.INSTANCE.apply(stack, hideTooltip, hiddenComponents);
      if (!tooltipApplied) {
         this.applyLegacyComponentVisibility(stack, componentFlags, hideTooltip);
         this.writeLegacyMask(storedFlags);
      } else if (this.getTag() != null) {
         this.getTag().remove("HideFlags");
      }

      this.syncEntriesWithStack(stack);
   }

   private void refreshSelectedFlags() {
      this.selectedFlags.clear();

      for (EntryModel entry : this.getEntries()) {
         if (entry instanceof HideFlagEntryModel flagEntry && Boolean.TRUE.equals(flagEntry.getValue())) {
            this.selectedFlags.add(flagEntry.getHideFlag());
         }
      }
   }

   private void syncEntriesWithStack(ItemStack stack) {
      EnumSet<ItemHideFlagsCategoryModel.HideFlag> actual = EnumSet.noneOf(ItemHideFlagsCategoryModel.HideFlag.class);
      actual.addAll(ItemHideFlagsCategoryModel.TooltipDisplaySupport.INSTANCE.read(stack));
      actual.addAll(this.readLegacyFlags(stack));
      if (actual.isEmpty()) {
         actual.addAll(this.readComponentVisibilityFallback(stack));
      }

      this.selectedFlags.clear();
      this.selectedFlags.addAll(actual);

      for (EntryModel entry : this.getEntries()) {
         if (entry instanceof HideFlagEntryModel flagEntry) {
            flagEntry.syncValue(this.selectedFlags.contains(flagEntry.getHideFlag()));
         }
      }
   }

   private void applyLegacyComponentVisibility(ItemStack stack, EnumSet<ItemHideFlagsCategoryModel.HideFlag> componentFlags, boolean hideTooltip) {
      if (hideTooltip) {
         stack.set(DataComponents.HIDE_TOOLTIP, Unit.INSTANCE);
      } else {
         stack.remove(DataComponents.HIDE_TOOLTIP);
      }

      this.applyComponentVisibilityFallback(stack, componentFlags);
   }

   private EnumSet<ItemHideFlagsCategoryModel.HideFlag> readComponentVisibilityFallback(ItemStack stack) {
      EnumSet<ItemHideFlagsCategoryModel.HideFlag> flags = EnumSet.noneOf(ItemHideFlagsCategoryModel.HideFlag.class);

      try {
         for (ItemHideFlagsCategoryModel.HideFlag flag : ItemHideFlagsCategoryModel.HideFlag.values()) {
            if (flag != ItemHideFlagsCategoryModel.HideFlag.OTHER) {
               for (DataComponentType<?> type : flag.hiddenComponents()) {
                  Object value = stack.get(type);
                  if (value != null) {
                     boolean show = true;

                     try {
                        Method getter = value.getClass().getMethod("showInTooltip");
                        show = (Boolean)getter.invoke(value);
                     } catch (ReflectiveOperationException ignored) {
                        try {
                           Field field = value.getClass().getDeclaredField("showInTooltip");
                           field.setAccessible(true);
                           show = field.getBoolean(value);
                        } catch (ReflectiveOperationException var13) {
                        }
                     }

                     if (!show) {
                        flags.add(flag);
                        break;
                     }
                  }
               }
            }
         }
      } catch (Exception var15) {
      }

      return flags;
   }

   private void writeLegacyMask(EnumSet<ItemHideFlagsCategoryModel.HideFlag> flags) {
      int mask = 0;

      for (ItemHideFlagsCategoryModel.HideFlag flag : flags) {
         mask |= flag.getValue();
      }

      if (mask != 0) {
         this.getOrCreateTag().putInt("HideFlags", mask);
      } else if (this.getTag() != null) {
         this.getTag().remove("HideFlags");
      }
   }

   private void setFlag(ItemHideFlagsCategoryModel.HideFlag flag, boolean value) {
      if (value) {
         this.selectedFlags.add(flag);
      } else {
         this.selectedFlags.remove(flag);
      }
   }

   private void applyComponentVisibilityFallback(ItemStack stack, Set<ItemHideFlagsCategoryModel.HideFlag> flags) {
      for (ItemHideFlagsCategoryModel.HideFlag flag : ItemHideFlagsCategoryModel.HideFlag.values()) {
         if (flag != ItemHideFlagsCategoryModel.HideFlag.OTHER) {
            boolean show = !flags.contains(flag);

            for (DataComponentType<?> type : flag.hiddenComponents()) {
               setShowInTooltip(stack, type, show);
            }
         }
      }
   }

   private static void setShowInTooltip(ItemStack stack, DataComponentType type, boolean show) {
      Object value = stack.get(type);
      if (value != null) {
         try {
            Class<?> clazz = value.getClass();
            Boolean current = null;

            try {
               Method getter = clazz.getMethod("showInTooltip");
               current = (Boolean)getter.invoke(value);
            } catch (NoSuchMethodException ignored) {
               try {
                  Field field = clazz.getDeclaredField("showInTooltip");
                  field.setAccessible(true);
                  current = field.getBoolean(value);
               } catch (NoSuchFieldException | IllegalAccessException var15) {
               }
            }

            if (current != null && current == show) {
               return;
            }

            try {
               Method method = clazz.getMethod("withShowInTooltip", boolean.class);
               if (clazz.isAssignableFrom(method.getReturnType())) {
                  Object newVal = method.invoke(value, show);
                  if (newVal != null) {
                     stack.set(type, newVal);
                     return;
                  }
               }
            } catch (NoSuchMethodException var14) {
            }

            for (Method method : clazz.getMethods()) {
               if (!Modifier.isStatic(method.getModifiers())
                  && method.getParameterCount() == 1
                  && method.getParameterTypes()[0] == boolean.class
                  && clazz.isAssignableFrom(method.getReturnType())) {
                  try {
                     Object newVal = method.invoke(value, show);
                     if (newVal != null) {
                        stack.set(type, newVal);
                        return;
                     }
                  } catch (ReflectiveOperationException var13) {
                  }
               }
            }

            if (clazz.isRecord()) {
               RecordComponent[] components = clazz.getRecordComponents();
               Object[] args = new Object[components.length];
               Class<?>[] types = new Class[components.length];
               boolean hasShowField = false;

               for (int i = 0; i < components.length; i++) {
                  RecordComponent rc = components[i];
                  types[i] = rc.getType();
                  Object arg = rc.getAccessor().invoke(value);
                  if (rc.getName().equals("showInTooltip") && (types[i] == boolean.class || types[i] == Boolean.class)) {
                     arg = show;
                     hasShowField = true;
                  }

                  args[i] = arg;
               }

               if (hasShowField) {
                  Constructor<?> ctor = clazz.getDeclaredConstructor(types);
                  ctor.setAccessible(true);
                  Object newVal = ctor.newInstance(args);
                  stack.set(type, newVal);
               }
            }
         } catch (ReflectiveOperationException var17) {
         }
      }
   }

   public enum HideFlag {
      ENCHANTMENTS(DataComponents.ENCHANTMENTS, DataComponents.STORED_ENCHANTMENTS),
      ATTRIBUTE_MODIFIERS(DataComponents.ATTRIBUTE_MODIFIERS),
      UNBREAKABLE(DataComponents.UNBREAKABLE),
      CAN_DESTROY(DataComponents.CAN_BREAK),
      CAN_PLACE_ON(DataComponents.CAN_PLACE_ON),
      OTHER(),
      DYED(DataComponents.DYED_COLOR),
      ARMOR_TRIMS(DataComponents.TRIM),
      JUKEBOX(DataComponents.JUKEBOX_PLAYABLE),
      LORE(DataComponents.LORE);

      private static final Map<DataComponentType<?>, ItemHideFlagsCategoryModel.HideFlag> COMPONENT_TO_FLAG = new HashMap<>();
      private final Set<DataComponentType<?>> hiddenComponents;

      HideFlag(DataComponentType<?>... components) {
         this.hiddenComponents = Set.of(components);
      }

      public MutableComponent getName() {
         return ModTexts.gui(this.name().toLowerCase(Locale.ROOT));
      }

      public int getValue() {
         return 1 << this.ordinal();
      }

      public Collection<DataComponentType<?>> hiddenComponents() {
         return this.hiddenComponents;
      }

      public static ItemHideFlagsCategoryModel.HideFlag fromComponent(DataComponentType<?> type) {
         return COMPONENT_TO_FLAG.get(type);
      }

      static {
         for (ItemHideFlagsCategoryModel.HideFlag flag : values()) {
            for (DataComponentType<?> type : flag.hiddenComponents) {
               COMPONENT_TO_FLAG.put(type, flag);
            }
         }
      }
   }

   private static final class TooltipDisplaySupport {
      static final ItemHideFlagsCategoryModel.TooltipDisplaySupport INSTANCE = new ItemHideFlagsCategoryModel.TooltipDisplaySupport();
      private final DataComponentType<Object> type;
      private final Constructor<?> ctor;
      private final Method hideTooltipGetter;
      private final Method hiddenComponentsGetter;

      private TooltipDisplaySupport() {
         DataComponentType<Object> t = null;
         Constructor<?> c = null;
         Method mHide = null;
         Method mHidden = null;

         try {
            Field field = DataComponents.class.getDeclaredField("TOOLTIP_DISPLAY");
            t = (DataComponentType<Object>)field.get(null);
            Class<?> displayClass = Class.forName("net.minecraft.world.item.component.TooltipDisplay");
            c = displayClass.getDeclaredConstructor(boolean.class, Set.class);
            mHide = displayClass.getMethod("hideTooltip");
            mHidden = displayClass.getMethod("hiddenComponents");
         } catch (ReflectiveOperationException var7) {
         }

         this.type = t;
         this.ctor = c;
         this.hideTooltipGetter = mHide;
         this.hiddenComponentsGetter = mHidden;
      }

      private boolean available() {
         return this.type != null && this.ctor != null && this.hideTooltipGetter != null && this.hiddenComponentsGetter != null;
      }

      private EnumSet<ItemHideFlagsCategoryModel.HideFlag> read(ItemStack stack) {
         EnumSet<ItemHideFlagsCategoryModel.HideFlag> flags = EnumSet.noneOf(ItemHideFlagsCategoryModel.HideFlag.class);
         if (!this.available()) {
            return flags;
         }

         Object value = stack.get(this.type);
         if (value == null) {
            return flags;
         }

         try {
            if ((Boolean)this.hideTooltipGetter.invoke(value)) {
               flags.add(ItemHideFlagsCategoryModel.HideFlag.OTHER);
            }

            Object hidden = this.hiddenComponentsGetter.invoke(value);
            if (hidden instanceof Iterable) {
               for (Object o : (Iterable)hidden) {
                  if (o instanceof DataComponentType<?> dc) {
                     ItemHideFlagsCategoryModel.HideFlag flag = ItemHideFlagsCategoryModel.HideFlag.fromComponent(dc);
                     if (flag != null) {
                        flags.add(flag);
                     }
                  }
               }
            }
         } catch (ReflectiveOperationException var10) {
         }

         return flags;
      }

      private boolean apply(ItemStack stack, boolean hideTooltip, Set<DataComponentType<?>> components) {
         if (!this.available()) {
            return false;
         }

         try {
            if (!hideTooltip && components.isEmpty()) {
               stack.remove(this.type);
            } else {
               Object value = this.ctor.newInstance(hideTooltip, Set.copyOf(components));
               stack.set(this.type, value);
            }

            return true;
         } catch (ReflectiveOperationException ignored) {
            return false;
         }
      }

      private void clear(ItemStack stack) {
         if (this.type != null) {
            stack.remove(this.type);
         }
      }
   }
}

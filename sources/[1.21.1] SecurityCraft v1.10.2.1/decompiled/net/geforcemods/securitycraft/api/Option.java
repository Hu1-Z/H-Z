package net.geforcemods.securitycraft.api;

import java.util.function.Supplier;
import net.geforcemods.securitycraft.misc.TargetingMode;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public abstract class Option<T> {
   private String name;
   protected T value;
   private T defaultValue;
   private T increment;
   private T minimum;
   private T maximum;

   protected Option(String optionName, T value) {
      this.name = optionName;
      this.value = value;
      this.defaultValue = value;
   }

   protected Option(String optionName, T value, T min, T max, T increment) {
      this.name = optionName;
      this.value = value;
      this.defaultValue = value;
      this.increment = increment;
      this.minimum = min;
      this.maximum = max;
   }

   public abstract void toggle();

   public abstract void load(CompoundTag var1);

   public abstract void save(CompoundTag var1, T var2);

   public void save(CompoundTag tag) {
      this.save(tag, this.value);
   }

   public void copy(Option<?> option) {
      this.value = (T)option.get();
   }

   public String getName() {
      return this.name;
   }

   public T get() {
      return this.value;
   }

   public void setValue(T value) {
      this.value = value;
   }

   public T getDefaultValue() {
      return this.defaultValue;
   }

   public T getIncrement() {
      return this.increment;
   }

   public T getMin() {
      return this.minimum;
   }

   public T getMax() {
      return this.maximum;
   }

   public boolean isSlider() {
      return false;
   }

   public String getKey(String denotation) {
      return "option." + denotation + "." + this.getName();
   }

   public String getDescriptionKey(String denotation) {
      return this.getKey(denotation) + ".description";
   }

   public Component getDefaultInfo() {
      return Component.translatable("securitycraft.option.default_with_range", new Object[]{this.getDefaultValue(), this.getMin(), this.getMax()})
         .withStyle(ChatFormatting.GRAY);
   }

   public Component getValueText() {
      return Component.literal(this.toString());
   }

   @Override
   public String toString() {
      return this.value + "";
   }

   public Option.EntityDataWrappedOption<T> wrapForEntityData(EntityDataAccessor<T> entityDataKey, Supplier<SynchedEntityData> entityData) {
      return new Option.EntityDataWrappedOption<>(this, entityDataKey, entityData);
   }

   public static class BooleanOption extends Option<Boolean> {
      public BooleanOption(String optionName, Boolean value) {
         super(optionName, value);
      }

      @Override
      public void toggle() {
         this.setValue(!(Boolean)this.get());
      }

      @Override
      public void load(CompoundTag tag) {
         if (tag.contains(this.getName())) {
            this.value = tag.getBoolean(this.getName());
         } else {
            this.value = (Boolean)this.getDefaultValue();
         }
      }

      public void save(CompoundTag tag, Boolean value) {
         tag.putBoolean(this.getName(), value);
      }

      @Override
      public Component getDefaultInfo() {
         return Component.translatable(
               "securitycraft.option.default",
               new Object[]{Component.translatable(this.getDefaultValue() ? "gui.securitycraft:invScan.yes" : "gui.securitycraft:invScan.no")}
            )
            .withStyle(ChatFormatting.GRAY);
      }

      @Override
      public Component getValueText() {
         return Component.translatable(this.get() ? "gui.securitycraft:invScan.yes" : "gui.securitycraft:invScan.no");
      }
   }

   public static class DisabledOption extends Option.BooleanOption {
      public DisabledOption(Boolean value) {
         super("disabled", value);
      }

      @Override
      public String getKey(String denotation) {
         return "option.generic.disabled";
      }
   }

   public static class DoubleOption extends Option<Double> {
      public DoubleOption(String optionName, Double value, Double min, Double max, Double increment) {
         super(optionName, value, min, max, increment);
      }

      @Override
      public void toggle() {
      }

      @Override
      public void load(CompoundTag tag) {
         if (tag.contains(this.getName())) {
            this.value = tag.getDouble(this.getName());
         } else {
            this.value = (Double)this.getDefaultValue();
         }
      }

      public void save(CompoundTag tag, Double value) {
         tag.putDouble(this.getName(), value);
      }

      @Override
      public String toString() {
         return Double.toString(this.value).length() > 5 ? Double.toString(this.value).substring(0, 5) : Double.toString(this.value);
      }

      @Override
      public boolean isSlider() {
         return true;
      }
   }

   public static class EntityDataWrappedOption<T> extends Option<T> {
      private final Option<T> wrapped;
      private final EntityDataAccessor<T> entityDataKey;
      private final Supplier<SynchedEntityData> entityData;

      public EntityDataWrappedOption(Option<T> wrapped, EntityDataAccessor<T> entityDataKey, Supplier<SynchedEntityData> entityData) {
         super(wrapped.getName(), wrapped.getDefaultValue());
         this.wrapped = wrapped;
         this.entityDataKey = entityDataKey;
         this.entityData = entityData;
      }

      @Override
      public void toggle() {
         this.wrapped.toggle();
      }

      @Override
      public void load(CompoundTag tag) {
         this.wrapped.load(tag);
         this.entityData.get().set(this.entityDataKey, this.wrapped.get());
      }

      @Override
      public void save(CompoundTag tag, T value) {
         this.wrapped.save(tag, value);
      }

      @Override
      public void save(CompoundTag tag) {
         this.wrapped.save(tag, (T)this.entityData.get().get(this.entityDataKey));
      }

      @Override
      public void copy(Option<?> option) {
         this.wrapped.copy(option);
      }

      @Override
      public final String getName() {
         return this.wrapped.getName();
      }

      @Override
      public T get() {
         return this.wrapped.get();
      }

      @Override
      public void setValue(T value) {
         this.wrapped.setValue(value);
         this.entityData.get().set(this.entityDataKey, this.wrapped.get());
      }

      @Override
      public T getDefaultValue() {
         return this.wrapped.getDefaultValue();
      }

      @Override
      public T getIncrement() {
         return this.wrapped.getIncrement();
      }

      @Override
      public T getMin() {
         return this.wrapped.getMin();
      }

      @Override
      public T getMax() {
         return this.wrapped.getMax();
      }

      @Override
      public boolean isSlider() {
         return this.wrapped.isSlider();
      }

      @Override
      public String getKey(String denotation) {
         return this.wrapped.getKey(denotation);
      }

      @Override
      public String getDescriptionKey(String denotation) {
         return this.wrapped.getDescriptionKey(denotation);
      }

      @Override
      public Component getDefaultInfo() {
         return this.wrapped.getDefaultInfo();
      }

      @Override
      public Component getValueText() {
         return this.wrapped.getValueText();
      }

      @Override
      public String toString() {
         return this.wrapped.toString();
      }

      public Option<T> getWrapped() {
         return this.wrapped;
      }

      public EntityDataAccessor<T> getEntityDataKey() {
         return this.entityDataKey;
      }
   }

   public static class EnumOption<T extends Enum<T>> extends Option<T> {
      private final Class<T> enumClass;

      public EnumOption(String optionName, T value, Class<T> enumClass) {
         super(optionName, value);
         this.enumClass = enumClass;
      }

      @Override
      public void toggle() {
         T[] enumConstants = (T[])((Enum[])this.enumClass.getEnumConstants());
         int next = (((Enum)this.value).ordinal() + 1) % enumConstants.length;
         this.value = enumConstants[next];
      }

      @Override
      public void load(CompoundTag tag) {
         T[] enumConstants = (T[])((Enum[])this.enumClass.getEnumConstants());
         int ordinal = tag.getInt(this.getName());
         if (ordinal >= 0 && ordinal < enumConstants.length) {
            this.value = enumConstants[ordinal];
         } else {
            this.value = (T)this.getDefaultValue();
         }
      }

      public void save(CompoundTag tag, T value) {
         tag.putInt(this.getName(), value.ordinal());
      }

      @Override
      public Component getValueText() {
         return Component.literal(((Enum)this.value).name());
      }

      @Override
      public Component getDefaultInfo() {
         return Component.translatable("securitycraft.option.default", new Object[]{this.getValueText()}).withStyle(ChatFormatting.GRAY);
      }
   }

   public static class IgnoreOwnerOption extends Option.BooleanOption {
      public IgnoreOwnerOption(Boolean value) {
         super("ignoreOwner", value);
      }

      @Override
      public String getKey(String denotation) {
         return "option.generic.ignoreOwner";
      }
   }

   public static class IntOption extends Option<Integer> {
      public IntOption(String optionName, Integer value, Integer min, Integer max, Integer increment) {
         super(optionName, value, min, max, increment);
      }

      @Override
      public void toggle() {
      }

      @Override
      public void load(CompoundTag tag) {
         if (tag.contains(this.getName())) {
            this.value = tag.getInt(this.getName());
         } else {
            this.value = (Integer)this.getDefaultValue();
         }
      }

      public void save(CompoundTag tag, Integer value) {
         tag.putInt(this.getName(), value);
      }

      @Override
      public boolean isSlider() {
         return true;
      }
   }

   public static class RespectInvisibilityOption extends Option.BooleanOption {
      public RespectInvisibilityOption() {
         this(false);
      }

      public RespectInvisibilityOption(Boolean value) {
         super("respectInvisibility", value);
      }

      @Override
      public String getKey(String denotation) {
         return "option.generic.respectInvisibility";
      }

      public boolean isConsideredInvisible(LivingEntity entity) {
         return (Boolean)this.get() && entity.hasEffect(MobEffects.INVISIBILITY);
      }
   }

   public static class SendAllowlistMessageOption extends Option.BooleanOption {
      public SendAllowlistMessageOption(Boolean value) {
         super("sendAllowlistMessage", value);
      }

      @Override
      public String getKey(String denotation) {
         return "option.generic.sendAllowlistMessage";
      }
   }

   public static class SendDenylistMessageOption extends Option.BooleanOption {
      public SendDenylistMessageOption(Boolean value) {
         super("sendDenylistMessage", value);
      }

      @Override
      public String getKey(String denotation) {
         return "option.generic.sendDenylistMessage";
      }
   }

   public static class SignalLengthOption extends Option.IntOption {
      public SignalLengthOption(int defaultLength) {
         super("signalLength", defaultLength, 0, 400, 5);
      }

      @Override
      public String getKey(String denotation) {
         return "option.generic.signalLength";
      }
   }

   public static class SmartModuleCooldownOption extends Option.IntOption {
      public SmartModuleCooldownOption() {
         super("smartModuleCooldown", 100, 20, 400, 1);
      }

      @Override
      public String getKey(String denotation) {
         return "option.generic.smartModuleCooldown";
      }
   }

   public static class TargetingModeOption extends Option.EnumOption<TargetingMode> {
      public TargetingModeOption(TargetingMode defaultValue) {
         super("targetingMode", defaultValue, TargetingMode.class);
      }

      @Override
      public String getKey(String denotation) {
         return "option.generic.targetingMode";
      }

      @Override
      public Component getValueText() {
         return this.value.translate();
      }
   }
}

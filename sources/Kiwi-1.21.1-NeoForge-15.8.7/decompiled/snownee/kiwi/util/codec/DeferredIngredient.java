package snownee.kiwi.util.codec;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Ingredient.TagValue;
import net.minecraft.world.item.crafting.Ingredient.Value;
import snownee.kiwi.mixin.customization.Ingredient_TagValueAccess;
import snownee.kiwi.util.DeferredHolder;

public class DeferredIngredient implements Supplier<Ingredient> {
   public static final Codec<Value> VALUE_CODEC = Codec.xor(DeferredIngredient.DeferredItemValue.CODEC, Ingredient_TagValueAccess.getCODEC())
      .xmap(it -> (Value)it.map(Function.identity(), Function.identity()), it -> {
         if (it instanceof TagValue tagValue) {
            return Either.right(tagValue);
         } else if (it instanceof DeferredIngredient.DeferredItemValue itemValue) {
            return Either.left(itemValue);
         } else {
            throw new UnsupportedOperationException("This is neither an item value nor a tag value.");
         }
      });
   public static final Codec<DeferredIngredient> CODEC = KCodecs.compactList(VALUE_CODEC).xmap(DeferredIngredient::new, it -> it.values);
   private Ingredient resolved;
   private final List<Value> values;

   public DeferredIngredient(List<Value> values) {
      this.values = values;
   }

   public Ingredient get() {
      if (this.resolved == null) {
         this.resolved = Ingredient.fromValues(this.values.stream());
      }

      return this.resolved;
   }

   public record DeferredItemValue(DeferredHolder<Item, Item> item) implements Value {
      public static final Codec<DeferredIngredient.DeferredItemValue> CODEC = DeferredHolder.codec(Registries.ITEM)
         .xmap(DeferredIngredient.DeferredItemValue::new, DeferredIngredient.DeferredItemValue::item);

      public Collection<ItemStack> getItems() {
         return List.of(this.item.get().getDefaultInstance());
      }
   }
}

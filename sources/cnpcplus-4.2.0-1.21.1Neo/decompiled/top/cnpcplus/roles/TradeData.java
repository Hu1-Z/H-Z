package top.cnpcplus.roles;

import java.util.Optional;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import top.cnpcplus.villagertrade.NameOnlyOffer;

public class TradeData {
   public ItemStack inputA = ItemStack.EMPTY;
   public ItemStack inputB = ItemStack.EMPTY;
   public ItemStack output = ItemStack.EMPTY;
   public int maxUses = 16;
   public int xp = 2;
   public float priceMult = 0.05F;
   public boolean limitEnabled = false;
   public int limitCount = 1;
   public double refreshInterval = 0.0;
   public int uses = 0;
   public long limitResetAt = 0L;
   public boolean nameOnly = false;

   public TradeData() {
   }

   public TradeData(ItemStack a, ItemStack b, ItemStack out, int maxUses, int xp, float mult) {
      this.inputA = a.copy();
      if (b != null) {
         this.inputB = b.copy();
      }

      this.output = out.copy();
      this.maxUses = maxUses;
      this.xp = xp;
      this.priceMult = mult;
   }

   public TradeData(ItemStack a, ItemStack b, ItemStack out, int maxUses, int xp, float mult, boolean limitOn, int limitCount, double refreshInterval) {
      this.inputA = a.copy();
      if (b != null) {
         this.inputB = b.copy();
      }

      this.output = out.copy();
      this.maxUses = maxUses;
      this.xp = xp;
      this.priceMult = mult;
      this.limitEnabled = limitOn;
      this.limitCount = limitCount;
      this.refreshInterval = refreshInterval;
   }

   public CompoundTag save(Provider registries, CompoundTag tag) {
      tag.put("A", this.inputA.saveOptional(registries));
      tag.put("B", this.inputB.saveOptional(registries));
      tag.put("O", this.output.saveOptional(registries));
      tag.putInt("MaxUses", this.maxUses);
      tag.putInt("XP", this.xp);
      tag.putFloat("Mult", this.priceMult);
      tag.putBoolean("LimitOn", this.limitEnabled);
      tag.putInt("LimitCount", this.limitCount);
      tag.putDouble("Refresh", this.refreshInterval);
      tag.putInt("Uses", this.uses);
      tag.putLong("LimitResetAt", this.limitResetAt);
      tag.putBoolean("NameOnly", this.nameOnly);
      return tag;
   }

   public static TradeData load(Provider registries, CompoundTag tag) {
      TradeData d = new TradeData();
      d.inputA = ItemStack.parseOptional(registries, tag.getCompound("A"));
      d.inputB = ItemStack.parseOptional(registries, tag.getCompound("B"));
      d.output = ItemStack.parseOptional(registries, tag.getCompound("O"));
      d.maxUses = tag.getInt("MaxUses");
      d.xp = tag.getInt("XP");
      d.priceMult = tag.getFloat("Mult");
      d.limitEnabled = tag.getBoolean("LimitOn");
      d.limitCount = tag.getInt("LimitCount");
      d.refreshInterval = tag.getDouble("Refresh");
      d.uses = tag.getInt("Uses");
      d.limitResetAt = tag.getLong("LimitResetAt");
      d.nameOnly = tag.getBoolean("NameOnly");
      return d;
   }

   public static ItemCost cost(ItemStack stack) {
      return new ItemCost(stack.getItemHolder(), stack.getCount(), DataComponentPredicate.allOf(stack.getComponents()), stack.copy());
   }

   public MerchantOffer toOffer() {
      return this.toOffer(0, this.maxUses);
   }

   public MerchantOffer toOffer(int uses, int maxUses) {
      MerchantOffer offer = new MerchantOffer(
         cost(this.inputA),
         this.inputB.isEmpty() ? Optional.empty() : Optional.of(cost(this.inputB)),
         this.output.copy(),
         uses,
         maxUses,
         this.xp,
         this.priceMult
      );
      ((NameOnlyOffer)offer).cnpcplus$setNameOnly(this.nameOnly);
      return offer;
   }

   public String displayName() {
      String a = this.inputA.isEmpty() ? "?" : this.inputA.getCount() + "x" + this.inputA.getItem().toString();
      String b = this.inputB.isEmpty() ? "" : " + " + this.inputB.getCount() + "x" + this.inputB.getItem().toString();
      String o = this.output.isEmpty() ? "?" : this.output.getCount() + "x" + this.output.getItem().toString();
      return a + b + " → " + o;
   }
}

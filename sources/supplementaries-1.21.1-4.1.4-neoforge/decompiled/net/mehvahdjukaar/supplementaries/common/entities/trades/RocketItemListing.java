package net.mehvahdjukaar.supplementaries.common.entities.trades;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.trades.ModItemListing;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.component.FireworkExplosion.Shape;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

public record RocketItemListing(ItemCost emeralds, Optional<ItemCost> priceSecondary, int rockets, int maxTrades, int xp, float priceMult, int level)
   implements ModItemListing {
   public static final MapCodec<RocketItemListing> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            ItemCost.CODEC.fieldOf("price").forGetter(RocketItemListing::emeralds),
            ItemCost.CODEC.optionalFieldOf("price_secondary").forGetter(RocketItemListing::priceSecondary),
            Codec.INT.fieldOf("amount").forGetter(RocketItemListing::rockets),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_trades", 16).forGetter(RocketItemListing::maxTrades),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("xp").forGetter(s -> Optional.of(s.xp)),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("price_multiplier", 0.05F).forGetter(RocketItemListing::priceMult),
            Codec.intRange(1, 5).optionalFieldOf("level", 1).forGetter(RocketItemListing::level)
         )
         .apply(instance, RocketItemListing::createDefault)
   );

   public static RocketItemListing createDefault(
      ItemCost price, Optional<ItemCost> price2, int rockets, int maxTrades, Optional<Integer> xp, float priceMult, int level
   ) {
      return new RocketItemListing(price, price2, rockets, maxTrades, xp.orElse(ModItemListing.defaultXp(false, level)), priceMult, level);
   }

   public MerchantOffer getOffer(Entity entity, RandomSource random) {
      ItemStack itemstack = new ItemStack(Items.FIREWORK_ROCKET, this.rockets);
      List<FireworkExplosion> explosions = new ArrayList<>();
      int stars = 0;
      List<Shape> usedShapes = new ArrayList<>();

      do {
         explosions.add(StarItemListing.createRandomFireworkStar(random, usedShapes));
      } while (random.nextFloat() < 0.42F && ++stars < 7);

      int flightDuration = random.nextInt(3) + 1;
      Fireworks fireworks = new Fireworks(flightDuration, explosions);
      itemstack.set(DataComponents.FIREWORKS, fireworks);
      return new MerchantOffer(this.emeralds, this.priceSecondary, itemstack, this.maxTrades, ModItemListing.defaultXp(true, this.level), this.priceMult);
   }

   public MapCodec<? extends ModItemListing> getCodec() {
      return CODEC;
   }

   public int getLevel() {
      return this.level;
   }
}

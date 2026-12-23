package glitchcore.event.village;

import com.google.common.collect.ImmutableList;
import glitchcore.event.Event;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;

public class WandererTradesEvent extends Event {
   protected List<ItemListing> generic = new ArrayList<>();
   protected List<ItemListing> rare = new ArrayList<>();

   public void addGenericTrade(ItemListing... trades) {
      Collections.addAll(this.generic, trades);
   }

   public void addGenericTrades(List<ItemListing> trades) {
      this.generic.addAll(trades);
   }

   public void addRareTrade(ItemListing... trades) {
      Collections.addAll(this.rare, trades);
   }

   public void addRareTrades(List<ItemListing> trades) {
      this.rare.addAll(trades);
   }

   public ImmutableList<ItemListing> getGenericTrades() {
      return ImmutableList.copyOf(this.generic);
   }

   public ImmutableList<ItemListing> getRareTrades() {
      return ImmutableList.copyOf(this.rare);
   }
}

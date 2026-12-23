package top.cnpcplus.quest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

public final class ItemProductionEvent extends Event {
   private final Player player;
   private final ItemStack stack;
   private final ItemProductionEvent.Source source;
   private final Level level;
   private final BlockPos pos;
   private final int count;
   private final String station;
   private final String recipeId;

   public ItemProductionEvent(Player player, ItemStack stack, ItemProductionEvent.Source source, Level level, BlockPos pos, int count) {
      this(player, stack, source, level, pos, count, "", "");
   }

   public ItemProductionEvent(
      Player player, ItemStack stack, ItemProductionEvent.Source source, Level level, BlockPos pos, int count, String station, String recipeId
   ) {
      this.player = player;
      this.stack = stack.copy();
      this.source = source;
      this.level = level;
      this.pos = pos.immutable();
      this.count = Math.max(0, count);
      this.station = station == null ? "" : station;
      this.recipeId = recipeId == null ? "" : recipeId;
   }

   public Player getPlayer() {
      return this.player;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public ItemProductionEvent.Source getSource() {
      return this.source;
   }

   public Level getLevel() {
      return this.level;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public int getCount() {
      return this.count;
   }

   public String getStation() {
      return this.station;
   }

   public String getRecipeId() {
      return this.recipeId;
   }

   public enum Source {
      WORKBENCH,
      CARPENTRY,
      ANVIL,
      SMITHING,
      BREWING,
      CAMPFIRE,
      FURNACE,
      DROP,
      GRINDSTONE;
   }
}

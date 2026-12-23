package dev.lootzones;

import dev.lootchest.admin.LootChestAdmin;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.Tags.Blocks;

public final class Zone {
   public static final int MAX_COUNT = 128;
   public static final int MAX_VOLUME = 2000000;
   public final UUID id;
   public final BlockPos min;
   public final BlockPos max;
   public final Block block;
   public final boolean paired;
   public final int count;
   public final LootRule loot;
   public int sky;
   public boolean denyDirt;
   public boolean denyGrass;
   public boolean denySand;
   final List<BlockPos> anchors = new ArrayList<>();
   long revision;

   public long revision() {
      return this.revision;
   }

   public Zone(UUID var1, BlockPos var2, BlockPos var3, Block var4, boolean var5, int var6, LootRule var7) {
      this.id = var1;
      this.min = new BlockPos(Math.min(var2.getX(), var3.getX()), Math.min(var2.getY(), var3.getY()), Math.min(var2.getZ(), var3.getZ()));
      this.max = new BlockPos(Math.max(var2.getX(), var3.getX()), Math.max(var2.getY(), var3.getY()), Math.max(var2.getZ(), var3.getZ()));
      this.block = var4;
      this.paired = var5;
      this.count = var6;
      this.loot = var7;
   }

   public static boolean candidate(ItemStack var0) {
      if (!(var0.getItem() instanceof BlockItem var1)) {
         return false;
      } else {
         Block var4 = var1.getBlock();
         if (!(var4 instanceof EntityBlock) || var4.defaultBlockState().hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            return false;
         }

         if (BuiltInRegistries.BLOCK.getKey(var4).getNamespace().equals("concord_deco")) {
            return LootChestAdmin.storage(var4);
         }

         String var3 = BuiltInRegistries.BLOCK.getKey(var4).getPath();
         return var3.contains("ender_chest")
            ? false
            : var4 instanceof ChestBlock
               || var4.defaultBlockState().is(Blocks.CHESTS)
               || var3.contains("chest")
               || var3.contains("barrel")
               || var3.contains("crate")
               || var3.contains("shulker_box")
               || var3.contains("storage_box")
               || var3.contains("locker")
               || var3.contains("cabinet")
               || var3.contains("safe");
      }
   }

   public static boolean canPair(Block var0) {
      return var0.defaultBlockState().hasProperty(ChestBlock.TYPE) && var0.defaultBlockState().hasProperty(ChestBlock.FACING);
   }

   public static long volume(BlockPos var0, BlockPos var1) {
      return (Math.abs((long)var0.getX() - var1.getX()) + 1L)
         * (Math.abs((long)var0.getY() - var1.getY()) + 1L)
         * (Math.abs((long)var0.getZ() - var1.getZ()) + 1L);
   }

   boolean contains(BlockPos var1) {
      return var1.getX() >= this.min.getX()
         && var1.getX() <= this.max.getX()
         && var1.getY() >= this.min.getY()
         && var1.getY() <= this.max.getY()
         && var1.getZ() >= this.min.getZ()
         && var1.getZ() <= this.max.getZ();
   }

   public CompoundTag summary() {
      CompoundTag var1 = new CompoundTag();
      var1.putUUID("id", this.id);
      var1.putLong("a", this.min.asLong());
      var1.putLong("b", this.max.asLong());
      var1.putString("block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
      var1.putBoolean("paired", this.paired);
      var1.putInt("count", this.count);
      var1.putBoolean("enabled", this.loot.enabled);
      var1.putLong("revision", this.revision);
      return var1;
   }

   public CompoundTag write(Provider var1) {
      CompoundTag var2 = this.summary();
      var2.put("loot", this.loot.write(var1));
      var2.putInt("sky", this.sky);
      var2.putBoolean("denyDirt", this.denyDirt);
      var2.putBoolean("denyGrass", this.denyGrass);
      var2.putBoolean("denySand", this.denySand);
      return var2;
   }

   public static Zone read(CompoundTag var0, Provider var1) {
      if (var0.hasUUID("id") && var0.contains("a") && var0.contains("b")) {
         BlockPos var2 = BlockPos.of(var0.getLong("a"));
         BlockPos var3 = BlockPos.of(var0.getLong("b"));
         ResourceLocation var4 = ResourceLocation.tryParse(var0.getString("block"));
         if (var4 != null && volume(var2, var3) <= 2000000L) {
            Block var5 = (Block)BuiltInRegistries.BLOCK.get(var4);
            boolean var6 = var0.getBoolean("paired");
            int var7 = var0.getInt("count");
            if (candidate(new ItemStack(var5)) && (!var6 || canPair(var5)) && var7 >= 1 && var7 <= 128) {
               LootRule var8 = LootRule.read(var0.getCompound("loot"), var1).orElse(null);
               if (var8 != null && !var8.entries.isEmpty()) {
                  Zone var9 = new Zone(var0.getUUID("id"), var2, var3, var5, var6, var7, var8);
                  var9.sky = Math.clamp(var0.getInt("sky"), 0, 2);
                  var9.denyDirt = var0.getBoolean("denyDirt");
                  var9.denyGrass = var0.getBoolean("denyGrass");
                  var9.denySand = var0.getBoolean("denySand");
                  var9.revision = var0.getLong("revision");
                  return var9;
               } else {
                  return null;
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }
}

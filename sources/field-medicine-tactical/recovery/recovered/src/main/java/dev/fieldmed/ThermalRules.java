package dev.fieldmed;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.neoforged.neoforge.network.PacketDistributor;

final class ThermalRules extends SavedData {
   private static final Factory<ThermalRules> FACTORY = new Factory<>(ThermalRules::new, ThermalRules::load);
   final Map<Block, ThermalSource> blocks = new HashMap<>();
   final Map<EntityType<?>, ThermalSource> entities = new HashMap<>();
   private final Map<ResourceLocation, Integer> biomes = new HashMap<>();
   private final Map<Climate, Integer> climates = new EnumMap<>(Climate.class);
   int warmer = 10;
   int snowball = 10;
   private int revision;

   static ThermalRules get(ServerPlayer var0) {
      return (ThermalRules)var0.serverLevel().getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "fieldmed_temperature");
   }

   static boolean admin(ServerPlayer var0) {
      return var0.hasPermissions(2) || var0.serverLevel().getServer().isSingleplayerOwner(var0.getGameProfile());
   }

   int rate(Holder<Biome> var1, Climate var2) {
      int var3 = this.climates.getOrDefault(var2, var2.rate);
      return var1.unwrapKey().map(var2x -> this.biomes.getOrDefault(var2x.location(), var3)).orElse(var3);
   }

   private static ThermalRules load(CompoundTag var0, Provider var1) {
      ThermalRules var2 = new ThermalRules();

      String[] var6;
      for (String var3 : var6 = new String[]{"block", "entity", "biome", "climate", "gear"}) {
         CompoundTag var7 = var0.getCompound(var3);

         for (String var8 : var7.getAllKeys()) {
            var2.edit(null, var3, var8, var7.getString(var8), false);
         }
      }

      var2.revision = var0.getInt("revision");
      return var2;
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      CompoundTag var3 = new CompoundTag();
      this.blocks.forEach((var1x, var2x) -> var3.putString(BuiltInRegistries.BLOCK.getKey(var1x).toString(), var2x.name()));
      var1.put("block", var3);
      CompoundTag var4 = new CompoundTag();
      this.entities.forEach((var1x, var2x) -> var4.putString(BuiltInRegistries.ENTITY_TYPE.getKey(var1x).toString(), var2x.name()));
      var1.put("entity", var4);
      CompoundTag var5 = new CompoundTag();
      this.biomes.forEach((var1x, var2x) -> var5.putString(var1x.toString(), formatRate(var2x)));
      var1.put("biome", var5);
      CompoundTag var6 = new CompoundTag();
      this.climates.forEach((var1x, var2x) -> var6.putString(var1x.name(), formatRate(var2x)));
      var1.put("climate", var6);
      CompoundTag var7 = new CompoundTag();
      var7.putString("warmer", Integer.toString(this.warmer));
      var7.putString("snowball", Integer.toString(this.snowball));
      var1.put("gear", var7);
      var1.putInt("revision", this.revision);
      return var1;
   }

   static String formatRate(int var0) {
      return String.format(Locale.ROOT, "%.2f", (double)var0 / 100.0);
   }

   private boolean edit(ServerPlayer var1, String var2, String var3, String var4, boolean var5) {
      try {
         if (var2.equals("gear")) {
            int var12 = var5 ? 10 : Integer.parseInt(var4);
            if (var12 >= 1 && var12 <= 10000) {
               if (var3.equals("warmer")) {
                  this.warmer = var12;
               } else {
                  if (!var3.equals("snowball")) {
                     return false;
                  }

                  this.snowball = var12;
               }

               return true;
            } else {
               return false;
            }
         } else if (!var2.equals("climate") && !var2.equals("biome")) {
            ResourceLocation var11 = ResourceLocation.tryParse(var3);
            if (var11 == null) {
               return false;
            } else {
               ThermalSource var7 = var5 ? null : ThermalSource.valueOf(var4);
               if (var2.equals("block")) {
                  Block var13 = (Block)BuiltInRegistries.BLOCK.getOptional(var11).orElse(null);
                  if (var13 == null || var13 == Blocks.AIR || var13.defaultBlockState().isAir()) {
                     return false;
                  }

                  if (var5) {
                     this.blocks.remove(var13);
                  } else {
                     this.blocks.put(var13, var7);
                  }
               } else {
                  if (!var2.equals("entity")) {
                     return false;
                  }

                  EntityType var14 = (EntityType)BuiltInRegistries.ENTITY_TYPE.getOptional(var11).orElse(null);
                  if (var14 == null) {
                     return false;
                  }

                  if (var5) {
                     this.entities.remove(var14);
                  } else {
                     this.entities.put(var14, var7);
                  }
               }

               return true;
            }
         } else {
            double var6 = var5 ? 0.0 : Double.parseDouble(var4.replace(',', '.'));
            if (Double.isFinite(var6) && !(Math.abs(var6) > 20.0)) {
               int var8 = (int)Math.round(var6 * 100.0);
               if (var2.equals("climate")) {
                  Climate var9 = Climate.valueOf(var3);
                  if (var5) {
                     this.climates.remove(var9);
                  } else {
                     this.climates.put(var9, var8);
                  }
               } else {
                  ResourceLocation var15 = ResourceLocation.tryParse(var3);
                  if (var15 == null || !var5 && var1 != null && !var1.registryAccess().registryOrThrow(Registries.BIOME).containsKey(var15)) {
                     return false;
                  }

                  if (var5) {
                     this.biomes.remove(var15);
                  } else {
                     this.biomes.put(var15, var8);
                  }
               }

               return true;
            } else {
               return false;
            }
         }
      } catch (IllegalArgumentException var10) {
         return false;
      }
   }

   static void handle(ServerPlayer var0, CompoundTag var1) {
      if (admin(var0) && FieldMedicine.state(var0).expanded && var0.isAlive()) {
         ThermalRules var2 = get(var0);
         String var3 = "";
         if (var1.contains("group")) {
            String var4 = var1.getString("key");
            String var5 = var1.getString("value");
            if (var1.getInt("revision") != var2.revision) {
               var3 = "conflict";
            } else if (var4.length() <= 256 && var5.length() <= 32 && var2.edit(var0, var1.getString("group"), var4, var5, var1.getBoolean("remove"))) {
               var2.revision++;
               var2.setDirty();
               var3 = "saved";
            } else {
               var3 = "invalid";
            }
         }

         CompoundTag var6 = new CompoundTag();
         var6.put("thermalRules", var2.save(new CompoundTag(), var0.registryAccess()));
         var6.putString("result", var3);
         PacketDistributor.sendToPlayer(var0, new HealthNetwork.Update(var6), new CustomPacketPayload[0]);
      }
   }
}

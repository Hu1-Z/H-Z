package net.mehvahdjukaar.supplementaries.common.utils;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import java.nio.file.Path;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.codec.CodecUtils;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.TetraCompat;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ScheduledTick;
import org.jetbrains.annotations.Nullable;

public class MiscUtils {
   public static final Codec<Long> LONG_STRING_CODEC = Codec.STRING.xmap(Long::parseLong, String::valueOf);
   public static final Codec<List<Item>> LENIENT_ITEM_OR_ITEM_LIST = CodecUtils.lenientListOrSingleCodec(BuiltInRegistries.ITEM.byNameCodec());
   public static final Codec<List<EntityType<?>>> LENIENT_ENTITY_OR_ITEM_LIST = CodecUtils.lenientListOrSingleCodec(BuiltInRegistries.ENTITY_TYPE.byNameCodec());
   private static final Supplier<ShulkerBoxBlockEntity> SHULKER_TILE = Suppliers.memoize(
      () -> new ShulkerBoxBlockEntity(BlockPos.ZERO, Blocks.SHULKER_BOX.defaultBlockState())
   );
   @Deprecated(forRemoval = true)
   public static MiscUtils.Festivity FESTIVITY = MiscUtils.Festivity.NONE;
   private static MiscUtils.Festivity festivity = null;

   public static boolean showsHints(TooltipFlag flagIn) {
      return PlatHelper.getPhysicalSide().isServer() ? false : ClientConfigs.General.TOOLTIP_HINTS.get();
   }

   @Nullable
   public static Entity cloneEntity(Entity entity, ServerLevel level) {
      CompoundTag c = new CompoundTag();
      entity.save(c);
      Optional<Entity> opt = EntityType.create(c, level);
      return opt.orElse(null);
   }

   public static Component truncateComponent(Component message, int maxLength) {
      if (message == null) {
         return null;
      }

      String s = message.getString();
      return (Component)(s.length() <= maxLength ? message : Component.literal(s.substring(0, maxLength)).withStyle(message.getStyle()));
   }

   public static MiscUtils.Festivity getFestivity() {
      if (festivity == null) {
         festivity = MiscUtils.Festivity.compute();
         FESTIVITY = festivity;
      }

      return festivity;
   }

   public static boolean isSword(Item i) {
      if (i.builtInRegistryHolder().is(ModTags.STATUE_SWORDS)) {
         return true;
      } else {
         return CompatHandler.TETRA && TetraCompat.isTetraSword(i) ? true : i instanceof SwordItem;
      }
   }

   public static boolean isTool(Item i) {
      if (i.builtInRegistryHolder().is(ModTags.STATUE_TOOLS)) {
         return true;
      } else {
         return CompatHandler.TETRA && TetraCompat.isTetraTool(i) ? true : i instanceof DiggerItem || i instanceof TridentItem;
      }
   }

   public static boolean isAllowedInShulker(ItemStack stack, Level level) {
      ShulkerBoxBlockEntity te = SHULKER_TILE.get();
      te.setLevel(level);
      boolean first = te.canPlaceItemThroughFace(0, stack, null);
      te.setLevel(null);
      return first && stack.getItem().canFitInsideContainerItems();
   }

   public static boolean withinDistanceDown(BlockPos pos, Vec3 vector, double distW, double distDown) {
      double dx = vector.x() - (pos.getX() + 0.5);
      double dy = vector.y() - (pos.getY() + 0.5);
      double dz = vector.z() - (pos.getZ() + 0.5);
      double myDistW = dx * dx + dz * dz;
      return myDistW < distW * distW && dy < distW && dy > -distDown;
   }

   public static void scheduleTickOverridingExisting(ServerLevel level, BlockPos pos, Block block, int delay) {
      ScheduledTick<Block> tick = new ScheduledTick(block, pos, level.getGameTime() + delay, level.nextSubTickCount());
      long l = ChunkPos.asLong(tick.pos());
      LevelChunkTicks<Block> container = (LevelChunkTicks<Block>)level.getBlockTicks().allContainers.get(l);
      container.removeIf(t -> t.pos().equals(tick.pos()) && t.type() == tick.type());
      container.schedule(tick);
   }

   public enum Festivity {
      NONE,
      HALLOWEEN,
      APRILS_FOOL,
      CHRISTMAS,
      EARTH_DAY,
      ST_VALENTINE,
      MY_BIRTHDAY,
      MOD_BIRTHDAY;

      private static boolean isThisModInDev() {
         Path dir = Path.of("").toAbsolutePath();

         try {
            for (int i = 0; i < 4 && dir != null; i++) {
               if (dir.resolve("supplementaries.dev").toFile().exists()) {
                  return true;
               }

               dir = dir.getParent();
            }
         } catch (Exception var2) {
         }

         return false;
      }

      public static MiscUtils.Festivity compute() {
         if (PlatHelper.isDev() && isThisModInDev()) {
            Random rand = new Random();
            if (rand.nextFloat() < 0.3F) {
               return values()[rand.nextInt(values().length - 1) + 1];
            }
         }

         if (PlatHelper.getPhysicalSide().isClient() && ClientConfigs.General.UNFUNNY.get()) {
            return NONE;
         }

         Calendar calendar = Calendar.getInstance();
         int month = calendar.get(2);
         int date = calendar.get(5);
         if ((month != 9 || date < 29) && (month != 10 || date != 1)) {
            if (month == 3 && date == 1) {
               return APRILS_FOOL;
            } else if (month == 1 && date == 14) {
               return ST_VALENTINE;
            } else if (month == 3 && date == 22) {
               return EARTH_DAY;
            } else if (month == 11 && date >= 20) {
               return CHRISTMAS;
            } else if (month == 1 && date == 7) {
               return MY_BIRTHDAY;
            } else {
               return month == 9 && date == 9 ? MOD_BIRTHDAY : NONE;
            }
         } else {
            return HALLOWEEN;
         }
      }

      public boolean isHalloween() {
         return this == HALLOWEEN;
      }

      public boolean isAprilsFool() {
         return this == APRILS_FOOL;
      }

      public boolean isStValentine() {
         return this == ST_VALENTINE;
      }

      public boolean isChristmas() {
         return this == CHRISTMAS;
      }

      public boolean isEarthDay() {
         return this == EARTH_DAY;
      }

      public boolean isBirthday() {
         return this == MOD_BIRTHDAY || this == MY_BIRTHDAY;
      }

      public float getCandyWrappingIndex() {
         return switch (this) {
            case HALLOWEEN -> 0.5F;
            case CHRISTMAS -> 1.0F;
            default -> 0.0F;
         };
      }
   }
}

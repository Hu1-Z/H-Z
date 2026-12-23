package net.mehvahdjukaar.supplementaries.common.items;

import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.UUID;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.ApiStatus.Internal;

public class CandyItem extends Item {
   private static final FoodProperties CANDIE_FOOD = new Builder().nutrition(1).saturationModifier(0.2F).fast().alwaysEdible().build();
   private static final int SUGAR_PER_CANDY = 200;
   private static final int EFFECT_THRESHOLD = 1600;
   private static final Object2IntMap<UUID> SWEET_TOOTH_COUNTER = (Object2IntMap<UUID>)(PlatHelper.getPhysicalSide().isServer()
      ? new Object2IntOpenHashMap()
      : new Object2IntArrayMap());

   public CandyItem(Properties properties) {
      super(properties.food(CANDIE_FOOD));
   }

   @Internal
   public static void tickSweetTooth(ServerPlayer entity) {
      UUID id = entity.getUUID();
      int newValue = SWEET_TOOTH_COUNTER.computeIntIfPresent(id, (k, i) -> i - 1);
      if (newValue <= 0) {
         SWEET_TOOTH_COUNTER.removeInt(id);
      }
   }

   public static void increaseSweetTooth(Level world, LivingEntity entity, int amount) {
      if (!world.isClientSide && entity instanceof Player) {
         UUID id = entity.getUUID();
         int i = SWEET_TOOTH_COUNTER.mergeInt(id, amount, Integer::sum);
         if (i > 1600) {
            entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 400));
         }
      }
   }

   public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity entity) {
      increaseSweetTooth(world, entity, 200);
      return super.finishUsingItem(stack, world, entity);
   }
}

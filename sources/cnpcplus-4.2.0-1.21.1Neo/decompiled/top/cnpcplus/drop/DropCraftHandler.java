package top.cnpcplus.drop;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.craftingview.RecipeAvailability;
import top.cnpcplus.drop.fx.runtime.DropFxEngine;
import top.cnpcplus.quest.ItemProductionEvent;
import top.cnpcplus.quest.ItemProductionEvents;

public final class DropCraftHandler {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   private static final Map<Integer, Level> PENDING = new HashMap<>();
   private static final Set<Integer> PLAYER_DROPPED = new HashSet<>();
   private static final int CHAIN_LIMIT = 64;
   private static final int RETRY_WINDOW_TICKS = 200;

   private DropCraftHandler() {
   }

   @SubscribeEvent
   public static void onItemToss(ItemTossEvent event) {
      if (!event.getEntity().level().isClientSide()) {
         ItemEntity item = event.getEntity();
         PENDING.put(item.getId(), item.level());
         PLAYER_DROPPED.add(item.getId());
      }
   }

   @SubscribeEvent
   public static void onEntityLeave(EntityLeaveLevelEvent event) {
      if (!event.getLevel().isClientSide()) {
         if (event.getEntity() instanceof ItemEntity) {
            PENDING.remove(event.getEntity().getId());
            PLAYER_DROPPED.remove(event.getEntity().getId());
         }
      }
   }

   public static void clearStatics() {
      PENDING.clear();
      PLAYER_DROPPED.clear();
   }

   @SubscribeEvent
   public static void onLevelTick(Post event) {
      if (!PENDING.isEmpty()) {
         if (event.getLevel() instanceof ServerLevel level) {
            for (Entry<Integer, Level> en : List.copyOf(PENDING.entrySet())) {
               if (en.getValue() == level) {
                  Integer id = en.getKey();
                  Entity found = level.getEntity(id);
                  if (found == null) {
                     PENDING.remove(id);
                  } else if (found instanceof ItemEntity item) {
                     if (!item.onGround()) {
                        if (item.tickCount > 200) {
                           PENDING.remove(id);
                        }
                     } else {
                        boolean crafted = tryCraft(level, item);
                        if (crafted || item.tickCount > 200) {
                           PENDING.remove(id);
                        }
                     }
                  } else {
                     PENDING.remove(id);
                  }
               }
            }
         }
      }
   }

   private static boolean tryCraft(ServerLevel level, ItemEntity trigger) {
      BlockPos pos = trigger.blockPosition();
      AABB box = new AABB(pos);
      List<DropRecipeData> recipes = DropRecipeRegistry.listSortedById();
      if (recipes.isEmpty()) {
         return false;
      }

      boolean any = false;

      for (int chain = 0; chain < 64; chain++) {
         List<ItemEntity> inputs = level.getEntitiesOfClass(ItemEntity.class, box)
            .stream()
            .filter(e -> PLAYER_DROPPED.contains(e.getId()) && !e.getItem().isEmpty())
            .toList();
         if (inputs.size() < 2) {
            return any;
         }

         CraftPlan plan = null;
         List<Integer> matched = new ArrayList<>();

         for (DropRecipeData r : recipes) {
            if (boundOk(r, level, pos)) {
               List<ItemEntity> eligible = r.availability.hasOptions()
                  ? inputs.stream().filter(e -> RecipeAvailability.allows(r.availability, e.getOwner() instanceof Player player ? player : null)).toList()
                  : inputs;
               CraftPlan p = CraftPlan.plan(eligible, r);
               if (p != null) {
                  matched.add(r.id);
                  if (plan == null) {
                     plan = p;
                  }
               }
            }
         }

         if (plan == null) {
            return any;
         }

         if (matched.size() > 1 && chain == 0) {
            LOGGER.debug("[drop] 同格命中多配方 ids={} 按id升序选用 id={} pos=({},{},{})", new Object[]{matched, plan.recipe.id, pos.getX(), pos.getY(), pos.getZ()});
         }

         Vec3 anchor = trigger.position();
         Player owner = trigger.getOwner() instanceof Player p ? p : null;
         if (owner == null) {
            for (ItemEntity input : plan.deduct.keySet()) {
               if (input.getOwner() instanceof Player p) {
                  owner = p;
                  break;
               }
            }
         }

         execute(level, pos, anchor, plan, owner);
         any = true;
         if (chain == 0) {
            LOGGER.debug(
               "[drop] 合成触发 pos=({},{},{}) id={} name={} result={}",
               new Object[]{pos.getX(), pos.getY(), pos.getZ(), plan.recipe.id, plan.recipe.name, plan.output.getCount() + "x" + plan.output.getItem()}
            );
         }
      }

      LOGGER.debug("[drop] 链式合成达到防御上限 pos=({},{},{})（配方疑似零消耗，已截断）", new Object[]{pos.getX(), pos.getY(), pos.getZ()});
      return true;
   }

   private static boolean boundOk(DropRecipeData r, ServerLevel level, BlockPos pos) {
      if (r.dim != null && !r.dim.isEmpty()) {
         return !level.dimension().location().toString().equals(r.dim)
            ? false
            : !r.hasBindPos || r.bindX == pos.getX() && r.bindY == pos.getY() && r.bindZ == pos.getZ();
      } else {
         return true;
      }
   }

   private static void execute(ServerLevel level, BlockPos pos, Vec3 anchor, CraftPlan plan, Player owner) {
      for (Entry<ItemEntity, Integer> en : plan.deduct.entrySet()) {
         ItemEntity e = en.getKey();
         if (!e.isRemoved()) {
            shrink(e, en.getValue());
         }
      }

      ItemEntity out = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, plan.output);
      out.setDefaultPickUpDelay();
      level.addFreshEntity(out);
      if (owner != null) {
         ItemProductionEvents.post(
            owner, plan.output, ItemProductionEvent.Source.DROP, level, pos, plan.output.getCount(), "drop", Integer.toString(plan.recipe.id)
         );
      }

      DropFxEngine.spawn(level, anchor.x, anchor.y, anchor.z, plan.recipe.fxs);
      String snd = plan.recipe.soundId;
      if (snd != null && !snd.isEmpty()) {
         try {
            ResourceLocation rl = ResourceLocation.parse(snd);
            Holder<SoundEvent> holder = Holder.direct(SoundEvent.createVariableRangeEvent(rl));
            level.playSeededSound(
               null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, holder, SoundSource.NEUTRAL, 1.0F, 1.0F, level.getRandom().nextLong()
            );
            LOGGER.debug("[drop] 播放合成音效 id={} pos=({},{},{})", new Object[]{snd, pos.getX(), pos.getY(), pos.getZ()});
         } catch (RuntimeException e) {
            LOGGER.debug("[drop] 音效 id 格式非法 {}", snd);
         }
      }
   }

   private static void shrink(ItemEntity e, int amount) {
      ItemStack s = e.getItem().copy();
      s.shrink(amount);
      if (s.isEmpty()) {
         e.discard();
      } else {
         e.setItem(s);
      }
   }
}

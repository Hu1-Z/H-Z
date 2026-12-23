package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.item.StackData;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(modid = "fracturepoint")
public final class LensGlass {
   private static final String CRACKS = "fp_lens_cracks";
   private static final String BASE = "fp_lens_base";
   private static final String SHATTERED = "fp_lens_shattered";
   public static final int IMPACTS = 5;
   public static final float STEP = 0.19F;
   private static final int AIM_TICKS = 60;
   private static final double LENS_X = 0.09;
   private static final double LENS_Y = 0.07;
   private static final double LENS_OUT = 0.1;
   private static final Map<LivingEntity, float[]> LAST_HIT = new WeakHashMap<>();

   private LensGlass() {
   }

   public static boolean hasGlass(ItemStack stack) {
      ArmorDefinition armor = stack.isEmpty() ? null : Gear.of(stack);
      return armor != null && armor.overlay() != null && armor.overlay().glass();
   }

   public static float wear(ItemStack stack) {
      if (stack.isDamageableItem() && stack.getMaxDamage() > 0) {
         CompoundTag current = StackData.tag(stack);
         int base = current == null ? 0 : current.getInt("fp_lens_base");
         float worn = (float)Math.max(0, stack.getDamageValue() - base) / stack.getMaxDamage();
         return Mth.clamp((worn - 0.1F) / 0.85F, 0.0F, 1.0F);
      } else {
         return 0.0F;
      }
   }

   public static boolean broken(ItemStack stack) {
      return hasGlass(stack) && wear(stack) >= 1.0F;
   }

   public static float[] impacts(ItemStack stack) {
      float[] out = new float[20];

      for (int i = 0; i < 5; i++) {
         out[i * 4 + 2] = 9.0F;
      }

      CompoundTag current = StackData.tag(stack);
      if (current != null && current.contains("fp_lens_cracks", 9)) {
         ListTag list = current.getList("fp_lens_cracks", 10);

         for (int i = 0; i < Math.min(5, list.size()); i++) {
            CompoundTag impact = list.getCompound(i);
            out[i * 4] = impact.getFloat("x");
            out[i * 4 + 1] = impact.getFloat("y");
            out[i * 4 + 2] = impact.getFloat("from");
            out[i * 4 + 3] = impact.getFloat("seed");
         }

         return out;
      } else {
         return out;
      }
   }

   public static boolean canReplace(ItemStack stack) {
      if (!hasGlass(stack)) {
         return false;
      }

      CompoundTag current = StackData.tag(stack);
      return wear(stack) > 0.0F || current != null && current.contains("fp_lens_cracks");
   }

   public static void replace(ItemStack stack) {
      int damage = stack.getDamageValue();
      StackData.edit(stack, tag -> {
         tag.remove("fp_lens_cracks");
         tag.remove("fp_lens_shattered");
         if (damage > 0) {
            tag.putInt("fp_lens_base", damage);
         } else {
            tag.remove("fp_lens_base");
         }
      });
   }

   private static int count(ItemStack stack) {
      CompoundTag current = StackData.tag(stack);
      return current == null ? 0 : current.getList("fp_lens_cracks", 10).size();
   }

   private static void addImpact(ItemStack stack, float x, float y, float from, RandomSource random) {
      if (count(stack) < 5) {
         CompoundTag impact = new CompoundTag();
         impact.putFloat("x", Mth.clamp(x, -1.0F, 1.0F));
         impact.putFloat("y", Mth.clamp(y, -1.0F, 1.0F));
         impact.putFloat("from", from);
         impact.putFloat("seed", random.nextFloat() * 200.0F);
         StackData.edit(stack, tag -> {
            ListTag list = tag.getList("fp_lens_cracks", 10);
            list.add(impact);
            tag.put("fp_lens_cracks", list);
         });
      }
   }

   public static void strike(ItemStack stack, float x, float y, RandomSource random) {
      if (hasGlass(stack) && !broken(stack)) {
         addImpact(stack, x, y, wear(stack) - 0.14F, random);
      }
   }

   private static float[] crossing(Player wearer, Vec3 from, Vec3 velocity) {
      Vec3 forward = Vec3.directionFromRotation(wearer.getXRot(), wearer.getYRot());
      double toward = velocity.dot(forward);
      if (toward > -1.0E-4) {
         return null;
      }

      Vec3 centre = wearer.getEyePosition().add(forward.scale(0.1));
      double t = centre.subtract(from).dot(forward) / toward;
      Vec3 offset = from.add(velocity.scale(t)).subtract(centre);
      float yaw = wearer.getYRot() * (float) (Math.PI / 180.0);
      Vec3 right = new Vec3(-Mth.cos(yaw), 0.0, -Mth.sin(yaw));
      Vec3 up = right.cross(forward);
      double x = offset.dot(right) / 0.09;
      double y = offset.dot(up) / 0.07;
      return !(Math.abs(x) > 1.25) && !(Math.abs(y) > 1.25) ? new float[]{(float)x, (float)y} : null;
   }

   private static float[] looking(Player wearer, Vec3 toward) {
      double horizontal = Math.sqrt(toward.x * toward.x + toward.z * toward.z);
      float yaw = (float)Math.toDegrees(Math.atan2(-toward.x, toward.z));
      float pitch = (float)(-Math.toDegrees(Math.atan2(toward.y, horizontal)));
      float side = Mth.wrapDegrees(yaw - wearer.getYRot());
      return Math.abs(side) > 110.0F ? null : new float[]{Mth.clamp(side / 75.0F, -1.0F, 1.0F), Mth.clamp(-(pitch - wearer.getXRot()) / 55.0F, -1.0F, 1.0F)};
   }

   private static void hurt(LivingEntity victim, DamageSource source, float amount) {
      if (!victim.level().isClientSide() && victim instanceof Player wearer) {
         boolean anyGlass = false;

         for (ItemStack stack : GearMenus.worn(wearer)) {
            anyGlass |= hasGlass(stack) && !broken(stack);
         }

         if (anyGlass) {
            Entity direct = source.getDirectEntity();
            RandomSource random = wearer.getRandom();
            float[] at = null;
            boolean through = false;
            if (direct != null && (direct instanceof Projectile || BulletHoles.isBullet(source)) && !source.is(DamageTypeTags.IS_EXPLOSION)) {
               Vec3 velocity = direct.getDeltaMovement();
               if (velocity.lengthSqr() > 1.0E-6) {
                  at = crossing(wearer, direct.position().subtract(velocity), velocity);
                  through = at != null;
                  if (at == null) {
                     at = looking(wearer, velocity.reverse());
                  }
               }
            } else if (source.getSourcePosition() != null) {
               at = looking(wearer, source.getSourcePosition().subtract(wearer.getEyePosition()));
               through = at != null && direct instanceof LivingEntity && amount >= 5.0F && Math.abs(at[0]) < 0.8F && random.nextFloat() < 0.35F;
            }

            if (at != null) {
               LAST_HIT.put(wearer, new float[]{at[0], at[1], wearer.tickCount});
               if (through) {
                  for (ItemStack stack : GearMenus.worn(wearer)) {
                     if (hasGlass(stack) && !broken(stack)) {
                        addImpact(stack, at[0] + (random.nextFloat() - 0.5F) * 0.08F, at[1] + (random.nextFloat() - 0.5F) * 0.08F, wear(stack) - 0.14F, random);
                     }
                  }
               }
            }
         }
      }
   }

   private static void tick(ServerPlayer player) {
      if (player.tickCount % 10 == 0) {
         for (ItemStack stack : GearMenus.worn(player)) {
            if (hasGlass(stack) && stack.isDamageableItem()) {
               CompoundTag current = StackData.tag(stack);
               if (current != null && current.getInt("fp_lens_base") > stack.getDamageValue()) {
                  StackData.edit(stack, tag -> {
                     if (stack.getDamageValue() > 0) {
                        tag.putInt("fp_lens_base", stack.getDamageValue());
                     } else {
                        tag.remove("fp_lens_base");
                     }
                  });
               }

               float wear = wear(stack);
               prune(stack, wear);
               int wanted = wear <= 0.0F ? 0 : Math.min(5, (int)Math.ceil(wear / 0.19F));
               float[] aim = LAST_HIT.get(player);
               boolean aimed = aim != null && player.tickCount - aim[2] < 60.0F && player.tickCount >= aim[2];
               RandomSource random = player.getRandom();

               for (int n = count(stack); n < wanted; n++) {
                  float x;
                  float y;
                  if (aimed) {
                     x = aim[0] + (random.nextFloat() - 0.5F) * 0.5F;
                     y = aim[1] + (random.nextFloat() - 0.5F) * 0.5F;
                  } else {
                     float angle = random.nextFloat() * (float) (Math.PI * 2);
                     float dist = 0.5F + 0.45F * (float)Math.sqrt(random.nextFloat());
                     x = (float)Math.cos(angle) * dist;
                     y = (float)Math.sin(angle) * dist;
                  }

                  addImpact(stack, x, y, n * 0.19F, random);
               }

               current = StackData.tag(stack);
               boolean shattered = current != null && current.getBoolean("fp_lens_shattered");
               if (wear >= 1.0F && !shattered) {
                  StackData.edit(stack, tag -> tag.putBoolean("fp_lens_shattered", true));
                  player.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.85F);
                  player.displayClientMessage(Component.translatable("message.fracturepoint.lens.shattered").withStyle(ChatFormatting.RED), true);
               } else if (wear < 1.0F && shattered) {
                  StackData.edit(stack, tag -> tag.remove("fp_lens_shattered"));
               }
            }
         }
      }
   }

   private static void prune(ItemStack stack, float wear) {
      CompoundTag current = StackData.tag(stack);
      if (current != null && current.contains("fp_lens_cracks") && !(wear >= 1.0F)) {
         boolean stale = false;

         for (Tag entry : current.getList("fp_lens_cracks", 10)) {
            stale |= ((CompoundTag)entry).getFloat("from") > wear;
         }

         if (stale) {
            StackData.edit(stack, tag -> {
               ListTag kept = new ListTag();

               for (Tag entryx : tag.getList("fp_lens_cracks", 10)) {
                  if (((CompoundTag)entryx).getFloat("from") <= wear) {
                     kept.add(entryx);
                  }
               }

               if (kept.isEmpty()) {
                  tag.remove("fp_lens_cracks");
               } else {
                  tag.put("fp_lens_cracks", kept);
               }
            });
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onHurt(LivingIncomingDamageEvent event) {
      if (!event.isCanceled()) {
         hurt(event.getEntity(), event.getSource(), event.getAmount());
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         tick(player);
      }
   }
}

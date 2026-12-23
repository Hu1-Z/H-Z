package com.concorddeco.gametest;

import com.concorddeco.compat.SuperbWarfare;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.platform.Ids;
import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class SuperbWarfareTests {
   private static final String EMPTY = "empty";
   private static final BlockPos CONCRETE = new BlockPos(4, 1, 4);

   @GameTest(skyAccess = true, template = "empty")
   public static void concreteStillBreaksTheOrdinaryWay(GameTestHelper helper) {
      helper.setBlock(CONCRETE, ModBlocks.REINFORCED_CONCRETE.get());
      helper.getLevel().destroyBlock(helper.absolutePos(CONCRETE), false);
      helper.assertBlockNotPresent(ModBlocks.REINFORCED_CONCRETE.get(), CONCRETE);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty", timeoutTicks = 100)
   public static void itsExplosionsLeaveConcreteStanding(GameTestHelper helper) {
      if (!SuperbWarfare.LOADED) {
         helper.succeed();
      } else {
         for (int x = -1; x <= 1; x++) {
            helper.setBlock(CONCRETE.offset(x, 0, 0), ModBlocks.REINFORCED_CONCRETE.get());
            helper.setBlock(CONCRETE.offset(x, 0, 1), Blocks.STONE);
         }

         Entity source = EntityType.ARMOR_STAND.create(helper.getLevel());
         Vec3 at = Vec3.atCenterOf(helper.absolutePos(CONCRETE.above()));
         source.setPos(at);
         helper.getLevel().addFreshEntity(source);

         try {
            Class<?> builder = Class.forName("com.atsuishio.superbwarfare.tools.CustomExplosion$Builder");
            Object explosion = builder.getConstructor(Entity.class).newInstance(source);
            explosion = call(builder, explosion, "damage", float.class, 400.0F);
            explosion = call(builder, explosion, "radius", float.class, 6.0F);
            explosion = call(builder, explosion, "position", Vec3.class, at);
            explosion = call(builder, explosion, "destroyBlock", boolean.class, true);
            builder.getMethod("explode").invoke(explosion);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Superb Warfare's explosion could not be set off", e);
         }

         helper.runAfterDelay(
            20L,
            () -> {
               for (int x = -1; x <= 1; x++) {
                  helper.assertBlockPresent(ModBlocks.REINFORCED_CONCRETE.get(), CONCRETE.offset(x, 0, 0));
               }

               helper.assertFalse(helper.getBlockState(CONCRETE.offset(0, 0, 1)).is(Blocks.STONE), "the explosion did not break the stone either");
               AABB around = new AABB(helper.absolutePos(CONCRETE)).inflate(6.0);
               helper.assertTrue(
                  helper.getLevel().getEntities(EntityType.ITEM, around, item -> item.getItem().is(ModBlocks.REINFORCED_CONCRETE.asItem())).isEmpty(),
                  "the explosion dropped concrete that is still standing"
               );
               helper.succeed();
            }
         );
      }
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void itsRocketsDoNotBreakConcrete(GameTestHelper helper) {
      if (!SuperbWarfare.LOADED) {
         helper.succeed();
      } else {
         BlockPos stone = CONCRETE.east(3);
         helper.setBlock(CONCRETE, ModBlocks.REINFORCED_CONCRETE.get());
         helper.setBlock(stone, Blocks.STONE);
         EntityType<?> type = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.get(Ids.of("superbwarfare", "rpg_rocket_standard"));
         helper.assertTrue(type != null, "no rocket in Superb Warfare");

         for (BlockPos target : new BlockPos[]{CONCRETE, stone}) {
            Entity rocket = type.create(helper.getLevel());
            BlockPos absolute = helper.absolutePos(target);
            rocket.setPos(Vec3.atCenterOf(absolute.above()));

            try {
               rocket.getClass()
                  .getMethod("destroyBlock", BlockHitResult.class)
                  .invoke(rocket, new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));
            } catch (ReflectiveOperationException e) {
               throw new IllegalStateException("Superb Warfare's rocket could not be made to hit", e);
            }
         }

         helper.assertBlockPresent(ModBlocks.REINFORCED_CONCRETE.get(), CONCRETE);
         helper.assertBlockNotPresent(Blocks.STONE, stone);
         helper.succeed();
      }
   }

   private static Object call(Class<?> type, Object target, String name, Class<?> parameter, Object value) throws ReflectiveOperationException {
      Method method = type.getMethod(name, parameter);
      return method.invoke(target, value);
   }
}

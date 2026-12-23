package com.concorddeco.gametest;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.WeaponBoxBlock;
import com.concorddeco.block.entity.WeaponBoxBlockEntity;
import com.concorddeco.compat.GunMods;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.platform.Ids;
import com.concorddeco.platform.Interactions;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class WeaponBoxTests {
   private static final String EMPTY = "empty";
   private static final BlockPos ANCHOR = new BlockPos(4, 1, 4);

   private static void place(GameTestHelper helper, Player player) {
      helper.setBlock(ANCHOR.below(), Blocks.STONE);
      helper.setBlock(ANCHOR.below().east(), Blocks.STONE);
      helper.setBlock(ANCHOR.below().west(), Blocks.STONE);
      BlockPos target = helper.absolutePos(ANCHOR);
      player.setYRot(180.0F);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.WEAPON_BOX.asItem()));
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target.below()), Direction.UP, target.below(), false)));
   }

   private static void use(GameTestHelper helper, Player player, int slot, boolean sneaking, ItemStack held) {
      BlockPos anchor = helper.absolutePos(ANCHOR);
      Direction facing = (Direction)helper.getLevel().getBlockState(anchor).getValue(DecoStructureBlock.FACING);
      Vec3 at = WeaponBoxBlock.slotCentre(anchor, facing, slot);
      player.setShiftKeyDown(sneaking);
      player.setItemInHand(InteractionHand.MAIN_HAND, held);
      BlockPos clicked = BlockPos.containing(at);
      Interactions.use(
         helper.getLevel().getBlockState(clicked), helper.getLevel(), player, InteractionHand.MAIN_HAND, new BlockHitResult(at, Direction.UP, clicked, false)
      );
   }

   private static boolean isOpen(GameTestHelper helper) {
      return (Boolean)helper.getBlockState(ANCHOR).getValue(WeaponBoxBlock.OPEN);
   }

   private static WeaponBoxBlockEntity box(GameTestHelper helper) {
      return (WeaponBoxBlockEntity)helper.getBlockEntity(ANCHOR);
   }

   @GameTest(skyAccess = true, template = "empty", timeoutTicks = 100)
   public static void opensBySneakingAndHoldsThreeItems(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player);
      helper.assertBlockPresent(ModBlocks.WEAPON_BOX.get(), ANCHOR);
      WeaponBoxBlock block = (WeaponBoxBlock)ModBlocks.WEAPON_BOX.get();
      helper.assertTrue(block.decoShape().cellCount() == 2, "the crate is " + block.decoShape().cellCount() + " cells");
      ItemStack swords = new ItemStack(Items.IRON_SWORD);
      use(helper, player, 1, false, swords);
      helper.assertTrue(box(helper).isEmpty() && !swords.isEmpty(), "laid in while shut");
      use(helper, player, 1, true, new ItemStack(Items.STONE));
      helper.assertTrue(isOpen(helper), "did not open");
      BlockPos anchor = helper.absolutePos(ANCHOR);
      Direction facing = (Direction)helper.getBlockState(ANCHOR).getValue(DecoStructureBlock.FACING);
      BlockPos other = block.cellPos(anchor, facing, 1);
      helper.assertTrue((Boolean)helper.getLevel().getBlockState(other).getValue(WeaponBoxBlock.OPEN), "not every cell opened");
      double top = Math.max(
         helper.getLevel().getBlockState(anchor).getShape(helper.getLevel(), anchor, CollisionContext.empty()).max(Axis.Y),
         helper.getLevel().getBlockState(other).getShape(helper.getLevel(), other, CollisionContext.empty()).max(Axis.Y)
      );
      helper.assertTrue(top > 1.0, "the open lid does not stand up: top at " + top);
      ItemStack stone = new ItemStack(Items.STONE, 5);
      use(helper, player, 0, false, stone);
      use(helper, player, 0, false, stone);
      use(helper, player, 2, false, stone);
      use(helper, player, 1, false, stone);
      helper.assertTrue(stone.getCount() == 2, stone.getCount() + " stone left, expected 2");

      for (int slot = 0; slot < 3; slot++) {
         helper.assertTrue(
            box(helper).item(slot).is(Items.STONE) && box(helper).item(slot).getCount() == 1, "slot " + slot + " holds " + box(helper).item(slot)
         );
      }

      player.getInventory().clearContent();
      use(helper, player, 2, false, ItemStack.EMPTY);
      helper.assertTrue(box(helper).item(2).isEmpty() && !box(helper).item(0).isEmpty(), "took the wrong one");
      helper.assertTrue(player.getInventory().countItem(Items.STONE) == 1, "taken stone not in the inventory");
      helper.runAfterDelay(
         11L,
         () -> {
            use(helper, player, 1, true, ItemStack.EMPTY);
            helper.assertFalse(isOpen(helper), "did not close");
            use(helper, player, 0, false, ItemStack.EMPTY);
            helper.assertTrue(!box(helper).item(0).isEmpty(), "taken out while shut");
            helper.getLevel().destroyBlock(other, true);
            helper.assertBlockNotPresent(ModBlocks.WEAPON_BOX.get(), ANCHOR);
            int dropped = helper.getLevel()
               .getEntities(EntityType.ITEM, new AABB(anchor).inflate(3.0), item -> item.getItem().is(Items.STONE))
               .stream()
               .mapToInt(item -> item.getItem().getCount())
               .sum();
            helper.assertTrue(dropped == 2, dropped + " stone dropped, expected 2");
            helper.succeed();
         }
      );
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void gunsOfGunModsGoIn(GameTestHelper helper) {
      helper.assertFalse(GunMods.isGun(new ItemStack(Items.CROSSBOW)), "a crossbow taken for a gun");
      List<ItemStack> guns = gunsOfLoadedMods();
      if (guns.isEmpty()) {
         helper.assertFalse(GunMods.anyLoaded(), "a gun mod is loaded but none of its guns was found");
         helper.succeed();
      } else {
         Player player = helper.makeMockPlayer(GameType.SURVIVAL);
         place(helper, player);
         use(helper, player, 1, true, ItemStack.EMPTY);

         for (int slot = 0; slot < guns.size(); slot++) {
            ItemStack gun = guns.get(slot);
            Item type = gun.getItem();
            helper.assertTrue(GunMods.isGun(gun), gun + " not taken for a gun");
            use(helper, player, slot, false, gun);
            helper.assertTrue(box(helper).item(slot).is(type), type + " did not go in");
            helper.assertTrue(gun.isEmpty(), type + " stayed in the hand");
         }

         helper.succeed();
      }
   }

   private static List<ItemStack> gunsOfLoadedMods() {
      List<ItemStack> guns = new ArrayList<>();

      for (String id : new String[]{"tacz:modern_kinetic_gun", "superbwarfare:ak_47"}) {
         Item item = (Item)BuiltInRegistries.ITEM.get(Ids.parse(id));
         if (item != null && item != Items.AIR) {
            guns.add(new ItemStack(item));
         }
      }

      return guns;
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void lidNeedsRoomAbove(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player);
      helper.setBlock(ANCHOR.above(), Blocks.STONE);
      use(helper, player, 1, true, ItemStack.EMPTY);
      helper.assertFalse(isOpen(helper), "opened into a block");
      helper.setBlock(ANCHOR.above(), Blocks.AIR);
      use(helper, player, 1, true, ItemStack.EMPTY);
      helper.assertTrue(isOpen(helper), "did not open with room above");
      helper.succeed();
   }
}

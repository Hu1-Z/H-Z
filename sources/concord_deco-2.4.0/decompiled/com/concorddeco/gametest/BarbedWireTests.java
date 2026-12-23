package com.concorddeco.gametest;

import com.concorddeco.block.BrunoSpiralBlock;
import com.concorddeco.block.LeaningWirePostBlock;
import com.concorddeco.block.WireStakeBlock;
import com.concorddeco.block.entity.WirePostBlockEntity;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.init.ModEffects;
import com.concorddeco.init.ModItems;
import com.concorddeco.item.BarbedWireItem;
import com.concorddeco.wire.Snag;
import com.concorddeco.wire.Wire;
import com.concorddeco.wire.WireCutting;
import com.concorddeco.wire.WireLink;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class BarbedWireTests {
   private static final String EMPTY = "empty";

   private static void post(GameTestHelper helper, BlockPos pos) {
      helper.setBlock(pos.below(), Blocks.STONE);
      helper.setBlock(pos, ModBlocks.WOODEN_WIRE_POST.get());
   }

   private static void click(GameTestHelper helper, Player player, BlockPos pos) {
      BlockPos target = helper.absolutePos(pos);
      Vec3 at = new Vec3(target.getX() + 0.75, target.getY() + 0.5, target.getZ() + 0.5);
      player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(at, Direction.EAST, target, false)));
   }

   private static WirePostBlockEntity postAt(GameTestHelper helper, BlockPos pos) {
      if (helper.getLevel().getBlockEntity(helper.absolutePos(pos)) instanceof WirePostBlockEntity post) {
         return post;
      } else {
         throw new IllegalStateException("No wire post at " + pos);
      }
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void coilStringsWireBetweenPostsAndStaysTied(GameTestHelper helper) {
      BlockPos first = new BlockPos(2, 2, 4);
      BlockPos second = new BlockPos(6, 2, 4);
      post(helper, first);
      post(helper, second);
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((ItemLike)ModItems.BARBED_WIRE.get()));
      click(helper, player, first);
      click(helper, player, second);
      WirePostBlockEntity a = postAt(helper, first);
      WirePostBlockEntity b = postAt(helper, second);
      helper.assertTrue(a.links().size() == 1 && b.links().size() == 1, "one strand on each post");
      WireLink link = a.links().get(0);
      helper.assertTrue(link.other().equals(helper.absolutePos(second)), "strand runs to the second post");
      helper.assertTrue(b.links().get(0).id() == link.id(), "both posts keep the same strand");
      helper.assertTrue(link.here() == 0.5F, "tied halfway up, where clicked");
      helper.assertTrue(player.getMainHandItem().getDamageValue() == 4, "4 blocks of wire used");
      BarbedWireItem.Anchor anchor = BarbedWireItem.anchor(player.getMainHandItem());
      helper.assertTrue(anchor != null && anchor.pos().equals(helper.absolutePos(second)), "the wire stays tied to the last post");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void postsFurtherThanFiveBlocksApartCannotBeStrung(GameTestHelper helper) {
      BlockPos first = new BlockPos(1, 2, 4);
      BlockPos second = new BlockPos(7, 2, 4);
      post(helper, first);
      post(helper, second);
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((ItemLike)ModItems.BARBED_WIRE.get()));
      click(helper, player, first);
      click(helper, player, second);
      helper.assertTrue(postAt(helper, first).links().isEmpty() && postAt(helper, second).links().isEmpty(), "6 blocks is too far");
      helper.assertTrue(player.getMainHandItem().getDamageValue() == 0, "no wire used");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void breakingAPostCutsItsStrands(GameTestHelper helper) {
      BlockPos first = new BlockPos(2, 2, 4);
      BlockPos second = new BlockPos(6, 2, 4);
      post(helper, first);
      post(helper, second);
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((ItemLike)ModItems.BARBED_WIRE.get()));
      click(helper, player, first);
      click(helper, player, second);
      click(helper, player, first);
      helper.assertTrue(postAt(helper, second).links().size() == 2, "two strands");
      helper.destroyBlock(first);
      helper.assertTrue(postAt(helper, second).links().isEmpty(), "the other post lost both strands");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty", timeoutTicks = 100)
   public static void wireHurtsWhatWalksIntoIt(GameTestHelper helper) {
      BlockPos first = new BlockPos(2, 2, 4);
      BlockPos second = new BlockPos(6, 2, 4);
      post(helper, first);
      post(helper, second);

      for (int x = 2; x <= 6; x++) {
         helper.setBlock(new BlockPos(x, 1, 4), Blocks.STONE);
      }

      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((ItemLike)ModItems.BARBED_WIRE.get()));
      click(helper, player, first);
      click(helper, player, second);
      Zombie zombie = (Zombie)helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
      float health = zombie.getHealth();
      helper.succeedWhen(() -> {
         helper.assertTrue(zombie.getHealth() < health, "the zombie is pricked");
         helper.assertTrue(zombie.hasEffect(ModEffects.ENTANGLED.holder()), "and caught in the barbs");
      });
   }

   @GameTest(skyAccess = true, template = "empty", timeoutTicks = 100)
   public static void spiralHurtsWhatWalksIntoIt(GameTestHelper helper) {
      BlockPos pos = new BlockPos(4, 2, 4);
      helper.setBlock(pos.below(), Blocks.STONE);
      helper.setBlock(pos, ModBlocks.BRUNO_SPIRAL.get());
      Zombie zombie = (Zombie)helper.spawnWithNoFreeWill(EntityType.ZOMBIE, pos);
      float health = zombie.getHealth();
      helper.succeedWhen(() -> helper.assertTrue(zombie.getHealth() < health, "the zombie is cut"));
   }

   private static double southAfterMove(GameTestHelper helper, Entity entity, BlockPos from, double lift) {
      Vec3 start = Vec3.atBottomCenterOf(helper.absolutePos(from)).add(0.0, lift, 0.0);
      entity.setNoGravity(true);
      entity.setPos(start);
      entity.move(MoverType.SELF, new Vec3(0.0, 0.0, 3.0));
      return entity.getZ() - start.z;
   }

   private static void fence(GameTestHelper helper, Player player) {
      BlockPos first = new BlockPos(2, 2, 4);
      BlockPos second = new BlockPos(6, 2, 4);
      post(helper, first);
      post(helper, second);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((ItemLike)ModItems.BARBED_WIRE.get()));
      click(helper, player, first);
      click(helper, player, second);
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void aStrandCannotBeWalkedThroughOrJumped(GameTestHelper helper) {
      fence(helper, helper.makeMockPlayer(GameType.SURVIVAL));
      Zombie walking = (Zombie)helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 2));
      helper.assertTrue(southAfterMove(helper, walking, new BlockPos(4, 2, 2), 0.0) < 2.0, "stopped at the wire");
      Zombie jumping = (Zombie)helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 1));
      helper.assertTrue(southAfterMove(helper, jumping, new BlockPos(4, 2, 2), 1.3) < 2.0, "stopped above it too");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void creativePlayersPassWire(GameTestHelper helper) {
      fence(helper, helper.makeMockPlayer(GameType.SURVIVAL));
      Player creative = helper.makeMockPlayer(GameType.CREATIVE);
      helper.assertTrue(creative.isCreative(), "the mock player is in creative");
      helper.assertTrue(southAfterMove(helper, creative, new BlockPos(4, 2, 2), 0.0) > 2.9, "walked through");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void aSpiralCannotBeWalkedThroughOrJumped(GameTestHelper helper) {
      for (int x = 3; x <= 5; x++) {
         helper.setBlock(new BlockPos(x, 1, 4), Blocks.STONE);
         helper.setBlock(new BlockPos(x, 2, 4), ModBlocks.BRUNO_SPIRAL.get());
      }

      Zombie walking = (Zombie)helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 2));
      helper.assertTrue(southAfterMove(helper, walking, new BlockPos(4, 2, 2), 0.0) < 1.5, "stopped at the coil");
      Zombie jumping = (Zombie)helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 1));
      helper.assertTrue(southAfterMove(helper, jumping, new BlockPos(4, 2, 2), 1.3) < 1.5, "stopped above it too");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void lookingAlongADiagonalLaysTheSpiralAt45Degrees(GameTestHelper helper) {
      BlockPos pos = new BlockPos(4, 2, 4);
      helper.setBlock(pos.below(), Blocks.STONE);
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.BRUNO_SPIRAL));
      BlockPos below = helper.absolutePos(pos.below());
      player.setYRot(45.0F);
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below).add(0.0, 0.5, 0.0), Direction.UP, below, false)));
      helper.assertTrue((Boolean)helper.getBlockState(pos).getValue(BrunoSpiralBlock.DIAGONAL), "laid diagonally");
      helper.destroyBlock(pos);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.BRUNO_SPIRAL));
      player.setYRot(10.0F);
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below).add(0.0, 0.5, 0.0), Direction.UP, below, false)));
      helper.assertFalse((Boolean)helper.getBlockState(pos).getValue(BrunoSpiralBlock.DIAGONAL), "laid straight");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty", timeoutTicks = 100)
   public static void entangledCannotJump(GameTestHelper helper) {
      Zombie zombie = (Zombie)helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
      zombie.addEffect(new MobEffectInstance(ModEffects.ENTANGLED.holder(), 100));
      helper.runAfterDelay(5L, () -> {
         zombie.setOnGround(true);
         zombie.setJumping(true);
         zombie.aiStep();
         helper.assertTrue(zombie.getDeltaMovement().y <= 0.0, "the jump is taken back");
         helper.succeed();
      });
   }

   @GameTest(skyAccess = true, template = "empty", timeoutTicks = 200)
   public static void entangledAreHeldUntilTheyTearFree(GameTestHelper helper) {
      Zombie zombie = (Zombie)helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
      zombie.addEffect(new MobEffectInstance(ModEffects.ENTANGLED.holder(), 400));
      Vec3 start = zombie.position();
      helper.onEachTick(() -> zombie.setDeltaMovement(0.05, zombie.getDeltaMovement().y, 0.0));
      helper.runAtTickTime(40L, () -> {
         helper.assertTrue(zombie.position().x - start.x <= 0.26, "the barbs hold it");
         helper.assertTrue(Snag.progress(zombie) > 0.0F, "pulling tears at the barbs");
      });
      helper.succeedWhen(() -> helper.assertTrue(zombie.position().x - start.x > 1.0, "torn free, it gets away"));
   }

   private static WireLink strung(GameTestHelper helper) {
      post(helper, new BlockPos(2, 2, 4));
      post(helper, new BlockPos(6, 2, 4));
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((ItemLike)ModItems.BARBED_WIRE.get()));
      click(helper, player, new BlockPos(2, 2, 4));
      click(helper, player, new BlockPos(6, 2, 4));
      return postAt(helper, new BlockPos(2, 2, 4)).links().get(0);
   }

   private static FakePlayer facingTheStrand(GameTestHelper helper, GameType mode) {
      FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
      player.setGameMode(mode);
      Vec3 eye = Vec3.atLowerCornerOf(helper.absolutePos(new BlockPos(4, 2, 2))).add(0.5, 0.45, 0.5);
      player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 0.0F);
      player.setYHeadRot(0.0F);
      return player;
   }

   private static void tick(FakePlayer player, int ticks) {
      for (int i = 0; i < ticks; i++) {
         WireCutting.onPlayerTick(new Post(player));
      }
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void aStrandIsNotCutAtATouchEvenInCreative(GameTestHelper helper) {
      WireLink link = strung(helper);
      BlockPos owner = helper.absolutePos(new BlockPos(2, 2, 4));
      FakePlayer player = facingTheStrand(helper, GameType.CREATIVE);
      WireCutting.start(player, owner, link.id());
      tick(player, 9);
      helper.assertTrue(postAt(helper, new BlockPos(2, 2, 4)).link(link.id()) != null, "still there after a touch");
      tick(player, 1);
      helper.assertTrue(postAt(helper, new BlockPos(2, 2, 4)).link(link.id()) == null, "cut when held");
      player.setGameMode(GameType.SURVIVAL);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void lookingAwayStopsTheCut(GameTestHelper helper) {
      WireLink link = strung(helper);
      BlockPos owner = helper.absolutePos(new BlockPos(2, 2, 4));
      FakePlayer player = facingTheStrand(helper, GameType.CREATIVE);
      WireCutting.start(player, owner, link.id());
      tick(player, 5);
      player.setYRot(180.0F);
      player.setYHeadRot(180.0F);
      tick(player, 1);
      player.setYRot(0.0F);
      player.setYHeadRot(0.0F);
      tick(player, 40);
      helper.assertTrue(
         postAt(helper, new BlockPos(2, 2, 4)).link(link.id()) != null, "the cut stopped when the player looked away, and does not go on by itself"
      );
      player.setGameMode(GameType.SURVIVAL);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void aPostThatLostItsEndOfAStrandGetsItBack(GameTestHelper helper) {
      WireLink link = strung(helper);
      postAt(helper, new BlockPos(6, 2, 4)).removeLink(link.id());
      helper.runAfterDelay(2L, () -> {
         helper.assertTrue(postAt(helper, new BlockPos(6, 2, 4)).link(link.id()) != null, "tied back on");
         helper.assertTrue(postAt(helper, new BlockPos(2, 2, 4)).link(link.id()) != null, "and kept at the other end");
         helper.succeed();
      });
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void aCoilUsedUpStaysInHand(GameTestHelper helper) {
      post(helper, new BlockPos(2, 2, 4));
      post(helper, new BlockPos(6, 2, 4));
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      ItemStack coil = new ItemStack((ItemLike)ModItems.BARBED_WIRE.get());
      coil.setDamageValue(coil.getMaxDamage() - 4);
      player.setItemInHand(InteractionHand.MAIN_HAND, coil);
      click(helper, player, new BlockPos(2, 2, 4));
      click(helper, player, new BlockPos(6, 2, 4));
      helper.assertTrue(postAt(helper, new BlockPos(2, 2, 4)).links().size() == 1, "the last of it is strung");
      helper.assertTrue(!player.getMainHandItem().isEmpty() && BarbedWireItem.remaining(player.getMainHandItem()) == 0, "the empty coil is still in hand");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void leaningPostsTieWireAlongTheirSlant(GameTestHelper helper) {
      BlockPos first = new BlockPos(2, 2, 4);
      BlockPos second = new BlockPos(5, 2, 4);
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      player.setYRot(0.0F);

      for (BlockPos pos : new BlockPos[]{first, second}) {
         helper.setBlock(pos.below(), Blocks.STONE);
         BlockPos target = helper.absolutePos(pos);
         player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.WOODEN_WIRE_POST_LEANING));
         player.getMainHandItem()
            .useOn(
               new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target.below()), Direction.UP, target.below(), false))
            );
         helper.assertBlockProperty(pos, LeaningWirePostBlock.FACING, Direction.NORTH);
      }

      BlockPos at = helper.absolutePos(first);
      double foot = 0.5 - LeaningWirePostBlock.RISE / 32.0;
      double top = LeaningWirePostBlock.RISE / 16.0;
      Vec3 low = Wire.anchor(helper.getLevel(), at, 0.25F);
      Vec3 high = Wire.anchor(helper.getLevel(), at, 0.5F);
      Vec3 above = Wire.anchor(helper.getLevel(), at, 0.9F);
      helper.assertTrue(
         Math.abs(low.z - (at.getZ() + foot + 0.25)) < 1.0E-6 && Math.abs(high.z - (at.getZ() + foot + 0.5)) < 1.0E-6,
         "anchors do not follow the slant: " + low + " " + high
      );
      helper.assertTrue(
         Math.abs(above.y - (at.getY() + top)) < 1.0E-6 && Math.abs(above.z - (at.getZ() + foot + top)) < 1.0E-6,
         "a knot above the top is not at the top: " + above
      );
      helper.assertTrue(
         Math.abs(Wire.anchor(helper.getLevel(), helper.absolutePos(second.below()), 0.75F).z - (at.getZ() + 0.5)) < 1.0E-6,
         "a block that is not a leaning post is not leaned"
      );
      VoxelShape shape = helper.getBlockState(first).getShape(helper.getLevel(), at);
      helper.assertTrue(shape.toAabbs().stream().anyMatch(box -> box.contains(0.5, 0.5, foot + 0.5)), "no post on the slant");
      helper.assertTrue(shape.toAabbs().stream().noneMatch(box -> box.maxY > top + 0.2), "post reaches too high: " + shape.bounds());
      double strutFoot = foot + top;
      helper.assertTrue(shape.toAabbs().stream().anyMatch(box -> box.contains(0.5, 0.05, strutFoot)), "no strut under the overhang");
      helper.assertTrue(shape.toAabbs().stream().noneMatch(box -> box.contains(0.5, 0.1, 0.5)), "solid between the feet");
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((ItemLike)ModItems.BARBED_WIRE.get()));
      click(helper, player, first);
      click(helper, player, second);
      helper.assertTrue(postAt(helper, first).links().size() == 1, "no strand between leaning posts");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void wireLiesInTheForkOfMetalStakes(GameTestHelper helper) {
      BlockPos first = new BlockPos(2, 2, 4);
      BlockPos second = new BlockPos(5, 2, 4);
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      player.setYRot(0.0F);

      for (BlockPos pos : new BlockPos[]{first, second}) {
         helper.setBlock(pos.below(), Blocks.STONE);
         BlockPos target = helper.absolutePos(pos);
         player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.METAL_WIRE_STAKE));
         player.getMainHandItem()
            .useOn(
               new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target.below()), Direction.UP, target.below(), false))
            );
         helper.assertBlockProperty(pos, WireStakeBlock.FACING, Direction.NORTH);
      }

      BlockPos at = helper.absolutePos(first);
      VoxelShape shape = helper.getBlockState(first).getShape(helper.getLevel(), at);
      helper.assertTrue(shape.toAabbs().stream().anyMatch(box -> box.contains(0.5, 0.1, 0.5)), "no stub at the foot");
      helper.assertTrue(
         shape.toAabbs().stream().anyMatch(box -> box.contains(0.5, 0.6, -0.15)) && shape.toAabbs().stream().anyMatch(box -> box.contains(0.5, 0.6, 1.09)),
         "no horns: " + shape.toAabbs()
      );
      helper.assertTrue(shape.toAabbs().stream().noneMatch(box -> box.contains(0.5, 0.85, 0.5)), "the fork is not open");
      WireStakeBlock block = (WireStakeBlock)ModBlocks.METAL_WIRE_STAKE.get();
      BlockState state = helper.getBlockState(first);
      Vec3 fork = new Vec3(at.getX() + 0.5, at.getY() + 0.3125F, at.getZ() + 0.5);
      float onStub = block.tieAt(state, new Vec3(0.6, 0.2, 0.4));
      helper.assertTrue(Wire.anchor(helper.getLevel(), at, onStub).equals(fork), "a click on the stub does not lie in the fork");
      float onFront = block.tieAt(state, new Vec3(0.5, 0.6, -0.15));
      float onBack = block.tieAt(state, new Vec3(0.5, 0.6, 1.09));
      Vec3 front = Wire.anchor(helper.getLevel(), at, onFront);
      Vec3 back = Wire.anchor(helper.getLevel(), at, onBack);
      helper.assertTrue(
         Math.abs(front.y - (at.getY() + Wire.tieHeight(0.6))) < 1.0E-6 && Math.abs(back.y - front.y) < 1.0E-6,
         "not hung at the height clicked: " + front + " " + back
      );
      helper.assertTrue(front.z < at.getZ() + 0.1 && back.z > at.getZ() + 0.9, "not hung on the horns: " + front + " " + back);

      for (Vec3 point : new Vec3[]{front, back}) {
         Vec3 local = point.subtract(Vec3.atLowerCornerOf(at));
         helper.assertTrue(shape.toAabbs().stream().anyMatch(box -> box.inflate(0.02).contains(local)), "the strand hangs off the horn at " + local);
      }

      helper.assertTrue(shape.toAabbs().stream().anyMatch(box -> box.contains(0.5, 0.2125, 0.5)), "nothing under the wire");
      helper.assertTrue(shape.toAabbs().stream().noneMatch(box -> box.contains(0.5, 0.3125, 0.5)), "the wire lies inside the stake");
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((ItemLike)ModItems.BARBED_WIRE.get()));
      click(helper, player, first);
      click(helper, player, second);
      helper.assertTrue(postAt(helper, first).links().size() == 1, "no strand between stakes");
      helper.succeed();
   }
}

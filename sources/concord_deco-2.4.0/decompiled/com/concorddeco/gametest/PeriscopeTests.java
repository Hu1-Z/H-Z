package com.concorddeco.gametest;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.Periscope;
import com.concorddeco.block.entity.PeriscopeBlockEntity;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class PeriscopeTests {
   private static final String EMPTY = "empty";
   private static final BlockPos OCULUS = new BlockPos(4, 1, 4);

   private static void set(GameTestHelper helper, DecoBlock part, BlockPos pos) {
      helper.setBlock(pos, (BlockState)part.get().defaultBlockState().setValue(DecoStructureBlock.FACING, Direction.NORTH));
   }

   private static void build(GameTestHelper helper) {
      set(helper, ModBlocks.PERISCOPE_OCULUS, OCULUS);
      set(helper, ModBlocks.PERISCOPE_TUBE, OCULUS.above());
      set(helper, ModBlocks.REINFORCED_CONCRETE_PERISCOPE_HOLE, OCULUS.above(2));
      set(helper, ModBlocks.PERISCOPE_VISOR, OCULUS.above(3));
   }

   private static PeriscopeBlockEntity eyepiece(GameTestHelper helper) {
      if (helper.getLevel().getBlockEntity(helper.absolutePos(OCULUS)) instanceof PeriscopeBlockEntity eyepiece) {
         return eyepiece;
      } else {
         throw new IllegalStateException("no periscope eyepiece");
      }
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void onlyAWholeColumnIsAPeriscope(GameTestHelper helper) {
      build(helper);
      BlockPos oculus = helper.absolutePos(OCULUS);
      Periscope.Assembly whole = Periscope.at(helper.getLevel(), oculus);
      helper.assertTrue(whole != null && whole.segments() == 2 && whole.visor().equals(oculus.above(3)), "not a periscope: " + whole);
      helper.assertTrue(
         Periscope.containing(helper.getLevel(), oculus.above(3)) != null && Periscope.containing(helper.getLevel(), oculus.above(2)) != null,
         "parts do not know their periscope"
      );
      PeriscopeBlockEntity eyepiece = eyepiece(helper);
      helper.assertTrue(
         Math.abs(eyepiece.sightPosition().y - (oculus.getY() + 3 + 0.34375)) < 1.0E-6, "the eye is not in the head: " + eyepiece.sightPosition()
      );
      helper.assertTrue(eyepiece.standPosition().equals(Vec3.atCenterOf(oculus)), "the player does not stand at the eyepiece");
      helper.setBlock(OCULUS.above(3), Blocks.AIR);
      helper.assertTrue(Periscope.at(helper.getLevel(), oculus) == null, "a periscope without a head");
      helper.setBlock(OCULUS.above(), Blocks.AIR);
      helper.setBlock(OCULUS.above(2), Blocks.AIR);
      set(helper, ModBlocks.PERISCOPE_VISOR, OCULUS.above());
      helper.assertTrue(Periscope.at(helper.getLevel(), oculus) == null, "a periscope without a tube");

      for (int i = 1; i <= 7; i++) {
         set(helper, ModBlocks.PERISCOPE_TUBE, OCULUS.above(i));
      }

      set(helper, ModBlocks.PERISCOPE_VISOR, OCULUS.above(8));
      helper.assertTrue(Periscope.at(helper.getLevel(), oculus) == null, "a periscope longer than the most tubes");
      helper.setBlock(OCULUS.above(7), Blocks.AIR);
      set(helper, ModBlocks.PERISCOPE_VISOR, OCULUS.above(7));
      helper.assertTrue(Periscope.at(helper.getLevel(), oculus) != null, "the longest periscope is not one");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void breakingAnyPartSendsItBackToRest(GameTestHelper helper) {
      build(helper);
      PeriscopeBlockEntity eyepiece = eyepiece(helper);
      float rest = eyepiece.restAzimuth();
      eyepiece.aimAt(rest + 90.0F, 20.0F);
      helper.assertTrue(Math.abs(Mth.wrapDegrees(eyepiece.aimAzimuth() - (rest + 90.0F))) < 0.001F, "a whole periscope did not turn");
      helper.assertTrue(eyepiece.openingPitch() == 20.0F, "a whole periscope did not tilt");
      helper.getLevel().destroyBlock(helper.absolutePos(OCULUS.above(2)), false);
      helper.assertTrue(Periscope.at(helper.getLevel(), helper.absolutePos(OCULUS)) == null, "still a periscope");
      helper.assertTrue(
         eyepiece.aimAzimuth() == rest && eyepiece.openingPitch() == 0.0F, "not back at rest: " + eyepiece.aimAzimuth() + " / " + eyepiece.openingPitch()
      );
      eyepiece.aimAt(rest + 45.0F, 0.0F);
      helper.assertTrue(eyepiece.aimAzimuth() == rest, "a periscope in pieces turned");
      set(helper, ModBlocks.REINFORCED_CONCRETE_PERISCOPE_HOLE, OCULUS.above(2));
      eyepiece.aimAt(rest - 60.0F, 0.0F);
      helper.getLevel().destroyBlock(helper.absolutePos(OCULUS.above(3)), false);
      helper.assertTrue(eyepiece.aimAzimuth() == rest, "breaking the head did not send it back");
      set(helper, ModBlocks.PERISCOPE_VISOR, OCULUS.above(3));
      helper.setBlock(OCULUS.above(4), Blocks.STONE);
      eyepiece.aimAt(rest + 30.0F, 0.0F);
      helper.getLevel().destroyBlock(helper.absolutePos(OCULUS.above(4)), false);
      helper.assertTrue(Math.abs(Mth.wrapDegrees(eyepiece.aimAzimuth() - (rest + 30.0F))) < 0.001F, "breaking a block above the head took the periscope apart");
      helper.succeed();
   }
}

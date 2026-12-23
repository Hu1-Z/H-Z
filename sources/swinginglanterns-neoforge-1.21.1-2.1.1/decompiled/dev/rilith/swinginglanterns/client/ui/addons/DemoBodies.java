package dev.rilith.swinginglanterns.client.ui.addons;

import dev.rilith.swinginglanterns.api.SwingBody;

public final class DemoBodies {
   public static final double BELL_PIVOT_Y = 0.75;
   public static final double BELL_SUSPENSION = 0.21875;
   public static final double BELL_CAPSULE_RADIUS = 0.27749999999999997;
   public static final double BELL_CEILING_MAX_DEGREES = 30.0;
   public static final double BELL_WIND_RESPONSE = 1.0;
   public static final double BELL_SERVER_SWING_STRENGTH = 1.0;
   public static final double BELL_MASS = 1.5;
   public static final double BELL_SWING_SPEED = 0.7;
   public static final double SIGN_CEILING_PIVOT_Y = 1.0;
   public static final double SIGN_BOARD_CENTRE_Y = 0.3125;
   public static final double SIGN_BOARD_HALF_HEIGHT = 0.3125;
   public static final double SIGN_CAPSULE_RADIUS = 0.25;
   public static final double SIGN_CEILING_MAX_DEGREES = 25.0;
   public static final double SIGN_WIND_RESPONSE = 0.6;
   public static final double CHAIN_PIVOT_Y = 1.0;
   public static final double CHAIN_SUSPENSION = 0.5;
   public static final double CHAIN_CAPSULE_RADIUS = 0.12125;
   public static final double CHAIN_CAPSULE_HALF_LENGTH = 0.37875000000000003;
   public static final double CHAIN_WIND_RESPONSE = 0.8;
   public static final double CHAIN_LINK_MASS = 0.18;
   public static final double CHAIN_PUSH_SCALE = 0.35;
   private static final SwingBody BELL = SwingBody.builder()
      .pivot(0.5, 0.75, 0.5)
      .suspension(0.21875)
      .capsule(0.27749999999999997, 0.0)
      .solidity(SwingBody.Solidity.SOLID)
      .windResponse(1.0)
      .serverSwingImpulse(1.0)
      .mass(1.5)
      .swingSpeed(0.7)
      .maxAngleDegrees(30.0)
      .hangsFromChains(true)
      .build();
   private static final SwingBody SIGN_TERRAIN_BOARD = sign(true);
   private static final SwingBody SIGN_RENDERED_BOARD = sign(false);
   private static final SwingBody CHAIN_LOWEST_LINK = SwingBody.builder()
      .pivot(0.5, 1.0, 0.5)
      .suspension(0.5)
      .capsule(0.12125, 0.37875000000000003)
      .solidity(SwingBody.Solidity.SOLID)
      .windResponse(0.8)
      .mass(0.18)
      .pushScale(0.35)
      .build();

   private DemoBodies() {
   }

   public static SwingBody bell() {
      return BELL;
   }

   public static SwingBody hangingSign(boolean boardIsBlockModel) {
      return boardIsBlockModel ? SIGN_TERRAIN_BOARD : SIGN_RENDERED_BOARD;
   }

   public static SwingBody chainLowestLink() {
      return CHAIN_LOWEST_LINK;
   }

   public static SwingBody forAddon(OfficialAddon addon, boolean boardIsBlockModel) {
      if (addon == OfficialAddons.BELLS) {
         return BELL;
      } else if (addon == OfficialAddons.SIGNS) {
         return hangingSign(boardIsBlockModel);
      } else {
         return addon == OfficialAddons.CHAINS ? CHAIN_LOWEST_LINK : null;
      }
   }

   public static boolean available() {
      return true;
   }

   private static SwingBody sign(boolean modelSwings) {
      return SwingBody.builder()
         .pivot(0.5, 1.0, 0.5)
         .suspension(0.6875)
         .capsule(0.25, 0.0625)
         .hinge(1.0, 0.0)
         .maxAngleDegrees(25.0)
         .solidity(SwingBody.Solidity.PASSABLE)
         .windResponse(0.6)
         .swingsBlockModel(modelSwings)
         .build();
   }
}

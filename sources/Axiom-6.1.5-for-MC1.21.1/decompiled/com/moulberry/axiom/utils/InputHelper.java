package com.moulberry.axiom.utils;

import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

public class InputHelper {
   public static final int EDIT_SHORTCUT_KEY_LEFT = class_310.field_1703 ? 343 : 341;
   public static final int EDIT_SHORTCUT_KEY_RIGHT = class_310.field_1703 ? 347 : 345;

   public static boolean isCtrlOrCmdDownRaw(long window) {
      return GLFW.glfwGetKey(window, EDIT_SHORTCUT_KEY_LEFT) != 0 || GLFW.glfwGetKey(window, EDIT_SHORTCUT_KEY_RIGHT) != 0;
   }

   public static boolean isCtrlDownRaw(long window) {
      return GLFW.glfwGetKey(window, 341) != 0 || GLFW.glfwGetKey(window, 345) != 0;
   }

   public static boolean isShiftDownRaw(long window) {
      return GLFW.glfwGetKey(window, 340) != 0 || GLFW.glfwGetKey(window, 344) != 0;
   }

   public static boolean isAltDownRaw(long window) {
      return GLFW.glfwGetKey(window, 342) != 0 || GLFW.glfwGetKey(window, 346) != 0;
   }

   public static boolean isSuperDownRaw(long window) {
      return GLFW.glfwGetKey(window, 343) != 0 || GLFW.glfwGetKey(window, 347) != 0;
   }

   public static boolean isKeyDownRaw(long window, int imguiKey) {
      int key = imguiKeyToGlfwKeysym(imguiKey);
      return key == 0 ? false : GLFW.glfwGetKey(window, key) != 0;
   }

   public static boolean isMouseDownRaw(long window, int imguiButton) {
      int button = imguiMouseToGlfwMouse(imguiButton);
      return GLFW.glfwGetMouseButton(window, button) != 0;
   }

   public static int imguiMouseToGlfwMouse(int imgui) {
      return switch (imgui) {
         case 0 -> 0;
         case 1 -> 1;
         case 2 -> 2;
         case 3 -> 3;
         case 4 -> 4;
         default -> -1;
      };
   }

   public static int glfwMouseToImguiMouse(int glfw) {
      return switch (glfw) {
         case 0 -> 0;
         case 1 -> 1;
         case 2 -> 2;
         case 3 -> 3;
         case 4 -> 4;
         default -> -1;
      };
   }

   public static int glfwKeysymToImguiKey(int glfwKey) {
      return switch (glfwKey) {
         case 32 -> 524;
         default -> 0;
         case 39 -> 596;
         case 44 -> 597;
         case 45 -> 598;
         case 46 -> 599;
         case 47 -> 600;
         case 48 -> 536;
         case 49 -> 537;
         case 50 -> 538;
         case 51 -> 539;
         case 52 -> 540;
         case 53 -> 541;
         case 54 -> 542;
         case 55 -> 543;
         case 56 -> 544;
         case 57 -> 545;
         case 59 -> 601;
         case 61 -> 602;
         case 65 -> 546;
         case 66 -> 547;
         case 67 -> 548;
         case 68 -> 549;
         case 69 -> 550;
         case 70 -> 551;
         case 71 -> 552;
         case 72 -> 553;
         case 73 -> 554;
         case 74 -> 555;
         case 75 -> 556;
         case 76 -> 557;
         case 77 -> 558;
         case 78 -> 559;
         case 79 -> 560;
         case 80 -> 561;
         case 81 -> 562;
         case 82 -> 563;
         case 83 -> 564;
         case 84 -> 565;
         case 85 -> 566;
         case 86 -> 567;
         case 87 -> 568;
         case 88 -> 569;
         case 89 -> 570;
         case 90 -> 571;
         case 91 -> 603;
         case 92 -> 604;
         case 93 -> 605;
         case 96 -> 606;
         case 256 -> 526;
         case 257 -> 525;
         case 258 -> 512;
         case 259 -> 523;
         case 260 -> 521;
         case 261 -> 522;
         case 262 -> 514;
         case 263 -> 513;
         case 264 -> 516;
         case 265 -> 515;
         case 266 -> 517;
         case 267 -> 518;
         case 268 -> 519;
         case 269 -> 520;
         case 280 -> 607;
         case 281 -> 608;
         case 282 -> 609;
         case 283 -> 610;
         case 284 -> 611;
         case 290 -> 572;
         case 291 -> 573;
         case 292 -> 574;
         case 293 -> 575;
         case 294 -> 576;
         case 295 -> 577;
         case 296 -> 578;
         case 297 -> 579;
         case 298 -> 580;
         case 299 -> 581;
         case 300 -> 582;
         case 301 -> 583;
         case 302 -> 584;
         case 303 -> 585;
         case 304 -> 586;
         case 305 -> 587;
         case 306 -> 588;
         case 307 -> 589;
         case 308 -> 590;
         case 309 -> 591;
         case 310 -> 592;
         case 311 -> 593;
         case 312 -> 594;
         case 313 -> 595;
         case 320 -> 612;
         case 321 -> 613;
         case 322 -> 614;
         case 323 -> 615;
         case 324 -> 616;
         case 325 -> 617;
         case 326 -> 618;
         case 327 -> 619;
         case 328 -> 620;
         case 329 -> 621;
         case 330 -> 622;
         case 331 -> 623;
         case 332 -> 624;
         case 333 -> 625;
         case 334 -> 626;
         case 335 -> 627;
         case 336 -> 628;
         case 340 -> 528;
         case 341 -> 527;
         case 342 -> 529;
         case 343 -> 530;
         case 344 -> 532;
         case 345 -> 531;
         case 346 -> 533;
         case 347 -> 534;
         case 348 -> 535;
      };
   }

   public static int imguiKeyToGlfwKeysym(int imguiKey) {
      return switch (imguiKey) {
         case 512 -> 258;
         case 513 -> 263;
         case 514 -> 262;
         case 515 -> 265;
         case 516 -> 264;
         case 517 -> 266;
         case 518 -> 267;
         case 519 -> 268;
         case 520 -> 269;
         case 521 -> 260;
         case 522 -> 261;
         case 523 -> 259;
         case 524 -> 32;
         case 525 -> 257;
         case 526 -> 256;
         case 527 -> 341;
         case 528 -> 340;
         case 529 -> 342;
         case 530 -> 343;
         case 531 -> 345;
         case 532 -> 344;
         case 533 -> 346;
         case 534 -> 347;
         case 535 -> 348;
         case 536 -> 48;
         case 537 -> 49;
         case 538 -> 50;
         case 539 -> 51;
         case 540 -> 52;
         case 541 -> 53;
         case 542 -> 54;
         case 543 -> 55;
         case 544 -> 56;
         case 545 -> 57;
         case 546 -> 65;
         case 547 -> 66;
         case 548 -> 67;
         case 549 -> 68;
         case 550 -> 69;
         case 551 -> 70;
         case 552 -> 71;
         case 553 -> 72;
         case 554 -> 73;
         case 555 -> 74;
         case 556 -> 75;
         case 557 -> 76;
         case 558 -> 77;
         case 559 -> 78;
         case 560 -> 79;
         case 561 -> 80;
         case 562 -> 81;
         case 563 -> 82;
         case 564 -> 83;
         case 565 -> 84;
         case 566 -> 85;
         case 567 -> 86;
         case 568 -> 87;
         case 569 -> 88;
         case 570 -> 89;
         case 571 -> 90;
         case 572 -> 290;
         case 573 -> 291;
         case 574 -> 292;
         case 575 -> 293;
         case 576 -> 294;
         case 577 -> 295;
         case 578 -> 296;
         case 579 -> 297;
         case 580 -> 298;
         case 581 -> 299;
         case 582 -> 300;
         case 583 -> 301;
         case 584 -> 302;
         case 585 -> 303;
         case 586 -> 304;
         case 587 -> 305;
         case 588 -> 306;
         case 589 -> 307;
         case 590 -> 308;
         case 591 -> 309;
         case 592 -> 310;
         case 593 -> 311;
         case 594 -> 312;
         case 595 -> 313;
         case 596 -> 39;
         case 597 -> 44;
         case 598 -> 45;
         case 599 -> 46;
         case 600 -> 47;
         case 601 -> 59;
         case 602 -> 61;
         case 603 -> 91;
         case 604 -> 92;
         case 605 -> 93;
         case 606 -> 96;
         case 607 -> 280;
         case 608 -> 281;
         case 609 -> 282;
         case 610 -> 283;
         case 611 -> 284;
         case 612 -> 320;
         case 613 -> 321;
         case 614 -> 322;
         case 615 -> 323;
         case 616 -> 324;
         case 617 -> 325;
         case 618 -> 326;
         case 619 -> 327;
         case 620 -> 328;
         case 621 -> 329;
         case 622 -> 330;
         case 623 -> 331;
         case 624 -> 332;
         case 625 -> 333;
         case 626 -> 334;
         case 627 -> 335;
         case 628 -> 336;
         default -> 0;
      };
   }
}

package crash_assistant_relocated_libs.jexl3.parser;

import java.io.IOException;
import java.util.Collections;
import java.util.Set;

public class ParserTokenManager implements ParserConstants {
   boolean comparatorNames = false;
   boolean jexl331 = true;
   Set<String> ignoredTokens = Collections.emptySet();
   static final long[] jjbitVec0 = new long[]{-4294967298L, -1L, -1L, -1L};
   static final long[] jjbitVec2 = new long[]{0L, 0L, -1L, -1L};
   static final long[] jjbitVec3 = new long[]{-3298534883329L, -1L, -1L, -1L};
   static final long[] jjbitVec4 = new long[]{-139637976727553L, -4123168604161L, -1L, -1L};
   static final long[] jjbitVec5 = new long[]{-2L, -1L, -1L, -1L};
   public static final String[] jjstrLiteralImages = new String[]{
      "",
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      "throw",
      "try",
      "catch",
      "finally",
      "instanceof",
      "(",
      ")",
      "{",
      "}",
      "[",
      "?[",
      "]",
      ";",
      ":",
      ",",
      ".",
      "?.",
      "...",
      "?",
      "?:",
      "??",
      "&&",
      "||",
      "!instanceof",
      "and",
      "or",
      "==",
      "!=",
      ">",
      ">=",
      "<",
      "<=",
      "=~",
      "!~",
      "=^",
      "=$",
      "!^",
      "!$",
      "===",
      "!==",
      "eq",
      "ne",
      "gt",
      "ge",
      "lt",
      "le",
      "+=",
      "-=",
      "*=",
      "/=",
      "%=",
      "&=",
      "|=",
      "^=",
      "<<=",
      ">>>=",
      ">>=",
      "=",
      "+",
      "++",
      "-",
      "--",
      "*",
      "/",
      "%",
      "!",
      "&",
      "|",
      "^",
      "<<",
      ">>>",
      ">>",
      "~",
      "..",
      "not",
      "div",
      "mod",
      "->",
      "=>",
      "#pragma",
      "if",
      "else",
      "do",
      "while",
      "for",
      "break",
      "continue",
      "function",
      "return",
      "new",
      "size",
      "empty",
      "var",
      "let",
      "const",
      "null",
      "true",
      "false",
      "switch",
      "case",
      "default",
      "import",
      "NaN",
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null
   };
   static final int[] jjnextStates = new int[]{
      38,
      39,
      44,
      45,
      46,
      16,
      63,
      69,
      54,
      61,
      23,
      24,
      26,
      18,
      19,
      21,
      50,
      52,
      10,
      70,
      71,
      73,
      55,
      56,
      58,
      12,
      13,
      16,
      28,
      29,
      31,
      34,
      35,
      36,
      40,
      41,
      16,
      44,
      45,
      46,
      16,
      65,
      66,
      68,
      14,
      15,
      42,
      43,
      47,
      48,
      34,
      35,
      37,
      27,
      33,
      12,
      13,
      15,
      7,
      8,
      10,
      1,
      2,
      4,
      17,
      18,
      20,
      23,
      24,
      25,
      29,
      30,
      32,
      28,
      34,
      13,
      14,
      16,
      8,
      9,
      11,
      35,
      36,
      38,
      24,
      25,
      26,
      30,
      31,
      33
   };
   int curLexState = 0;
   int defaultLexState = 0;
   int jjnewStateCnt;
   int jjround;
   int jjmatchedPos;
   int jjmatchedKind;
   public static final String[] lexStateNames = new String[]{"DEFAULT", "NEVER", "DOT_ID"};
   public static final int[] jjnewLexState = new int[]{
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      2,
      2,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      0,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      0,
      0,
      -1
   };
   static final long[] jjtoToken = new long[]{-511L, 1209216499948978175L, 7L};
   static final long[] jjtoSkip = new long[]{510L, 0L, 0L};
   static final long[] jjtoSpecial = new long[]{0L, 0L, 0L};
   static final long[] jjtoMore = new long[]{0L, 0L, 0L};
   protected SimpleCharStream input_stream;
   private final int[] jjrounds = new int[74];
   private final int[] jjstateSet = new int[148];
   private final StringBuilder jjimage = new StringBuilder();
   private StringBuilder image = this.jjimage;
   private int jjimageLen;
   private int lengthOfMatch;
   protected int curChar;

   private final int jjStopStringLiteralDfa_0(int pos, long active0, long active1) {
      switch (pos) {
         case 0:
            if ((active0 & 25769819648L) == 0L && (active1 & 281474946826240L) == 0L) {
               if ((active1 & 16777216L) != 0L) {
                  return 54;
               }

               if ((active0 & 83886080L) == 0L && (active1 & 262144L) == 0L) {
                  if ((active1 & 131072L) != 0L) {
                     return 33;
                  }

                  if ((active0 & 288230376151711744L) == 0L && (active1 & 256L) == 0L) {
                     return -1;
                  }

                  return 63;
               }

               return 12;
            }

            this.jjmatchedKind = 114;
            return 74;
         case 1:
            if ((active0 & 8589950464L) == 0L && (active1 & 281474779054080L) == 0L) {
               if ((active0 & 17179869184L) == 0L && (active1 & 167772160L) == 0L) {
                  return -1;
               }

               return 74;
            }

            if (this.jjmatchedPos != 1) {
               this.jjmatchedKind = 114;
               this.jjmatchedPos = 1;
            }

            return 74;
         case 2:
            if ((active0 & 8589935616L) == 0L && (active1 & 141167525625856L) == 0L) {
               if ((active0 & 14848L) == 0L && (active1 & 140307253428224L) == 0L) {
                  return -1;
               }

               if (this.jjmatchedPos != 2) {
                  this.jjmatchedKind = 114;
                  this.jjmatchedPos = 2;
               }

               return 74;
            }

            return 74;
         case 3:
            if ((active0 & 14848L) == 0L && (active1 & 119382105653248L) == 0L) {
               if ((active1 & 20925147774976L) != 0L) {
                  return 74;
               }

               return -1;
            }

            this.jjmatchedKind = 114;
            this.jjmatchedPos = 3;
            return 74;
         case 4:
            if ((active0 & 12288L) == 0L && (active1 & 114364241674240L) == 0L) {
               if ((active0 & 2560L) == 0L && (active1 & 5017863979008L) == 0L) {
                  return -1;
               }

               return 74;
            }

            this.jjmatchedKind = 114;
            this.jjmatchedPos = 4;
            return 74;
         case 5:
            if ((active0 & 12288L) == 0L && (active1 & 35190814539776L) == 0L) {
               if ((active1 & 79173427134464L) != 0L) {
                  return 74;
               }

               return -1;
            }

            this.jjmatchedKind = 114;
            this.jjmatchedPos = 5;
            return 74;
         case 6:
            if ((active0 & 8192L) == 0L && (active1 & 6442450944L) == 0L) {
               if ((active0 & 4096L) == 0L && (active1 & 35184372088832L) == 0L) {
                  return -1;
               }

               return 74;
            }

            this.jjmatchedKind = 114;
            this.jjmatchedPos = 6;
            return 74;
         case 7:
            if ((active0 & 8192L) != 0L) {
               this.jjmatchedKind = 114;
               this.jjmatchedPos = 7;
               return 74;
            } else {
               if ((active1 & 6442450944L) != 0L) {
                  return 74;
               }

               return -1;
            }
         case 8:
            if ((active0 & 8192L) != 0L) {
               this.jjmatchedKind = 114;
               this.jjmatchedPos = 8;
               return 74;
            }

            return -1;
         case 9:
            if ((active0 & 8192L) != 0L) {
               return 74;
            }

            return -1;
         default:
            return -1;
      }
   }

   private final int jjStartNfa_0(int pos, long active0, long active1) {
      return this.jjMoveNfa_0(this.jjStopStringLiteralDfa_0(pos, active0, active1), pos + 1);
   }

   private int jjStopAtPos(int pos, int kind) {
      this.jjmatchedKind = kind;
      this.jjmatchedPos = pos;
      return pos + 1;
   }

   private int jjMoveStringLiteralDfa0_0() {
      switch (this.curChar) {
         case 33:
            this.jjmatchedKind = 74;
            return this.jjMoveStringLiteralDfa1_0(391499153932288L, 0L);
         case 34:
         case 36:
         case 39:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         case 57:
         case 64:
         case 65:
         case 66:
         case 67:
         case 68:
         case 69:
         case 70:
         case 71:
         case 72:
         case 73:
         case 74:
         case 75:
         case 76:
         case 77:
         case 79:
         case 80:
         case 81:
         case 82:
         case 83:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 90:
         case 92:
         case 95:
         case 96:
         case 103:
         case 104:
         case 106:
         case 107:
         case 112:
         case 113:
         case 117:
         case 120:
         case 121:
         case 122:
         default:
            return this.jjMoveNfa_0(0, 0);
         case 35:
            return this.jjMoveStringLiteralDfa1_0(0L, 16777216L);
         case 37:
            this.jjmatchedKind = 73;
            return this.jjMoveStringLiteralDfa1_0(576460752303423488L, 0L);
         case 38:
            this.jjmatchedKind = 75;
            return this.jjMoveStringLiteralDfa1_0(1152921505680588800L, 0L);
         case 40:
            return this.jjStopAtPos(0, 14);
         case 41:
            return this.jjStopAtPos(0, 15);
         case 42:
            this.jjmatchedKind = 71;
            return this.jjMoveStringLiteralDfa1_0(144115188075855872L, 0L);
         case 43:
            this.jjmatchedKind = 67;
            return this.jjMoveStringLiteralDfa1_0(36028797018963968L, 16L);
         case 44:
            return this.jjStopAtPos(0, 23);
         case 45:
            this.jjmatchedKind = 69;
            return this.jjMoveStringLiteralDfa1_0(72057594037927936L, 4194368L);
         case 46:
            this.jjmatchedKind = 24;
            return this.jjMoveStringLiteralDfa1_0(67108864L, 262144L);
         case 47:
            this.jjmatchedKind = 72;
            return this.jjMoveStringLiteralDfa1_0(288230376151711744L, 0L);
         case 58:
            return this.jjStopAtPos(0, 22);
         case 59:
            return this.jjStopAtPos(0, 21);
         case 60:
            this.jjmatchedKind = 39;
            return this.jjMoveStringLiteralDfa1_0(-9223370937343148032L, 16384L);
         case 61:
            this.jjmatchedKind = 66;
            return this.jjMoveStringLiteralDfa1_0(169359150415872L, 8388608L);
         case 62:
            this.jjmatchedKind = 37;
            return this.jjMoveStringLiteralDfa1_0(274877906944L, 98307L);
         case 63:
            this.jjmatchedKind = 27;
            return this.jjMoveStringLiteralDfa1_0(839385088L, 0L);
         case 78:
            return this.jjMoveStringLiteralDfa1_0(0L, 140737488355328L);
         case 91:
            return this.jjStopAtPos(0, 18);
         case 93:
            return this.jjStopAtPos(0, 20);
         case 94:
            this.jjmatchedKind = 77;
            return this.jjMoveStringLiteralDfa1_0(4611686018427387904L, 0L);
         case 97:
            return this.jjMoveStringLiteralDfa1_0(8589934592L, 0L);
         case 98:
            return this.jjMoveStringLiteralDfa1_0(0L, 1073741824L);
         case 99:
            return this.jjMoveStringLiteralDfa1_0(2048L, 18144089341952L);
         case 100:
            return this.jjMoveStringLiteralDfa1_0(0L, 35184507355136L);
         case 101:
            return this.jjMoveStringLiteralDfa1_0(0L, 68786585600L);
         case 102:
            return this.jjMoveStringLiteralDfa1_0(4096L, 4402878349312L);
         case 105:
            return this.jjMoveStringLiteralDfa1_0(8192L, 70368777732096L);
         case 108:
            return this.jjMoveStringLiteralDfa1_0(0L, 274877906944L);
         case 109:
            return this.jjMoveStringLiteralDfa1_0(0L, 2097152L);
         case 110:
            return this.jjMoveStringLiteralDfa1_0(0L, 1116692021248L);
         case 111:
            return this.jjMoveStringLiteralDfa1_0(17179869184L, 0L);
         case 114:
            return this.jjMoveStringLiteralDfa1_0(0L, 8589934592L);
         case 115:
            return this.jjMoveStringLiteralDfa1_0(0L, 8830452760576L);
         case 116:
            return this.jjMoveStringLiteralDfa1_0(1536L, 2199023255552L);
         case 118:
            return this.jjMoveStringLiteralDfa1_0(0L, 137438953472L);
         case 119:
            return this.jjMoveStringLiteralDfa1_0(0L, 268435456L);
         case 123:
            return this.jjStopAtPos(0, 16);
         case 124:
            this.jjmatchedKind = 76;
            return this.jjMoveStringLiteralDfa1_0(2305843011361177600L, 0L);
         case 125:
            return this.jjStopAtPos(0, 17);
         case 126:
            return this.jjStartNfaWithStates_0(0, 81, 33);
      }
   }

   private int jjMoveStringLiteralDfa1_0(long active0, long active1) {
      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_0(0, active0, active1);
         return 1;
      }

      switch (this.curChar) {
         case 36:
            if ((active0 & 17592186044416L) != 0L) {
               return this.jjStopAtPos(1, 44);
            }

            if ((active0 & 70368744177664L) != 0L) {
               return this.jjStopAtPos(1, 46);
            }
         case 37:
         case 39:
         case 40:
         case 41:
         case 42:
         case 44:
         case 47:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         case 57:
         case 59:
         case 64:
         case 65:
         case 66:
         case 67:
         case 68:
         case 69:
         case 70:
         case 71:
         case 72:
         case 73:
         case 74:
         case 75:
         case 76:
         case 77:
         case 78:
         case 79:
         case 80:
         case 81:
         case 82:
         case 83:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 90:
         case 92:
         case 93:
         case 95:
         case 96:
         case 98:
         case 99:
         case 100:
         case 103:
         case 106:
         case 107:
         case 113:
         case 115:
         case 116:
         case 118:
         case 120:
         case 121:
         case 122:
         case 123:
         case 125:
         default:
            break;
         case 38:
            if ((active0 & 1073741824L) != 0L) {
               return this.jjStopAtPos(1, 30);
            }
            break;
         case 43:
            if ((active1 & 16L) != 0L) {
               return this.jjStopAtPos(1, 68);
            }
            break;
         case 45:
            if ((active1 & 64L) != 0L) {
               return this.jjStopAtPos(1, 70);
            }
            break;
         case 46:
            if ((active0 & 33554432L) != 0L) {
               return this.jjStopAtPos(1, 25);
            }

            if ((active1 & 262144L) != 0L) {
               this.jjmatchedKind = 82;
               this.jjmatchedPos = 1;
            }

            return this.jjMoveStringLiteralDfa2_0(active0, 67108864L, active1, 0L);
         case 58:
            if ((active0 & 268435456L) != 0L) {
               return this.jjStopAtPos(1, 28);
            }
            break;
         case 60:
            if ((active1 & 16384L) != 0L) {
               this.jjmatchedKind = 78;
               this.jjmatchedPos = 1;
            }

            return this.jjMoveStringLiteralDfa2_0(active0, Long.MIN_VALUE, active1, 0L);
         case 61:
            if ((active0 & 34359738368L) != 0L) {
               this.jjmatchedKind = 35;
               this.jjmatchedPos = 1;
            } else if ((active0 & 68719476736L) != 0L) {
               this.jjmatchedKind = 36;
               this.jjmatchedPos = 1;
            } else {
               if ((active0 & 274877906944L) != 0L) {
                  return this.jjStopAtPos(1, 38);
               }

               if ((active0 & 1099511627776L) != 0L) {
                  return this.jjStopAtPos(1, 40);
               }

               if ((active0 & 36028797018963968L) != 0L) {
                  return this.jjStopAtPos(1, 55);
               }

               if ((active0 & 72057594037927936L) != 0L) {
                  return this.jjStopAtPos(1, 56);
               }

               if ((active0 & 144115188075855872L) != 0L) {
                  return this.jjStopAtPos(1, 57);
               }

               if ((active0 & 288230376151711744L) != 0L) {
                  return this.jjStopAtPos(1, 58);
               }

               if ((active0 & 576460752303423488L) != 0L) {
                  return this.jjStopAtPos(1, 59);
               }

               if ((active0 & 1152921504606846976L) != 0L) {
                  return this.jjStopAtPos(1, 60);
               }

               if ((active0 & 2305843009213693952L) != 0L) {
                  return this.jjStopAtPos(1, 61);
               }

               if ((active0 & 4611686018427387904L) != 0L) {
                  return this.jjStopAtPos(1, 62);
               }
            }

            return this.jjMoveStringLiteralDfa2_0(active0, 422212465065984L, active1, 0L);
         case 62:
            if ((active1 & 65536L) != 0L) {
               this.jjmatchedKind = 80;
               this.jjmatchedPos = 1;
            } else {
               if ((active1 & 4194304L) != 0L) {
                  return this.jjStopAtPos(1, 86);
               }

               if ((active1 & 8388608L) != 0L) {
                  return this.jjStopAtPos(1, 87);
               }
            }

            return this.jjMoveStringLiteralDfa2_0(active0, 0L, active1, 32771L);
         case 63:
            if ((active0 & 536870912L) != 0L) {
               return this.jjStopAtPos(1, 29);
            }
            break;
         case 91:
            if ((active0 & 524288L) != 0L) {
               return this.jjStopAtPos(1, 19);
            }
            break;
         case 94:
            if ((active0 & 8796093022208L) != 0L) {
               return this.jjStopAtPos(1, 43);
            }

            if ((active0 & 35184372088832L) != 0L) {
               return this.jjStopAtPos(1, 45);
            }
            break;
         case 97:
            return this.jjMoveStringLiteralDfa2_0(active0, 2048L, active1, 162865159864320L);
         case 101:
            return this.jjMoveStringLiteralDfa2_0(active0, 0L, active1, 35485019799552L);
         case 102:
            if ((active1 & 33554432L) != 0L) {
               return this.jjStartNfaWithStates_0(1, 89, 74);
            }
            break;
         case 104:
            return this.jjMoveStringLiteralDfa2_0(active0, 512L, active1, 268435456L);
         case 105:
            return this.jjMoveStringLiteralDfa2_0(active0, 4294971392L, active1, 34360786944L);
         case 108:
            return this.jjMoveStringLiteralDfa2_0(active0, 0L, active1, 67108864L);
         case 109:
            return this.jjMoveStringLiteralDfa2_0(active0, 0L, active1, 70437463654400L);
         case 110:
            return this.jjMoveStringLiteralDfa2_0(active0, 8589942784L, active1, 0L);
         case 111:
            if ((active1 & 134217728L) != 0L) {
               return this.jjStartNfaWithStates_0(1, 91, 74);
            }

            return this.jjMoveStringLiteralDfa2_0(active0, 0L, active1, 552442789888L);
         case 112:
            return this.jjMoveStringLiteralDfa2_0(active0, 0L, active1, 16777216L);
         case 114:
            if ((active0 & 17179869184L) != 0L) {
               return this.jjStartNfaWithStates_0(1, 34, 74);
            }

            return this.jjMoveStringLiteralDfa2_0(active0, 1024L, active1, 2200096997376L);
         case 117:
            return this.jjMoveStringLiteralDfa2_0(active0, 0L, active1, 1103806595072L);
         case 119:
            return this.jjMoveStringLiteralDfa2_0(active0, 0L, active1, 8796093022208L);
         case 124:
            if ((active0 & 2147483648L) != 0L) {
               return this.jjStopAtPos(1, 31);
            }
            break;
         case 126:
            if ((active0 & 2199023255552L) != 0L) {
               return this.jjStopAtPos(1, 41);
            }

            if ((active0 & 4398046511104L) != 0L) {
               return this.jjStopAtPos(1, 42);
            }
      }

      return this.jjStartNfa_0(0, active0, active1);
   }

   private int jjMoveStringLiteralDfa2_0(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_0(0, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_0(1, active0, active1);
         return 2;
      }

      switch (this.curChar) {
         case 46:
            if ((active0 & 67108864L) != 0L) {
               return this.jjStopAtPos(2, 26);
            }
         case 47:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         case 57:
         case 58:
         case 59:
         case 60:
         case 63:
         case 64:
         case 65:
         case 66:
         case 67:
         case 68:
         case 69:
         case 70:
         case 71:
         case 72:
         case 73:
         case 74:
         case 75:
         case 76:
         case 77:
         case 79:
         case 80:
         case 81:
         case 82:
         case 83:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 90:
         case 91:
         case 92:
         case 93:
         case 94:
         case 95:
         case 96:
         case 97:
         case 98:
         case 99:
         case 103:
         case 104:
         case 106:
         case 107:
         case 109:
         case 111:
         case 113:
         case 120:
         default:
            break;
         case 61:
            if ((active0 & 140737488355328L) != 0L) {
               return this.jjStopAtPos(2, 47);
            }

            if ((active0 & 281474976710656L) != 0L) {
               return this.jjStopAtPos(2, 48);
            }

            if ((active0 & Long.MIN_VALUE) != 0L) {
               return this.jjStopAtPos(2, 63);
            }

            if ((active1 & 2L) != 0L) {
               return this.jjStopAtPos(2, 65);
            }
            break;
         case 62:
            if ((active1 & 32768L) != 0L) {
               this.jjmatchedKind = 79;
               this.jjmatchedPos = 2;
            }

            return this.jjMoveStringLiteralDfa3_0(active0, 0L, active1, 1L);
         case 78:
            if ((active1 & 140737488355328L) != 0L) {
               return this.jjStartNfaWithStates_0(2, 111, 74);
            }
            break;
         case 100:
            if ((active0 & 8589934592L) != 0L) {
               return this.jjStartNfaWithStates_0(2, 33, 74);
            }

            if ((active1 & 2097152L) != 0L) {
               return this.jjStartNfaWithStates_0(2, 85, 74);
            }
            break;
         case 101:
            return this.jjMoveStringLiteralDfa3_0(active0, 0L, active1, 1073741824L);
         case 102:
            return this.jjMoveStringLiteralDfa3_0(active0, 0L, active1, 35184372088832L);
         case 105:
            return this.jjMoveStringLiteralDfa3_0(active0, 0L, active1, 8796361457664L);
         case 108:
            return this.jjMoveStringLiteralDfa3_0(active0, 0L, active1, 5497558138880L);
         case 110:
            return this.jjMoveStringLiteralDfa3_0(active0, 4294971392L, active1, 556198264832L);
         case 112:
            return this.jjMoveStringLiteralDfa3_0(active0, 0L, active1, 70437463654400L);
         case 114:
            if ((active1 & 536870912L) != 0L) {
               return this.jjStartNfaWithStates_0(2, 93, 74);
            }

            if ((active1 & 137438953472L) != 0L) {
               return this.jjStartNfaWithStates_0(2, 101, 74);
            }

            return this.jjMoveStringLiteralDfa3_0(active0, 512L, active1, 16777216L);
         case 115:
            return this.jjMoveStringLiteralDfa3_0(active0, 8192L, active1, 17592253153280L);
         case 116:
            if ((active1 & 524288L) != 0L) {
               return this.jjStartNfaWithStates_0(2, 83, 74);
            }

            if ((active1 & 274877906944L) != 0L) {
               return this.jjStartNfaWithStates_0(2, 102, 74);
            }

            return this.jjMoveStringLiteralDfa3_0(active0, 2048L, active1, 8589934592L);
         case 117:
            return this.jjMoveStringLiteralDfa3_0(active0, 0L, active1, 2199023255552L);
         case 118:
            if ((active1 & 1048576L) != 0L) {
               return this.jjStartNfaWithStates_0(2, 84, 74);
            }
            break;
         case 119:
            if ((active1 & 17179869184L) != 0L) {
               return this.jjStartNfaWithStates_0(2, 98, 74);
            }
            break;
         case 121:
            if ((active0 & 1024L) != 0L) {
               return this.jjStartNfaWithStates_0(2, 10, 74);
            }
            break;
         case 122:
            return this.jjMoveStringLiteralDfa3_0(active0, 0L, active1, 34359738368L);
      }

      return this.jjStartNfa_0(1, active0, active1);
   }

   private int jjMoveStringLiteralDfa3_0(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_0(1, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_0(2, active0, active1);
         return 3;
      }

      switch (this.curChar) {
         case 61:
            if ((active1 & 1L) != 0L) {
               return this.jjStopAtPos(3, 64);
            }
            break;
         case 97:
            return this.jjMoveStringLiteralDfa4_0(active0, 4096L, active1, 35185462607872L);
         case 99:
            return this.jjMoveStringLiteralDfa4_0(active0, 2048L, active1, 4294967296L);
         case 101:
            if ((active1 & 67108864L) != 0L) {
               return this.jjStartNfaWithStates_0(3, 90, 74);
            }

            if ((active1 & 34359738368L) != 0L) {
               return this.jjStartNfaWithStates_0(3, 99, 74);
            }

            if ((active1 & 2199023255552L) != 0L) {
               return this.jjStartNfaWithStates_0(3, 105, 74);
            }

            if ((active1 & 17592186044416L) != 0L) {
               return this.jjStartNfaWithStates_0(3, 108, 74);
            }
            break;
         case 108:
            if ((active1 & 1099511627776L) != 0L) {
               return this.jjStartNfaWithStates_0(3, 104, 74);
            }

            return this.jjMoveStringLiteralDfa4_0(active0, 0L, active1, 268435456L);
         case 111:
            return this.jjMoveStringLiteralDfa4_0(active0, 512L, active1, 70368744177664L);
         case 115:
            return this.jjMoveStringLiteralDfa4_0(active0, 4294967296L, active1, 4947802324992L);
         case 116:
            return this.jjMoveStringLiteralDfa4_0(active0, 8192L, active1, 8866959982592L);
         case 117:
            return this.jjMoveStringLiteralDfa4_0(active0, 0L, active1, 8589934592L);
      }

      return this.jjStartNfa_0(2, active0, active1);
   }

   private int jjMoveStringLiteralDfa4_0(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_0(2, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_0(3, active0, active1);
         return 4;
      }

      switch (this.curChar) {
         case 97:
            return this.jjMoveStringLiteralDfa5_0(active0, 8192L, active1, 0L);
         case 98:
         case 100:
         case 102:
         case 106:
         case 109:
         case 110:
         case 111:
         case 112:
         case 113:
         case 115:
         case 118:
         case 120:
         default:
            break;
         case 99:
            return this.jjMoveStringLiteralDfa5_0(active0, 0L, active1, 8796093022208L);
         case 101:
            if ((active1 & 268435456L) != 0L) {
               return this.jjStartNfaWithStates_0(4, 92, 74);
            }

            if ((active1 & 4398046511104L) != 0L) {
               return this.jjStartNfaWithStates_0(4, 106, 74);
            }
            break;
         case 103:
            return this.jjMoveStringLiteralDfa5_0(active0, 0L, active1, 16777216L);
         case 104:
            if ((active0 & 2048L) != 0L) {
               return this.jjStartNfaWithStates_0(4, 11, 74);
            }
            break;
         case 105:
            return this.jjMoveStringLiteralDfa5_0(active0, 0L, active1, 2147483648L);
         case 107:
            if ((active1 & 1073741824L) != 0L) {
               return this.jjStartNfaWithStates_0(4, 94, 74);
            }
            break;
         case 108:
            return this.jjMoveStringLiteralDfa5_0(active0, 4096L, active1, 0L);
         case 114:
            return this.jjMoveStringLiteralDfa5_0(active0, 0L, active1, 70377334112256L);
         case 116:
            if ((active1 & 549755813888L) != 0L) {
               return this.jjStartNfaWithStates_0(4, 103, 74);
            }

            return this.jjMoveStringLiteralDfa5_0(active0, 4294967296L, active1, 4294967296L);
         case 117:
            return this.jjMoveStringLiteralDfa5_0(active0, 0L, active1, 35184372088832L);
         case 119:
            if ((active0 & 512L) != 0L) {
               return this.jjStartNfaWithStates_0(4, 9, 74);
            }
            break;
         case 121:
            if ((active1 & 68719476736L) != 0L) {
               return this.jjStartNfaWithStates_0(4, 100, 74);
            }
      }

      return this.jjStartNfa_0(3, active0, active1);
   }

   private int jjMoveStringLiteralDfa5_0(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_0(3, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_0(4, active0, active1);
         return 5;
      }

      switch (this.curChar) {
         case 97:
            return this.jjMoveStringLiteralDfa6_0(active0, 4294967296L, active1, 0L);
         case 98:
         case 99:
         case 100:
         case 101:
         case 102:
         case 103:
         case 106:
         case 107:
         case 111:
         case 112:
         case 113:
         case 114:
         case 115:
         default:
            break;
         case 104:
            if ((active1 & 8796093022208L) != 0L) {
               return this.jjStartNfaWithStates_0(5, 107, 74);
            }
            break;
         case 105:
            return this.jjMoveStringLiteralDfa6_0(active0, 0L, active1, 4294967296L);
         case 108:
            return this.jjMoveStringLiteralDfa6_0(active0, 4096L, active1, 35184372088832L);
         case 109:
            return this.jjMoveStringLiteralDfa6_0(active0, 0L, active1, 16777216L);
         case 110:
            if ((active1 & 8589934592L) != 0L) {
               return this.jjStartNfaWithStates_0(5, 97, 74);
            }

            return this.jjMoveStringLiteralDfa6_0(active0, 8192L, active1, 2147483648L);
         case 116:
            if ((active1 & 70368744177664L) != 0L) {
               return this.jjStartNfaWithStates_0(5, 110, 74);
            }
      }

      return this.jjStartNfa_0(4, active0, active1);
   }

   private int jjMoveStringLiteralDfa6_0(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_0(4, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_0(5, active0, active1);
         return 6;
      }

      switch (this.curChar) {
         case 97:
            if ((active1 & 16777216L) != 0L) {
               return this.jjStopAtPos(6, 88);
            }
         case 98:
         case 100:
         case 101:
         case 102:
         case 103:
         case 104:
         case 105:
         case 106:
         case 107:
         case 108:
         case 109:
         case 112:
         case 113:
         case 114:
         case 115:
         case 118:
         case 119:
         case 120:
         default:
            break;
         case 99:
            return this.jjMoveStringLiteralDfa7_0(active0, 8192L, active1, 0L);
         case 110:
            return this.jjMoveStringLiteralDfa7_0(active0, 4294967296L, active1, 0L);
         case 111:
            return this.jjMoveStringLiteralDfa7_0(active0, 0L, active1, 4294967296L);
         case 116:
            if ((active1 & 35184372088832L) != 0L) {
               return this.jjStartNfaWithStates_0(6, 109, 74);
            }
            break;
         case 117:
            return this.jjMoveStringLiteralDfa7_0(active0, 0L, active1, 2147483648L);
         case 121:
            if ((active0 & 4096L) != 0L) {
               return this.jjStartNfaWithStates_0(6, 12, 74);
            }
      }

      return this.jjStartNfa_0(5, active0, active1);
   }

   private int jjMoveStringLiteralDfa7_0(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_0(5, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_0(6, active0, active1);
         return 7;
      }

      switch (this.curChar) {
         case 99:
            return this.jjMoveStringLiteralDfa8_0(active0, 4294967296L, active1, 0L);
         case 101:
            if ((active1 & 2147483648L) != 0L) {
               return this.jjStartNfaWithStates_0(7, 95, 74);
            }

            return this.jjMoveStringLiteralDfa8_0(active0, 8192L, active1, 0L);
         case 110:
            if ((active1 & 4294967296L) != 0L) {
               return this.jjStartNfaWithStates_0(7, 96, 74);
            }
         default:
            return this.jjStartNfa_0(6, active0, active1);
      }
   }

   private int jjMoveStringLiteralDfa8_0(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_0(6, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_0(7, active0, 0L);
         return 8;
      }

      switch (this.curChar) {
         case 101:
            return this.jjMoveStringLiteralDfa9_0(active0, 4294967296L);
         case 111:
            return this.jjMoveStringLiteralDfa9_0(active0, 8192L);
         default:
            return this.jjStartNfa_0(7, active0, 0L);
      }
   }

   private int jjMoveStringLiteralDfa9_0(long old0, long active0) {
      if ((active0 = active0 & old0) == 0L) {
         return this.jjStartNfa_0(7, old0, 0L);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_0(8, active0, 0L);
         return 9;
      }

      switch (this.curChar) {
         case 102:
            if ((active0 & 8192L) != 0L) {
               return this.jjStartNfaWithStates_0(9, 13, 74);
            }
         default:
            return this.jjStartNfa_0(8, active0, 0L);
         case 111:
            return this.jjMoveStringLiteralDfa10_0(active0, 4294967296L);
      }
   }

   private int jjMoveStringLiteralDfa10_0(long old0, long active0) {
      if ((active0 = active0 & old0) == 0L) {
         return this.jjStartNfa_0(8, old0, 0L);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_0(9, active0, 0L);
         return 10;
      }

      switch (this.curChar) {
         case 102:
            if ((active0 & 4294967296L) != 0L) {
               return this.jjStopAtPos(10, 32);
            }
         default:
            return this.jjStartNfa_0(9, active0, 0L);
      }
   }

   private int jjStartNfaWithStates_0(int pos, int kind, int state) {
      this.jjmatchedKind = kind;
      this.jjmatchedPos = pos;

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         return pos + 1;
      }

      return this.jjMoveNfa_0(state, pos + 1);
   }

   private int jjMoveNfa_0(int startState, int curPos) {
      int startsAt = 0;
      this.jjnewStateCnt = 74;
      int i = 1;
      this.jjstateSet[0] = startState;
      int kind = Integer.MAX_VALUE;

      while (true) {
         if (++this.jjround == Integer.MAX_VALUE) {
            this.ReInitRounds();
         }

         if (this.curChar < 64) {
            long l = 1L << this.curChar;

            do {
               i--;
               switch (this.jjstateSet[i]) {
                  case 0:
                     if ((287948901175001088L & l) != 0L) {
                        this.jjCheckNAddStates(0, 5);
                     } else if (this.curChar == 47) {
                        this.jjAddStates(6, 7);
                     } else if (this.curChar == 35) {
                        this.jjAddStates(8, 9);
                     } else if (this.curChar == 39) {
                        this.jjCheckNAddStates(10, 12);
                     } else if (this.curChar == 34) {
                        this.jjCheckNAddStates(13, 15);
                     } else if (this.curChar == 46) {
                        this.jjCheckNAdd(12);
                     } else if (this.curChar == 36) {
                        if (kind > 114) {
                           kind = 114;
                        }

                        this.jjCheckNAddTwoStates(3, 4);
                     }

                     if ((287667426198290432L & l) != 0L) {
                        if (kind > 119) {
                           kind = 119;
                        }

                        this.jjCheckNAddTwoStates(9, 10);
                     } else if (this.curChar == 48) {
                        if (kind > 119) {
                           kind = 119;
                        }

                        this.jjCheckNAddStates(16, 18);
                     } else if (this.curChar == 35) {
                        this.jjCheckNAdd(7);
                     }
                     break;
                  case 1:
                     if ((287948969894477824L & l) != 0L) {
                        if (kind > 112) {
                           kind = 112;
                        }

                        this.jjstateSet[this.jjnewStateCnt++] = 1;
                     }
                     break;
                  case 2:
                     if (this.curChar == 36) {
                        if (kind > 114) {
                           kind = 114;
                        }

                        this.jjCheckNAddTwoStates(3, 4);
                     }
                     break;
                  case 3:
                  case 74:
                     if ((287948969894477824L & l) != 0L) {
                        if (kind > 114) {
                           kind = 114;
                        }

                        this.jjCheckNAddTwoStates(3, 4);
                     }
                  case 4:
                  case 10:
                  case 13:
                  case 16:
                  case 19:
                  case 24:
                  case 27:
                  case 29:
                  case 31:
                  case 32:
                  case 35:
                  case 41:
                  case 46:
                  case 50:
                  case 59:
                  case 60:
                  case 61:
                  default:
                     break;
                  case 5:
                     if ((571230650368L & l) != 0L) {
                        if (kind > 114) {
                           kind = 114;
                        }

                        this.jjCheckNAddTwoStates(3, 4);
                     }
                     break;
                  case 6:
                     if (this.curChar == 35) {
                        this.jjCheckNAdd(7);
                     }
                     break;
                  case 7:
                     if ((287948901175001088L & l) != 0L) {
                        if (kind > 118) {
                           kind = 118;
                        }

                        this.jjCheckNAdd(7);
                     }
                     break;
                  case 8:
                     if ((287667426198290432L & l) != 0L) {
                        if (kind > 119) {
                           kind = 119;
                        }

                        this.jjCheckNAddTwoStates(9, 10);
                     }
                     break;
                  case 9:
                     if ((287948901175001088L & l) != 0L) {
                        if (kind > 119) {
                           kind = 119;
                        }

                        this.jjCheckNAddTwoStates(9, 10);
                     }
                     break;
                  case 11:
                     if (this.curChar == 46) {
                        this.jjCheckNAdd(12);
                     }
                     break;
                  case 12:
                     if ((287948901175001088L & l) != 0L) {
                        this.jjCheckNAddStates(25, 27);
                     }
                     break;
                  case 14:
                     if ((43980465111040L & l) != 0L) {
                        this.jjCheckNAdd(15);
                     }
                     break;
                  case 15:
                     if ((287948901175001088L & l) != 0L) {
                        if (kind > 124) {
                           kind = 124;
                        }

                        this.jjCheckNAddTwoStates(15, 16);
                     }
                     break;
                  case 17:
                     if (this.curChar == 34) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 18:
                     if ((-17179878401L & l) != 0L) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 20:
                     if ((-9217L & l) != 0L) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 21:
                     if (this.curChar == 34 && kind > 128) {
                        kind = 128;
                     }
                     break;
                  case 22:
                     if (this.curChar == 39) {
                        this.jjCheckNAddStates(10, 12);
                     }
                     break;
                  case 23:
                     if ((-549755823105L & l) != 0L) {
                        this.jjCheckNAddStates(10, 12);
                     }
                     break;
                  case 25:
                     if ((-9217L & l) != 0L) {
                        this.jjCheckNAddStates(10, 12);
                     }
                     break;
                  case 26:
                     if (this.curChar == 39 && kind > 128) {
                        kind = 128;
                     }
                     break;
                  case 28:
                     this.jjCheckNAddStates(28, 30);
                     break;
                  case 30:
                     if ((-2L & l) != 0L) {
                        this.jjCheckNAddStates(28, 30);
                     }
                     break;
                  case 33:
                     if (this.curChar == 47) {
                        this.jjCheckNAddStates(31, 33);
                     }
                     break;
                  case 34:
                     if ((-140737488369409L & l) != 0L) {
                        this.jjCheckNAddStates(31, 33);
                     }
                     break;
                  case 36:
                     if (this.curChar == 47 && kind > 130) {
                        kind = 130;
                     }
                     break;
                  case 37:
                     if ((287948901175001088L & l) != 0L) {
                        this.jjCheckNAddStates(0, 5);
                     }
                     break;
                  case 38:
                     if ((287948901175001088L & l) != 0L) {
                        this.jjCheckNAddTwoStates(38, 39);
                     }
                     break;
                  case 39:
                     if (this.curChar == 46) {
                        this.jjCheckNAdd(40);
                     }
                     break;
                  case 40:
                     if ((287948901175001088L & l) != 0L) {
                        if (kind > 124) {
                           kind = 124;
                        }

                        this.jjCheckNAddStates(34, 36);
                     }
                     break;
                  case 42:
                     if ((43980465111040L & l) != 0L) {
                        this.jjCheckNAdd(43);
                     }
                     break;
                  case 43:
                     if ((287948901175001088L & l) != 0L) {
                        if (kind > 124) {
                           kind = 124;
                        }

                        this.jjCheckNAddTwoStates(43, 16);
                     }
                     break;
                  case 44:
                     if ((287948901175001088L & l) != 0L) {
                        this.jjCheckNAddStates(37, 40);
                     }
                     break;
                  case 45:
                     if (this.curChar == 46) {
                        this.jjCheckNAddTwoStates(46, 16);
                     }
                     break;
                  case 47:
                     if ((43980465111040L & l) != 0L) {
                        this.jjCheckNAdd(48);
                     }
                     break;
                  case 48:
                     if ((287948901175001088L & l) != 0L) {
                        if (kind > 124) {
                           kind = 124;
                        }

                        this.jjCheckNAddTwoStates(48, 16);
                     }
                     break;
                  case 49:
                     if (this.curChar == 48) {
                        if (kind > 119) {
                           kind = 119;
                        }

                        this.jjCheckNAddStates(16, 18);
                     }
                     break;
                  case 51:
                     if ((287948901175001088L & l) != 0L) {
                        if (kind > 119) {
                           kind = 119;
                        }

                        this.jjCheckNAddTwoStates(51, 10);
                     }
                     break;
                  case 52:
                     if ((71776119061217280L & l) != 0L) {
                        if (kind > 119) {
                           kind = 119;
                        }

                        this.jjCheckNAddTwoStates(52, 10);
                     }
                     break;
                  case 53:
                     if (this.curChar == 35) {
                        this.jjAddStates(8, 9);
                     }
                     break;
                  case 54:
                     if ((287948901175001088L & l) != 0L) {
                        if (kind > 118) {
                           kind = 118;
                        }

                        this.jjCheckNAdd(7);
                     } else if (this.curChar == 35) {
                        if (kind > 6) {
                           kind = 6;
                        }

                        this.jjCheckNAddStates(22, 24);
                     }
                     break;
                  case 55:
                     if ((-9217L & l) != 0L) {
                        if (kind > 6) {
                           kind = 6;
                        }

                        this.jjCheckNAddStates(22, 24);
                     }
                     break;
                  case 56:
                     if ((9216L & l) != 0L && kind > 6) {
                        kind = 6;
                     }
                     break;
                  case 57:
                     if (this.curChar == 10 && kind > 6) {
                        kind = 6;
                     }
                     break;
                  case 58:
                     if (this.curChar == 13) {
                        this.jjstateSet[this.jjnewStateCnt++] = 57;
                     }
                     break;
                  case 62:
                     if (this.curChar == 47) {
                        this.jjAddStates(6, 7);
                     }
                     break;
                  case 63:
                     if (this.curChar == 47) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjCheckNAddStates(19, 21);
                     } else if (this.curChar == 42) {
                        this.jjCheckNAddTwoStates(64, 65);
                     }
                     break;
                  case 64:
                     if ((-4398046511105L & l) != 0L) {
                        this.jjCheckNAddTwoStates(64, 65);
                     }
                     break;
                  case 65:
                     if (this.curChar == 42) {
                        this.jjCheckNAddStates(41, 43);
                     }
                     break;
                  case 66:
                     if ((-145135534866433L & l) != 0L) {
                        this.jjCheckNAddTwoStates(67, 65);
                     }
                     break;
                  case 67:
                     if ((-4398046511105L & l) != 0L) {
                        this.jjCheckNAddTwoStates(67, 65);
                     }
                     break;
                  case 68:
                     if (this.curChar == 47 && kind > 7) {
                        kind = 7;
                     }
                     break;
                  case 69:
                     if (this.curChar == 47) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjCheckNAddStates(19, 21);
                     }
                     break;
                  case 70:
                     if ((-9217L & l) != 0L) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjCheckNAddStates(19, 21);
                     }
                     break;
                  case 71:
                     if ((9216L & l) != 0L && kind > 8) {
                        kind = 8;
                     }
                     break;
                  case 72:
                     if (this.curChar == 10 && kind > 8) {
                        kind = 8;
                     }
                     break;
                  case 73:
                     if (this.curChar == 13) {
                        this.jjstateSet[this.jjnewStateCnt++] = 72;
                     }
               }
            } while (i != startsAt);
         } else if (this.curChar < 128) {
            long l = 1L << (this.curChar & 63);

            do {
               i--;
               switch (this.jjstateSet[i]) {
                  case 0:
                     if ((576460745995190271L & l) != 0L) {
                        if (kind > 114) {
                           kind = 114;
                        }

                        this.jjCheckNAddTwoStates(3, 4);
                     } else if (this.curChar == 126) {
                        this.jjCheckNAdd(33);
                     } else if (this.curChar == 96) {
                        this.jjCheckNAddStates(28, 30);
                     }

                     if (this.curChar == 64) {
                        this.jjCheckNAdd(1);
                     }
                     break;
                  case 1:
                     if ((576460745995190270L & l) != 0L) {
                        if (kind > 112) {
                           kind = 112;
                        }

                        this.jjCheckNAdd(1);
                     }
                     break;
                  case 2:
                     if ((576460745995190271L & l) != 0L) {
                        if (kind > 114) {
                           kind = 114;
                        }

                        this.jjCheckNAddTwoStates(3, 4);
                     }
                     break;
                  case 3:
                     if ((576460745995190271L & l) != 0L) {
                        if (kind > 114) {
                           kind = 114;
                        }

                        this.jjCheckNAddTwoStates(3, 4);
                     }
                     break;
                  case 4:
                     if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 5;
                     }
                     break;
                  case 5:
                     if (this.curChar == 92) {
                        if (kind > 114) {
                           kind = 114;
                        }

                        this.jjCheckNAddTwoStates(3, 4);
                     }
                  case 6:
                  case 7:
                  case 8:
                  case 9:
                  case 11:
                  case 12:
                  case 14:
                  case 15:
                  case 17:
                  case 21:
                  case 22:
                  case 26:
                  case 33:
                  case 36:
                  case 37:
                  case 38:
                  case 39:
                  case 40:
                  case 42:
                  case 43:
                  case 44:
                  case 45:
                  case 47:
                  case 48:
                  case 49:
                  case 52:
                  case 53:
                  case 56:
                  case 57:
                  case 58:
                  case 61:
                  case 62:
                  case 63:
                  case 65:
                  case 68:
                  case 69:
                  case 71:
                  case 72:
                  case 73:
                  default:
                     break;
                  case 10:
                     if ((18691697676544L & l) != 0L && kind > 119) {
                        kind = 119;
                     }
                     break;
                  case 13:
                     if ((137438953504L & l) != 0L) {
                        this.jjAddStates(44, 45);
                     }
                     break;
                  case 16:
                     if ((360777252948L & l) != 0L && kind > 124) {
                        kind = 124;
                     }
                     break;
                  case 18:
                     if ((-268435457L & l) != 0L) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 19:
                     if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 20;
                     }
                     break;
                  case 20:
                     this.jjCheckNAddStates(13, 15);
                     break;
                  case 23:
                     if ((-268435457L & l) != 0L) {
                        this.jjCheckNAddStates(10, 12);
                     }
                     break;
                  case 24:
                     if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 25;
                     }
                     break;
                  case 25:
                     this.jjCheckNAddStates(10, 12);
                     break;
                  case 27:
                     if (this.curChar == 96) {
                        this.jjCheckNAddStates(28, 30);
                     }
                     break;
                  case 28:
                     if ((-4563402753L & l) != 0L) {
                        this.jjCheckNAddStates(28, 30);
                     }
                     break;
                  case 29:
                     if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 30;
                     }
                     break;
                  case 30:
                     this.jjCheckNAddStates(28, 30);
                     break;
                  case 31:
                     if (this.curChar == 96 && kind > 129) {
                        kind = 129;
                     }
                     break;
                  case 32:
                     if (this.curChar == 126) {
                        this.jjCheckNAdd(33);
                     }
                     break;
                  case 34:
                     this.jjAddStates(31, 33);
                     break;
                  case 35:
                     if (this.curChar == 92) {
                        this.jjCheckNAdd(33);
                     }
                     break;
                  case 41:
                     if ((137438953504L & l) != 0L) {
                        this.jjAddStates(46, 47);
                     }
                     break;
                  case 46:
                     if ((137438953504L & l) != 0L) {
                        this.jjAddStates(48, 49);
                     }
                     break;
                  case 50:
                     if ((72057594054705152L & l) != 0L) {
                        this.jjCheckNAdd(51);
                     }
                     break;
                  case 51:
                     if ((541165879422L & l) != 0L) {
                        if (kind > 119) {
                           kind = 119;
                        }

                        this.jjCheckNAddTwoStates(51, 10);
                     }
                     break;
                  case 54:
                     if (this.curChar == 78) {
                        this.jjstateSet[this.jjnewStateCnt++] = 60;
                     }
                     break;
                  case 55:
                     if (kind > 6) {
                        kind = 6;
                     }

                     this.jjAddStates(22, 24);
                     break;
                  case 59:
                     if (this.curChar == 78 && kind > 124) {
                        kind = 124;
                     }
                     break;
                  case 60:
                     if (this.curChar == 97) {
                        this.jjstateSet[this.jjnewStateCnt++] = 59;
                     }
                     break;
                  case 64:
                     this.jjCheckNAddTwoStates(64, 65);
                     break;
                  case 66:
                  case 67:
                     this.jjCheckNAddTwoStates(67, 65);
                     break;
                  case 70:
                     if (kind > 8) {
                        kind = 8;
                     }

                     this.jjAddStates(19, 21);
                     break;
                  case 74:
                     if ((576460745995190271L & l) != 0L) {
                        if (kind > 114) {
                           kind = 114;
                        }

                        this.jjCheckNAddTwoStates(3, 4);
                     } else if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 5;
                     }
               }
            } while (i != startsAt);
         } else {
            int hiByte = this.curChar >> 8;
            int i1 = hiByte >> 6;
            long l1 = 1L << (hiByte & 63);
            int i2 = (this.curChar & 0xFF) >> 6;
            long l2 = 1L << (this.curChar & 63);

            do {
               i--;
               switch (this.jjstateSet[i]) {
                  case 18:
                  case 20:
                     if (jjCanMove_0(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 23:
                  case 25:
                     if (jjCanMove_0(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(10, 12);
                     }
                     break;
                  case 28:
                     if (jjCanMove_1(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(28, 30);
                     }
                     break;
                  case 30:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(28, 30);
                     }
                     break;
                  case 34:
                     if (jjCanMove_0(hiByte, i1, i2, l1, l2)) {
                        this.jjAddStates(31, 33);
                     }
                     break;
                  case 55:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        if (kind > 6) {
                           kind = 6;
                        }

                        this.jjAddStates(22, 24);
                     }
                     break;
                  case 64:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddTwoStates(64, 65);
                     }
                     break;
                  case 66:
                  case 67:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddTwoStates(67, 65);
                     }
                     break;
                  case 70:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjAddStates(19, 21);
                     }
                     break;
                  default:
                     if (i1 != 0 && l1 != 0L && i2 != 0 && l2 == 0L) {
                     }
               }
            } while (i != startsAt);
         }

         if (kind != Integer.MAX_VALUE) {
            this.jjmatchedKind = kind;
            this.jjmatchedPos = curPos;
            kind = Integer.MAX_VALUE;
         }

         curPos++;
         i = this.jjnewStateCnt;
         this.jjnewStateCnt = startsAt;
         startsAt = 74 - this.jjnewStateCnt;
         if (i == startsAt) {
            return curPos;
         }

         try {
            this.curChar = this.input_stream.readChar();
         } catch (IOException e) {
            return curPos;
         }
      }
   }

   private final int jjStopStringLiteralDfa_1(int pos, long active0, long active1) {
      switch (pos) {
         case 0:
            if ((active1 & 131072L) != 0L) {
               return 22;
            } else if ((active1 & 16777216L) != 0L) {
               return 0;
            } else {
               if ((active0 & 288230376151711744L) == 0L && (active1 & 256L) == 0L) {
                  return -1;
               }

               return 27;
            }
         default:
            return -1;
      }
   }

   private final int jjStartNfa_1(int pos, long active0, long active1) {
      return this.jjMoveNfa_1(this.jjStopStringLiteralDfa_1(pos, active0, active1), pos + 1);
   }

   private int jjMoveStringLiteralDfa0_1() {
      switch (this.curChar) {
         case 33:
            this.jjmatchedKind = 74;
            return this.jjMoveStringLiteralDfa1_1(391499153932288L, 0L);
         case 34:
         case 36:
         case 39:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         case 57:
         case 64:
         case 65:
         case 66:
         case 67:
         case 68:
         case 69:
         case 70:
         case 71:
         case 72:
         case 73:
         case 74:
         case 75:
         case 76:
         case 77:
         case 78:
         case 79:
         case 80:
         case 81:
         case 82:
         case 83:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 90:
         case 92:
         case 95:
         case 96:
         case 97:
         case 98:
         case 99:
         case 100:
         case 102:
         case 104:
         case 105:
         case 106:
         case 107:
         case 109:
         case 111:
         case 112:
         case 113:
         case 114:
         case 115:
         case 116:
         case 117:
         case 118:
         case 119:
         case 120:
         case 121:
         case 122:
         default:
            return this.jjMoveNfa_1(5, 0);
         case 35:
            return this.jjMoveStringLiteralDfa1_1(0L, 16777216L);
         case 37:
            this.jjmatchedKind = 73;
            return this.jjMoveStringLiteralDfa1_1(576460752303423488L, 0L);
         case 38:
            this.jjmatchedKind = 75;
            return this.jjMoveStringLiteralDfa1_1(1152921505680588800L, 0L);
         case 40:
            return this.jjStopAtPos(0, 14);
         case 41:
            return this.jjStopAtPos(0, 15);
         case 42:
            this.jjmatchedKind = 71;
            return this.jjMoveStringLiteralDfa1_1(144115188075855872L, 0L);
         case 43:
            this.jjmatchedKind = 67;
            return this.jjMoveStringLiteralDfa1_1(36028797018963968L, 16L);
         case 44:
            return this.jjStopAtPos(0, 23);
         case 45:
            this.jjmatchedKind = 69;
            return this.jjMoveStringLiteralDfa1_1(72057594037927936L, 4194368L);
         case 46:
            this.jjmatchedKind = 24;
            return this.jjMoveStringLiteralDfa1_1(67108864L, 262144L);
         case 47:
            this.jjmatchedKind = 72;
            return this.jjMoveStringLiteralDfa1_1(288230376151711744L, 0L);
         case 58:
            return this.jjStopAtPos(0, 22);
         case 59:
            return this.jjStopAtPos(0, 21);
         case 60:
            this.jjmatchedKind = 39;
            return this.jjMoveStringLiteralDfa1_1(-9223370937343148032L, 16384L);
         case 61:
            this.jjmatchedKind = 66;
            return this.jjMoveStringLiteralDfa1_1(169359150415872L, 8388608L);
         case 62:
            this.jjmatchedKind = 37;
            return this.jjMoveStringLiteralDfa1_1(274877906944L, 98307L);
         case 63:
            this.jjmatchedKind = 27;
            return this.jjMoveStringLiteralDfa1_1(839385088L, 0L);
         case 91:
            return this.jjStopAtPos(0, 18);
         case 93:
            return this.jjStopAtPos(0, 20);
         case 94:
            this.jjmatchedKind = 77;
            return this.jjMoveStringLiteralDfa1_1(4611686018427387904L, 0L);
         case 101:
            return this.jjMoveStringLiteralDfa1_1(562949953421312L, 0L);
         case 103:
            return this.jjMoveStringLiteralDfa1_1(6755399441055744L, 0L);
         case 108:
            return this.jjMoveStringLiteralDfa1_1(27021597764222976L, 0L);
         case 110:
            return this.jjMoveStringLiteralDfa1_1(1125899906842624L, 0L);
         case 123:
            return this.jjStopAtPos(0, 16);
         case 124:
            this.jjmatchedKind = 76;
            return this.jjMoveStringLiteralDfa1_1(2305843011361177600L, 0L);
         case 125:
            return this.jjStopAtPos(0, 17);
         case 126:
            return this.jjStartNfaWithStates_1(0, 81, 22);
      }
   }

   private int jjMoveStringLiteralDfa1_1(long active0, long active1) {
      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_1(0, active0, active1);
         return 1;
      }

      switch (this.curChar) {
         case 36:
            if ((active0 & 17592186044416L) != 0L) {
               return this.jjStopAtPos(1, 44);
            }

            if ((active0 & 70368744177664L) != 0L) {
               return this.jjStopAtPos(1, 46);
            }
            break;
         case 38:
            if ((active0 & 1073741824L) != 0L) {
               return this.jjStopAtPos(1, 30);
            }
            break;
         case 43:
            if ((active1 & 16L) != 0L) {
               return this.jjStopAtPos(1, 68);
            }
            break;
         case 45:
            if ((active1 & 64L) != 0L) {
               return this.jjStopAtPos(1, 70);
            }
            break;
         case 46:
            if ((active0 & 33554432L) != 0L) {
               return this.jjStopAtPos(1, 25);
            }

            if ((active1 & 262144L) != 0L) {
               this.jjmatchedKind = 82;
               this.jjmatchedPos = 1;
            }

            return this.jjMoveStringLiteralDfa2_1(active0, 67108864L, active1, 0L);
         case 58:
            if ((active0 & 268435456L) != 0L) {
               return this.jjStopAtPos(1, 28);
            }
            break;
         case 60:
            if ((active1 & 16384L) != 0L) {
               this.jjmatchedKind = 78;
               this.jjmatchedPos = 1;
            }

            return this.jjMoveStringLiteralDfa2_1(active0, Long.MIN_VALUE, active1, 0L);
         case 61:
            if ((active0 & 34359738368L) != 0L) {
               this.jjmatchedKind = 35;
               this.jjmatchedPos = 1;
            } else if ((active0 & 68719476736L) != 0L) {
               this.jjmatchedKind = 36;
               this.jjmatchedPos = 1;
            } else {
               if ((active0 & 274877906944L) != 0L) {
                  return this.jjStopAtPos(1, 38);
               }

               if ((active0 & 1099511627776L) != 0L) {
                  return this.jjStopAtPos(1, 40);
               }

               if ((active0 & 36028797018963968L) != 0L) {
                  return this.jjStopAtPos(1, 55);
               }

               if ((active0 & 72057594037927936L) != 0L) {
                  return this.jjStopAtPos(1, 56);
               }

               if ((active0 & 144115188075855872L) != 0L) {
                  return this.jjStopAtPos(1, 57);
               }

               if ((active0 & 288230376151711744L) != 0L) {
                  return this.jjStopAtPos(1, 58);
               }

               if ((active0 & 576460752303423488L) != 0L) {
                  return this.jjStopAtPos(1, 59);
               }

               if ((active0 & 1152921504606846976L) != 0L) {
                  return this.jjStopAtPos(1, 60);
               }

               if ((active0 & 2305843009213693952L) != 0L) {
                  return this.jjStopAtPos(1, 61);
               }

               if ((active0 & 4611686018427387904L) != 0L) {
                  return this.jjStopAtPos(1, 62);
               }
            }

            return this.jjMoveStringLiteralDfa2_1(active0, 422212465065984L, active1, 0L);
         case 62:
            if ((active1 & 65536L) != 0L) {
               this.jjmatchedKind = 80;
               this.jjmatchedPos = 1;
            } else {
               if ((active1 & 4194304L) != 0L) {
                  return this.jjStopAtPos(1, 86);
               }

               if ((active1 & 8388608L) != 0L) {
                  return this.jjStopAtPos(1, 87);
               }
            }

            return this.jjMoveStringLiteralDfa2_1(active0, 0L, active1, 32771L);
         case 63:
            if ((active0 & 536870912L) != 0L) {
               return this.jjStopAtPos(1, 29);
            }
            break;
         case 91:
            if ((active0 & 524288L) != 0L) {
               return this.jjStopAtPos(1, 19);
            }
            break;
         case 94:
            if ((active0 & 8796093022208L) != 0L) {
               return this.jjStopAtPos(1, 43);
            }

            if ((active0 & 35184372088832L) != 0L) {
               return this.jjStopAtPos(1, 45);
            }
            break;
         case 101:
            if ((active0 & 1125899906842624L) != 0L) {
               return this.jjStopAtPos(1, 50);
            }

            if ((active0 & 4503599627370496L) != 0L) {
               return this.jjStopAtPos(1, 52);
            }

            if ((active0 & 18014398509481984L) != 0L) {
               return this.jjStopAtPos(1, 54);
            }
            break;
         case 105:
            return this.jjMoveStringLiteralDfa2_1(active0, 4294967296L, active1, 0L);
         case 112:
            return this.jjMoveStringLiteralDfa2_1(active0, 0L, active1, 16777216L);
         case 113:
            if ((active0 & 562949953421312L) != 0L) {
               return this.jjStopAtPos(1, 49);
            }
            break;
         case 116:
            if ((active0 & 2251799813685248L) != 0L) {
               return this.jjStopAtPos(1, 51);
            }

            if ((active0 & 9007199254740992L) != 0L) {
               return this.jjStopAtPos(1, 53);
            }
            break;
         case 124:
            if ((active0 & 2147483648L) != 0L) {
               return this.jjStopAtPos(1, 31);
            }
            break;
         case 126:
            if ((active0 & 2199023255552L) != 0L) {
               return this.jjStopAtPos(1, 41);
            }

            if ((active0 & 4398046511104L) != 0L) {
               return this.jjStopAtPos(1, 42);
            }
      }

      return this.jjStartNfa_1(0, active0, active1);
   }

   private int jjMoveStringLiteralDfa2_1(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_1(0, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_1(1, active0, active1);
         return 2;
      }

      switch (this.curChar) {
         case 46:
            if ((active0 & 67108864L) != 0L) {
               return this.jjStopAtPos(2, 26);
            }
            break;
         case 61:
            if ((active0 & 140737488355328L) != 0L) {
               return this.jjStopAtPos(2, 47);
            }

            if ((active0 & 281474976710656L) != 0L) {
               return this.jjStopAtPos(2, 48);
            }

            if ((active0 & Long.MIN_VALUE) != 0L) {
               return this.jjStopAtPos(2, 63);
            }

            if ((active1 & 2L) != 0L) {
               return this.jjStopAtPos(2, 65);
            }
            break;
         case 62:
            if ((active1 & 32768L) != 0L) {
               this.jjmatchedKind = 79;
               this.jjmatchedPos = 2;
            }

            return this.jjMoveStringLiteralDfa3_1(active0, 0L, active1, 1L);
         case 110:
            return this.jjMoveStringLiteralDfa3_1(active0, 4294967296L, active1, 0L);
         case 114:
            return this.jjMoveStringLiteralDfa3_1(active0, 0L, active1, 16777216L);
      }

      return this.jjStartNfa_1(1, active0, active1);
   }

   private int jjMoveStringLiteralDfa3_1(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_1(1, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_1(2, active0, active1);
         return 3;
      }

      switch (this.curChar) {
         case 61:
            if ((active1 & 1L) != 0L) {
               return this.jjStopAtPos(3, 64);
            }
         default:
            return this.jjStartNfa_1(2, active0, active1);
         case 97:
            return this.jjMoveStringLiteralDfa4_1(active0, 0L, active1, 16777216L);
         case 115:
            return this.jjMoveStringLiteralDfa4_1(active0, 4294967296L, active1, 0L);
      }
   }

   private int jjMoveStringLiteralDfa4_1(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_1(2, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_1(3, active0, active1);
         return 4;
      }

      switch (this.curChar) {
         case 103:
            return this.jjMoveStringLiteralDfa5_1(active0, 0L, active1, 16777216L);
         case 116:
            return this.jjMoveStringLiteralDfa5_1(active0, 4294967296L, active1, 0L);
         default:
            return this.jjStartNfa_1(3, active0, active1);
      }
   }

   private int jjMoveStringLiteralDfa5_1(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_1(3, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_1(4, active0, active1);
         return 5;
      }

      switch (this.curChar) {
         case 97:
            return this.jjMoveStringLiteralDfa6_1(active0, 4294967296L, active1, 0L);
         case 109:
            return this.jjMoveStringLiteralDfa6_1(active0, 0L, active1, 16777216L);
         default:
            return this.jjStartNfa_1(4, active0, active1);
      }
   }

   private int jjMoveStringLiteralDfa6_1(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_1(4, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_1(5, active0, active1);
         return 6;
      }

      switch (this.curChar) {
         case 97:
            if ((active1 & 16777216L) != 0L) {
               return this.jjStopAtPos(6, 88);
            }
         default:
            return this.jjStartNfa_1(5, active0, active1);
         case 110:
            return this.jjMoveStringLiteralDfa7_1(active0, 4294967296L, active1, 0L);
      }
   }

   private int jjMoveStringLiteralDfa7_1(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_1(5, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_1(6, active0, 0L);
         return 7;
      }

      switch (this.curChar) {
         case 99:
            return this.jjMoveStringLiteralDfa8_1(active0, 4294967296L);
         default:
            return this.jjStartNfa_1(6, active0, 0L);
      }
   }

   private int jjMoveStringLiteralDfa8_1(long old0, long active0) {
      if ((active0 = active0 & old0) == 0L) {
         return this.jjStartNfa_1(6, old0, 0L);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_1(7, active0, 0L);
         return 8;
      }

      switch (this.curChar) {
         case 101:
            return this.jjMoveStringLiteralDfa9_1(active0, 4294967296L);
         default:
            return this.jjStartNfa_1(7, active0, 0L);
      }
   }

   private int jjMoveStringLiteralDfa9_1(long old0, long active0) {
      if ((active0 = active0 & old0) == 0L) {
         return this.jjStartNfa_1(7, old0, 0L);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_1(8, active0, 0L);
         return 9;
      }

      switch (this.curChar) {
         case 111:
            return this.jjMoveStringLiteralDfa10_1(active0, 4294967296L);
         default:
            return this.jjStartNfa_1(8, active0, 0L);
      }
   }

   private int jjMoveStringLiteralDfa10_1(long old0, long active0) {
      if ((active0 = active0 & old0) == 0L) {
         return this.jjStartNfa_1(8, old0, 0L);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_1(9, active0, 0L);
         return 10;
      }

      switch (this.curChar) {
         case 102:
            if ((active0 & 4294967296L) != 0L) {
               return this.jjStopAtPos(10, 32);
            }
         default:
            return this.jjStartNfa_1(9, active0, 0L);
      }
   }

   private int jjStartNfaWithStates_1(int pos, int kind, int state) {
      this.jjmatchedKind = kind;
      this.jjmatchedPos = pos;

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         return pos + 1;
      }

      return this.jjMoveNfa_1(state, pos + 1);
   }

   private int jjMoveNfa_1(int startState, int curPos) {
      int startsAt = 0;
      this.jjnewStateCnt = 38;
      int i = 1;
      this.jjstateSet[0] = startState;
      int kind = Integer.MAX_VALUE;

      while (true) {
         if (++this.jjround == Integer.MAX_VALUE) {
            this.ReInitRounds();
         }

         if (this.curChar < 64) {
            long l = 1L << this.curChar;

            do {
               i--;
               switch (this.jjstateSet[i]) {
                  case 0:
                     if (this.curChar == 35) {
                        if (kind > 6) {
                           kind = 6;
                        }

                        this.jjCheckNAddStates(61, 63);
                     }
                     break;
                  case 1:
                     if ((-9217L & l) != 0L) {
                        if (kind > 6) {
                           kind = 6;
                        }

                        this.jjCheckNAddStates(61, 63);
                     }
                     break;
                  case 2:
                     if ((9216L & l) != 0L && kind > 6) {
                        kind = 6;
                     }
                     break;
                  case 3:
                     if (this.curChar == 10 && kind > 6) {
                        kind = 6;
                     }
                     break;
                  case 4:
                     if (this.curChar == 13) {
                        this.jjstateSet[this.jjnewStateCnt++] = 3;
                     }
                     break;
                  case 5:
                     if (this.curChar == 47) {
                        this.jjAddStates(53, 54);
                     } else if (this.curChar == 39) {
                        this.jjCheckNAddStates(55, 57);
                     } else if (this.curChar == 34) {
                        this.jjCheckNAddStates(58, 60);
                     } else if (this.curChar == 35) {
                        this.jjstateSet[this.jjnewStateCnt++] = 0;
                     }
                     break;
                  case 6:
                     if (this.curChar == 34) {
                        this.jjCheckNAddStates(58, 60);
                     }
                     break;
                  case 7:
                     if ((-17179878401L & l) != 0L) {
                        this.jjCheckNAddStates(58, 60);
                     }
                  case 8:
                  case 13:
                  case 16:
                  case 18:
                  case 20:
                  case 21:
                  case 24:
                  default:
                     break;
                  case 9:
                     if ((-9217L & l) != 0L) {
                        this.jjCheckNAddStates(58, 60);
                     }
                     break;
                  case 10:
                     if (this.curChar == 34 && kind > 128) {
                        kind = 128;
                     }
                     break;
                  case 11:
                     if (this.curChar == 39) {
                        this.jjCheckNAddStates(55, 57);
                     }
                     break;
                  case 12:
                     if ((-549755823105L & l) != 0L) {
                        this.jjCheckNAddStates(55, 57);
                     }
                     break;
                  case 14:
                     if ((-9217L & l) != 0L) {
                        this.jjCheckNAddStates(55, 57);
                     }
                     break;
                  case 15:
                     if (this.curChar == 39 && kind > 128) {
                        kind = 128;
                     }
                     break;
                  case 17:
                     this.jjCheckNAddStates(64, 66);
                     break;
                  case 19:
                     if ((-2L & l) != 0L) {
                        this.jjCheckNAddStates(64, 66);
                     }
                     break;
                  case 22:
                     if (this.curChar == 47) {
                        this.jjCheckNAddStates(67, 69);
                     }
                     break;
                  case 23:
                     if ((-140737488369409L & l) != 0L) {
                        this.jjCheckNAddStates(67, 69);
                     }
                     break;
                  case 25:
                     if (this.curChar == 47 && kind > 130) {
                        kind = 130;
                     }
                     break;
                  case 26:
                     if (this.curChar == 47) {
                        this.jjAddStates(53, 54);
                     }
                     break;
                  case 27:
                     if (this.curChar == 47) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjCheckNAddStates(50, 52);
                     } else if (this.curChar == 42) {
                        this.jjCheckNAddTwoStates(28, 29);
                     }
                     break;
                  case 28:
                     if ((-4398046511105L & l) != 0L) {
                        this.jjCheckNAddTwoStates(28, 29);
                     }
                     break;
                  case 29:
                     if (this.curChar == 42) {
                        this.jjCheckNAddStates(70, 72);
                     }
                     break;
                  case 30:
                     if ((-145135534866433L & l) != 0L) {
                        this.jjCheckNAddTwoStates(31, 29);
                     }
                     break;
                  case 31:
                     if ((-4398046511105L & l) != 0L) {
                        this.jjCheckNAddTwoStates(31, 29);
                     }
                     break;
                  case 32:
                     if (this.curChar == 47 && kind > 7) {
                        kind = 7;
                     }
                     break;
                  case 33:
                     if (this.curChar == 47) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjCheckNAddStates(50, 52);
                     }
                     break;
                  case 34:
                     if ((-9217L & l) != 0L) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjCheckNAddStates(50, 52);
                     }
                     break;
                  case 35:
                     if ((9216L & l) != 0L && kind > 8) {
                        kind = 8;
                     }
                     break;
                  case 36:
                     if (this.curChar == 10 && kind > 8) {
                        kind = 8;
                     }
                     break;
                  case 37:
                     if (this.curChar == 13) {
                        this.jjstateSet[this.jjnewStateCnt++] = 36;
                     }
               }
            } while (i != startsAt);
         } else if (this.curChar < 128) {
            long l = 1L << (this.curChar & 63);

            do {
               i--;
               switch (this.jjstateSet[i]) {
                  case 1:
                     if (kind > 6) {
                        kind = 6;
                     }

                     this.jjAddStates(61, 63);
                  case 2:
                  case 3:
                  case 4:
                  case 6:
                  case 10:
                  case 11:
                  case 15:
                  case 22:
                  case 25:
                  case 26:
                  case 27:
                  case 29:
                  case 32:
                  case 33:
                  default:
                     break;
                  case 5:
                     if (this.curChar == 126) {
                        this.jjCheckNAdd(22);
                     } else if (this.curChar == 96) {
                        this.jjCheckNAddStates(64, 66);
                     }
                     break;
                  case 7:
                     if ((-268435457L & l) != 0L) {
                        this.jjCheckNAddStates(58, 60);
                     }
                     break;
                  case 8:
                     if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 9;
                     }
                     break;
                  case 9:
                     this.jjCheckNAddStates(58, 60);
                     break;
                  case 12:
                     if ((-268435457L & l) != 0L) {
                        this.jjCheckNAddStates(55, 57);
                     }
                     break;
                  case 13:
                     if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 14;
                     }
                     break;
                  case 14:
                     this.jjCheckNAddStates(55, 57);
                     break;
                  case 16:
                     if (this.curChar == 96) {
                        this.jjCheckNAddStates(64, 66);
                     }
                     break;
                  case 17:
                     if ((-4563402753L & l) != 0L) {
                        this.jjCheckNAddStates(64, 66);
                     }
                     break;
                  case 18:
                     if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 19;
                     }
                     break;
                  case 19:
                     this.jjCheckNAddStates(64, 66);
                     break;
                  case 20:
                     if (this.curChar == 96 && kind > 129) {
                        kind = 129;
                     }
                     break;
                  case 21:
                     if (this.curChar == 126) {
                        this.jjCheckNAdd(22);
                     }
                     break;
                  case 23:
                     this.jjAddStates(67, 69);
                     break;
                  case 24:
                     if (this.curChar == 92) {
                        this.jjCheckNAdd(22);
                     }
                     break;
                  case 28:
                     this.jjCheckNAddTwoStates(28, 29);
                     break;
                  case 30:
                  case 31:
                     this.jjCheckNAddTwoStates(31, 29);
                     break;
                  case 34:
                     if (kind > 8) {
                        kind = 8;
                     }

                     this.jjAddStates(50, 52);
               }
            } while (i != startsAt);
         } else {
            int hiByte = this.curChar >> 8;
            int i1 = hiByte >> 6;
            long l1 = 1L << (hiByte & 63);
            int i2 = (this.curChar & 0xFF) >> 6;
            long l2 = 1L << (this.curChar & 63);

            do {
               i--;
               switch (this.jjstateSet[i]) {
                  case 1:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        if (kind > 6) {
                           kind = 6;
                        }

                        this.jjAddStates(61, 63);
                     }
                     break;
                  case 2:
                  case 3:
                  case 4:
                  case 5:
                  case 6:
                  case 8:
                  case 10:
                  case 11:
                  case 13:
                  case 15:
                  case 16:
                  case 18:
                  case 20:
                  case 21:
                  case 22:
                  case 24:
                  case 25:
                  case 26:
                  case 27:
                  case 29:
                  case 32:
                  case 33:
                  default:
                     if (i1 != 0 && l1 != 0L && i2 != 0 && l2 == 0L) {
                     }
                     break;
                  case 7:
                  case 9:
                     if (jjCanMove_0(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(58, 60);
                     }
                     break;
                  case 12:
                  case 14:
                     if (jjCanMove_0(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(55, 57);
                     }
                     break;
                  case 17:
                     if (jjCanMove_1(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(64, 66);
                     }
                     break;
                  case 19:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(64, 66);
                     }
                     break;
                  case 23:
                     if (jjCanMove_0(hiByte, i1, i2, l1, l2)) {
                        this.jjAddStates(67, 69);
                     }
                     break;
                  case 28:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddTwoStates(28, 29);
                     }
                     break;
                  case 30:
                  case 31:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddTwoStates(31, 29);
                     }
                     break;
                  case 34:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjAddStates(50, 52);
                     }
               }
            } while (i != startsAt);
         }

         if (kind != Integer.MAX_VALUE) {
            this.jjmatchedKind = kind;
            this.jjmatchedPos = curPos;
            kind = Integer.MAX_VALUE;
         }

         curPos++;
         i = this.jjnewStateCnt;
         this.jjnewStateCnt = startsAt;
         startsAt = 38 - this.jjnewStateCnt;
         if (i == startsAt) {
            return curPos;
         }

         try {
            this.curChar = this.input_stream.readChar();
         } catch (IOException e) {
            return curPos;
         }
      }
   }

   private final int jjStopStringLiteralDfa_2(int pos, long active0, long active1) {
      switch (pos) {
         case 0:
            if ((active1 & 131072L) != 0L) {
               return 23;
            } else {
               if ((active0 & 288230376151711744L) == 0L && (active1 & 256L) == 0L) {
                  if ((active1 & 16777216L) != 0L) {
                     return 0;
                  }

                  return -1;
               }

               return 28;
            }
         default:
            return -1;
      }
   }

   private final int jjStartNfa_2(int pos, long active0, long active1) {
      return this.jjMoveNfa_2(this.jjStopStringLiteralDfa_2(pos, active0, active1), pos + 1);
   }

   private int jjMoveStringLiteralDfa0_2() {
      switch (this.curChar) {
         case 33:
            this.jjmatchedKind = 74;
            return this.jjMoveStringLiteralDfa1_2(391499153932288L, 0L);
         case 34:
         case 36:
         case 39:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         case 57:
         case 64:
         case 65:
         case 66:
         case 67:
         case 68:
         case 69:
         case 70:
         case 71:
         case 72:
         case 73:
         case 74:
         case 75:
         case 76:
         case 77:
         case 78:
         case 79:
         case 80:
         case 81:
         case 82:
         case 83:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 90:
         case 92:
         case 95:
         case 96:
         case 97:
         case 98:
         case 99:
         case 100:
         case 101:
         case 102:
         case 103:
         case 104:
         case 105:
         case 106:
         case 107:
         case 108:
         case 109:
         case 110:
         case 111:
         case 112:
         case 113:
         case 114:
         case 115:
         case 116:
         case 117:
         case 118:
         case 119:
         case 120:
         case 121:
         case 122:
         default:
            return this.jjMoveNfa_2(5, 0);
         case 35:
            return this.jjMoveStringLiteralDfa1_2(0L, 16777216L);
         case 37:
            this.jjmatchedKind = 73;
            return this.jjMoveStringLiteralDfa1_2(576460752303423488L, 0L);
         case 38:
            this.jjmatchedKind = 75;
            return this.jjMoveStringLiteralDfa1_2(1152921505680588800L, 0L);
         case 40:
            return this.jjStopAtPos(0, 14);
         case 41:
            return this.jjStopAtPos(0, 15);
         case 42:
            this.jjmatchedKind = 71;
            return this.jjMoveStringLiteralDfa1_2(144115188075855872L, 0L);
         case 43:
            this.jjmatchedKind = 67;
            return this.jjMoveStringLiteralDfa1_2(36028797018963968L, 16L);
         case 44:
            return this.jjStopAtPos(0, 23);
         case 45:
            this.jjmatchedKind = 69;
            return this.jjMoveStringLiteralDfa1_2(72057594037927936L, 4194368L);
         case 46:
            this.jjmatchedKind = 24;
            return this.jjMoveStringLiteralDfa1_2(67108864L, 262144L);
         case 47:
            this.jjmatchedKind = 72;
            return this.jjMoveStringLiteralDfa1_2(288230376151711744L, 0L);
         case 58:
            return this.jjStopAtPos(0, 22);
         case 59:
            return this.jjStopAtPos(0, 21);
         case 60:
            this.jjmatchedKind = 39;
            return this.jjMoveStringLiteralDfa1_2(-9223370937343148032L, 16384L);
         case 61:
            this.jjmatchedKind = 66;
            return this.jjMoveStringLiteralDfa1_2(169359150415872L, 8388608L);
         case 62:
            this.jjmatchedKind = 37;
            return this.jjMoveStringLiteralDfa1_2(274877906944L, 98307L);
         case 63:
            this.jjmatchedKind = 27;
            return this.jjMoveStringLiteralDfa1_2(839385088L, 0L);
         case 91:
            return this.jjStopAtPos(0, 18);
         case 93:
            return this.jjStopAtPos(0, 20);
         case 94:
            this.jjmatchedKind = 77;
            return this.jjMoveStringLiteralDfa1_2(4611686018427387904L, 0L);
         case 123:
            return this.jjStopAtPos(0, 16);
         case 124:
            this.jjmatchedKind = 76;
            return this.jjMoveStringLiteralDfa1_2(2305843011361177600L, 0L);
         case 125:
            return this.jjStopAtPos(0, 17);
         case 126:
            return this.jjStartNfaWithStates_2(0, 81, 23);
      }
   }

   private int jjMoveStringLiteralDfa1_2(long active0, long active1) {
      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_2(0, active0, active1);
         return 1;
      }

      switch (this.curChar) {
         case 36:
            if ((active0 & 17592186044416L) != 0L) {
               return this.jjStopAtPos(1, 44);
            }

            if ((active0 & 70368744177664L) != 0L) {
               return this.jjStopAtPos(1, 46);
            }
            break;
         case 38:
            if ((active0 & 1073741824L) != 0L) {
               return this.jjStopAtPos(1, 30);
            }
            break;
         case 43:
            if ((active1 & 16L) != 0L) {
               return this.jjStopAtPos(1, 68);
            }
            break;
         case 45:
            if ((active1 & 64L) != 0L) {
               return this.jjStopAtPos(1, 70);
            }
            break;
         case 46:
            if ((active0 & 33554432L) != 0L) {
               return this.jjStopAtPos(1, 25);
            }

            if ((active1 & 262144L) != 0L) {
               this.jjmatchedKind = 82;
               this.jjmatchedPos = 1;
            }

            return this.jjMoveStringLiteralDfa2_2(active0, 67108864L, active1, 0L);
         case 58:
            if ((active0 & 268435456L) != 0L) {
               return this.jjStopAtPos(1, 28);
            }
            break;
         case 60:
            if ((active1 & 16384L) != 0L) {
               this.jjmatchedKind = 78;
               this.jjmatchedPos = 1;
            }

            return this.jjMoveStringLiteralDfa2_2(active0, Long.MIN_VALUE, active1, 0L);
         case 61:
            if ((active0 & 34359738368L) != 0L) {
               this.jjmatchedKind = 35;
               this.jjmatchedPos = 1;
            } else if ((active0 & 68719476736L) != 0L) {
               this.jjmatchedKind = 36;
               this.jjmatchedPos = 1;
            } else {
               if ((active0 & 274877906944L) != 0L) {
                  return this.jjStopAtPos(1, 38);
               }

               if ((active0 & 1099511627776L) != 0L) {
                  return this.jjStopAtPos(1, 40);
               }

               if ((active0 & 36028797018963968L) != 0L) {
                  return this.jjStopAtPos(1, 55);
               }

               if ((active0 & 72057594037927936L) != 0L) {
                  return this.jjStopAtPos(1, 56);
               }

               if ((active0 & 144115188075855872L) != 0L) {
                  return this.jjStopAtPos(1, 57);
               }

               if ((active0 & 288230376151711744L) != 0L) {
                  return this.jjStopAtPos(1, 58);
               }

               if ((active0 & 576460752303423488L) != 0L) {
                  return this.jjStopAtPos(1, 59);
               }

               if ((active0 & 1152921504606846976L) != 0L) {
                  return this.jjStopAtPos(1, 60);
               }

               if ((active0 & 2305843009213693952L) != 0L) {
                  return this.jjStopAtPos(1, 61);
               }

               if ((active0 & 4611686018427387904L) != 0L) {
                  return this.jjStopAtPos(1, 62);
               }
            }

            return this.jjMoveStringLiteralDfa2_2(active0, 422212465065984L, active1, 0L);
         case 62:
            if ((active1 & 65536L) != 0L) {
               this.jjmatchedKind = 80;
               this.jjmatchedPos = 1;
            } else {
               if ((active1 & 4194304L) != 0L) {
                  return this.jjStopAtPos(1, 86);
               }

               if ((active1 & 8388608L) != 0L) {
                  return this.jjStopAtPos(1, 87);
               }
            }

            return this.jjMoveStringLiteralDfa2_2(active0, 0L, active1, 32771L);
         case 63:
            if ((active0 & 536870912L) != 0L) {
               return this.jjStopAtPos(1, 29);
            }
            break;
         case 91:
            if ((active0 & 524288L) != 0L) {
               return this.jjStopAtPos(1, 19);
            }
            break;
         case 94:
            if ((active0 & 8796093022208L) != 0L) {
               return this.jjStopAtPos(1, 43);
            }

            if ((active0 & 35184372088832L) != 0L) {
               return this.jjStopAtPos(1, 45);
            }
            break;
         case 105:
            return this.jjMoveStringLiteralDfa2_2(active0, 4294967296L, active1, 0L);
         case 112:
            return this.jjMoveStringLiteralDfa2_2(active0, 0L, active1, 16777216L);
         case 124:
            if ((active0 & 2147483648L) != 0L) {
               return this.jjStopAtPos(1, 31);
            }
            break;
         case 126:
            if ((active0 & 2199023255552L) != 0L) {
               return this.jjStopAtPos(1, 41);
            }

            if ((active0 & 4398046511104L) != 0L) {
               return this.jjStopAtPos(1, 42);
            }
      }

      return this.jjStartNfa_2(0, active0, active1);
   }

   private int jjMoveStringLiteralDfa2_2(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_2(0, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_2(1, active0, active1);
         return 2;
      }

      switch (this.curChar) {
         case 46:
            if ((active0 & 67108864L) != 0L) {
               return this.jjStopAtPos(2, 26);
            }
            break;
         case 61:
            if ((active0 & 140737488355328L) != 0L) {
               return this.jjStopAtPos(2, 47);
            }

            if ((active0 & 281474976710656L) != 0L) {
               return this.jjStopAtPos(2, 48);
            }

            if ((active0 & Long.MIN_VALUE) != 0L) {
               return this.jjStopAtPos(2, 63);
            }

            if ((active1 & 2L) != 0L) {
               return this.jjStopAtPos(2, 65);
            }
            break;
         case 62:
            if ((active1 & 32768L) != 0L) {
               this.jjmatchedKind = 79;
               this.jjmatchedPos = 2;
            }

            return this.jjMoveStringLiteralDfa3_2(active0, 0L, active1, 1L);
         case 110:
            return this.jjMoveStringLiteralDfa3_2(active0, 4294967296L, active1, 0L);
         case 114:
            return this.jjMoveStringLiteralDfa3_2(active0, 0L, active1, 16777216L);
      }

      return this.jjStartNfa_2(1, active0, active1);
   }

   private int jjMoveStringLiteralDfa3_2(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_2(1, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_2(2, active0, active1);
         return 3;
      }

      switch (this.curChar) {
         case 61:
            if ((active1 & 1L) != 0L) {
               return this.jjStopAtPos(3, 64);
            }
         default:
            return this.jjStartNfa_2(2, active0, active1);
         case 97:
            return this.jjMoveStringLiteralDfa4_2(active0, 0L, active1, 16777216L);
         case 115:
            return this.jjMoveStringLiteralDfa4_2(active0, 4294967296L, active1, 0L);
      }
   }

   private int jjMoveStringLiteralDfa4_2(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_2(2, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_2(3, active0, active1);
         return 4;
      }

      switch (this.curChar) {
         case 103:
            return this.jjMoveStringLiteralDfa5_2(active0, 0L, active1, 16777216L);
         case 116:
            return this.jjMoveStringLiteralDfa5_2(active0, 4294967296L, active1, 0L);
         default:
            return this.jjStartNfa_2(3, active0, active1);
      }
   }

   private int jjMoveStringLiteralDfa5_2(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_2(3, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_2(4, active0, active1);
         return 5;
      }

      switch (this.curChar) {
         case 97:
            return this.jjMoveStringLiteralDfa6_2(active0, 4294967296L, active1, 0L);
         case 109:
            return this.jjMoveStringLiteralDfa6_2(active0, 0L, active1, 16777216L);
         default:
            return this.jjStartNfa_2(4, active0, active1);
      }
   }

   private int jjMoveStringLiteralDfa6_2(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_2(4, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_2(5, active0, active1);
         return 6;
      }

      switch (this.curChar) {
         case 97:
            if ((active1 & 16777216L) != 0L) {
               return this.jjStopAtPos(6, 88);
            }
         default:
            return this.jjStartNfa_2(5, active0, active1);
         case 110:
            return this.jjMoveStringLiteralDfa7_2(active0, 4294967296L, active1, 0L);
      }
   }

   private int jjMoveStringLiteralDfa7_2(long old0, long active0, long old1, long active1) {
      if (((active0 = active0 & old0) | (active1 = active1 & old1)) == 0L) {
         return this.jjStartNfa_2(5, old0, old1);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_2(6, active0, 0L);
         return 7;
      }

      switch (this.curChar) {
         case 99:
            return this.jjMoveStringLiteralDfa8_2(active0, 4294967296L);
         default:
            return this.jjStartNfa_2(6, active0, 0L);
      }
   }

   private int jjMoveStringLiteralDfa8_2(long old0, long active0) {
      if ((active0 = active0 & old0) == 0L) {
         return this.jjStartNfa_2(6, old0, 0L);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_2(7, active0, 0L);
         return 8;
      }

      switch (this.curChar) {
         case 101:
            return this.jjMoveStringLiteralDfa9_2(active0, 4294967296L);
         default:
            return this.jjStartNfa_2(7, active0, 0L);
      }
   }

   private int jjMoveStringLiteralDfa9_2(long old0, long active0) {
      if ((active0 = active0 & old0) == 0L) {
         return this.jjStartNfa_2(7, old0, 0L);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_2(8, active0, 0L);
         return 9;
      }

      switch (this.curChar) {
         case 111:
            return this.jjMoveStringLiteralDfa10_2(active0, 4294967296L);
         default:
            return this.jjStartNfa_2(8, active0, 0L);
      }
   }

   private int jjMoveStringLiteralDfa10_2(long old0, long active0) {
      if ((active0 = active0 & old0) == 0L) {
         return this.jjStartNfa_2(8, old0, 0L);
      }

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         this.jjStopStringLiteralDfa_2(9, active0, 0L);
         return 10;
      }

      switch (this.curChar) {
         case 102:
            if ((active0 & 4294967296L) != 0L) {
               return this.jjStopAtPos(10, 32);
            }
         default:
            return this.jjStartNfa_2(9, active0, 0L);
      }
   }

   private int jjStartNfaWithStates_2(int pos, int kind, int state) {
      this.jjmatchedKind = kind;
      this.jjmatchedPos = pos;

      try {
         this.curChar = this.input_stream.readChar();
      } catch (IOException e) {
         return pos + 1;
      }

      return this.jjMoveNfa_2(state, pos + 1);
   }

   private int jjMoveNfa_2(int startState, int curPos) {
      int startsAt = 0;
      this.jjnewStateCnt = 39;
      int i = 1;
      this.jjstateSet[0] = startState;
      int kind = Integer.MAX_VALUE;

      while (true) {
         if (++this.jjround == Integer.MAX_VALUE) {
            this.ReInitRounds();
         }

         if (this.curChar < 64) {
            long l = 1L << this.curChar;

            do {
               i--;
               switch (this.jjstateSet[i]) {
                  case 0:
                     if (this.curChar == 35) {
                        if (kind > 6) {
                           kind = 6;
                        }

                        this.jjCheckNAddStates(61, 63);
                     }
                     break;
                  case 1:
                     if ((-9217L & l) != 0L) {
                        if (kind > 6) {
                           kind = 6;
                        }

                        this.jjCheckNAddStates(61, 63);
                     }
                     break;
                  case 2:
                     if ((9216L & l) != 0L && kind > 6) {
                        kind = 6;
                     }
                     break;
                  case 3:
                     if (this.curChar == 10 && kind > 6) {
                        kind = 6;
                     }
                     break;
                  case 4:
                     if (this.curChar == 13) {
                        this.jjstateSet[this.jjnewStateCnt++] = 3;
                     }
                     break;
                  case 5:
                     if ((287948969894477824L & l) != 0L) {
                        if (kind > 113) {
                           kind = 113;
                        }

                        this.jjCheckNAdd(6);
                     } else if (this.curChar == 47) {
                        this.jjAddStates(73, 74);
                     } else if (this.curChar == 39) {
                        this.jjCheckNAddStates(75, 77);
                     } else if (this.curChar == 34) {
                        this.jjCheckNAddStates(78, 80);
                     } else if (this.curChar == 35) {
                        this.jjstateSet[this.jjnewStateCnt++] = 0;
                     }
                     break;
                  case 6:
                     if ((287948969894477824L & l) != 0L) {
                        if (kind > 113) {
                           kind = 113;
                        }

                        this.jjCheckNAdd(6);
                     }
                     break;
                  case 7:
                     if (this.curChar == 34) {
                        this.jjCheckNAddStates(78, 80);
                     }
                     break;
                  case 8:
                     if ((-17179878401L & l) != 0L) {
                        this.jjCheckNAddStates(78, 80);
                     }
                  case 9:
                  case 14:
                  case 17:
                  case 19:
                  case 21:
                  case 22:
                  case 25:
                  default:
                     break;
                  case 10:
                     if ((-9217L & l) != 0L) {
                        this.jjCheckNAddStates(78, 80);
                     }
                     break;
                  case 11:
                     if (this.curChar == 34 && kind > 128) {
                        kind = 128;
                     }
                     break;
                  case 12:
                     if (this.curChar == 39) {
                        this.jjCheckNAddStates(75, 77);
                     }
                     break;
                  case 13:
                     if ((-549755823105L & l) != 0L) {
                        this.jjCheckNAddStates(75, 77);
                     }
                     break;
                  case 15:
                     if ((-9217L & l) != 0L) {
                        this.jjCheckNAddStates(75, 77);
                     }
                     break;
                  case 16:
                     if (this.curChar == 39 && kind > 128) {
                        kind = 128;
                     }
                     break;
                  case 18:
                     this.jjCheckNAddStates(13, 15);
                     break;
                  case 20:
                     if ((-2L & l) != 0L) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 23:
                     if (this.curChar == 47) {
                        this.jjCheckNAddStates(84, 86);
                     }
                     break;
                  case 24:
                     if ((-140737488369409L & l) != 0L) {
                        this.jjCheckNAddStates(84, 86);
                     }
                     break;
                  case 26:
                     if (this.curChar == 47 && kind > 130) {
                        kind = 130;
                     }
                     break;
                  case 27:
                     if (this.curChar == 47) {
                        this.jjAddStates(73, 74);
                     }
                     break;
                  case 28:
                     if (this.curChar == 47) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjCheckNAddStates(81, 83);
                     } else if (this.curChar == 42) {
                        this.jjCheckNAddTwoStates(29, 30);
                     }
                     break;
                  case 29:
                     if ((-4398046511105L & l) != 0L) {
                        this.jjCheckNAddTwoStates(29, 30);
                     }
                     break;
                  case 30:
                     if (this.curChar == 42) {
                        this.jjCheckNAddStates(87, 89);
                     }
                     break;
                  case 31:
                     if ((-145135534866433L & l) != 0L) {
                        this.jjCheckNAddTwoStates(32, 30);
                     }
                     break;
                  case 32:
                     if ((-4398046511105L & l) != 0L) {
                        this.jjCheckNAddTwoStates(32, 30);
                     }
                     break;
                  case 33:
                     if (this.curChar == 47 && kind > 7) {
                        kind = 7;
                     }
                     break;
                  case 34:
                     if (this.curChar == 47) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjCheckNAddStates(81, 83);
                     }
                     break;
                  case 35:
                     if ((-9217L & l) != 0L) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjCheckNAddStates(81, 83);
                     }
                     break;
                  case 36:
                     if ((9216L & l) != 0L && kind > 8) {
                        kind = 8;
                     }
                     break;
                  case 37:
                     if (this.curChar == 10 && kind > 8) {
                        kind = 8;
                     }
                     break;
                  case 38:
                     if (this.curChar == 13) {
                        this.jjstateSet[this.jjnewStateCnt++] = 37;
                     }
               }
            } while (i != startsAt);
         } else if (this.curChar < 128) {
            long l = 1L << (this.curChar & 63);

            do {
               i--;
               switch (this.jjstateSet[i]) {
                  case 1:
                     if (kind > 6) {
                        kind = 6;
                     }

                     this.jjAddStates(61, 63);
                  case 2:
                  case 3:
                  case 4:
                  case 7:
                  case 11:
                  case 12:
                  case 16:
                  case 23:
                  case 26:
                  case 27:
                  case 28:
                  case 30:
                  case 33:
                  case 34:
                  default:
                     break;
                  case 5:
                     if ((576460745995190271L & l) != 0L) {
                        if (kind > 113) {
                           kind = 113;
                        }

                        this.jjCheckNAdd(6);
                     } else if (this.curChar == 126) {
                        this.jjCheckNAdd(23);
                     } else if (this.curChar == 96) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 6:
                     if ((576460745995190271L & l) != 0L) {
                        if (kind > 113) {
                           kind = 113;
                        }

                        this.jjCheckNAdd(6);
                     }
                     break;
                  case 8:
                     if ((-268435457L & l) != 0L) {
                        this.jjCheckNAddStates(78, 80);
                     }
                     break;
                  case 9:
                     if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 10;
                     }
                     break;
                  case 10:
                     this.jjCheckNAddStates(78, 80);
                     break;
                  case 13:
                     if ((-268435457L & l) != 0L) {
                        this.jjCheckNAddStates(75, 77);
                     }
                     break;
                  case 14:
                     if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 15;
                     }
                     break;
                  case 15:
                     this.jjCheckNAddStates(75, 77);
                     break;
                  case 17:
                     if (this.curChar == 96) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 18:
                     if ((-4563402753L & l) != 0L) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 19:
                     if (this.curChar == 92) {
                        this.jjstateSet[this.jjnewStateCnt++] = 20;
                     }
                     break;
                  case 20:
                     this.jjCheckNAddStates(13, 15);
                     break;
                  case 21:
                     if (this.curChar == 96 && kind > 129) {
                        kind = 129;
                     }
                     break;
                  case 22:
                     if (this.curChar == 126) {
                        this.jjCheckNAdd(23);
                     }
                     break;
                  case 24:
                     this.jjAddStates(84, 86);
                     break;
                  case 25:
                     if (this.curChar == 92) {
                        this.jjCheckNAdd(23);
                     }
                     break;
                  case 29:
                     this.jjCheckNAddTwoStates(29, 30);
                     break;
                  case 31:
                  case 32:
                     this.jjCheckNAddTwoStates(32, 30);
                     break;
                  case 35:
                     if (kind > 8) {
                        kind = 8;
                     }

                     this.jjAddStates(81, 83);
               }
            } while (i != startsAt);
         } else {
            int hiByte = this.curChar >> 8;
            int i1 = hiByte >> 6;
            long l1 = 1L << (hiByte & 63);
            int i2 = (this.curChar & 0xFF) >> 6;
            long l2 = 1L << (this.curChar & 63);

            do {
               i--;
               switch (this.jjstateSet[i]) {
                  case 1:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        if (kind > 6) {
                           kind = 6;
                        }

                        this.jjAddStates(61, 63);
                     }
                     break;
                  case 2:
                  case 3:
                  case 4:
                  case 5:
                  case 6:
                  case 7:
                  case 9:
                  case 11:
                  case 12:
                  case 14:
                  case 16:
                  case 17:
                  case 19:
                  case 21:
                  case 22:
                  case 23:
                  case 25:
                  case 26:
                  case 27:
                  case 28:
                  case 30:
                  case 33:
                  case 34:
                  default:
                     if (i1 != 0 && l1 != 0L && i2 != 0 && l2 == 0L) {
                     }
                     break;
                  case 8:
                  case 10:
                     if (jjCanMove_0(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(78, 80);
                     }
                     break;
                  case 13:
                  case 15:
                     if (jjCanMove_0(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(75, 77);
                     }
                     break;
                  case 18:
                     if (jjCanMove_1(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 20:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddStates(13, 15);
                     }
                     break;
                  case 24:
                     if (jjCanMove_0(hiByte, i1, i2, l1, l2)) {
                        this.jjAddStates(84, 86);
                     }
                     break;
                  case 29:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddTwoStates(29, 30);
                     }
                     break;
                  case 31:
                  case 32:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        this.jjCheckNAddTwoStates(32, 30);
                     }
                     break;
                  case 35:
                     if (jjCanMove_2(hiByte, i1, i2, l1, l2)) {
                        if (kind > 8) {
                           kind = 8;
                        }

                        this.jjAddStates(81, 83);
                     }
               }
            } while (i != startsAt);
         }

         if (kind != Integer.MAX_VALUE) {
            this.jjmatchedKind = kind;
            this.jjmatchedPos = curPos;
            kind = Integer.MAX_VALUE;
         }

         curPos++;
         i = this.jjnewStateCnt;
         this.jjnewStateCnt = startsAt;
         startsAt = 39 - this.jjnewStateCnt;
         if (i == startsAt) {
            return curPos;
         }

         try {
            this.curChar = this.input_stream.readChar();
         } catch (IOException e) {
            return curPos;
         }
      }
   }

   protected Token jjFillToken() {
      String im = jjstrLiteralImages[this.jjmatchedKind];
      String curTokenImage = im == null ? this.input_stream.getImage() : im;
      int beginLine = this.input_stream.getBeginLine();
      int beginColumn = this.input_stream.getBeginColumn();
      int endLine = this.input_stream.getEndLine();
      int endColumn = this.input_stream.getEndColumn();
      Token t = Token.newToken(this.jjmatchedKind);
      t.kind = this.jjmatchedKind;
      t.image = curTokenImage;
      t.beginLine = beginLine;
      t.endLine = endLine;
      t.beginColumn = beginColumn;
      t.endColumn = endColumn;
      return t;
   }

   private static final boolean jjCanMove_0(int hiByte, int i1, int i2, long l1, long l2) {
      switch (hiByte) {
         case 0:
            return (jjbitVec2[i2] & l2) != 0L;
         case 32:
            return (jjbitVec3[i2] & l2) != 0L;
         default:
            return (jjbitVec0[i1] & l1) != 0L;
      }
   }

   private static final boolean jjCanMove_1(int hiByte, int i1, int i2, long l1, long l2) {
      switch (hiByte) {
         case 0:
            return (jjbitVec2[i2] & l2) != 0L;
         case 32:
            return (jjbitVec4[i2] & l2) != 0L;
         default:
            return (jjbitVec0[i1] & l1) != 0L;
      }
   }

   private static final boolean jjCanMove_2(int hiByte, int i1, int i2, long l1, long l2) {
      switch (hiByte) {
         case 0:
            return (jjbitVec2[i2] & l2) != 0L;
         default:
            return (jjbitVec5[i1] & l1) != 0L;
      }
   }

   public Token getNextToken() {
      int curPos = 0;

      while (true) {
         try {
            this.curChar = this.input_stream.beginToken();
         } catch (Exception e) {
            this.jjmatchedKind = 0;
            this.jjmatchedPos = -1;
            return this.jjFillToken();
         }

         this.image = this.jjimage;
         this.image.setLength(0);
         this.jjimageLen = 0;
         switch (this.curLexState) {
            case 0:
               try {
                  this.input_stream.backup(0);

                  while (this.curChar <= 32 && (4294981120L & 1L << this.curChar) != 0L) {
                     this.curChar = this.input_stream.beginToken();
                  }
               } catch (IOException e1) {
                  continue;
               }

               this.jjmatchedKind = Integer.MAX_VALUE;
               this.jjmatchedPos = 0;
               curPos = this.jjMoveStringLiteralDfa0_0();
               break;
            case 1:
               try {
                  this.input_stream.backup(0);

                  while (this.curChar <= 32 && (4294981120L & 1L << this.curChar) != 0L) {
                     this.curChar = this.input_stream.beginToken();
                  }
               } catch (IOException e1) {
                  continue;
               }

               this.jjmatchedKind = Integer.MAX_VALUE;
               this.jjmatchedPos = 0;
               curPos = this.jjMoveStringLiteralDfa0_1();
               break;
            case 2:
               try {
                  this.input_stream.backup(0);

                  while (this.curChar <= 32 && (4294981120L & 1L << this.curChar) != 0L) {
                     this.curChar = this.input_stream.beginToken();
                  }
               } catch (IOException e1) {
                  continue;
               }

               this.jjmatchedKind = Integer.MAX_VALUE;
               this.jjmatchedPos = 0;
               curPos = this.jjMoveStringLiteralDfa0_2();
         }

         if (this.jjmatchedKind == Integer.MAX_VALUE) {
            int error_line = this.input_stream.getEndLine();
            int error_column = this.input_stream.getEndColumn();
            String error_after = null;
            boolean EOFSeen = false;

            try {
               this.input_stream.readChar();
               this.input_stream.backup(1);
            } catch (IOException e1) {
               EOFSeen = true;
               error_after = curPos <= 1 ? "" : this.input_stream.getImage();
               if (this.curChar != 10 && this.curChar != 13) {
                  error_column++;
               } else {
                  error_line++;
                  error_column = 0;
               }
            }

            if (!EOFSeen) {
               this.input_stream.backup(1);
               error_after = curPos <= 1 ? "" : this.input_stream.getImage();
            }

            throw new TokenMgrException(EOFSeen, this.curLexState, error_line, error_column, error_after, this.curChar, 0);
         }

         if (this.jjmatchedPos + 1 < curPos) {
            this.input_stream.backup(curPos - this.jjmatchedPos - 1);
         }

         if ((jjtoToken[this.jjmatchedKind >> 6] & 1L << (this.jjmatchedKind & 63)) != 0L) {
            Token matchedToken = this.jjFillToken();
            this.TokenLexicalActions(matchedToken);
            if (jjnewLexState[this.jjmatchedKind] != -1) {
               this.curLexState = jjnewLexState[this.jjmatchedKind];
            }

            return matchedToken;
         }

         if (jjnewLexState[this.jjmatchedKind] != -1) {
            this.curLexState = jjnewLexState[this.jjmatchedKind];
         }
      }
   }

   void SkipLexicalActions(Token matchedToken) {
      switch (this.jjmatchedKind) {
      }
   }

   void MoreLexicalActions() {
      this.jjimageLen = this.jjimageLen + (this.lengthOfMatch = this.jjmatchedPos + 1);
      switch (this.jjmatchedKind) {
      }
   }

   void TokenLexicalActions(Token matchedToken) {
      switch (this.jjmatchedKind) {
         case 114:
            this.image.append(this.input_stream.getSuffix(this.jjimageLen + (this.lengthOfMatch = this.jjmatchedPos + 1)));
            matchedToken.image = StringParser.unescapeIdentifier(matchedToken.image);
            int length = matchedToken.image.length();
            if (!this.ignoredTokens.contains(matchedToken.image)) {
               if (this.comparatorNames && length == 2) {
                  switch (matchedToken.image) {
                     case "ne":
                        matchedToken.kind = 50;
                        break;
                     case "eq":
                        matchedToken.kind = 49;
                        break;
                     case "lt":
                        matchedToken.kind = 53;
                        break;
                     case "le":
                        matchedToken.kind = 54;
                        break;
                     case "gt":
                        matchedToken.kind = 51;
                        break;
                     case "ge":
                        matchedToken.kind = 52;
                  }
               } else if (this.jexl331 && length >= 3 && length <= 10) {
                  switch (matchedToken.image) {
                     case "try":
                        matchedToken.kind = 10;
                        break;
                     case "catch":
                        matchedToken.kind = 11;
                        break;
                     case "finally":
                        matchedToken.kind = 12;
                        break;
                     case "throw":
                        matchedToken.kind = 9;
                        break;
                     case "instanceof":
                        matchedToken.kind = 13;
                        break;
                     case "!instanceof":
                        matchedToken.kind = 32;
                  }
               }
            } else {
               Token n;
               do {
                  n = this.getNextToken();
               } while (n != null && this.ignoredTokens.contains(n.image));

               matchedToken = JexlParser.assignToken(n, matchedToken);
            }
      }
   }

   private void jjCheckNAdd(int state) {
      if (this.jjrounds[state] != this.jjround) {
         this.jjstateSet[this.jjnewStateCnt++] = state;
         this.jjrounds[state] = this.jjround;
      }
   }

   private void jjAddStates(int start, int end) {
      do {
         this.jjstateSet[this.jjnewStateCnt++] = jjnextStates[start];
      } while (start++ != end);
   }

   private void jjCheckNAddTwoStates(int state1, int state2) {
      this.jjCheckNAdd(state1);
      this.jjCheckNAdd(state2);
   }

   private void jjCheckNAddStates(int start, int end) {
      do {
         this.jjCheckNAdd(jjnextStates[start]);
      } while (start++ != end);
   }

   public ParserTokenManager(SimpleCharStream stream) {
      this.input_stream = stream;
   }

   public ParserTokenManager(SimpleCharStream stream, int lexState) {
      this.ReInit(stream);
      this.SwitchTo(lexState);
   }

   public void ReInit(SimpleCharStream stream) {
      this.jjmatchedPos = this.jjnewStateCnt = 0;
      this.curLexState = this.defaultLexState;
      this.input_stream = stream;
      this.ReInitRounds();
   }

   private void ReInitRounds() {
      this.jjround = -2147483647;
      int i = 74;

      while (i-- > 0) {
         this.jjrounds[i] = Integer.MIN_VALUE;
      }
   }

   public void ReInit(SimpleCharStream stream, int lexState) {
      this.ReInit(stream);
      this.SwitchTo(lexState);
   }

   public void SwitchTo(int lexState) {
      if (lexState < 3 && lexState >= 0) {
         this.curLexState = lexState;
      } else {
         throw new TokenMgrException("Error: Ignoring invalid lexical state : " + lexState + ". State unchanged.", 2);
      }
   }
}

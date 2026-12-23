package crash_assistant_relocated_libs.jexl3.parser;

public interface ParserConstants {
   int EOF = 0;
   int THROW = 9;
   int TRY = 10;
   int CATCH = 11;
   int FINALLY = 12;
   int ISA = 13;
   int LPAREN = 14;
   int RPAREN = 15;
   int LCURLY = 16;
   int RCURLY = 17;
   int LBRACKET = 18;
   int QLBRACKET = 19;
   int RBRACKET = 20;
   int SEMICOL = 21;
   int COLON = 22;
   int COMMA = 23;
   int DOT = 24;
   int QDOT = 25;
   int ELIPSIS = 26;
   int QMARK = 27;
   int ELVIS = 28;
   int NULLP = 29;
   int AND = 30;
   int OR = 31;
   int NISA = 32;
   int _AND = 33;
   int _OR = 34;
   int eq = 35;
   int ne = 36;
   int gt = 37;
   int ge = 38;
   int lt = 39;
   int le = 40;
   int req = 41;
   int rne = 42;
   int seq = 43;
   int eeq = 44;
   int sne = 45;
   int ene = 46;
   int eqstrict = 47;
   int neqstrict = 48;
   int EQ = 49;
   int NE = 50;
   int GT = 51;
   int GE = 52;
   int LT = 53;
   int LE = 54;
   int plus_assign = 55;
   int minus_assign = 56;
   int mult_assign = 57;
   int div_assign = 58;
   int mod_assign = 59;
   int and_assign = 60;
   int or_assign = 61;
   int xor_assign = 62;
   int lshift_assign = 63;
   int rshiftu_assign = 64;
   int rshift_assign = 65;
   int assign = 66;
   int plus = 67;
   int plusplus = 68;
   int minus = 69;
   int minusminus = 70;
   int mult = 71;
   int div = 72;
   int mod = 73;
   int not = 74;
   int and = 75;
   int or = 76;
   int xor = 77;
   int lshift = 78;
   int rshiftu = 79;
   int rshift = 80;
   int tilda = 81;
   int range = 82;
   int NOT = 83;
   int DIV = 84;
   int MOD = 85;
   int LAMBDA = 86;
   int FATARROW = 87;
   int PRAGMA = 88;
   int IF = 89;
   int ELSE = 90;
   int DO = 91;
   int WHILE = 92;
   int FOR = 93;
   int BREAK = 94;
   int CONTINUE = 95;
   int FUNCTION = 96;
   int RETURN = 97;
   int NEW = 98;
   int SIZE = 99;
   int EMPTY = 100;
   int VAR = 101;
   int LET = 102;
   int CONST = 103;
   int NULL = 104;
   int TRUE = 105;
   int FALSE = 106;
   int SWITCH = 107;
   int CASE = 108;
   int CASE_DEFAULT = 109;
   int IMPORT = 110;
   int NAN_LITERAL = 111;
   int ANNOTATION = 112;
   int DOT_IDENTIFIER = 113;
   int IDENTIFIER = 114;
   int LETTER = 115;
   int DIGIT = 116;
   int ESCAPE = 117;
   int REGISTER = 118;
   int INTEGER_LITERAL = 119;
   int DECIMAL_LITERAL = 120;
   int HEX_LITERAL = 121;
   int OCTAL_LITERAL = 122;
   int INT_SFX = 123;
   int FLOAT_LITERAL = 124;
   int EXPONENT = 125;
   int FLT_CLS = 126;
   int FLT_SFX = 127;
   int STRING_LITERAL = 128;
   int JXLT_LITERAL = 129;
   int REGEX_LITERAL = 130;
   int DEFAULT = 0;
   int NEVER = 1;
   int DOT_ID = 2;
   String[] tokenImage = new String[]{
      "<EOF>",
      "\" \"",
      "\"\\t\"",
      "\"\\n\"",
      "\"\\r\"",
      "\"\\f\"",
      "<token of kind 6>",
      "<token of kind 7>",
      "<token of kind 8>",
      "\"throw\"",
      "\"try\"",
      "\"catch\"",
      "\"finally\"",
      "\"instanceof\"",
      "\"(\"",
      "\")\"",
      "\"{\"",
      "\"}\"",
      "\"[\"",
      "\"?[\"",
      "\"]\"",
      "\";\"",
      "\":\"",
      "\",\"",
      "\".\"",
      "\"?.\"",
      "\"...\"",
      "\"?\"",
      "\"?:\"",
      "\"??\"",
      "\"&&\"",
      "\"||\"",
      "\"!instanceof\"",
      "\"and\"",
      "\"or\"",
      "\"==\"",
      "\"!=\"",
      "\">\"",
      "\">=\"",
      "\"<\"",
      "\"<=\"",
      "\"=~\"",
      "\"!~\"",
      "\"=^\"",
      "\"=$\"",
      "\"!^\"",
      "\"!$\"",
      "\"===\"",
      "\"!==\"",
      "\"eq\"",
      "\"ne\"",
      "\"gt\"",
      "\"ge\"",
      "\"lt\"",
      "\"le\"",
      "\"+=\"",
      "\"-=\"",
      "\"*=\"",
      "\"/=\"",
      "\"%=\"",
      "\"&=\"",
      "\"|=\"",
      "\"^=\"",
      "\"<<=\"",
      "\">>>=\"",
      "\">>=\"",
      "\"=\"",
      "\"+\"",
      "\"++\"",
      "\"-\"",
      "\"--\"",
      "\"*\"",
      "\"/\"",
      "\"%\"",
      "\"!\"",
      "\"&\"",
      "\"|\"",
      "\"^\"",
      "\"<<\"",
      "\">>>\"",
      "\">>\"",
      "\"~\"",
      "\"..\"",
      "\"not\"",
      "\"div\"",
      "\"mod\"",
      "\"->\"",
      "\"=>\"",
      "\"#pragma\"",
      "\"if\"",
      "\"else\"",
      "\"do\"",
      "\"while\"",
      "\"for\"",
      "\"break\"",
      "\"continue\"",
      "\"function\"",
      "\"return\"",
      "\"new\"",
      "\"size\"",
      "\"empty\"",
      "\"var\"",
      "\"let\"",
      "\"const\"",
      "\"null\"",
      "\"true\"",
      "\"false\"",
      "\"switch\"",
      "\"case\"",
      "\"default\"",
      "\"import\"",
      "\"NaN\"",
      "<ANNOTATION>",
      "<DOT_IDENTIFIER>",
      "<IDENTIFIER>",
      "<LETTER>",
      "<DIGIT>",
      "<ESCAPE>",
      "<REGISTER>",
      "<INTEGER_LITERAL>",
      "<DECIMAL_LITERAL>",
      "<HEX_LITERAL>",
      "<OCTAL_LITERAL>",
      "<INT_SFX>",
      "<FLOAT_LITERAL>",
      "<EXPONENT>",
      "<FLT_CLS>",
      "<FLT_SFX>",
      "<STRING_LITERAL>",
      "<JXLT_LITERAL>",
      "<REGEX_LITERAL>"
   };
}

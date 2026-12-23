package crash_assistant_relocated_libs.jexl3.parser;

public class TokenMgrException extends RuntimeException implements JavaccError {
   private static final long serialVersionUID = 1L;
   public static final int LEXICAL_ERROR = 0;
   public static final int STATIC_LEXER_ERROR = 1;
   public static final int INVALID_LEXICAL_STATE = 2;
   public static final int LOOP_DETECTED = 3;
   private final int errorCode;
   private int state;
   private char current;
   private String after;
   private boolean eof;
   private int line;
   private int column;

   protected static String addEscapes(String str) {
      StringBuilder retval = new StringBuilder();

      for (int i = 0; i < str.length(); i++) {
         switch (str.charAt(i)) {
            case '\u0000':
               break;
            case '\b':
               retval.append("//b");
               break;
            case '\t':
               retval.append("//t");
               break;
            case '\n':
               retval.append("//n");
               break;
            case '\f':
               retval.append("//f");
               break;
            case '\r':
               retval.append("//r");
               break;
            case '"':
               retval.append("//\"");
               break;
            case '\'':
               retval.append("//'");
               break;
            case '/':
               retval.append("////");
               break;
            default:
               char ch;
               if ((ch = str.charAt(i)) >= ' ' && ch <= '~') {
                  retval.append(ch);
               } else {
                  String s = "0000" + Integer.toString(ch, 16);
                  retval.append("//u").append(s.substring(s.length() - 4));
               }
         }
      }

      return retval.toString();
   }

   public TokenMgrException(boolean EOFSeen, int lexState, int errorLine, int errorColumn, String errorAfter, int curChar, int reason) {
      this.eof = EOFSeen;
      this.state = lexState;
      this.line = errorLine;
      this.column = errorColumn;
      this.after = errorAfter;
      this.current = (char)curChar;
      this.errorCode = reason;
   }

   public TokenMgrException(String message, int reason) {
      super(message);
      this.errorCode = reason;
   }

   @Override
   public String getAfter() {
      return this.after;
   }

   @Override
   public int getColumn() {
      return this.column;
   }

   public int getErrorCode() {
      return this.errorCode;
   }

   @Override
   public int getLine() {
      return this.line;
   }

   @Override
   public String getMessage() {
      return "Lexical error at line "
         + this.line
         + ", column "
         + this.column
         + ".  Encountered: "
         + (this.eof ? "<EOF> " : StringParser.escapeString(String.valueOf(this.current), '"') + " (" + this.current + "), ")
         + "after : "
         + StringParser.escapeString(this.after, '"');
   }
}

package crash_assistant_relocated_libs.jexl3.parser;

public class ParseException extends Exception implements JavaccError {
   private static final long serialVersionUID = 1L;
   private String after = "";
   private int line = -1;
   private int column = -1;

   public ParseException() {
   }

   public ParseException(String message) {
      super(message);
   }

   public ParseException(Token currentToken, int[][] expectedTokenSequences, String[] tokenImage) {
      super("parse error");
      Token tok = currentToken.next;
      this.after = tok.image;
      this.line = tok.beginLine;
      this.column = tok.beginColumn;
   }

   @Override
   public String getAfter() {
      return this.after;
   }

   @Override
   public int getColumn() {
      return this.column;
   }

   @Override
   public int getLine() {
      return this.line;
   }
}

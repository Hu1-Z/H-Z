package crash_assistant_relocated_libs.nightconfig.toml;

import crash_assistant_relocated_libs.nightconfig.core.UnmodifiableConfig;
import crash_assistant_relocated_libs.nightconfig.core.io.CharacterOutput;
import crash_assistant_relocated_libs.nightconfig.core.io.ConfigWriter;
import crash_assistant_relocated_libs.nightconfig.core.io.IndentStyle;
import crash_assistant_relocated_libs.nightconfig.core.io.NewlineStyle;
import crash_assistant_relocated_libs.nightconfig.core.io.WriterOutput;
import crash_assistant_relocated_libs.nightconfig.core.utils.StringUtils;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class TomlWriter implements ConfigWriter {
   private boolean lenientBareKeys = false;
   private Predicate<UnmodifiableConfig> writeTableInlinePredicate = UnmodifiableConfig::isEmpty;
   private Predicate<String> writeStringLiteralPredicate = c -> false;
   private Predicate<List<?>> indentArrayElementsPredicate = c -> false;
   private char[] indent = IndentStyle.TABS.chars;
   private char[] newline = NewlineStyle.system().chars;
   private int currentIndentLevel;

   @Override
   public void write(UnmodifiableConfig config, Writer writer) {
      this.currentIndentLevel = -1;
      CharacterOutput output = new WriterOutput(writer);
      TableWriter.writeNormal(config, new ArrayList<>(), output, this);
   }

   public boolean isLenientWithBareKeys() {
      return this.lenientBareKeys;
   }

   public void setLenientWithBareKeys(boolean lenientBareKeys) {
      this.lenientBareKeys = lenientBareKeys;
   }

   public void setWriteTableInlinePredicate(Predicate<UnmodifiableConfig> writeTableInlinePredicate) {
      this.writeTableInlinePredicate = writeTableInlinePredicate;
   }

   public void setWriteStringLiteralPredicate(Predicate<String> writeStringLiteralPredicate) {
      this.writeStringLiteralPredicate = writeStringLiteralPredicate;
   }

   public void setIndentArrayElementsPredicate(Predicate<List<?>> indentArrayElementsPredicate) {
      this.indentArrayElementsPredicate = indentArrayElementsPredicate;
   }

   public void setIndent(IndentStyle indentStyle) {
      this.indent = indentStyle.chars;
   }

   public void setIndent(String indentString) {
      this.indent = indentString.toCharArray();
   }

   public void setNewline(NewlineStyle newlineStyle) {
      this.newline = newlineStyle.chars;
   }

   public void setNewline(String newlineString) {
      this.newline = newlineString.toCharArray();
   }

   void increaseIndentLevel() {
      this.currentIndentLevel++;
   }

   void decreaseIndentLevel() {
      this.currentIndentLevel--;
   }

   void writeIndent(CharacterOutput output) {
      for (int i = 0; i < this.currentIndentLevel; i++) {
         output.write(this.indent);
      }
   }

   void writeNewline(CharacterOutput output) {
      output.write(this.newline);
   }

   void writeComment(String commentString, CharacterOutput output) {
      for (String comment : StringUtils.splitLines(commentString)) {
         this.writeIndent(output);
         output.write('#');
         output.write(comment);
         output.write(this.newline);
      }
   }

   void writeKey(String key, CharacterOutput output) {
      if (Toml.isValidBareKey(key, this.lenientBareKeys)) {
         output.write(key);
      } else if (this.writeStringLiteralPredicate.test(key)) {
         StringWriter.writeLiteral(key, output);
      } else {
         StringWriter.writeBasic(key, output);
      }
   }

   boolean writesInline(UnmodifiableConfig config) {
      return this.writeTableInlinePredicate.test(config);
   }

   boolean writesLiteral(String string) {
      return this.writeStringLiteralPredicate.test(string);
   }

   boolean writesIndented(List<?> list) {
      return this.indentArrayElementsPredicate.test(list);
   }
}

package crash_assistant_relocated_libs.nightconfig.json;

import crash_assistant_relocated_libs.nightconfig.core.Config;
import crash_assistant_relocated_libs.nightconfig.core.ConfigFormat;
import crash_assistant_relocated_libs.nightconfig.core.io.CharacterInput;
import crash_assistant_relocated_libs.nightconfig.core.io.CharsWrapper;
import crash_assistant_relocated_libs.nightconfig.core.io.ConfigParser;
import crash_assistant_relocated_libs.nightconfig.core.io.ParsingException;
import crash_assistant_relocated_libs.nightconfig.core.io.ParsingMode;
import crash_assistant_relocated_libs.nightconfig.core.io.ReaderInput;
import crash_assistant_relocated_libs.nightconfig.core.io.Utils;
import crash_assistant_relocated_libs.nightconfig.core.utils.FastStringReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public final class JsonParser implements ConfigParser<Config> {
   private static final char[] SPACES = new char[]{' ', '\t', '\n', '\r'};
   private static final char[] TRUE_LAST = new char[]{'r', 'u', 'e'};
   private static final char[] FALSE_LAST = new char[]{'a', 'l', 's', 'e'};
   private static final char[] NULL_LAST = new char[]{'u', 'l', 'l'};
   private static final char[] NUMBER_END = new char[]{',', '}', ']', ' ', '\t', '\n', '\r'};
   private final ConfigFormat<Config> configFormat;
   private boolean emptyDataAccepted = false;

   public JsonParser() {
      this(JsonFormat.fancyInstance());
   }

   JsonParser(ConfigFormat<Config> configFormat) {
      this.configFormat = configFormat;
   }

   @Override
   public ConfigFormat<Config> getFormat() {
      return this.configFormat;
   }

   public boolean isEmptyDataAccepted() {
      return this.emptyDataAccepted;
   }

   public JsonParser setEmptyDataAccepted(boolean emptyDataAccepted) {
      this.emptyDataAccepted = emptyDataAccepted;
      return this;
   }

   public Object parseDocument(String json) {
      return this.parseDocument(new FastStringReader(json));
   }

   public Object parseDocument(Reader reader) {
      CharacterInput input = new ReaderInput(reader);
      if (input.peek() == -1) {
         if (this.emptyDataAccepted) {
            return this.configFormat.createConfig();
         } else {
            throw new ParsingException("No json data: input is empty");
         }
      } else {
         char firstChar = input.readCharAndSkip(SPACES);
         if (firstChar == '{') {
            return this.parseObject(input, this.configFormat.createConfig(), ParsingMode.MERGE);
         } else if (firstChar == '[') {
            return this.parseArray(input, new ArrayList(), ParsingMode.MERGE);
         } else {
            throw new ParsingException("Invalid first character for a json document: " + firstChar);
         }
      }
   }

   @Override
   public Config parse(Reader reader) {
      Config config = JsonFormat.minimalInstance().createConfig();
      this.parse(reader, config, ParsingMode.MERGE);
      return config;
   }

   @Override
   public void parse(Reader reader, Config destination, ParsingMode parsingMode) {
      CharacterInput input = new ReaderInput(reader);
      if (input.peek() == -1) {
         if (!this.emptyDataAccepted) {
            throw new ParsingException("No json data: input is empty");
         }
      } else {
         char firstChar = input.readCharAndSkip(SPACES);
         if (firstChar != '{') {
            throw new ParsingException("Invalid first character for a json object: " + firstChar);
         }

         parsingMode.prepareParsing(destination);
         this.parseObject(input, destination, parsingMode);
      }
   }

   public <T> List<T> parseList(String json) {
      return this.parseList(new FastStringReader(json));
   }

   public <T> List<T> parseList(Reader reader) {
      List<Object> list = new ArrayList<>();
      this.parseList(reader, list, ParsingMode.MERGE);
      return (List<T>)list;
   }

   public void parseList(Reader reader, List<?> destination, ParsingMode parsingMode) {
      CharacterInput input = new ReaderInput(reader);
      if (input.peek() == -1) {
         if (!this.emptyDataAccepted) {
            throw new ParsingException("No json data: input is empty");
         }
      } else {
         char firstChar = input.readCharAndSkip(SPACES);
         if (firstChar != '[') {
            throw new ParsingException("Invalid first character for a json array: " + firstChar);
         }

         this.parseArray(input, destination, parsingMode);
      }
   }

   private <T extends Config> T parseObject(CharacterInput input, T config, ParsingMode parsingMode) {
      char kfirst = input.readCharAndSkip(SPACES);
      if (kfirst == '}') {
         return config;
      }

      if (kfirst != '"') {
         throw new ParsingException("Invalid beginning of a key: " + kfirst);
      }

      this.parseKVPair(input, config, parsingMode);

      while (true) {
         char vsep = input.readCharAndSkip(SPACES);
         if (vsep == '}') {
            return config;
         }

         if (vsep != ',') {
            throw new ParsingException("Invalid value separator: " + vsep);
         }

         kfirst = input.readCharAndSkip(SPACES);
         if (kfirst != '"') {
            throw new ParsingException("Invalid beginning of a key: " + kfirst);
         }

         this.parseKVPair(input, config, parsingMode);
      }
   }

   private void parseKVPair(CharacterInput input, Config config, ParsingMode parsingMode) {
      String key = this.parseString(input);
      char sep = input.readCharAndSkip(SPACES);
      if (sep != ':') {
         throw new ParsingException("Invalid key-value separator: " + sep);
      }

      char vfirst = input.readCharAndSkip(SPACES);
      Object value = this.parseValue(input, vfirst, parsingMode, config);
      parsingMode.put(config, key, value);
   }

   private <T> List<T> parseArray(CharacterInput input, List<T> list, ParsingMode parsingMode) {
      return this.parseArray(input, list, parsingMode, null);
   }

   private <T> List<T> parseArray(CharacterInput input, List<T> list, ParsingMode parsingMode, Config parentConfig) {
      boolean first = true;

      char valueFirst;
      char next;
      do {
         valueFirst = input.readCharAndSkip(SPACES);
         if (first && valueFirst == ']') {
            return list;
         }

         first = false;
         T value = (T)this.parseValue(input, valueFirst, parsingMode, parentConfig);
         list.add(value);
         next = input.readCharAndSkip(SPACES);
         if (next == ']') {
            return list;
         }
      } while (next == ',');

      throw new ParsingException("Invalid value separator: " + valueFirst);
   }

   private Object parseValue(CharacterInput input, char firstChar, ParsingMode parsingMode, Config parentConfig) {
      switch (firstChar) {
         case '"':
            return this.parseString(input);
         case '[':
            return this.parseArray(input, new ArrayList(), parsingMode, parentConfig);
         case 'f':
            return this.parseFalse(input);
         case 'n':
            return this.parseNull(input);
         case 't':
            return this.parseTrue(input);
         case '{':
            return this.parseObject(input, parentConfig == null ? this.configFormat.createConfig() : parentConfig.createSubConfig(), parsingMode);
         default:
            input.pushBack(firstChar);
            return this.parseNumber(input);
      }
   }

   private Number parseNumber(CharacterInput input) {
      CharsWrapper chars = input.readCharsUntil(NUMBER_END);
      if (!chars.contains('.') && !chars.contains('e') && !chars.contains('E')) {
         long l = Utils.parseLong(chars, 10);
         int small = (int)l;
         return l == small ? small : l;
      } else {
         return Utils.parseDouble(chars);
      }
   }

   private boolean parseTrue(CharacterInput input) {
      CharsWrapper chars = input.readChars(3);
      if (!chars.contentEquals(TRUE_LAST)) {
         throw new ParsingException("Invalid value: t" + chars + " - expected boolean true");
      } else {
         return true;
      }
   }

   private boolean parseFalse(CharacterInput input) {
      CharsWrapper chars = input.readChars(4);
      if (!chars.contentEquals(FALSE_LAST)) {
         throw new ParsingException("Invalid value: f" + chars + " - expected boolean false");
      } else {
         return false;
      }
   }

   private Object parseNull(CharacterInput input) {
      CharsWrapper chars = input.readChars(3);
      if (!chars.contentEquals(NULL_LAST)) {
         throw new ParsingException("Invaid value: n" + chars + " - expected null");
      } else {
         return null;
      }
   }

   private String parseString(CharacterInput input) {
      StringBuilder builder = new StringBuilder();
      boolean escape = false;

      char c;
      while ((c = input.readChar()) != '"' || escape) {
         if (escape) {
            builder.append(this.escape(c, input));
            escape = false;
         } else if (c == '\\') {
            escape = true;
         } else {
            builder.append(c);
         }
      }

      return builder.toString();
   }

   private char escape(char c, CharacterInput input) {
      switch (c) {
         case '"':
         case '/':
         case '\\':
            return c;
         case 'b':
            return '\b';
         case 'f':
            return '\f';
         case 'n':
            return '\n';
         case 'r':
            return '\r';
         case 't':
            return '\t';
         case 'u':
            CharsWrapper chars = input.readChars(4);
            return (char)Utils.parseInt(chars, 16);
         default:
            throw new ParsingException("Invalid escapement: \\" + c);
      }
   }
}

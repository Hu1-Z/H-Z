package org.antlr.axiom.v4.runtime.misc;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.antlr.axiom.v4.runtime.Vocabulary;
import org.antlr.axiom.v4.runtime.VocabularyImpl;
import org.antlr.axiom.v4.runtime.atn.ATN;
import org.antlr.axiom.v4.runtime.atn.ATNDeserializer;

public class InterpreterDataReader {
   public static InterpreterDataReader.InterpreterData parseFile(String fileName) {
      InterpreterDataReader.InterpreterData result = new InterpreterDataReader.InterpreterData();
      result.ruleNames = new ArrayList<>();

      try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
         List<String> literalNames = new ArrayList<>();
         List<String> symbolicNames = new ArrayList<>();
         String line = br.readLine();
         if (!line.equals("token literal names:")) {
            throw new RuntimeException("Unexpected data entry");
         }

         while ((line = br.readLine()) != null && !line.isEmpty()) {
            literalNames.add(line.equals("null") ? "" : line);
         }

         line = br.readLine();
         if (!line.equals("token symbolic names:")) {
            throw new RuntimeException("Unexpected data entry");
         }

         while ((line = br.readLine()) != null && !line.isEmpty()) {
            symbolicNames.add(line.equals("null") ? "" : line);
         }

         result.vocabulary = new VocabularyImpl(literalNames.toArray(new String[0]), symbolicNames.toArray(new String[0]));
         line = br.readLine();
         if (!line.equals("rule names:")) {
            throw new RuntimeException("Unexpected data entry");
         }

         while ((line = br.readLine()) != null && !line.isEmpty()) {
            result.ruleNames.add(line);
         }

         if (line.equals("channel names:")) {
            result.channels = new ArrayList<>();

            while ((line = br.readLine()) != null && !line.isEmpty()) {
               result.channels.add(line);
            }

            line = br.readLine();
            if (!line.equals("mode names:")) {
               throw new RuntimeException("Unexpected data entry");
            }

            result.modes = new ArrayList<>();

            while ((line = br.readLine()) != null && !line.isEmpty()) {
               result.modes.add(line);
            }
         }

         line = br.readLine();
         if (!line.equals("atn:")) {
            throw new RuntimeException("Unexpected data entry");
         }

         line = br.readLine();
         String[] elements = line.split(",");
         char[] serializedATN = new char[elements.length];

         for (int i = 0; i < elements.length; i++) {
            String element = elements[i];
            int value;
            if (element.startsWith("[")) {
               value = Integer.parseInt(element.substring(1).trim());
            } else if (element.endsWith("]")) {
               value = Integer.parseInt(element.substring(0, element.length() - 1).trim());
            } else {
               value = Integer.parseInt(element.trim());
            }

            serializedATN[i] = (char)value;
         }

         ATNDeserializer deserializer = new ATNDeserializer();
         result.atn = deserializer.deserialize(serializedATN);
      } catch (IOException var22) {
      }

      return result;
   }

   public static class InterpreterData {
      ATN atn;
      Vocabulary vocabulary;
      List<String> ruleNames;
      List<String> channels;
      List<String> modes;
   }
}

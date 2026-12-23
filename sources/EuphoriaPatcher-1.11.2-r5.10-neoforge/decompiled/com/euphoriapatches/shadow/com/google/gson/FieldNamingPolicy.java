package com.euphoriapatches.shadow.com.google.gson;

import java.lang.reflect.Field;
import java.util.Locale;

public enum FieldNamingPolicy implements FieldNamingStrategy {
   IDENTITY {
      @Override
      public String translateName(Field f) {
         return f.getName();
      }
   },
   UPPER_CAMEL_CASE {
      @Override
      public String translateName(Field f) {
         return upperCaseFirstLetter(f.getName());
      }
   },
   UPPER_CAMEL_CASE_WITH_SPACES {
      @Override
      public String translateName(Field f) {
         return upperCaseFirstLetter(separateCamelCase(f.getName(), " "));
      }
   },
   LOWER_CASE_WITH_UNDERSCORES {
      @Override
      public String translateName(Field f) {
         return separateCamelCase(f.getName(), "_").toLowerCase(Locale.ENGLISH);
      }
   },
   LOWER_CASE_WITH_DASHES {
      @Override
      public String translateName(Field f) {
         return separateCamelCase(f.getName(), "-").toLowerCase(Locale.ENGLISH);
      }
   },
   LOWER_CASE_WITH_DOTS {
      @Override
      public String translateName(Field f) {
         return separateCamelCase(f.getName(), ".").toLowerCase(Locale.ENGLISH);
      }
   };

   FieldNamingPolicy() {
   }

   static String separateCamelCase(String name, String separator) {
      StringBuilder translation = new StringBuilder();
      int i = 0;

      for (int length = name.length(); i < length; i++) {
         char character = name.charAt(i);
         if (Character.isUpperCase(character) && translation.length() != 0) {
            translation.append(separator);
         }

         translation.append(character);
      }

      return translation.toString();
   }

   static String upperCaseFirstLetter(String name) {
      int firstLetterIndex = 0;
      int limit = name.length() - 1;

      while (!Character.isLetter(name.charAt(firstLetterIndex)) && firstLetterIndex < limit) {
         firstLetterIndex++;
      }

      char firstLetter = name.charAt(firstLetterIndex);
      if (Character.isUpperCase(firstLetter)) {
         return name;
      }

      char uppercased = Character.toUpperCase(firstLetter);
      return firstLetterIndex == 0 ? uppercased + name.substring(1) : name.substring(0, firstLetterIndex) + uppercased + name.substring(firstLetterIndex + 1);
   }
}

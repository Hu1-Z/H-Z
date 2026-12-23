package org.enginehub.linbus.format.snbt.impl.reader;

public sealed interface SnbtToken
   permits SnbtToken.CompoundStart,
   SnbtToken.CompoundEnd,
   SnbtToken.ListLikeStart,
   SnbtToken.ListLikeEnd,
   SnbtToken.EntrySeparator,
   SnbtToken.ListTypeSeparator,
   SnbtToken.Separator,
   SnbtToken.Text {
   enum CompoundEnd implements SnbtToken {
      INSTANCE;

      @Override
      public String toString() {
         return "'}'";
      }
   }

   enum CompoundStart implements SnbtToken {
      INSTANCE;

      @Override
      public String toString() {
         return "'{'";
      }
   }

   enum EntrySeparator implements SnbtToken {
      INSTANCE;

      @Override
      public String toString() {
         return "':'";
      }
   }

   enum ListLikeEnd implements SnbtToken {
      INSTANCE;

      @Override
      public String toString() {
         return "']'";
      }
   }

   enum ListLikeStart implements SnbtToken {
      INSTANCE;

      @Override
      public String toString() {
         return "'['";
      }
   }

   enum ListTypeSeparator implements SnbtToken {
      INSTANCE;

      @Override
      public String toString() {
         return "';'";
      }
   }

   enum Separator implements SnbtToken {
      INSTANCE;

      @Override
      public String toString() {
         return "','";
      }
   }

   record Text(boolean quoted, String content) implements SnbtToken {
   }
}

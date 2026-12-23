package com.github.franckyi.databindings.api.event;

import java.util.List;

public interface ObservableListChangeEvent<E> {
   List<ObservableListChangeEvent.ChangeEntry<E>> getAllChanged();

   List<ObservableListChangeEvent.SimpleChangeEntry<E>> getAdded(boolean var1);

   List<ObservableListChangeEvent.SimpleChangeEntry<E>> getRemoved(boolean var1);

   List<ObservableListChangeEvent.ChangeEntry<E>> getReplaced();

   interface ChangeEntry<E> {
      int getIndex();

      E getOldValue();

      E getNewValue();

      default boolean wasAdded() {
         return this.getOldValue() == null && this.getNewValue() != null;
      }

      default boolean wasAddedOrReplaced() {
         return this.wasAdded() || this.wasReplaced();
      }

      default boolean wasRemoved() {
         return this.getOldValue() != null && this.getNewValue() == null;
      }

      default boolean wasRemovedOrReplaced() {
         return this.wasRemoved() || this.wasReplaced();
      }

      default boolean wasReplaced() {
         return this.getOldValue() != null && this.getNewValue() != null;
      }
   }

   interface SimpleChangeEntry<E> {
      int getIndex();

      E getValue();
   }
}

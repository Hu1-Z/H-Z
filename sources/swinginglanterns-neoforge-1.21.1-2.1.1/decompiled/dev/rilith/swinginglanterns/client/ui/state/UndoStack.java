package dev.rilith.swinginglanterns.client.ui.state;

import dev.rilith.swinginglanterns.client.ui.schema.Binding;
import dev.rilith.swinginglanterns.client.ui.schema.Translator;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;

public final class UndoStack {
   public static final int CAPACITY = 100;
   private final int capacity;
   private final ArrayDeque<UndoStack.Entry> undo = new ArrayDeque<>();
   private final ArrayDeque<UndoStack.Entry> redo = new ArrayDeque<>();

   public UndoStack() {
      this(100);
   }

   public UndoStack(int capacity) {
      if (capacity < 1) {
         throw new IllegalArgumentException("capacity must be at least 1, was " + capacity);
      }

      this.capacity = capacity;
   }

   public void push(UndoStack.Entry entry) {
      Objects.requireNonNull(entry, "entry");
      this.redo.clear();
      this.undo.push(entry);

      while (this.undo.size() > this.capacity) {
         this.undo.removeLast();
      }
   }

   public boolean canUndo() {
      return !this.undo.isEmpty();
   }

   public boolean canRedo() {
      return !this.redo.isEmpty();
   }

   public UndoStack.Entry peekUndo() {
      return this.undo.peek();
   }

   public UndoStack.Entry peekRedo() {
      return this.redo.peek();
   }

   public UndoStack.Entry undo() {
      UndoStack.Entry entry = this.undo.poll();
      if (entry != null) {
         this.redo.push(entry);
      }

      return entry;
   }

   public UndoStack.Entry redo() {
      UndoStack.Entry entry = this.redo.poll();
      if (entry != null) {
         this.undo.push(entry);
      }

      return entry;
   }

   public void clearRedo() {
      this.redo.clear();
   }

   public void clear() {
      this.undo.clear();
      this.redo.clear();
   }

   public int size() {
      return this.undo.size();
   }

   public int redoSize() {
      return this.redo.size();
   }

   public int capacity() {
      return this.capacity;
   }

   public record Entry(Binding.Snapshot before, Binding.Snapshot after, UndoStack.Label label) {
      public Entry {
         Objects.requireNonNull(before, "before");
         Objects.requireNonNull(after, "after");
         Objects.requireNonNull(label, "label");
      }
   }

   public record Label(String key, List<String> argKeys) {
      public Label {
         Objects.requireNonNull(key, "key");
         argKeys = List.copyOf(argKeys);
      }

      public static UndoStack.Label of(String key, String... argKeys) {
         return new UndoStack.Label(key, List.of(argKeys));
      }

      public String text(Translator tr) {
         Object[] args = new Object[this.argKeys.size()];

         for (int i = 0; i < args.length; i++) {
            args[i] = tr.tr(this.argKeys.get(i));
         }

         return tr.tr(this.key, args);
      }
   }
}

package fi.dy.masa.malilib.config.options.table;

import fi.dy.masa.malilib.config.options.table.type.BooleanEntry;
import fi.dy.masa.malilib.config.options.table.type.DoubleEntry;
import fi.dy.masa.malilib.config.options.table.type.Entry;
import fi.dy.masa.malilib.config.options.table.type.IntegerEntry;
import fi.dy.masa.malilib.config.options.table.type.LabelEntry;
import fi.dy.masa.malilib.config.options.table.type.StringEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record TableRow(List<Entry> list) {
   public TableRow() {
      this(new ArrayList<>());
   }

   public TableRow(Entry... objs) {
      this(new ArrayList<>());
      Collections.addAll(this.list, objs);
   }

   public static TableRow of(Entry... entries) {
      TableRow tableRow = new TableRow();

      for (Entry entry : entries) {
         tableRow.add(entry);
      }

      return tableRow;
   }

   public static TableRow of(Object... entries) {
      TableRow tableRow = new TableRow();

      for (Object entry : entries) {
         switch (entry) {
            case String s:
               tableRow.add(new StringEntry(s));
               break;
            case Integer i:
               tableRow.add(new IntegerEntry(i));
               break;
            case Double v:
               tableRow.add(new DoubleEntry(v));
               break;
            case Boolean b:
               tableRow.add(new BooleanEntry(b));
               break;
            case Label l:
               tableRow.add(new LabelEntry(l));
               break;
            case Entry e:
               tableRow.add(e);
               break;
            default:
               throw new IllegalArgumentException("Unsupported entry type: " + entry.getClass().getName());
         }
      }

      return tableRow;
   }

   public void add(Entry entry) {
      this.list.add(entry);
   }

   public Entry get(int index) {
      return this.list.get(index);
   }

   public IntegerEntry getIntEntry(int index) {
      return (IntegerEntry)this.list.get(index);
   }

   public DoubleEntry getDoubleEntry(int index) {
      return (DoubleEntry)this.list.get(index);
   }

   public BooleanEntry getBooleanEntry(int index) {
      return (BooleanEntry)this.list.get(index);
   }

   public StringEntry getStringEntry(int index) {
      return (StringEntry)this.list.get(index);
   }

   public LabelEntry getLabelEntry(int index) {
      return (LabelEntry)this.list.get(index);
   }

   public Integer getInt(int index) {
      return ((IntegerEntry)this.list.get(index)).getValue();
   }

   public Double getDouble(int index) {
      return ((DoubleEntry)this.list.get(index)).getValue();
   }

   public Boolean getBoolean(int index) {
      return ((BooleanEntry)this.list.get(index)).getValue();
   }

   public String getString(int index) {
      return ((StringEntry)this.list.get(index)).getValue();
   }

   public Label getLabel(int index) {
      return ((LabelEntry)this.list.get(index)).getValue();
   }

   @Override
   public boolean equals(Object other) {
      if (other instanceof TableRow(List<Entry> list1)) {
         if (this.list.size() != list1.size()) {
            return false;
         }

         for (int i = 0; i < this.list.size(); i++) {
            if (!this.list.get(i).equals(list1.get(i))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }
}

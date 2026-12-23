package fi.dy.masa.malilib.util.data.tag;

import com.google.common.collect.Lists;
import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.util.data.tag.util.SizeTracker;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;

public class ListData extends BaseData implements ArrayData {
   public static final String TAG_NAME = "TAG_List";
   protected final ArrayList<BaseData> list;

   public ListData() {
      this(new ArrayList<>());
   }

   public ListData(ArrayList<BaseData> list) {
      super(9, "TAG_List");
      this.list = list;
   }

   public int getContainedType() {
      int type = 0;

      for (BaseData entry : this.list) {
         int dataType = entry.type;
         if (type == 0) {
            type = dataType;
         } else if (type != dataType) {
            return 10;
         }
      }

      return type;
   }

   @Override
   public int size() {
      return this.list.size();
   }

   @Override
   public void clear() {
      this.list.clear();
   }

   @Override
   public boolean set(int index, BaseData value) {
      int type = this.getContainedType();
      if (type != 0 && value.type == type) {
         if (index < this.size() && index >= 0) {
            this.list.set(index, value);
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   public boolean add(int index, BaseData value) {
      int type = this.getContainedType();
      if (type != 0 && value.type == type) {
         if (index < this.size() && index >= 0) {
            this.list.add(index, value);
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   public BaseData remove(int index) {
      return index < this.list.size() ? this.list.remove(index) : EmptyData.INSTANCE;
   }

   public boolean add(BaseData entry) {
      int type = this.getContainedType();
      if (type != 0 && entry.getType() != type) {
         return false;
      }

      this.list.add(entry);
      return true;
   }

   public boolean addAll(ListData listData) {
      for (BaseData entry : listData.list) {
         this.add(entry);
      }

      return true;
   }

   @Override
   public BaseData get(int index) {
      return this.list.get(index);
   }

   public byte getByteAt(int index) {
      return this.list.get(index).type == 1 ? ((ByteData)this.list.get(index)).value : 0;
   }

   public short getShortAt(int index) {
      return this.list.get(index).type == 2 ? ((ShortData)this.list.get(index)).value : 0;
   }

   public int getIntAt(int index) {
      return this.list.get(index).type == 3 ? ((IntData)this.list.get(index)).value : 0;
   }

   public long getLongAt(int index) {
      return this.list.get(index).type == 4 ? ((LongData)this.list.get(index)).value : 0L;
   }

   public float getFloatAt(int index) {
      return this.list.get(index).type == 5 ? ((FloatData)this.list.get(index)).value : 0.0F;
   }

   public double getDoubleAt(int index) {
      return this.list.get(index).type == 6 ? ((DoubleData)this.list.get(index)).value : 0.0;
   }

   public CompoundData getCompoundAt(int index) {
      return this.list.get(index).type == 10 ? (CompoundData)this.list.get(index) : new CompoundData();
   }

   public ListData copy() {
      ListData copy = new ListData();

      for (BaseData data : this.list) {
         copy.list.add(data.copy());
      }

      return copy;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder("[");

      for (int i = 0; i < this.list.size(); i++) {
         if (i != 0) {
            sb.append(',');
         }

         sb.append(this.list.get(i).toString());
      }

      return sb.append(']').toString();
   }

   @Override
   public void write(DataOutput output) throws IOException {
      int containedType = this.list.isEmpty() ? 0 : this.getContainedType();
      int listSize = this.list.size();
      output.writeByte(containedType);
      output.writeInt(listSize);

      for (int i = 0; i < listSize; i++) {
         this.list.get(i).write(output);
      }
   }

   public static ListData read(DataInput input, int depth, SizeTracker sizeTracker) throws IOException {
      if (depth > 512) {
         throw new IOException("Tried to read NBT tag with too high complexity, depth > 512");
      }

      int tagType = input.readByte();
      int len = input.readInt();
      sizeTracker.increment(5);
      if (tagType == 0 && len > 0) {
         throw new IOException("ListData of type TAG_End");
      }

      ArrayList<BaseData> list = Lists.newArrayListWithCapacity(len);

      for (int i = 0; i < len; i++) {
         BaseData data;
         try {
            data = BaseData.createTag(tagType, input, depth + 1, sizeTracker);
         } catch (IOException e) {
            MaLiLib.LOGGER.warn("Failed to read data for list member at index {}", i);
            throw e;
         }

         if (data == null) {
            throw new IOException("ListData: Failed to read entry at index " + i);
         }

         list.add(data);
      }

      return new ListData(list);
   }
}

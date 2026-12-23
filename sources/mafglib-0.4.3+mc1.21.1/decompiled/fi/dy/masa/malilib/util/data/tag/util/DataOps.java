package fi.dy.masa.malilib.util.data.tag.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.RecordBuilder.AbstractStringBuilder;
import fi.dy.masa.malilib.util.data.tag.ArrayData;
import fi.dy.masa.malilib.util.data.tag.BaseData;
import fi.dy.masa.malilib.util.data.tag.ByteArrayData;
import fi.dy.masa.malilib.util.data.tag.ByteData;
import fi.dy.masa.malilib.util.data.tag.CompoundData;
import fi.dy.masa.malilib.util.data.tag.DoubleData;
import fi.dy.masa.malilib.util.data.tag.EmptyData;
import fi.dy.masa.malilib.util.data.tag.FloatData;
import fi.dy.masa.malilib.util.data.tag.IntArrayData;
import fi.dy.masa.malilib.util.data.tag.IntData;
import fi.dy.masa.malilib.util.data.tag.ListData;
import fi.dy.masa.malilib.util.data.tag.LongArrayData;
import fi.dy.masa.malilib.util.data.tag.LongData;
import fi.dy.masa.malilib.util.data.tag.ShortData;
import fi.dy.masa.malilib.util.data.tag.StringData;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;

public class DataOps implements DynamicOps<BaseData> {
   public static final DataOps INSTANCE = new DataOps();

   private DataOps() {
   }

   public BaseData empty() {
      return EmptyData.INSTANCE;
   }

   public BaseData emptyList() {
      return new ListData();
   }

   public BaseData emptyMap() {
      return new CompoundData();
   }

   @Override
   public String toString() {
      return "DATA";
   }

   public <U> U convertTo(DynamicOps<U> ops, BaseData data) {
      return (U)(switch (data.getType()) {
         case 0 -> (Object)ops.empty();
         case 1 -> (Object)ops.createByte(((ByteData)data).value);
         case 2 -> (Object)ops.createShort(((ShortData)data).value);
         case 3 -> (Object)ops.createInt(((IntData)data).value);
         case 4 -> (Object)ops.createLong(((LongData)data).value);
         case 5 -> (Object)ops.createFloat(((FloatData)data).value);
         case 6 -> (Object)ops.createDouble(((DoubleData)data).value);
         case 7 -> (Object)ops.createByteList(ByteBuffer.wrap(((ByteArrayData)data).value));
         case 8 -> (Object)ops.createString(((StringData)data).value);
         case 9 -> (Object)this.convertList(ops, data);
         case 10 -> (Object)this.convertMap(ops, data);
         case 11 -> (Object)ops.createIntList(Arrays.stream(((IntArrayData)data).value));
         case 12 -> (Object)ops.createLongList(Arrays.stream(((LongArrayData)data).value));
         default -> throw new RuntimeException("(DataOps) Invalid data type: " + data.getType());
      });
   }

   public BaseData createNumeric(Number number) {
      return new DoubleData(number.doubleValue());
   }

   public DataResult<Number> getNumberValue(BaseData data) {
      return data.asNumber().<DataResult<Number>>map(DataResult::success).orElseGet(() -> DataResult.error(() -> "(DataOps) Not a number: " + data.toString()));
   }

   public Number getNumberValue(BaseData data, Number defaultValue) {
      DataResult<Number> result = this.getNumberValue(data);
      return result.hasResultOrPartial() ? (Number)result.getPartialOrThrow() : defaultValue;
   }

   public BaseData createByte(byte value) {
      return new ByteData(value);
   }

   public BaseData createShort(short value) {
      return new ShortData(value);
   }

   public BaseData createInt(int value) {
      return new IntData(value);
   }

   public BaseData createLong(long value) {
      return new LongData(value);
   }

   public BaseData createFloat(float value) {
      return new FloatData(value);
   }

   public BaseData createDouble(double value) {
      return new DoubleData(value);
   }

   public BaseData createBoolean(boolean value) {
      return new ByteData((byte)(value ? 1 : 0));
   }

   public DataResult<Boolean> getBooleanValue(BaseData data) {
      if (data.getType() == 1) {
         byte value = ((ByteData)data).value;
         if (value == 0 || value == 1) {
            return DataResult.success(value == 1);
         }
      }

      return DataResult.error(() -> "(DataOps) Not a boolean: " + data.toString());
   }

   public BaseData createString(String s) {
      return new StringData(s);
   }

   public DataResult<String> getStringValue(BaseData data) {
      return data.getType() == 8 ? DataResult.success(((StringData)data).value) : DataResult.error(() -> "(DataOps) Not a string: " + data.toString());
   }

   public DataResult<BaseData> mergeToList(BaseData data, BaseData entry) {
      return createArrayFactory(data)
         .map(factory -> DataResult.success(factory.accept(entry).result()))
         .orElseGet(() -> DataResult.error(() -> "(DataOps) Not a list: " + data.toString()));
   }

   public DataResult<BaseData> mergeToList(BaseData data, List<BaseData> entry) {
      return createArrayFactory(data)
         .map(factory -> DataResult.success(factory.acceptAll(entry).result()))
         .orElseGet(() -> DataResult.error(() -> "(DataOps) Not a list: " + data.toString()));
   }

   public DataResult<BaseData> mergeToMap(BaseData data, BaseData key, BaseData entry) {
      if (data.getType() != 10 && data.getType() != 0) {
         return DataResult.error(() -> "(DataOps) Not a Map: " + data.toString());
      } else if (key.getType() == 8) {
         String keyValue = ((StringData)key).value;
         CompoundData compoundData = data instanceof CompoundData comp ? comp.copy() : new CompoundData();
         compoundData.put(keyValue, entry);
         return DataResult.success(compoundData);
      } else {
         return DataResult.error(() -> "(DataOps) Not a String key: " + key.toString());
      }
   }

   public DataResult<BaseData> mergeToMap(BaseData data, MapLike<BaseData> mapLike) {
      if (data.getType() != 10 && data.getType() != 0) {
         return DataResult.error(() -> "(DataOps) Not a Map: " + data.toString());
      }

      Iterator<Pair<BaseData, BaseData>> iter = mapLike.entries().iterator();
      if (!iter.hasNext()) {
         return data == this.empty() ? DataResult.success(this.emptyMap()) : DataResult.success(data);
      }

      CompoundData compoundData = data instanceof CompoundData comp ? comp.copy() : new CompoundData();
      List<BaseData> list = new ArrayList<>();
      iter.forEachRemaining(pair -> {
         BaseData entry = (BaseData)pair.getFirst();
         if (entry.getType() == 8) {
            compoundData.put(((StringData)pair.getFirst()).value, (BaseData)pair.getSecond());
         } else {
            list.add(entry);
         }
      });
      return !list.isEmpty()
         ? DataResult.error(() -> "(DataOps) Some keys are not strings: " + list.toString(), compoundData)
         : DataResult.success(compoundData);
   }

   public DataResult<BaseData> mergeToMap(BaseData data, Map<BaseData, BaseData> map) {
      if (data.getType() != 10 && data.getType() != 0) {
         return DataResult.error(() -> "(DataOps) Not a Map: " + data.toString());
      }

      if (map.isEmpty()) {
         return data == this.empty() ? DataResult.success(this.emptyMap()) : DataResult.success(data);
      }

      CompoundData compoundData = data instanceof CompoundData comp ? comp.copy() : new CompoundData();
      List<BaseData> list = new ArrayList<>();

      for (Entry<BaseData, BaseData> entry : map.entrySet()) {
         BaseData key = entry.getKey();
         if (key.getType() == 8) {
            compoundData.put(((StringData)key).value, entry.getValue());
         } else {
            list.add(key);
         }
      }

      return !list.isEmpty()
         ? DataResult.error(() -> "(DataOps) Some keys are not strings: " + list.toString(), compoundData)
         : DataResult.success(compoundData);
   }

   public DataResult<Stream<Pair<BaseData, BaseData>>> getMapValues(BaseData data) {
      return data.getType() == 10
         ? DataResult.success(((CompoundData)data).entrySet().stream().map(ent -> Pair.of(this.createString(ent.getKey()), ent.getValue())))
         : DataResult.error(() -> "(DataOps) Not a Map: " + data.toString());
   }

   public DataResult<Consumer<BiConsumer<BaseData, BaseData>>> getMapEntries(BaseData data) {
      return data.getType() == 10 ? DataResult.success((Consumer<BiConsumer>)biCons -> {
         for (Entry<String, BaseData> entry : ((CompoundData)data).entrySet()) {
            biCons.accept(this.createString(entry.getKey()), entry.getValue());
         }
      }) : DataResult.error(() -> "(DataOps) Not a Map: " + data.toString());
   }

   public DataResult<MapLike<BaseData>> getMap(BaseData data) {
      if (data.getType() == 10) {
         final CompoundData comp = (CompoundData)data;
         return DataResult.success(new MapLike<BaseData>() {
            @Nullable
            public BaseData get(BaseData key) {
               if (key.getType() == 8) {
                  return comp.getData(((StringData)key).value).orElse(null);
               } else {
                  throw new RuntimeException("(DataOps) Key is not a string: " + key.toString());
               }
            }

            @Nullable
            public BaseData get(String key) {
               return comp.getData(key).orElse(null);
            }

            public Stream<Pair<BaseData, BaseData>> entries() {
               return comp.entrySet().stream().map(entry -> Pair.of(DataOps.this.createString(entry.getKey()), entry.getValue()));
            }
         });
      } else {
         return DataResult.error(() -> "(DataOps) Not a Map: " + data.toString());
      }
   }

   public BaseData createMap(Stream<Pair<BaseData, BaseData>> stream) {
      CompoundData data = new CompoundData();
      stream.forEach(pair -> {
         BaseData key = (BaseData)pair.getFirst();
         BaseData value = (BaseData)pair.getSecond();
         if (key.getType() == 8) {
            data.put(((StringData)key).value, value);
         } else {
            throw new RuntimeException("(DataOps) Key is not a string: " + key.toString());
         }
      });
      return data;
   }

   public DataResult<Stream<BaseData>> getStream(BaseData data) {
      return data instanceof ArrayData array ? DataResult.success(array.stream()) : DataResult.error(() -> "(DataOps) Not an Array: " + data.toString());
   }

   public DataResult<Consumer<Consumer<BaseData>>> getList(BaseData data) {
      return data instanceof ArrayData array ? DataResult.success(array::forEach) : DataResult.error(() -> "(DataOps) Not a List: " + data.toString());
   }

   public BaseData createList(Stream<BaseData> stream) {
      return new ListData(stream.collect(Util.toMutableList()));
   }

   public DataResult<ByteBuffer> getByteBuffer(BaseData data) {
      return data.getType() == 7 ? DataResult.success(ByteBuffer.wrap(((ByteArrayData)data).value)) : super.getByteBuffer(data);
   }

   public BaseData createByteList(ByteBuffer buf) {
      ByteBuffer buffer = buf.duplicate().clear();
      byte[] bs = new byte[buf.capacity()];
      buffer.get(0, bs, 0, bs.length);
      return new ByteArrayData(bs);
   }

   public DataResult<IntStream> getIntStream(BaseData data) {
      return data.getType() == 11 ? DataResult.success(Arrays.stream(((IntArrayData)data).value)) : super.getIntStream(data);
   }

   public BaseData createIntList(IntStream stream) {
      return new IntArrayData(stream.toArray());
   }

   public DataResult<LongStream> getLongStream(BaseData data) {
      return data.getType() == 12 ? DataResult.success(Arrays.stream(((LongArrayData)data).value)) : super.getLongStream(data);
   }

   public BaseData createLongList(LongStream stream) {
      return new LongArrayData(stream.toArray());
   }

   public RecordBuilder<BaseData> mapBuilder() {
      return new DataOps.Builder();
   }

   @Nullable
   public BaseData remove(BaseData data, String key) {
      return data.getType() == 10 ? ((CompoundData)data).getData(key).orElse(null) : null;
   }

   private static Optional<DataOps.ArrayFactory> createArrayFactory(BaseData data) {
      if (data.getType() == 0) {
         return Optional.of(new DataOps.GenericArrayFactory());
      } else if (data.getType() == 9) {
         return Optional.of(new DataOps.GenericArrayFactory((ListData)data));
      } else if (data.getType() == 7) {
         return Optional.of(new DataOps.ByteArrayFactory(((ByteArrayData)data).value));
      } else if (data.getType() == 11) {
         return Optional.of(new DataOps.IntArrayFactory(((IntArrayData)data).value));
      } else {
         return data.getType() == 12 ? Optional.of(new DataOps.LongArrayFactory(((LongArrayData)data).value)) : Optional.empty();
      }
   }

   private interface ArrayFactory {
      DataOps.ArrayFactory accept(BaseData var1);

      default DataOps.ArrayFactory acceptAll(Iterable<BaseData> iterable) {
         DataOps.ArrayFactory listFactory = this;

         for (BaseData data : iterable) {
            listFactory = listFactory.accept(data);
         }

         return listFactory;
      }

      default DataOps.ArrayFactory acceptAll(Stream<BaseData> stream) {
         return this.acceptAll(stream::iterator);
      }

      BaseData result();
   }

   private class Builder extends AbstractStringBuilder<BaseData, CompoundData> {
      protected Builder() {
         super(DataOps.this);
      }

      protected CompoundData initBuilder() {
         return new CompoundData();
      }

      protected CompoundData append(String key, BaseData value, CompoundData data) {
         data.put(key, value);
         return data;
      }

      protected DataResult<BaseData> build(CompoundData data, BaseData prefix) {
         if (prefix != null && prefix.getType() != 0) {
            if (prefix.getType() != 10) {
               return DataResult.error(() -> "(DataOps) Not a map: " + prefix.toString());
            }

            CompoundData result = ((CompoundData)prefix).copy();

            for (Entry<String, BaseData> entry : data.entrySet()) {
               result.put(entry.getKey(), entry.getValue().copy());
            }

            return DataResult.success(result);
         } else {
            return DataResult.success(data);
         }
      }
   }

   private static class ByteArrayFactory implements DataOps.ArrayFactory {
      private final ByteArrayList values = new ByteArrayList();

      public ByteArrayFactory(byte[] bs) {
         this.values.addElements(0, bs);
      }

      @Override
      public DataOps.ArrayFactory accept(BaseData data) {
         if (data.getType() == 1) {
            this.values.add(((ByteData)data).value);
            return this;
         } else {
            return new DataOps.GenericArrayFactory(this.values).accept(data);
         }
      }

      @Override
      public BaseData result() {
         return new ByteArrayData(this.values.toByteArray());
      }
   }

   private static class GenericArrayFactory implements DataOps.ArrayFactory {
      private final ListData listData = new ListData();

      public GenericArrayFactory() {
      }

      public GenericArrayFactory(ListData listData) {
         this.listData.add(listData);
      }

      public GenericArrayFactory(IntArrayList list) {
         list.forEach(i -> this.listData.add(new IntData(i)));
      }

      public GenericArrayFactory(ByteArrayList list) {
         list.forEach(b -> this.listData.add(new ByteData(b)));
      }

      public GenericArrayFactory(LongArrayList list) {
         list.forEach(l -> this.listData.add(new LongData(l)));
      }

      @Override
      public DataOps.ArrayFactory accept(BaseData data) {
         this.listData.add(data);
         return this;
      }

      @Override
      public BaseData result() {
         return this.listData;
      }
   }

   private static class IntArrayFactory implements DataOps.ArrayFactory {
      private final IntArrayList values = new IntArrayList();

      public IntArrayFactory(int[] is) {
         this.values.addElements(0, is);
      }

      @Override
      public DataOps.ArrayFactory accept(BaseData data) {
         if (data.getType() == 3) {
            this.values.add(((IntData)data).value);
            return this;
         } else {
            return new DataOps.GenericArrayFactory(this.values).accept(data);
         }
      }

      @Override
      public BaseData result() {
         return new IntArrayData(this.values.toIntArray());
      }
   }

   private static class LongArrayFactory implements DataOps.ArrayFactory {
      private final LongArrayList values = new LongArrayList();

      public LongArrayFactory(long[] ls) {
         this.values.addElements(0, ls);
      }

      @Override
      public DataOps.ArrayFactory accept(BaseData data) {
         if (data.getType() == 4) {
            this.values.add(((LongData)data).value);
            return this;
         } else {
            return new DataOps.GenericArrayFactory(this.values).accept(data);
         }
      }

      @Override
      public BaseData result() {
         return new LongArrayData(this.values.toLongArray());
      }
   }
}

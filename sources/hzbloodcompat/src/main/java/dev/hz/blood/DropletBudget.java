package dev.hz.blood;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToDoubleFunction;

/** Retain strongest droplets. Preserve the surviving list's relative order. */
public final class DropletBudget {
    private DropletBudget(){}
    public static <T> void trim(List<T> drops,int limit,ToDoubleFunction<T> volume){
        int excess=drops.size()-Math.max(0,limit);
        if(excess<=0)return;
        List<Integer> indices=new ArrayList<>(drops.size());
        for(int i=0;i<drops.size();i++)indices.add(i);
        indices.sort(Comparator.comparingDouble(i->volume.applyAsDouble(drops.get(i))));
        boolean[] remove=new boolean[drops.size()];
        for(int i=0;i<excess;i++)remove[indices.get(i)]=true;
        int write=0;
        for(int read=0;read<remove.length;read++)if(!remove[read])drops.set(write++,drops.get(read));
        drops.subList(write,drops.size()).clear();
    }
    public static final class Deferred<T>{
        private boolean ticking;
        private final ArrayList<T> pending=new ArrayList<>();
        public void begin(){pending.clear();ticking=true;}
        public boolean offer(T value,int limit){
            if(!ticking)return false;
            if(pending.size()<Math.max(0,limit))pending.add(value);
            return true;
        }
        public List<T> end(){ticking=false;List<T> result=List.copyOf(pending);pending.clear();return result;}
    }
}

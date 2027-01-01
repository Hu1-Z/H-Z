package dev.hz.blood;
import java.util.ArrayList;
import java.util.List;
public final class DropletBudgetTest{
    public static void main(String[] args){
        var list=new ArrayList<Integer>();
        for(int i=0;i<807;i++)list.add(i);
        var queue=new DropletBudget.Deferred<Integer>();
        queue.begin();
        for(int i=list.size()-1;i>=0;i--){
            if(i%3==0){if(!queue.offer(1000+i,600))throw new AssertionError();list.remove(i);}
        }
        // Split children inserted only after the backwards traversal.
        for(int n=0;n<1600;n++)list.add(n);
        DropletBudget.trim(list,600,Integer::doubleValue);
        List<Integer> replay=queue.end();
        if(replay.size()!=269||list.size()!=600||queue.offer(0,600))throw new AssertionError("deferred state");
        list.addAll(replay);DropletBudget.trim(list,600,Integer::doubleValue);
        if(list.size()!=600||list.stream().anyMatch(x->x<1200))throw new AssertionError("volume cap");
        for(int limit:new int[]{50,600,4000}){
            queue.begin();for(int i=0;i<10000;i++)queue.offer(i,limit);
            if(queue.end().size()!=limit)throw new AssertionError("pending cap");
        }
        var stable=new ArrayList<>(List.of(8,1,7,2,6));
        DropletBudget.trim(stable,3,Integer::doubleValue);
        if(!stable.equals(List.of(8,7,6)))throw new AssertionError("ordering");
        System.out.println("Blood flight deferred impact launch, subdivision overflow and cap passed");
    }
}

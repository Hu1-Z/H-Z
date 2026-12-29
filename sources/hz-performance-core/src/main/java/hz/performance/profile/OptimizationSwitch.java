package hz.performance.profile;

import java.nio.file.Path;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.LoggerFactory;

/** A true startup switch: PatchSelector applies no H-Z mixins when disabled. */
public final class OptimizationSwitch {
    public enum Choice {NO,YES}
    private static Path file(){
        try{
            Path config=FMLPaths.CONFIGDIR.get();
            if(config!=null)return config.resolve("hz-performance-disabled.txt");
        }catch(RuntimeException | LinkageError ignored){}
        return Path.of("config","hz-performance-disabled.txt");
    }
    private static final OptimizationSwitchStore STORE=new OptimizationSwitchStore(file());
    private OptimizationSwitch(){}
    public static boolean enabledAtStartup(){
        return !STORE.disabledAtStartup()&&Boolean.parseBoolean(System.getProperty("hz.enabled","true"));
    }
    public static Choice get(){return STORE.requested()?Choice.YES:Choice.NO;}
    public static void set(Choice choice){STORE.request(choice==Choice.YES);}
    public static void save(){
        try{
            STORE.save();
            LoggerFactory.getLogger("H-Z Performance").info("Full optimization disable requested: {}; restart required: {}",STORE.requested(),STORE.restartRequired());
        }catch(java.io.IOException e){
            LoggerFactory.getLogger("H-Z Performance").error("Could not save optimization startup switch",e);
        }
    }
}

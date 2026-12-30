package dev.hz.undead;

/** Server-side UI request validation, using RegionData's command-equivalent rules. */
final class RegionEdit {
    record Result(boolean success,String status){}
    static Result apply(RegionData region,RegionCommands.Selection sel,RegionNetwork.Action action,String id,int value){
        return switch(action){
            case REFRESH,POPULATION -> new Result(true,"");
            case CREATE -> {
                if(sel.a()==null||sel.b()==null)yield new Result(false,"need_points");
                if(!preset(value))yield new Result(false,"invalid");
                yield result(region.add(id,sel.a(),sel.b(),Preset.values()[value]),"created","invalid_create");
            }
            case DELETE -> result(region.remove(id),"deleted","unknown");
            case PRESET -> result(preset(value)&&region.setPreset(id,Preset.values()[value]),"saved","invalid");
            case DENSITY -> result(region.setDensity(id,value),"saved","invalid_density");
            case SIEGE -> result((value==0||value==1)&&region.setSiege(id,value==1),"saved","invalid_siege");
            case POS1,POS2 -> new Result(false,"invalid");
        };
    }
    private static boolean preset(int n){return n>=0&&n<Preset.values().length;}
    private static Result result(boolean success,String yes,String no){return new Result(success,success?yes:no);}
}

package com.c2h6s.etshtinker.interfaces;

import com.c2h6s.etshtinker.util.Vector2i;

import java.util.Map;

public interface IIonizedCannonLevelModuleItem extends IIonizedCannonModuleItem {
    Map<Vector2i,Integer> getBoostLevelMap();
    Map<Vector2i,Integer> getBoostLevelMap(int rotation);
    boolean canRotate();
    @Override
    default IIonizedCannonModule getModule(){
        return LEVEL_MODULE;
    }
    IIonizedCannonModule LEVEL_MODULE = () -> false;
    IIonizedCannonModule LEVEL_MODULE_UNIQUE = () -> true;
}

package com.c2h6s.etshtinker.interfaces;

public interface IIonizedCannonBoostModuleItem extends IIonizedCannonModuleItem{
    IIonizedCannonBoostModule getBoostModule();
    default IIonizedCannonModule getModule(){
        return getBoostModule();
    }
}

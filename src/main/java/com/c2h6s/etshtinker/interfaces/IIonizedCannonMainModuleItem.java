package com.c2h6s.etshtinker.interfaces;

public interface IIonizedCannonMainModuleItem extends IIonizedCannonModuleItem {
    IIonizedCannonMainModule getMainModule();
    @Override
    default IIonizedCannonModule getModule(){
        return this.getMainModule();
    }
}

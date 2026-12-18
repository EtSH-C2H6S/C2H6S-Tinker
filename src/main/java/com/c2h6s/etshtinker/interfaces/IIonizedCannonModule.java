package com.c2h6s.etshtinker.interfaces;

public interface IIonizedCannonModule {
    boolean isUnique();

    static IIonizedCannonModule create(boolean isUnique){
        return () -> isUnique;
    }
}

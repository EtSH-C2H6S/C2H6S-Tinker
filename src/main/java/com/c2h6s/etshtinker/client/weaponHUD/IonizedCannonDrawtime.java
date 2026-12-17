package com.c2h6s.etshtinker.client.weaponHUD;

public class IonizedCannonDrawtime {
    public static float percentage;

    public static void setPercentage(float f){
        percentage =f;
    }
    public static float getPercentage(){
        return percentage;
    }


    public static float reloadingPercentage;
    public static int bulletRemains;

    public static int getBulletRemains() {
        return bulletRemains;
    }
    public static void setBulletRemains(int bulletRemains) {
        IonizedCannonDrawtime.bulletRemains = bulletRemains;
    }

    public static float getReloadingPercentage() {
        return reloadingPercentage;
    }
    public static void setReloadingPercentage(float reloadingPercentage) {
        IonizedCannonDrawtime.reloadingPercentage = reloadingPercentage;
    }



}

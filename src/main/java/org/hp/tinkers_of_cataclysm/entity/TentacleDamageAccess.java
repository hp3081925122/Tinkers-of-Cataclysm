package org.hp.tinkers_of_cataclysm.entity;

public interface TentacleDamageAccess {
    void toc$setTentacleDamage(float damage);

    float toc$getTentacleDamage();

    void toc$setLaunchDelayTicks(int ticks);

    void toc$setBypassInitialInvuln(boolean bypass);

    boolean toc$shouldBypassInitialInvuln();
}

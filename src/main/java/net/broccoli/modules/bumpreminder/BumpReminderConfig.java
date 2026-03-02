package net.broccoli.modules.bumpreminder;

public enum BumpReminderConfig {

    BUMPREMINDER_ROLEID("1474928147332862165");

    private String id;

    private BumpReminderConfig(String id) {
        this.id = id;
    }

    public String getID() {
        return id;
    }
}

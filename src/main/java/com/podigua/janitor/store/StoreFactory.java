package com.podigua.janitor.store;

public class StoreFactory {
    private static CleanStore CLEAN_STORE;
    private static SyncStore SYNC_STORE;
    private static SettingStore SETTING_STORE;

    public static CleanStore clean() {
        if (CLEAN_STORE == null) {
            CLEAN_STORE = new CleanStore();
        }
        return CLEAN_STORE;
    }
    public static SyncStore sync() {
        if (SYNC_STORE == null) {
            SYNC_STORE = new SyncStore();
        }
        return SYNC_STORE;
    }

    public static SettingStore setting() {
        if (SETTING_STORE == null) {
            SETTING_STORE = new SettingStore();
        }
        return SETTING_STORE;
    }
}

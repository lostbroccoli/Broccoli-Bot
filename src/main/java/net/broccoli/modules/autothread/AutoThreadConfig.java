package net.broccoli.modules.autothread;

import java.util.List;

public enum AutoThreadConfig {

    AUTOTHREAD_CHANNEL(List.of("1473626980070195334", "1473625428857065494", "1473628271357988864"));

    private List<String> list;

    private AutoThreadConfig(List<String> id) {
        this.list = id;
    }

    public List<String> getList() {
        return list;
    }
}

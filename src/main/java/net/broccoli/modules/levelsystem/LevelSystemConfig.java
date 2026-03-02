package net.broccoli.modules.levelsystem;

import java.util.List;

public enum LevelSystemConfig {

    //IGNORED_CHANNEL(List.of("1473626980070195334", "1473625428857065494", "1473628271357988864"));

    CRUMBS_COUNT(3);

    private int standardcrumbs;
    private List<String> list;

    private LevelSystemConfig(int standardcrumbs) {
        this.standardcrumbs = standardcrumbs;
    }

    private LevelSystemConfig(List<String> id) {
        this.list = id;
    }

    public List<String> getIgnoredChannelList() {
        return list;
    }

    public int getStandardcrumbs() {
        return standardcrumbs;
    }
}

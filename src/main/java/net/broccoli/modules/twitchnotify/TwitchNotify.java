package net.broccoli.modules.twitchnotify;

import java.util.List;

public class TwitchNotify {

    private String serverid;
    private String channelid;
    private List<String> creatornames;

    public TwitchNotify(String serverid, String channelid, List<String> creatornames) {
        this.serverid = serverid;
        this.channelid = channelid;
        this.creatornames = creatornames;
    }

    public String getServerid() {
        return serverid;
    }

    public void setServerid(String serverid) {
        this.serverid = serverid;
    }

    public String getChannelid() {
        return channelid;
    }

    public void setChannelid(String channelid) {
        this.channelid = channelid;
    }

    public List<String> getCreatornames() {
        return creatornames;
    }

    public void setCreatornames(List<String> creatornames) {
        this.creatornames = creatornames;
    }
}

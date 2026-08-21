package net.broccoli.modules.levelsystem;

import java.util.List;

public class LevelSystem {

    private String serverid;
    private String channel;
    private String title;
    private String desc;
    private String colorcode;
    private List<String> teamroles;

    public LevelSystem(String serverid, String channel, String title, String desc, String colorcode, List<String> teamroles) {
        this.serverid = serverid;
        this.channel = channel;
        this.title = title;
        this.desc = desc;
        this.colorcode = colorcode;
        this.teamroles = teamroles;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getColorcode() {
        return colorcode;
    }

    public void setColorcode(String colorcode) {
        this.colorcode = colorcode;
    }

    public List<String> getTeamroles() {
        return teamroles;
    }

    public void setTeamroles(List<String> teamroles) {
        this.teamroles = teamroles;
    }

    public String getServerid() {
        return serverid;
    }

    public void setServerid(String serverid) {
        this.serverid = serverid;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }
}

package net.broccoli.modules.jointocreate;

import java.util.List;

public class JoinToCreate {

    private String category;
    private String serverid;
    private String channelid;
    private int slotcount;
    private List<String> teamroles;

    public int getSlotcount() {
        return slotcount;
    }

    public void setSlotcount(int slotcount) {
        this.slotcount = slotcount;
    }

    public String getChannelid() {
        return channelid;
    }

    public void setChannelid(String channelid) {
        this.channelid = channelid;
    }

    public JoinToCreate(String serverid, String category, String channelid, int slotcount, List<String> teamroles) {
        this.category = category;
        this.serverid = serverid;
        this.channelid = channelid;
        this.slotcount = slotcount;
        this.teamroles = teamroles;
    }

    public List<String> getTeamroles() {
        return teamroles;
    }

    public void setTeamroles(List<String> teamroles) {
        this.teamroles = teamroles;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}

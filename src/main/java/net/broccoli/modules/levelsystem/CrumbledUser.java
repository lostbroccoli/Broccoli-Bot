package net.broccoli.modules.levelsystem;

public class CrumbledUser {

    private String serverid;
    private String userid;
    private Long crumbles;
    private String purchased_colorroles;

    public CrumbledUser(String serverid, String userid, Long crumbles, String purchased_colorroles) {
        this.serverid = serverid;
        this.userid = userid;
        this.crumbles = crumbles;
        this.purchased_colorroles = purchased_colorroles;
    }

    public String getServerid() {
        return serverid;
    }

    public void setServerid(String serverid) {
        this.serverid = serverid;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public Long getCrumbles() {
        return crumbles;
    }

    public void setCrumbles(Long crumbles) {
        this.crumbles = crumbles;
    }

    public String getPurchased_colorroles() {
        return purchased_colorroles;
    }

    public void setPurchased_colorroles(String purchased_colorroles) {
        this.purchased_colorroles = purchased_colorroles;
    }
}

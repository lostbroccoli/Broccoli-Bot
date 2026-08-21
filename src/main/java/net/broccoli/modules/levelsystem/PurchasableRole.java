package net.broccoli.modules.levelsystem;

public class PurchasableRole {

    private String serverid;
    private String roleid;
    private Long price;

    public PurchasableRole(String serverid, String roleid, Long price) {
        this.serverid = serverid;
        this.roleid = roleid;
        this.price = price;
    }

    public String getServerid() {
        return serverid;
    }

    public void setServerid(String serverid) {
        this.serverid = serverid;
    }

    public String getRoleid() {
        return roleid;
    }

    public void setRoleid(String roleid) {
        this.roleid = roleid;
    }

    public Long getPrice() {
        return price;
    }

    public void setPrice(Long price) {
        this.price = price;
    }
}

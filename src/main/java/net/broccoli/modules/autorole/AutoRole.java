package net.broccoli.modules.autorole;

import java.util.List;

public class AutoRole {

    private String serverid;
    private String roleid;

    public AutoRole(String serverid, String roleid) {
        this.serverid = serverid;
        this.roleid = roleid;
    }

    public String getServerid() {
        return serverid;
    }

    public void setServerid(String serverid) {
        this.serverid = serverid;
    }

    public String getRole() {
        return roleid;
    }

    public void setRoleID(String roleid) {
        this.roleid = roleid;
    }
}

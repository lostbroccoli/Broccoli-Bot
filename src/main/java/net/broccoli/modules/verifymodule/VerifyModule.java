package net.broccoli.modules.verifymodule;

import java.util.List;

public class VerifyModule {

    private String serverid;
    private String colorcode;
    private String paneltitle;
    private String paneldesc;
    private String panelchannel;
    private String ticketcategory;
    private String ticketlog;
    private List<String> roleids;
    private String verifiedrole;

    public void setServerid(String serverid) {
        this.serverid = serverid;
    }

    public void setColorcode(String colorcode) {
        this.colorcode = colorcode;
    }

    public void setPaneltitle(String paneltitle) {
        this.paneltitle = paneltitle;
    }

    public void setPaneldesc(String paneldesc) {
        this.paneldesc = paneldesc;
    }

    public void setPanelchannel(String panelchannel) {
        this.panelchannel = panelchannel;
    }

    public void setTicketcategory(String ticketcategory) {
        this.ticketcategory = ticketcategory;
    }

    public void setTicketlog(String ticketlog) {
        this.ticketlog = ticketlog;
    }

    public void setRoleids(List<String> roleids) {
        this.roleids = roleids;
    }

    public void setVerifiedrole(String verifiedrole) {
        this.verifiedrole = verifiedrole;
    }

    public String getServerid() {
        return serverid;
    }

    public String getColorcode() {
        return colorcode;
    }

    public String getPaneltitle() {
        return paneltitle;
    }

    public String getPaneldesc() {
        return paneldesc;
    }

    public String getPanelchannel() {
        return panelchannel;
    }

    public String getTicketcategory() {
        return ticketcategory;
    }

    public String getTicketlog() {
        return ticketlog;
    }

    public List<String> getRoleids() {
        return roleids;
    }

    public String getVerifiedrole() {
        return verifiedrole;
    }

    public VerifyModule(String serverid, String colorcode, String paneltitle, String paneldesc, String panelchannel, String ticketcategory, String ticketlog, List<String> roleids, String verifiedrole) {
        this.serverid = serverid;
        this.colorcode = colorcode;
        this.paneltitle = paneltitle;
        this.paneldesc = paneldesc;
        this.panelchannel = panelchannel;
        this.ticketcategory = ticketcategory;
        this.ticketlog = ticketlog;
        this.roleids = roleids;
        this.verifiedrole = verifiedrole;
    }
}

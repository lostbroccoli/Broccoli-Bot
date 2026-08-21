package net.broccoli.modules.bumpreminder;

import java.util.List;

public class BumpRemind {

    private String serverid;
    private String colorcode;
    private String paneltitle;
    private String paneldesc;
    private String bumpchannel;
    private String pingrole;
    private Long time;

    public BumpRemind(String serverid, String colorcode, String paneltitle, String paneldesc, String bumpchannel, String pingrole, Long time) {
        this.serverid = serverid;
        this.colorcode = colorcode;
        this.paneltitle = paneltitle;
        this.paneldesc = paneldesc;
        this.bumpchannel = bumpchannel;
        this.pingrole = pingrole;
        this.time = time;
    }

    public String getServerid() {
        return serverid;
    }

    public void setServerid(String serverid) {
        this.serverid = serverid;
    }

    public String getColorcode() {
        return colorcode;
    }

    public void setColorcode(String colorcode) {
        this.colorcode = colorcode;
    }

    public String getPaneltitle() {
        return paneltitle;
    }

    public void setPaneltitle(String paneltitle) {
        this.paneltitle = paneltitle;
    }

    public String getPaneldesc() {
        return paneldesc;
    }

    public void setPaneldesc(String paneldesc) {
        this.paneldesc = paneldesc;
    }

    public String getBumpchannel() {
        return bumpchannel;
    }

    public void setBumpchannel(String bumpchannel) {
        this.bumpchannel = bumpchannel;
    }

    public String getPingrole() {
        return pingrole;
    }

    public void setPingrole(String pingrole) {
        this.pingrole = pingrole;
    }

    public Long getTime() {
        return time;
    }

    public void setTime(Long time) {
        this.time = time;
    }
}

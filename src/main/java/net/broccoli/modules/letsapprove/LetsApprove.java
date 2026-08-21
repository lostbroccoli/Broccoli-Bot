package net.broccoli.modules.letsapprove;

import java.util.List;

public class LetsApprove {

    private String serverid;
    private String colorcode;
    private String votingtitle;
    private String votingdesc;
    private String votingchannel;
    private String reactchannel;
    private List<String> teamroles;
    private String verifiedrole;
    private String unverifiedrole;
    private int pollduration;

    public LetsApprove(String serverid, String colorcode, String votingtitle, String votingdesc, String votingchannel, String reactchannel, List<String> teamroles, String verifiedrole, String unverifiedrole, int pollduration) {
        this.serverid = serverid;
        this.colorcode = colorcode;
        this.votingtitle = votingtitle;
        this.votingdesc = votingdesc;
        this.votingchannel = votingchannel;
        this.reactchannel = reactchannel;
        this.teamroles = teamroles;
        this.verifiedrole = verifiedrole;
        this.unverifiedrole = unverifiedrole;
        this.pollduration = pollduration;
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

    public String getVotingtitle() {
        return votingtitle;
    }

    public void setVotingtitle(String votingtitle) {
        this.votingtitle = votingtitle;
    }

    public String getVotingdesc() {
        return votingdesc;
    }

    public void setVotingdesc(String votingdesc) {
        this.votingdesc = votingdesc;
    }

    public String getVotingchannel() {
        return votingchannel;
    }

    public void setVotingchannel(String votingchannel) {
        this.votingchannel = votingchannel;
    }

    public List<String> getTeamroles() {
        return teamroles;
    }

    public void setTeamroles(List<String> teamroles) {
        this.teamroles = teamroles;
    }

    public String getVerifiedrole() {
        return verifiedrole;
    }

    public void setVerifiedrole(String verifiedrole) {
        this.verifiedrole = verifiedrole;
    }

    public int getPollduration() {
        return pollduration;
    }

    public void setPollduration(int pollduration) {
        this.pollduration = pollduration;
    }

    public String getReactchannel() {
        return reactchannel;
    }

    public void setReactchannel(String reactchannel) {
        this.reactchannel = reactchannel;
    }

    public String getUnverifiedrole() {
        return unverifiedrole;
    }

    public void setUnverifiedrole(String unverifiedrole) {
        this.unverifiedrole = unverifiedrole;
    }
}

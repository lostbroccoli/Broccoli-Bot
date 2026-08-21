package net.broccoli.modules.serverprotection;

import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.util.List;

public class ServerProtection {

    private String serverid;
    private String loggingchannelid;
    private List<String> whitelisted_roles;
    private List<String> whitelisted_users;
    private int account_age_allowed_days;

    public ServerProtection(String serverid, String loggingchannelid, List<String> whitelisted_roles, List<String> whitelisted_users, int account_age_allowed_days) {
        this.serverid = serverid;
        this.loggingchannelid = loggingchannelid;
        this.whitelisted_roles = whitelisted_roles;
        this.whitelisted_users = whitelisted_users;
        this.account_age_allowed_days = account_age_allowed_days;
    }

    public String getServerid() {
        return serverid;
    }

    public void setServerid(String serverid) {
        this.serverid = serverid;
    }

    public String getLoggingchannelid() {
        return loggingchannelid;
    }

    public void setLoggingchannelid(String loggingchannelid) {
        this.loggingchannelid = loggingchannelid;
    }

    public List<String> getWhitelisted_roles() {
        return whitelisted_roles;
    }

    public void setWhitelisted_roles(List<String> whitelisted_roles) {
        this.whitelisted_roles = whitelisted_roles;
    }

    public List<String> getWhitelisted_users() {
        return whitelisted_users;
    }

    public void setWhitelisted_users(List<String> whitelisted_users) {
        this.whitelisted_users = whitelisted_users;
    }

    public int getAccount_age_allowed_days() {
        return account_age_allowed_days;
    }

    public void setAccount_age_allowed_days(int account_age_allowed_days) {
        this.account_age_allowed_days = account_age_allowed_days;
    }
}

package net.broccoli.modules.serverprotection;

import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.mysql.BroccoliData;
import net.broccoli.modules.twitchnotify.TwitchNotify;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class ServerProtectionManager {

    private BroccoliData broccoliData = new BroccoliData();

    public void createTables() {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS serverprotectionmodule(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), loggingchannel VARCHAR(255), whitelisted_roles VARCHAR(255), whitelisted_members VARCHAR(255), account_age_allowed_days BIGINT default 7);");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                statement.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public ServerProtection getServerProtectionModule(String serverid){
        if(!new ModuleManager().getModules(serverid).get("en_serverprotection")) return null;

        Statement statement = null;
        ResultSet set = null;
        ServerProtection serverProtection = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM serverprotectionmodule WHERE serverid = '" + serverid + "';");
            while (set.next()) {
                serverProtection = new ServerProtection(
                        serverid,
                        set.getString("loggingchannel"),
                        List.of(set.getString("whitelisted_roles").split(",")),
                        List.of(set.getString("whitelisted_members").split(",")),
                        set.getInt("account_age_allowed_days"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                set.close();
                statement.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return serverProtection;
    }
}

package net.broccoli.modules.jointocreate;

import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.mysql.BroccoliData;
import net.broccoli.modules.verifymodule.VerifyModule;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class JoinToCreateManager {

    private BroccoliData broccoliData = new BroccoliData();

    public void createTables() {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS jointocreate(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), category VARCHAR(255), channelid VARCHAR(255), standard_slot BIGINT, teamroles VARCHAR(255));");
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

    public JoinToCreate getJoinToCreateModule(String serverid) {
        if (!new ModuleManager().getModules(serverid).get("en_jointocreatesystem")) return null;

        Statement statement = null;
        ResultSet set = null;
        JoinToCreate joinToCreaten = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM jointocreate WHERE serverid = '" + serverid + "';");
            while (set.next()) {
                joinToCreaten = new JoinToCreate(
                        serverid,
                        set.getString("category"),
                        set.getString("channelid"),
                        set.getInt("standard_slot"),
                        List.of(set.getString("teamroles").split(",")));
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
        return joinToCreaten;
    }
}

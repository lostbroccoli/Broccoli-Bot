package net.broccoli.modules.verifymodule;

import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.mysql.BroccoliData;
import net.broccoli.modules.ticketmodule.TicketModule;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.List;

public class VerifyModuleManager {

    private BroccoliData broccoliData = new BroccoliData();

    public void createTables() {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS verifymodule(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), colorcode VARCHAR(255), paneltitle VARCHAR(255), paneldesc VARCHAR(255), panelchannel VARCHAR(255), ticketcategory VARCHAR(255), ticketlog VARCHAR(255), roleids VARCHAR(255), verifiedrole VARCHAR(255));");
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

    public VerifyModule getVerifyModule(String serverid) {
        if(!new ModuleManager().getModules(serverid).get("en_verifysystem")) return null;

        Statement statement = null;
        ResultSet set = null;
        VerifyModule VerifyModule = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM verifymodule WHERE serverid = '" + serverid + "';");
            while (set.next()) {
                VerifyModule = new VerifyModule(
                        serverid,
                        set.getString("colorcode"),
                        set.getString("paneltitle"),
                        set.getString("paneldesc"),
                        set.getString("panelchannel"),
                        set.getString("ticketcategory"),
                        set.getString("ticketlog"),
                        List.of(set.getString("roleids").split(",")),
                        set.getString("verifiedrole"));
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
        return VerifyModule;
    }
}

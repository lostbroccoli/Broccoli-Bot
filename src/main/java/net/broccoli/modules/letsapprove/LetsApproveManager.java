package net.broccoli.modules.letsapprove;

import net.broccoli.modules.mysql.BroccoliData;
import net.broccoli.modules.verifymodule.VerifyModule;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class LetsApproveManager {

    private BroccoliData broccoliData = new BroccoliData();

    public void createTables() {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS letsapprove(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), colorcode VARCHAR(255), votingtitle VARCHAR(255), votingdesc VARCHAR(255), votingchannel VARCHAR(255), reactchannel VARCHAR(255), teamroles VARCHAR(255), verifiedrole VARCHAR(255), unverifiedrole VARCHAR(255), pollduration INT);");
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

    public LetsApprove getLetsApproveSystem(String serverid) {
        Statement statement = null;
        ResultSet set = null;
        LetsApprove letsApprove = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM letsapprove WHERE serverid = '" + serverid + "';");
            while (set.next()) {
                letsApprove = new LetsApprove(
                        serverid,
                        set.getString("colorcode"),
                        set.getString("votingtitle"),
                        set.getString("votingdesc"),
                        set.getString("votingchannel"),
                        set.getString("reactchannel"),
                        List.of(set.getString("teamroles").split(",")),
                        set.getString("verifiedrole"),
                        set.getString("unverifiedrole"),
                        set.getInt("pollduration"));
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
        return letsApprove;
    }
}

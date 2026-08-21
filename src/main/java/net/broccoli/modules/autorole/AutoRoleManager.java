package net.broccoli.modules.autorole;

import net.broccoli.modules.levelsystem.LevelSystem;
import net.broccoli.modules.mysql.BroccoliData;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import javax.management.relation.Role;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AutoRoleManager extends ListenerAdapter {

    private BroccoliData broccoliData = new BroccoliData();

    public void createTables(){
        try {
            Statement statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS autorolesystem(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), role VARCHAR(255));");
            statement.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<AutoRole> getAutoRoles(String serverid) {
        Statement statement = null;
        ResultSet set = null;
        ArrayList<AutoRole> autoRole = new ArrayList<>();
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM autorolesystem WHERE serverid = '" + serverid + "';");

            while (set.next()) {
                autoRole.add((new AutoRole(serverid, set.getString("role"))));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (statement != null) {
                    statement.close();
                }
                if (set != null) {
                    set.close();
                }

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return autoRole;
    }

    @Override
    public void onGuildMemberJoin(@NotNull GuildMemberJoinEvent event) {
        if(getAutoRoles(event.getGuild().getId()) != null) {
            for(AutoRole role : getAutoRoles(event.getGuild().getId())){
                if(role.getServerid().equals(event.getGuild().getId())){
                    event.getGuild().addRoleToMember(event.getMember(), event.getGuild().getRoleById(role.getRole())).queue();
                }
            }
        }
    }
}

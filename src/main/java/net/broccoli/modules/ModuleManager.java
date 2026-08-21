package net.broccoli.modules;

import net.broccoli.Broccoli;
import net.broccoli.modules.automatedmessages.AutoMessages;
import net.broccoli.modules.autorole.AutoRoleManager;
import net.broccoli.modules.bumpreminder.BumpRemindManager;
import net.broccoli.modules.interactions.InteractionData;
import net.broccoli.modules.jointocreate.JoinToCreateManager;
import net.broccoli.modules.letsapprove.LetsApproveManager;
import net.broccoli.modules.levelsystem.LevelSystem;
import net.broccoli.modules.levelsystem.LevelSystemManager;
import net.broccoli.modules.levelsystem.PurchasableRole;
import net.broccoli.modules.mysql.BroccoliData;
import net.broccoli.modules.serverprotection.ServerProtectionManager;
import net.broccoli.modules.ticketmodule.TicketModule;
import net.broccoli.modules.ticketmodule.TicketModuleManager;
import net.broccoli.modules.twitchnotify.TwitchNotifyManager;
import net.broccoli.modules.verifymodule.VerifyModule;
import net.broccoli.modules.verifymodule.VerifyModuleManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.selections.SelectOption;
import net.dv8tion.jda.api.components.selections.StringSelectMenu;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;

public class ModuleManager extends ListenerAdapter {

    private BroccoliData broccoliData = new BroccoliData();

    public void init() {
        createTables();

        for(Guild guild : Broccoli.getJda().getGuilds()) {
            if(!getAllServersIDs().contains(guild.getId())) {
                insertServer(guild.getId(), guild.getName());
            }
        }

        new TicketModuleManager(Broccoli.getJda()).createTables();
        new VerifyModuleManager().createTables();
        new BumpRemindManager().createTables();
        new JoinToCreateManager().createTables();
        new LevelSystemManager().createTables();
        new AutoMessages().createTables();
        new InteractionData().createTables();
        new AutoRoleManager().createTables();
        new LetsApproveManager().createTables();
        new TwitchNotifyManager().createTables();
        new ServerProtectionManager().createTables();
    }

    private void createTables() {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS servers(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), standard_footer VARCHAR(255), en_automsg boolean DEFAULT false, en_autothread boolean DEFAULT false , en_bumpreminder boolean DEFAULT false, en_interactions boolean DEFAULT false, en_levelsystem boolean DEFAULT false, en_ticketsystem boolean DEFAULT false, en_verifysystem boolean DEFAULT false, en_bumpremindsystem boolean DEFAULT false, en_jointocreatesystem boolean DEFAULT false, en_autorolesystem boolean DEFAULT false, en_twitchnotify boolean DEFAULT false, en_serverprotection boolean DEFAULT FALSE);");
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

    public void insertServer(String serverid, String standard_footer) {
        PreparedStatement statement = null;
        try {
            statement = broccoliData.getConnection().prepareStatement("INSERT INTO servers (serverid, standard_footer) VALUES (?,?);");
            statement.setString(1, serverid);
            statement.setString(2, standard_footer);
            statement.executeUpdate();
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

    public String getStandardFooter(String serverid) {
        Statement statement = null;
        String footer = null;
        ResultSet set = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT standard_footer FROM servers WHERE serverid = '" + serverid + "';");
            while (set.next()) {
                footer = set.getString("standard_footer");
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
        return footer;
    }

    public ArrayList<String> getAllServersIDs() {
        Statement statement = null;
        ArrayList<String> serverids = new ArrayList<>();
        ResultSet set = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM servers;");
            while (set.next()) {
                serverids.add(set.getString("serverid"));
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
        return serverids;
    }

    public HashMap<String, Boolean> getModules(String serverid) {
        HashMap<String, Boolean> modulelist = new HashMap<>();
        String sql = "SELECT * FROM servers WHERE serverid = ?;";

        PreparedStatement pstmt = null;
        ResultSet set = null;
        try {
            pstmt = broccoliData.getConnection().prepareStatement(sql);
            pstmt.setString(1, serverid);

             set = pstmt.executeQuery();
                if (set.next()) {
                    ResultSetMetaData metaData = set.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    // Iteriere durch alle Spalten im ResultSet
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);

                        // Variante 1: Über den Präfix "en_" filtern
                        if (columnName.startsWith("en_")) {
                            modulelist.put(columnName, set.getBoolean(i));
                        }
                    }
                }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }finally {
            try {
                pstmt.close();
                set.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }


        return modulelist;
    }

    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        switch (event.getName()) {
            case "setup":
                if (getModules(event.getGuild().getId()).get("en_levelsystem")) {
                    LevelSystem levelSystem = new LevelSystemManager().getLevelSystem(event.getGuild().getId());

                    EmbedBuilder embedBuilder = new EmbedBuilder();
                    embedBuilder.setTitle(levelSystem.getTitle());
                    embedBuilder.setDescription(levelSystem.getDesc());
                    embedBuilder.setColor(Color.decode(levelSystem.getColorcode()));
                    embedBuilder.setFooter(getStandardFooter(event.getGuild().getId()));

                    ArrayList<SelectOption> selectableOptions = new ArrayList<>();
                    selectableOptions.add(SelectOption.of("Deine Krümel anzeigen", "show").withEmoji(Emoji.fromUnicode(("\uD83C\uDF6A"))));
                    selectableOptions.add(SelectOption.of("Eigene Rolle kaufen | 50.0000 Krümel", "own_role").withEmoji(Emoji.fromUnicode("✨")));

                    for (PurchasableRole item : new LevelSystemManager().getPurchasableRoles(event.getGuild().getId())) {
                        selectableOptions.add(SelectOption.of(event.getGuild().getRoleById(item.getRoleid()).getName() + " | " + item.getPrice() + " Krümel", item.getRoleid()).withEmoji(Emoji.fromUnicode("🩷")));
                    }

                    event.getGuild().getTextChannelById(levelSystem.getChannel()).sendMessageEmbeds(embedBuilder.build()).addComponents(
                            ActionRow.of(StringSelectMenu.create("crumble_store").addOptions(selectableOptions).build())).queue();

                }

                if (getModules(event.getGuild().getId()).get("en_ticketsystem")) {
                    TicketModule ticketModule = new TicketModuleManager(Broccoli.getJda()).getTicketModule(event.getGuild().getId());

                    EmbedBuilder embedBuilder = new EmbedBuilder();
                    embedBuilder.setTitle(ticketModule.getPaneltitle());
                    embedBuilder.setDescription(ticketModule.getPaneldesc());
                    embedBuilder.setColor(Color.decode(ticketModule.getColorcode()));
                    embedBuilder.setFooter(getStandardFooter(event.getGuild().getId()));

                    event.getGuild().getTextChannelById(ticketModule.getPanelchannel()).sendMessageEmbeds(embedBuilder.build()).addComponents(ActionRow.of(Button.primary("open_ticket", "Ticket öffnen!"))).queue();
                }

                if (getModules(event.getGuild().getId()).get("en_verifysystem")) {
                    VerifyModule verifyModule = new VerifyModuleManager().getVerifyModule(event.getGuild().getId());

                    EmbedBuilder embedBuilder = new EmbedBuilder();
                    embedBuilder.setTitle(verifyModule.getPaneltitle());
                    embedBuilder.setDescription(verifyModule.getPaneldesc());
                    embedBuilder.setColor(Color.decode(verifyModule.getColorcode()));
                    embedBuilder.setFooter(getStandardFooter(event.getGuild().getId()));

                    event.getGuild().getTextChannelById(verifyModule.getPanelchannel()).sendMessageEmbeds(embedBuilder.build()).addComponents(ActionRow.of(Button.primary("open_verifyticket", "Verifizierung starten!"))).queue();
                }


                event.reply("Success!").setEphemeral(true).queue();
        }
    }
}

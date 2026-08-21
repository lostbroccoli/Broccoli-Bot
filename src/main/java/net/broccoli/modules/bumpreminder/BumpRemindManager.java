package net.broccoli.modules.bumpreminder;

import net.broccoli.Broccoli;
import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.mysql.BroccoliData;
import net.broccoli.modules.ticketmodule.TicketModule;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.awt.*;
import java.sql.*;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BumpRemindManager {

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ModuleManager manager = new ModuleManager();
    private BroccoliData broccoliData = new BroccoliData();

    public void createTables() {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS bumpremindsystem(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), colorcode VARCHAR(255), paneltitle VARCHAR(255), paneldesc VARCHAR(255), bumpchannel VARCHAR(255), pingrole VARCHAR(255), time BIGINT(0));");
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

    public BumpRemind getBumpRemind(String serverid) {
        if (!new ModuleManager().getModules(serverid).get("en_bumpremindsystem")) return null;

        Statement statement = null;
        ResultSet set = null;
        BumpRemind bumpRemind = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM bumpremindsystem WHERE serverid = '" + serverid + "';");
            while (set.next()) {
                bumpRemind = new BumpRemind(
                        serverid,
                        set.getString("colorcode"),
                        set.getString("paneltitle"),
                        set.getString("paneldesc"),
                        set.getString("bumpchannel"),
                        set.getString("pingrole"),
                        set.getLong("time"));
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
        return bumpRemind;

    }

    public void updateTime(String serverid, Long time) {
        BumpRemind remind = getBumpRemind(serverid);
        PreparedStatement statement = null;
        try {
            statement = broccoliData.getConnection().prepareStatement("UPDATE bumpremindsystem SET `time` = ? WHERE serverid = ?;");
            statement.setLong(1, time);
            statement.setString(2, serverid);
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

    public long getTime(String serverId) {
        String sql = "SELECT `time` FROM bumpremindsystem WHERE serverid = ?;";
        PreparedStatement pstmt = null;
        try {
            pstmt = broccoliData.getConnection().prepareStatement(sql);

            pstmt.setString(1, serverId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Liest die Spalte `time` als long (Millisekunden) aus
                    return rs.getLong("time");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                pstmt.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return 0L;
    }

    public void startTimer() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                long now = System.currentTimeMillis();

                for (String serverid : manager.getAllServersIDs()) {
                    try {
                        long targetTime = getTime(serverid);
                        BumpRemind bumpRemind = new BumpRemindManager().getBumpRemind(serverid);

                        // 1. Prüfen: Timer muss aktiv sein (> 0) UND abgelaufen sein (<= now)
                        if (targetTime > 0 && targetTime <= now) {

                            // 2. Zeit SOFORT in der DB auf 0 setzen, um Spam zu verhindern
                            updateTime(serverid, now + 1000 * 60 * 120); // Erstelle dafür eine Methode (UPDATE ... SET time = 0)

                            // 3. Sichere JDA-Abfragen (Null-Checks)
                            Guild guild = Broccoli.getJda().getGuildById(serverid);
                            Role role = guild.getRoleById(bumpRemind.getPingrole());
                            String mention = (role != null) ? role.getAsMention() : "";

                            // Embed aufbauen
                            EmbedBuilder embed = new EmbedBuilder()
                                    .setTitle(bumpRemind.getPaneltitle())
                                    .setDescription(bumpRemind.getPaneldesc())
                                    .setColor(Color.decode(bumpRemind.getColorcode()))
                                    .setFooter(new ModuleManager().getStandardFooter(serverid));


                            // Nachricht senden
                            Broccoli.getJda().getGuildById(serverid).getTextChannelById(bumpRemind.getBumpchannel()).sendMessage(mention).setEmbeds(embed.build()).queue();
                        }

                        if(bumpRemind != null) {

                            long millis = targetTime - System.currentTimeMillis();
                            long stunden = millis / 3600000L;
                            long minuten = (millis % 3600000L) / 60000L;
                            Broccoli.getJda().getGuildById(serverid).getTextChannelById(bumpRemind.getBumpchannel()).getManager().setName("✨ㆍbumpen-" + stunden + "h|" + minuten + "m").queue();
                        }

                    } catch (Exception innerEx) {
                        // Falls bei EINEM Server etwas schiefgeht, läuft die Schleife für die anderen weiter
                        innerEx.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, 10, TimeUnit.MINUTES);
    }
}


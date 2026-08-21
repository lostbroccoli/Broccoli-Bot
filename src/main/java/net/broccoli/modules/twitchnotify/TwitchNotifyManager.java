package net.broccoli.modules.twitchnotify;

import com.github.twitch4j.TwitchClient;
import com.github.twitch4j.TwitchClientBuilder;
import com.github.twitch4j.events.ChannelGoLiveEvent;
import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.mysql.BroccoliData;
import net.broccoli.modules.verifymodule.VerifyModule;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;

import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;

public class TwitchNotifyManager {

    private BroccoliData broccoliData = new BroccoliData();

    public TwitchNotifyManager() { twitchClient = null; jda = null; }

    public void createTables() {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS twitchnotifymodule(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), channelid VARCHAR(255), creatornames VARCHAR(255));");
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

    public TwitchNotify getTwitchNotifyModule(String serverid) {
        if (!new ModuleManager().getModules(serverid).get("en_twitchnotify")) return null;

        Statement statement = null;
        ResultSet set = null;
        TwitchNotify twitchNotify = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM twitchnotifymodule WHERE serverid = '" + serverid + "';");
            while (set.next()) {
                twitchNotify = new TwitchNotify(
                        serverid,
                        set.getString("channelid"),
                        List.of(set.getString("creatornames").split(",")));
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
        return twitchNotify;
    }

    private final TwitchClient twitchClient;
    private final JDA jda;

    public TwitchNotifyManager(JDA jda, Guild guild) {
        this.jda = jda;
        // 1. Twitch Client aufbauen
        this.twitchClient = TwitchClientBuilder.builder()
                .withClientId("nftznbqmaqewow6lljn4jchxhb9rgo")         // Hier deine Client ID eintragen
                .withClientSecret("rbzo1kvjp3g66tyl6pd843lrdbb3yh")  // Hier dein Client Secret eintragen
                .withEnableHelix(true)
                .build();

        // 2. Streamer eintragen, die überwacht werden sollen
        if(getTwitchNotifyModule(guild.getId()).getCreatornames() == null) return;
        List<String> streamersToWatch = getTwitchNotifyModule(guild.getId()).getCreatornames();

        // Twitch4J sagen, dass es diese Kanäle regelmäßig prüfen soll
        twitchClient.getClientHelper().enableStreamEventListener(streamersToWatch);

        // 3. Event-Listener für das "Go Live" Event registrieren
        twitchClient.getEventManager().onEvent(ChannelGoLiveEvent.class, event -> {

            String streamerName = event.getChannel().getName();
            String streamTitle = event.getStream().getTitle();
            String gameName = event.getStream().getGameName();
            String streamUrl = "https://twitch.tv/" + streamerName;

            // Ersetze "{width}" und "{height}" für das Vorschaubild der Twitch-API
            String thumbnailUrl = event.getStream().getThumbnailUrl()
                    .replace("{width}", "1280")
                    .replace("{height}", "720");

            // Discord Channel suchen
            TextChannel channel = jda.getTextChannelById(getTwitchNotifyModule(guild.getId()).getChannelid());

            if (channel != null) {
                // Ein schönes Embed bauen
                EmbedBuilder embed = new EmbedBuilder()
                        .setTitle("🔴 " + streamerName + " ist jetzt live auf Twitch!", streamUrl)
                        .setDescription("**Titel:** " + streamTitle)
                        .addField("Kategorie/Spiel", gameName, false)
                        .setImage(thumbnailUrl)
                        .setColor(new Color(100, 65, 165)); // Das typische Twitch-Lila

                // Nachricht senden inkl. Ping an @everyone (Optional)
                channel.sendMessage(streamerName + " ist live!").addEmbeds(embed.build()).queue();
            }

        });

    }
}

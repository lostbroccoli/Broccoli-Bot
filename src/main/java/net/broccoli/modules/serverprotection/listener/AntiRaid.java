package net.broccoli.modules.serverprotection.listener;

import net.broccoli.modules.serverprotection.ServerProtection;
import net.broccoli.modules.serverprotection.ServerProtectionManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.awt.Color;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AntiRaid extends ListenerAdapter {

    private static final int MAX_JOINS = 5;
    private static final int TIME_WINDOW_SEC = 10;
    private static final int RAID_LOCKDOWN_MIN = 5;

    // NEU: Haupt-Maps, die die Server-ID (Long) als Schlüssel verwenden!
    private final Map<Long, Queue<JoinRecord>> guildRecentJoins = new ConcurrentHashMap<>();
    private final Map<Long, Boolean> activeRaids = new ConcurrentHashMap<>();

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    private record JoinRecord(Member member, long joinTimeMillis) {}

    @Override
    public void onGuildMemberJoin(GuildMemberJoinEvent event) {
        Guild guild = event.getGuild();
        long guildId = guild.getIdLong(); // Die ID des betroffenen Servers
        long now = System.currentTimeMillis();

        // 1. Prüfen, ob DIESER Server gerade im Raid-Modus ist
        boolean isRaidActive = activeRaids.getOrDefault(guildId, false);

        if (isRaidActive) {
            guild.kick(event.getMember()).reason("Server-Lockdown: Aktiver Raid.").queue();
            return;
        }

        // 2. Warteschlange für genau DIESEN Server holen (oder neu erstellen, falls er noch keine hat)
        Queue<JoinRecord> recentJoins = guildRecentJoins.computeIfAbsent(guildId, k -> new ConcurrentLinkedQueue<>());

        recentJoins.add(new JoinRecord(event.getMember(), now));

        // 3. Veraltete Einträge für diesen Server löschen
        recentJoins.removeIf(record -> now - record.joinTimeMillis() > (TIME_WINDOW_SEC * 1000L));

        // 4. Raid-Erkennung für diesen Server
        if (recentJoins.size() >= MAX_JOINS) {
            activateRaidMode(guild, recentJoins);
        }
    }

    private void activateRaidMode(Guild guild, Queue<JoinRecord> recentJoins) {
        long guildId = guild.getIdLong();
        if(new ServerProtectionManager().getServerProtectionModule(String.valueOf(guildId)) == null) return;
        ServerProtection protection = new ServerProtectionManager().getServerProtectionModule(String.valueOf(guildId));
        // Raid-Modus nur für diesen Server aktivieren
        activeRaids.put(guildId, true);
        EmbedBuilder embed = new EmbedBuilder()
                .setTitle("🚨 MASSEN-JOIN ERKANNT auf dem Server!!!")
                .setDescription("Betroffene User:innen: " + recentJoins)
                .setColor(Color.RED);
        guild.getTextChannelById(new ServerProtectionManager().getServerProtectionModule(guild.getId()).getLoggingchannelid()).sendMessageEmbeds(embed.build()).queue();

        // Kicken der Verursacher
        for (JoinRecord record : recentJoins) {
            guild.kick(record.member()).reason("Anti-Raid: Massen-Beitritt erkannt").queue(
                    success -> {}, error -> {}
            );
        }
        recentJoins.clear();

        // LOG-CHANNEL: In einem echten Multi-Server-Bot holst du die Channel-ID jetzt aus deiner Datenbank!
        // long logChannelId = datenbank.getLogChannel(guildId);
        // TextChannel logChannel = guild.getTextChannelById(logChannelId);

        // (Als Platzhalter senden wir es hier an den System-Kanal des Servers)
        TextChannel logChannel = guild.getTextChannelById(protection.getLoggingchannelid());
        if (logChannel != null) {
            EmbedBuilder embed1 = new EmbedBuilder()
                    .setTitle("🛡️ ANTI-RAID MODUS AKTIVIERT")
                    .setDescription("Server-Lockdown für **" + RAID_LOCKDOWN_MIN + " Minuten** aktiviert.")
                    .setColor(Color.RED);
            logChannel.sendMessageEmbeds(embed1.build()).queue();
        }

        // Timer setzen, um den Raid-Modus nur für diesen Server wieder aufzuheben
        scheduler.schedule(() -> {
            activeRaids.put(guildId, false); // Deaktiviert den Lockdown

            if (logChannel != null) {
                EmbedBuilder embed2 = new EmbedBuilder()
                        .setTitle("✅ ANTI-RAID MODUS DEAKTIVIERT")
                        .setDescription("Der Server-Lockdown wurde aufgehoben.")
                        .setColor(Color.GREEN);
                logChannel.sendMessageEmbeds(embed2.build()).queue();
            }
        }, RAID_LOCKDOWN_MIN, TimeUnit.MINUTES);
    }
}
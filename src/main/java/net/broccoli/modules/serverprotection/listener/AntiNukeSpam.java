package net.broccoli.modules.serverprotection.listener;

import net.broccoli.modules.serverprotection.ServerProtection;
import net.broccoli.modules.serverprotection.ServerProtectionManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.audit.ActionType;
import net.dv8tion.jda.api.audit.AuditLogEntry;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.channel.ChannelDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.role.RoleDeleteEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.awt.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public class AntiNukeSpam extends ListenerAdapter {

    private static final Pattern INVITE_PATTERN = Pattern.compile(
            "(?:https?://)?(?:www\\.)?(?:discord\\.(?:gg|io|me|li|com/invite)|discordapp\\.com/invite)/[a-zA-Z0-9]+",
            Pattern.CASE_INSENSITIVE
    );

    // NEU: Der Key ist jetzt ein String im Format "GuildID_UserID"
    private final Map<String, List<Long>> messageHistory = new ConcurrentHashMap<>();
    private final Map<String, List<Long>> deletionHistory = new ConcurrentHashMap<>();

    // Einstellungen
    private static final int MAX_MESSAGES_IN_5_SEC = 5;
    private static final int MAX_DELETIONS_IN_10_SEC = 3;

    // ==========================================
    // 1. ANTI-INVITE & ANTI-SPAM
    // ==========================================
    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (!event.isFromGuild() || event.getAuthor().isBot()) return;

        Member member = event.getMember();
        Message message = event.getMessage();
        Guild guild = event.getGuild();
        if(new ServerProtectionManager().getServerProtectionModule(guild.getId()) == null) return;
        ServerProtection protection = new ServerProtectionManager().getServerProtectionModule(guild.getId());

        if(new ServerProtectionManager().getServerProtectionModule(guild.getId()) == null) return;
        if (member == null) return;

        // Moderatoren/Admins vom Schutz ausnehmen
        if (member.hasPermission(Permission.BAN_MEMBERS)) return;

        // Eindeutigen Schlüssel für diese Server-Nutzer-Kombination erstellen
        String userGuildKey = guild.getId() + "_" + member.getId();
        long now = System.currentTimeMillis();

        // --- A. Anti-Invite Check (Server-unabhängig, funktioniert überall gleich) ---
        if (INVITE_PATTERN.matcher(message.getContentRaw()).find()) {
            message.delete().queue();
            event.getChannel().sendMessage(member.getAsMention() + " ❌ Einladungslinks sind hier verboten!").queue();

            EmbedBuilder embed = new EmbedBuilder()
                    .setTitle("🛡️ Benutzer versuchte, einen Discord-Einladungslink zu versenden!")
                    .setDescription("Betroffene User:in: " + member.getEffectiveName())
                    .setColor(Color.RED);
            guild.getTextChannelById(protection.getLoggingchannelid()).sendMessageEmbeds(embed.build()).queue();

            return;
        }
    }

    // ==========================================
    // 2. ANTI-NUKE (Kanal & Rolle)
    // ==========================================
    @Override
    public void onChannelDelete(ChannelDeleteEvent event) {
        checkNukeAttempt(event.getGuild(), ActionType.CHANNEL_DELETE, "Exzessives Löschen von Kanälen");
    }

    @Override
    public void onRoleDelete(RoleDeleteEvent event) {
        checkNukeAttempt(event.getGuild(), ActionType.ROLE_DELETE, "Exzessives Löschen von Rollen");
    }

    /**
     * Prüft das Audit-Log und wendet den Anti-Nuke-Schutz auf Serverbene an.
     */
    private void checkNukeAttempt(Guild guild, ActionType actionType, String reason) {
        guild.retrieveAuditLogs()
                .type(actionType)
                .limit(1)
                .queue(logs -> {
                    if (logs.isEmpty()) return;
                    AuditLogEntry entry = logs.get(0);
                    long executorId = entry.getUserIdLong();

                    // Eigene Bot-Aktionen ignorieren
                    if (executorId == guild.getJDA().getSelfUser().getIdLong()) return;

                    // Eindeutigen Schlüssel für diesen Server und diesen Moderator erstellen
                    String modGuildKey = guild.getId() + "_" + executorId;
                    handleAntiNukeTrigger(guild, executorId, modGuildKey, reason);
                });
    }

    private void handleAntiNukeTrigger(Guild guild, long executorId, String modGuildKey, String reason) {
        long now = System.currentTimeMillis();

        deletionHistory.putIfAbsent(modGuildKey, new ArrayList<>());
        List<Long> deletions = deletionHistory.get(modGuildKey);

        synchronized (deletions) {
            deletions.add(now);
            deletions.removeIf(time -> now - time > 10000);

            if (deletions.size() >= MAX_DELETIONS_IN_10_SEC) {
                deletions.clear(); // Zähler zurücksetzen

                guild.retrieveMemberById(executorId).queue(targetMember -> {
                    if (targetMember.isOwner()) return; // Owner kann nicht bestraft werden

                    // Alle Rechte entziehen (Rollen entfernen)
                    for (Role role : targetMember.getRoles()) {
                        if (!role.isManaged()) {
                            guild.removeRoleFromMember(targetMember, role).queue();
                        }
                    }

                    EmbedBuilder embed = new EmbedBuilder()
                            .setTitle("🚨 ANTI-NUKE auf Server!")
                            .setDescription("Betroffene Mod-User:in: " + targetMember.getUser().getAsTag())
                            .setColor(Color.RED);
                    guild.getTextChannelById(new ServerProtectionManager().getServerProtectionModule(guild.getId()).getLoggingchannelid()).sendMessageEmbeds(embed.build()).queue();

                    // Optionaler Ban:
                    guild.ban(targetMember, 0, java.util.concurrent.TimeUnit.DAYS)
                            .reason("Anti-Nuke System: " + reason)
                            .queue();

                });
            }
        }
    }
}
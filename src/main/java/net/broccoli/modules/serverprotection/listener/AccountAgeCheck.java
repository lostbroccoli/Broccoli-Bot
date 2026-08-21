package net.broccoli.modules.serverprotection.listener;

import net.broccoli.modules.serverprotection.ServerProtection;
import net.broccoli.modules.serverprotection.ServerProtectionManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.awt.*;
import java.time.OffsetDateTime;

public class AccountAgeCheck extends ListenerAdapter {

    @Override
    public void onGuildMemberJoin(GuildMemberJoinEvent event) {
        Member member = event.getMember();
        if(new ServerProtectionManager().getServerProtectionModule(event.getGuild().getId()) == null) return;
        ServerProtection protection = new ServerProtectionManager().getServerProtectionModule(event.getGuild().getId());
        // Erstellungsdatum des Discord-Accounts
        OffsetDateTime timeCreated = member.getUser().getTimeCreated();

        // Stichtag: Aktueller Zeitpunkt minus 7 Tage
        OffsetDateTime cutoffDate = OffsetDateTime.now().minusDays(protection.getAccount_age_allowed_days());

        // Ist das Erstellungsdatum NACH dem Stichtag, ist der Account jünger als 7 Tage
        if (timeCreated.isAfter(cutoffDate)) {
            String reason = "Anti-Alt Schutz: Account ist jünger als " + protection.getAccount_age_allowed_days() + " Tage.";

            // Kickt den Nutzer vom Server
            event.getGuild().kick(member)
                    .reason(reason)
                    .queue(
                            success -> {
                                EmbedBuilder embed = new EmbedBuilder()
                                        .setTitle("🚨 Account ist jünger als !" + protection.getAccount_age_allowed_days() + " Tage!")
                                        .setDescription("Betroffene Mod-User:in: " + member.getUser().getAsTag())
                                        .setColor(Color.RED);
                                event.getGuild().getTextChannelById(new ServerProtectionManager().getServerProtectionModule(event.getGuild().getId()).getLoggingchannelid()).sendMessageEmbeds(embed.build()).queue();
                            }
                    );
        }
    }
}

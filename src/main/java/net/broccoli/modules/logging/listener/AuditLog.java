package net.broccoli.modules.logging.listener;

import net.broccoli.Broccoli;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.guild.GuildAuditLogEntryCreateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

import java.awt.*;

public class AuditLog extends ListenerAdapter {

    @Override
    public void onGuildAuditLogEntryCreate(@NonNull GuildAuditLogEntryCreateEvent event) {
        switch (event.getEntry().getType()) {
            case BAN: case KICK: case UNBAN:
                event.getGuild().retrieveMemberById(event.getEntry().getTargetId()).useCache(false).queue(member -> {
                    if(member == null) return;

                    event.getGuild().getTextChannelById("1477376456895234160").sendMessageEmbeds(
                            new EmbedBuilder().setColor(Color.decode(Broccoli.ColorCode)).setTitle(event.getEntry().getUser().getName() + "hat eine Aktion ausgeführt: " + event.getEntry().getType().toString())
                                    .setDescription("Betroffene User*in: " + member.getEffectiveName() + "\nGrund: \n```text " + event.getEntry().getReason() + "```").build()
                    ).complete();
                });
                break;
        }
    }
}

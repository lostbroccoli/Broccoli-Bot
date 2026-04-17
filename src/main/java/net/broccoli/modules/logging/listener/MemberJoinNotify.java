package net.broccoli.modules.logging.listener;

import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.TimeUnit;

public class MemberJoinNotify extends ListenerAdapter {

    @Override
    public void onGuildMemberJoin(@NonNull GuildMemberJoinEvent event) {
        if (event.getMember() == null) return;

        event.getGuild().getTextChannelById("1474111322412290173").sendMessage(event.getGuild().getRoleById("1473418335512432661").getAsMention() + " \n" + event.getMember().getAsMention() + "ist gerade auf dem Server gelandet!").onSuccess(msg -> {
            msg.delete().queueAfter(5L, TimeUnit.MINUTES);
        }).complete();
    }
}

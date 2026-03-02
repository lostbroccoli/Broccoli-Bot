package net.broccoli.modules.bumpreminder;

import net.broccoli.Broccoli;
import net.broccoli.modules.ticketmodule.TicketModuleConfig;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

import java.awt.*;
import java.util.Timer;
import java.util.TimerTask;

public class BumpReminder extends ListenerAdapter {

    @Override
    public void onMessageReceived(@NonNull MessageReceivedEvent event) {
        if (!event.getAuthor().isBot()) {
            return;
        }


        if (!event.getAuthor().getName().equals("DISBOARD")) {
            return;
        }


        event.getChannel().asTextChannel().sendMessageEmbeds(new EmbedBuilder()
                .setColor(Color.decode(Broccoli.ColorCode))
                .setTitle("Bump erfolgreich!")
                .setDescription("Ich melde mich in 2 Stunden wieder!")
                .setFooter(TicketModuleConfig.TICKET_FOOTER.getID()).build()).queue();
        startTimer(event.getChannel().asTextChannel());

    }


    private void startTimer(TextChannel channel) {
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                channel.sendMessageEmbeds(new EmbedBuilder()
                        .setColor(Color.decode(Broccoli.ColorCode))
                        .setTitle("Es ist Zeit zu bumpen! <:deku_heartlove:1474836747178344672>")
                        .setDescription(channel.getGuild().getRoleById(BumpReminderConfig.BUMPREMINDER_ROLEID.getID()).getAsMention() + "\nNutze /bump um den Server zu unterstützen!")
                        .setFooter(TicketModuleConfig.TICKET_FOOTER.getID()).build()).queue();
            }
        }, 1000 * 60 * 120);
    }
}

package net.broccoli.modules.bumpreminder.listener;

import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.bumpreminder.BumpRemind;
import net.broccoli.modules.bumpreminder.BumpRemindManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

import java.awt.*;

public class MessageReceived extends ListenerAdapter {

    @Override
    public void onMessageReceived(@NonNull MessageReceivedEvent event) {
        if (!event.getAuthor().isBot()) {
            return;
        }


        if (!event.getAuthor().getName().equals("DISBOARD")) {
            return;
        }

        BumpRemind bumpRemind = new BumpRemindManager().getBumpRemind(event.getGuild().getId());

        event.getChannel().asTextChannel().sendMessageEmbeds(new EmbedBuilder()
                .setColor(Color.decode(bumpRemind.getColorcode()))
                .setTitle("Bump erfolgreich!")
                .setDescription("Ich melde mich in 2 Stunden wieder!")
                .setFooter(new ModuleManager().getStandardFooter(event.getGuild().getId())).build()).queue();
        new BumpRemindManager().updateTime(event.getGuild().getId(), System.currentTimeMillis() + 1000 * 60 * 120);

    }
}

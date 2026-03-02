package net.broccoli.modules.autothread;

import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

public class AutoThread extends ListenerAdapter {

    @Override
    public void onMessageReceived(@NonNull MessageReceivedEvent event) {
        if(AutoThreadConfig.AUTOTHREAD_CHANNEL.getList().contains(event.getChannel().getId())) {
            event.getMessage().createThreadChannel(event.getAuthor().getName()).queue();
        }
    }
}

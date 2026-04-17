package net.broccoli.modules.levelsystem.listener;

import net.broccoli.modules.levelsystem.LevelSystem;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

public class MessageReceived extends ListenerAdapter {

    @Override
    public void onMessageReceived(@NonNull MessageReceivedEvent event) {
        if(LevelSystem.getCrumbledUsers().contains(event.getMember())) {
            return;
        }

        if(event.getAuthor().isBot()) return;

        LevelSystem.getCrumbledUsers().add(event.getMember());

        if(event.getMessage().getContentRaw().equalsIgnoreCase("danke bot")) {
            event.getMessage().reply("Jo Brudi kein Ding!").queue();
        }
    }
}

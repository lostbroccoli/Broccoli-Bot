package net.broccoli.modules.levelsystem.listener;

import net.broccoli.modules.levelsystem.LevelSystemManager;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

public class MessageReceived extends ListenerAdapter {

    private LevelSystemManager levelSystemManager = new LevelSystemManager();

    @Override
    public void onMessageReceived(@NonNull MessageReceivedEvent event) {
        if(event.getAuthor().isBot()) return;
        if(LevelSystemManager.getCrumbledUsers().contains(levelSystemManager.getCrumbledUser(event.getGuild().getId(), event.getMember().getId()))) {
            return;
        }

        LevelSystemManager.getCrumbledUsers().add(levelSystemManager.getCrumbledUser(event.getGuild().getId(), event.getMember().getId()));

    }
}

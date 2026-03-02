package net.broccoli.modules.levelsystem.listener;

import net.broccoli.modules.levelsystem.LevelSystem;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

public class MessageReceived extends ListenerAdapter {

    @Override
    public void onMessageReceived(@NonNull MessageReceivedEvent event) {
        if(LevelSystem.user_crumbles.contains(event.getMember())) {
            return;
        }

        LevelSystem.user_crumbles.add(event.getMember());
    }
}

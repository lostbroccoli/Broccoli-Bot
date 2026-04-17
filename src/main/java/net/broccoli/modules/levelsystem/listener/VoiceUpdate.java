package net.broccoli.modules.levelsystem.listener;

import net.broccoli.modules.levelsystem.LevelSystem;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

public class VoiceUpdate extends ListenerAdapter {

    @Override
    public void onGuildVoiceUpdate(@NonNull GuildVoiceUpdateEvent event) {
        if (event.getChannelJoined() == null) {
            return;
        }

        if (event.getMember().getVoiceState().getChannel().getMembers().size() > 1) {
            LevelSystem.user_crumbles.add(event.getMember());
        }


        if (LevelSystem.user_crumbles.contains(event.getMember())) {
            return;
        }
        LevelSystem.user_crumbles.add(event.getMember());
    }
}

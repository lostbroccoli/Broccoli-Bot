package net.broccoli.modules.jointocreate.listener;

import net.broccoli.modules.jointocreate.JoinToCreate;
import net.broccoli.modules.jointocreate.JoinToCreateManager;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.entities.channel.unions.AudioChannelUnion;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.restaction.ChannelAction;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class VoiceUpdate extends ListenerAdapter {

    @Override
    public void onGuildVoiceUpdate(@NotNull GuildVoiceUpdateEvent event) {
        JoinToCreate joinToCreate = new JoinToCreateManager().getJoinToCreateModule(event.getGuild().getId());
        if(joinToCreate != null) {


            if(event.getChannelJoined() != null) {
                if(!event.getChannelJoined().getId().equals(joinToCreate.getChannelid())) return;

                ChannelAction<VoiceChannel> channelAction = event.getGuild().createVoiceChannel(event.getMember().getEffectiveName())
                        .addMemberPermissionOverride(event.getMember().getIdLong(),
                                List.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND, Permission.VOICE_MOVE_OTHERS, Permission.VOICE_CONNECT, Permission.VOICE_STREAM, Permission.VOICE_SPEAK, Permission.MANAGE_CHANNEL),
                                List.of(Permission.VOICE_USE_SOUNDBOARD, Permission.VOICE_USE_EXTERNAL_SOUNDS));
                for(String roleid : joinToCreate.getTeamroles()) {
                    channelAction.addRolePermissionOverride(Long.valueOf(roleid),
                            List.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND, Permission.VOICE_MOVE_OTHERS, Permission.VOICE_CONNECT, Permission.VOICE_STREAM, Permission.VOICE_SPEAK, Permission.MANAGE_CHANNEL, Permission.VOICE_DEAF_OTHERS, Permission.VOICE_MUTE_OTHERS),
                            null);
                }
                channelAction.setUserlimit(joinToCreate.getSlotcount());
                channelAction.setParent(event.getChannelJoined().getParentCategory()).onSuccess(channel -> {
                            event.getGuild().moveVoiceMember(event.getMember(), channel).submit();
                        }).queue();
            }

            if(event.getChannelLeft() != null) {
                if(!event.getChannelLeft().getParentCategoryId().equals(joinToCreate.getCategory())) return;
                if(event.getChannelLeft().getId().equals(joinToCreate.getChannelid())) return;

                if(event.getChannelLeft().asVoiceChannel().getMembers().size() == 0) {
                    event.getChannelLeft().delete().queue();
                }
            }

        }
    }
}

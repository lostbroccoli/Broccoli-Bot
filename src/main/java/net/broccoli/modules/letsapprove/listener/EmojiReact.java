package net.broccoli.modules.letsapprove.listener;

import dev.omardiaa.transcript.core.model.payload.message.Embed;
import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.letsapprove.LetsApprove;
import net.broccoli.modules.letsapprove.LetsApproveManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.utils.messages.MessagePollData;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.time.Duration;
import java.time.temporal.TemporalUnit;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class EmojiReact extends ListenerAdapter {

    private LetsApproveManager manager = new LetsApproveManager();

    @Override
    public void onMessageReactionAdd(@NotNull MessageReactionAddEvent event) {
        if (manager.getLetsApproveSystem(event.getGuild().getId()) == null) return;


        LetsApprove letsApprove = manager.getLetsApproveSystem(event.getGuild().getId());
        if (!event.getChannel().getId().equals(letsApprove.getReactchannel())) return;

        for (String roleid : letsApprove.getTeamroles()) {
            if (hasRole(event.getMember(), event.getGuild().getRoleById(roleid))) {
                if (hasRole(event.getGuild().getMemberById(event.getMessageAuthorId()), event.getGuild().getRoleById(letsApprove.getUnverifiedrole()))) {

                    switch (event.getEmoji().asUnicode().getName()) {
                        case "✅":
                            event.retrieveMessage().queue(msg -> {
                                EmbedBuilder embedBuilder = new EmbedBuilder();
                                embedBuilder.setColor(Color.decode(letsApprove.getColorcode()));
                                embedBuilder.setTitle(letsApprove.getVotingtitle());
                                embedBuilder.setFooter(event.getMessageAuthorId());
                                embedBuilder.setDescription(">>> " + msg.getContentRaw());


                                MessagePollData poll = MessagePollData.builder(letsApprove.getVotingtitle())
                                        .addAnswer("Finde ich sympathisch, kann gerne beitreten!", Emoji.fromUnicode("🟩"))
                                        .addAnswer("Ich bin mir unsicher.", Emoji.fromUnicode("🟦"))
                                        .addAnswer("Ich möchte nicht, dass diese Person beitritt.", Emoji.fromUnicode("🟥"))
                                        .setDuration(Duration.ofHours(Long.valueOf(letsApprove.getPollduration())))
                                        .setMultiAnswer(false)
                                        .build();
                                event.getGuild().getTextChannelById(letsApprove.getVotingchannel()).sendMessageEmbeds(embedBuilder.build())
                                        .setPoll(poll).queue();


                                msg.delete().submit();
                            });
                            break;

                        case "❌":
                            event.getGuild().getJDA().retrieveUserById(event.getMessageAuthorId()).queue(
                                    user -> {
                                        user.openPrivateChannel().flatMap(channel -> channel.sendMessage("Hey du! Wir konnten dich leider nicht in die Gruppe mit aufnehmen. Tut uns sehr leid :/ Wir wünschen dir noch alles Gute!")).submit();
                                        event.getGuild().getMemberById(event.getMessageAuthorId()).kick().queue();
                                    });
                            break;

                    }

                }
            }
        }
    }

    private static boolean hasRole(Member member, Role role) {
        List<Role> memberRoles = member.getRoles();
        return memberRoles.contains(role);
    }
}


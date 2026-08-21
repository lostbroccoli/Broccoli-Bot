package net.broccoli.modules.letsapprove.listener;

import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.letsapprove.LetsApprove;
import net.broccoli.modules.letsapprove.LetsApproveManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.messages.MessagePoll;
import net.dv8tion.jda.api.events.message.MessageUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PollEnd extends ListenerAdapter {

    @Override
    public void onMessageUpdate(@NotNull MessageUpdateEvent event) {
        MessagePoll poll = event.getMessage().getPoll();
        if (new LetsApproveManager().getLetsApproveSystem(event.getGuild().getId()) == null) return;
        LetsApprove letsApprove = new LetsApproveManager().getLetsApproveSystem(event.getGuild().getId());
        // Wenn die Nachricht eine Umfrage hat UND die Ergebnisse gerade finalisiert wurden

        if(!event.getChannel().getId().equals(letsApprove.getVotingchannel())) return;

        if (poll != null && poll.isFinalizedVotes()) {
            EmbedBuilder embedBuilder = new EmbedBuilder();
            embedBuilder.setColor(Color.decode(letsApprove.getColorcode()));
            embedBuilder.setTitle(letsApprove.getVotingtitle());
            embedBuilder.setFooter(event.getMessage().getEmbeds().get(0).getFooter().getText());

            for(MessagePoll.Answer answer : poll.getAnswers()) {
                embedBuilder.addField(answer.getText() + " : ", String.valueOf(answer.getVotes()), true);
            }

            event.getChannel().asTextChannel().sendMessageEmbeds(embedBuilder.build()).addComponents(ActionRow.of(Button.primary("letapprove_accept", "Verifizieren!"), Button.danger("letsapprove_deny", "Ablehnen"))).queue();

        }
    }
}

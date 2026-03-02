package net.broccoli.modules.ticketmodule;

import dev.omardiaa.transcript.jda.service.TranscriberClient;
import net.broccoli.Broccoli;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;


public class TicketModule extends ListenerAdapter {

    public void setup(){
        EmbedBuilder builder = new EmbedBuilder();
        builder.setTitle("Tickets");
        builder.setDescription("Hier kannst du Tickets öffnen, wenn du ein Anliegen hast.");
        builder.setColor(Color.decode(Broccoli.ColorCode));
        builder.setFooter(TicketModuleConfig.TICKET_FOOTER.getID());
        Broccoli.getJda().getTextChannelById(TicketModuleConfig.TICKET_SUPPORT_PANEL_CHANNEL.getID()).sendMessageEmbeds(builder.build())
                .setComponents(ActionRow.of(Button.primary("open_ticket", "Ticket öffnen")))
                .queue();
    }

    private ArrayList<String> users = new ArrayList<>();
    private final TranscriberClient client;

    public TicketModule(JDA jda) {
        this.client = new TranscriberClient(jda);
    }

    @Override
    public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {

        switch (event.getComponentId()) {
            case "open_ticket":
                if (users.contains(event.getUser().getId())) {
                    event.reply("Du hast bereits ein Ticket geöffnet!").setEphemeral(true).queue();
                    break;
                }

                users.add(event.getUser().getId());

                EmbedBuilder builder = new EmbedBuilder();
                builder.setTitle("Du hast ein Ticket geöffnet!");
                builder.setDescription("Beschreibe dein Anliegen so detailliert wie möglich, sodass wir uns sofort darum können. Während du am Schreiben bist, wird ein Teammitglied* sich schon bald um dein Anliegen kümmern!");
                builder.setFooter(TicketModuleConfig.TICKET_FOOTER.getID());
                builder.setColor(Color.decode(Broccoli.ColorCode));

                event.getGuild().getCategoryById(TicketModuleConfig.TICKET_CATEGORY.getID()).createTextChannel("ticket-" + event.getUser().getName()).onSuccess(channel -> {
                    channel.sendMessageEmbeds(builder.build())
                            .setComponents(ActionRow.of(Button.danger("close_ticket", "Ticket schließen"))).and(
                                    event.reply("Ticket " + channel.getAsMention() + " ist geöffnet!").setEphemeral(true)
                            ).and(channel.sendMessage(event.getUser().getAsMention())).submit();
                }).queue();
                break;

            case "close_ticket":
                if(!hasRole(event.getMember(), event.getGuild().getRoleById(TicketModuleConfig.TICKET_TEAMROLE.getID()))) {
                    event.reply("Nur ein Teammitglied* kann das Ticket schließen!").setEphemeral(true).queue();
                    break;
                }
                event.reply("Bist du sicher, dass du das Ticket schließen möchtest?")
                        .setComponents(ActionRow.of(Button.danger("close_ticket_confirm", "Ticket schließen"))).setEphemeral(true).queue();
                break;
            case "close_ticket_confirm":
                client.transcribe(event.getChannel().asTextChannel())
                        .thenAccept(transcript -> {
                            event.getGuild().getTextChannelById(TicketModuleConfig.TICKET_LOGGING_CHANNEL.getID()).sendFiles(transcript.toFileUpload()).onSuccess(message ->
                                    event.getChannel().delete().submit()
                            ).queue();
                        })
                        .exceptionally(throwable -> {
                            return null;
                        });
                users.remove(event.getUser().getId());
                break;
            default:
                break;
        }
    }

    private static boolean hasRole(Member member, Role role) {
        List<Role> memberRoles = member.getRoles();
        return memberRoles.contains(role);
    }

}

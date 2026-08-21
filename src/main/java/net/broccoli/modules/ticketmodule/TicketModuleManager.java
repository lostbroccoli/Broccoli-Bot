package net.broccoli.modules.ticketmodule;

import dev.omardiaa.transcript.jda.exception.TranscriberPermissionException;
import dev.omardiaa.transcript.jda.service.TranscriberClient;
import net.broccoli.Broccoli;
import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.mysql.BroccoliData;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.restaction.ChannelAction;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TicketModuleManager extends ListenerAdapter {

    private BroccoliData broccoliData = new BroccoliData();

    public void createTables() {
        Statement statement = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS ticketmodule(id BIGINT AUTO_INCREMENT PRIMARY KEY, serverid VARCHAR(255), colorcode VARCHAR(255), paneltitle VARCHAR(255), paneldesc VARCHAR(255), panelchannel VARCHAR(255), ticketcategory VARCHAR(255), ticketlog VARCHAR(255), roleids VARCHAR(255));");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                statement.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public TicketModule getTicketModule(String serverid) {
        if(!new ModuleManager().getModules(serverid).get("en_ticketsystem")) return null;

        Statement statement = null;
        ResultSet set = null;
        TicketModule ticketModule = null;
        try {
            statement = broccoliData.getConnection().createStatement();
            set = statement.executeQuery("SELECT * FROM ticketmodule WHERE serverid = '" + serverid + "';");
            while (set.next()) {
                ticketModule = new TicketModule(
                        serverid,
                        set.getString("colorcode"),
                        set.getString("paneltitle"),
                        set.getString("paneldesc"),
                        set.getString("panelchannel"),
                        set.getString("ticketcategory"),
                        set.getString("ticketlog"),
                        List.of(set.getString("roleids").split(",")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                set.close();
                statement.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return ticketModule;
    }


    private ArrayList<String> users = new ArrayList<>();
    private final TranscriberClient client;

    public TicketModuleManager(JDA jda) {
        this.client = new TranscriberClient(jda);
    }

    @Override
    public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {

        TicketModule ticketModule = getTicketModule(event.getGuild().getId());
        if(ticketModule == null) return;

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
                builder.setFooter(new ModuleManager().getStandardFooter(event.getGuild().getId()));
                builder.setColor(Color.decode(ticketModule.getColorcode()));

                ChannelAction<TextChannel> textChannelChannelAction = event.getGuild().getCategoryById(ticketModule.getTicketcategory()).createTextChannel("ticket-" + event.getUser().getName());

                for (String roleid : ticketModule.getRoleids()) {
                    textChannelChannelAction.addRolePermissionOverride(Long.valueOf(roleid), java.util.List.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND, Permission.MESSAGE_ATTACH_FILES), null);
                }

                textChannelChannelAction.addMemberPermissionOverride(event.getMember().getIdLong(), java.util.List.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND, Permission.MESSAGE_ATTACH_FILES), null).onSuccess(channel -> {
                    channel.sendMessageEmbeds(builder.build())
                            .setComponents(ActionRow.of(net.dv8tion.jda.api.components.buttons.Button.danger("close_ticket", "Ticket schließen"))).and(
                                    event.reply("Ticket " + channel.getAsMention() + " ist geöffnet!").setEphemeral(true)
                            ).and(channel.sendMessage(event.getUser().getAsMention())).submit();
                }).queue();
                break;

            case "close_ticket":
                for(String ids : ticketModule.getRoleids()) {
                    if (hasRole(event.getMember(), event.getGuild().getRoleById(ids))) {
                        event.reply("Bist du sicher, dass du das Ticket schließen möchtest?")
                                .setComponents(ActionRow.of(Button.danger("close_ticket_confirm", "Ticket schließen"))).setEphemeral(true).queue();
                        break;
                    }
                }
                break;

            case "close_ticket_confirm":
                event.deferReply().queue();

                client.transcribe(event.getChannel().asTextChannel())
                        .thenAccept(transcript -> {
                            event.getGuild().getTextChannelById(ticketModule.getTicketlog()).sendFiles(transcript.toFileUpload()).onSuccess(message ->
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

package net.broccoli.modules.verifymodule.listener;

import dev.omardiaa.transcript.jda.service.TranscriberClient;
import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.ticketmodule.TicketModule;
import net.broccoli.modules.verifymodule.VerifyModule;
import net.broccoli.modules.verifymodule.VerifyModuleManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.modals.Modal;
import net.dv8tion.jda.api.requests.restaction.ChannelAction;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ButtonInteractions extends ListenerAdapter {

    private VerifyModuleManager verifyModuleManager = new VerifyModuleManager();
    public static HashMap<String, String> verify_users = new HashMap<>();
    private final TranscriberClient client;

    public ButtonInteractions(JDA jda) {
        this.client = new TranscriberClient(jda);
    }

    @Override
    public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {

        VerifyModule verifyModule = verifyModuleManager.getVerifyModule(event.getGuild().getId());
        if(verifyModule == null) return;

        switch (event.getComponentId()) {
            case "open_verifyticket":
                if (verify_users.containsValue(event.getUser().getId())) {
                    event.reply("Du hast bereits ein Ticket geöffnet!").setEphemeral(true).queue();
                    break;
                }

                TextInput name = TextInput.create("intro_name", TextInputStyle.SHORT).setPlaceholder("Dein Name").setRequired(true).build();
                TextInput age = TextInput.create("intro_age", TextInputStyle.SHORT).setPlaceholder("Dein Alter").setRequired(true).build();
                TextInput whyareyouhere = TextInput.create("intro_whyareyouhere", TextInputStyle.PARAGRAPH).setPlaceholder("Ich möchte meine Schlafprobleme verbessern").setRequired(true).build();
                TextInput freetime = TextInput.create("intro_freetime", TextInputStyle.PARAGRAPH).setPlaceholder("My Hero Academia schauen!").setRequired(true).build();


                Modal modal = Modal.create("introduction", "Deine Verifizierung!").addComponents(
                        Label.of("Wie lautet dein Name?", name), Label.of("Wie alt bist du?", age), Label.of("Was führt dich hierher?", whyareyouhere), Label.of("Was machst du in deiner Freizeit?", freetime)).build();

                event.replyModal(modal).queue();

                break;

            case "close_verifyticket":
                for(String ids : verifyModule.getRoleids()) {
                    if (hasRole(event.getMember(), event.getGuild().getRoleById(ids))) {
                        event.reply("Bist du sicher, dass du das Ticket schließen möchtest?")
                                .setComponents(ActionRow.of(Button.danger("close_verifyticket_confirm", "Ticket schließen"))).setEphemeral(true).queue();
                        break;
                    }
                }
                event.reply("Nur ein Teammitglied* kann das Ticket schließen!").setEphemeral(true).queue();
                break;

            case "close_verifyticket_confirm":
                client.transcribe(event.getChannel().asTextChannel())
                        .thenAccept(transcript -> {
                            event.getGuild().getTextChannelById(verifyModule.getTicketlog()).sendFiles(transcript.toFileUpload()).onSuccess(message ->
                                    event.getChannel().delete().submit()
                            ).queue();
                        })
                        .exceptionally(throwable -> {
                            return null;
                        });
                verify_users.remove(event.getChannelId());
                break;
            case "verify_user_confirm":
                for(String ids : verifyModule.getRoleids()) {
                    if (hasRole(event.getMember(), event.getGuild().getRoleById(ids))) {
                        event.reply("Bist du sicher, dass du diese User:in verifizieren möchtest?")
                                .setComponents(ActionRow.of(Button.danger("verify_user", "Ja, ich bin sicher!"))).setEphemeral(true).queue();
                        break;
                    }
                }
                break;
            case "verifydeny_user_confirm":
                for(String ids : verifyModule.getRoleids()) {
                    if (hasRole(event.getMember(), event.getGuild().getRoleById(ids))) {
                        event.reply("Bist du sicher, dass du diese User:in NICHT verifizieren möchtest?")
                                .setComponents(ActionRow.of(Button.danger("denyverify_user", "Ja, ich möchte die Verifizierung ablehnen!"))).setEphemeral(true).queue();
                        break;
                    }
                }
                event.reply("Nur ein Teammitglied* kann das Ticket schließen!").setEphemeral(true).queue();
                break;
            case "verify_user":
                event.getGuild().addRoleToMember(event.getGuild().getJDA().getUserById(verify_users.get(event.getChannelId())), event.getGuild().getRoleById(verifyModule.getVerifiedrole())).queue();
                event.getGuild().removeRoleFromMember(event.getGuild().getJDA().getUserById(verify_users.get(event.getChannelId())), event.getGuild().getRolesByName("unverified", true).get(0)).queue();
                client.transcribe(event.getChannel().asTextChannel())
                        .thenAccept(transcript -> {
                            event.getGuild().getTextChannelById(verifyModule.getTicketlog()).sendFiles(transcript.toFileUpload()).onSuccess(message ->
                                    event.getChannel().delete().submit()
                            ).queue();
                        })
                        .exceptionally(throwable -> {
                            return null;
                        });
                verify_users.remove(event.getChannelId());

                break;
            case "denyverify_user":
                event.getGuild().ban(event.getGuild().retrieveMemberById(verify_users.get(event.getChannelId())).complete(), 0, TimeUnit.DAYS).queue();

                client.transcribe(event.getChannel().asTextChannel())
                        .thenAccept(transcript -> {
                            event.getGuild().getTextChannelById(verifyModule.getTicketlog()).sendFiles(transcript.toFileUpload()).onSuccess(message ->
                                    event.getChannel().delete().submit()
                            ).queue();
                        })
                        .exceptionally(throwable -> {
                            return null;
                        });
                verify_users.remove(event.getChannelId());
            default:
                break;
        }
    }
    private static boolean hasRole(Member member, Role role) {
        List<Role> memberRoles = member.getRoles();
        return memberRoles.contains(role);
    }
}

package net.broccoli.modules.verifymodule.listener;

import net.broccoli.modules.ModuleManager;
import net.broccoli.modules.verifymodule.VerifyModule;
import net.broccoli.modules.verifymodule.VerifyModuleManager;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.restaction.ChannelAction;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

public class ModalInteractions extends ListenerAdapter {

    @Override
    public void onModalInteraction(@NotNull ModalInteractionEvent event) {

        VerifyModule verifyModule = new VerifyModuleManager().getVerifyModule(event.getGuild().getId());

        switch (event.getModalId()){
            case "introduction":
                EmbedBuilder builder = new EmbedBuilder();
                builder.setTitle("Du hast deine Verifizierung eingereicht!");
                builder.setDescription("Grundlegendes: \nName: " + event.getValue("intro_name").getAsString() + ", " + event.getValue("intro_age").getAsString() + " Jahre alt. \n\n> Was führt dich hierher? \n" + event.getValue("intro_whyareyouhere").getAsString() + "\n\n> Was machst du in deiner Freizeit? \n" + event.getValue("intro_freetime").getAsString());
                builder.setFooter(new ModuleManager().getStandardFooter(event.getGuild().getId()));
                builder.setColor(Color.decode(verifyModule.getColorcode()));

                ChannelAction<TextChannel> textChannelChannelAction = event.getGuild().getCategoryById(verifyModule.getTicketcategory()).createTextChannel("verify-" + event.getUser().getName());

                for (String roleid : verifyModule.getRoleids()) {
                    textChannelChannelAction.addRolePermissionOverride(Long.valueOf(roleid), java.util.List.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND, Permission.MESSAGE_ATTACH_FILES), null);
                }

                textChannelChannelAction.addMemberPermissionOverride(event.getMember().getIdLong(), java.util.List.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND, Permission.MESSAGE_ATTACH_FILES, Permission.MESSAGE_HISTORY), null).onSuccess(channel -> {
                    channel.sendMessageEmbeds(builder.build())
                            .setComponents(ActionRow.of(net.dv8tion.jda.api.components.buttons.Button.danger("close_verifyticket", "Ticket schließen")),
                                    ActionRow.of(net.dv8tion.jda.api.components.buttons.Button.success("verify_user_confirm", "User:in verifizieren")),
                                    ActionRow.of(Button.primary("verifydeny_user_confirm", "User:in ablehnen"))).and(
                                    event.reply("Ticket " + channel.getAsMention() + " ist geöffnet!").setEphemeral(true)
                            ).and(channel.sendMessage(event.getUser().getAsMention())).submit();
                    ButtonInteractions.verify_users.put(channel.getId(), event.getUser().getId());

                }).queue();
        }
    }
}

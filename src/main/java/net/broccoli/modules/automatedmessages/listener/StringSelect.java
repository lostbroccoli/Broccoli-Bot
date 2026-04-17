package net.broccoli.modules.automatedmessages.listener;

import net.broccoli.modules.automatedmessages.AutoMessages;
import net.dv8tion.jda.api.components.selections.SelectOption;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

public class StringSelect extends ListenerAdapter {

    AutoMessages  autoMessages = new AutoMessages();

    @Override
    public void onStringSelectInteraction(@NonNull StringSelectInteractionEvent event) {
        if(!event.getComponent().getCustomId().equals("delete_automsg")) {
            return;
        }

        SelectOption option = event.getSelectedOptions().get(0);

        autoMessages.deleteMessages(Integer.valueOf(option.getLabel()));
        event.reply("Erfolgreich!").setEphemeral(true).queue();
    }
}

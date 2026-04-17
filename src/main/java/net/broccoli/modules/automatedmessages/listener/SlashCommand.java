package net.broccoli.modules.automatedmessages.listener;

import net.broccoli.Broccoli;
import net.broccoli.modules.automatedmessages.AutoMessages;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.selections.SelectOption;
import net.dv8tion.jda.api.components.selections.StringSelectMenu;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collection;

public class SlashCommand extends ListenerAdapter {

    private AutoMessages autoMessages = new  AutoMessages();

    @Override
    public void onSlashCommandInteraction(@NonNull SlashCommandInteractionEvent event) {
        switch (event.getName()) {
            case "automessage":
                switch (event.getSubcommandName()) {
                    case "create":
                        if(!(event.getOption("unit").getAsString().equalsIgnoreCase("d") || event.getOption("unit").getAsString().equalsIgnoreCase("h") ||  event.getOption("unit").getAsString().equalsIgnoreCase("m"))) {
                            event.reply("Du musst für die Unit eine gültige Angabe machen! D: Tage, H: Stunde, M: Minuten").setEphemeral(true).queue();
                            return;
                        }

                        AutoMessages message = new  AutoMessages(event.getOption("text").getAsString(), event.getOption("delay").getAsInt(), event.getOption("unit").getAsString());

                        message.insert(message);

                        event.reply("Erfolgreich!").setEphemeral(true).queue();

                        break;
                    case "delete":
                        EmbedBuilder b = new EmbedBuilder();
                        b.setTitle("Wähle aus, welche Nachricht zu löschen ist!");
                        b.setColor(Color.decode(Broccoli.ColorCode));


                        Collection<SelectOption> options = new ArrayList<>();

                        for (AutoMessages messages : autoMessages.getAllMessages()){
                            options.add(SelectOption.of(messages.getId().toString() + " : " +  messages.getText().substring(0, 20), messages.getId().toString()));
                        }

                        if(options.isEmpty()) {
                            event.reply("Keine Nachrichten vorhanden!").setEphemeral(true).queue();
                            return;
                        }

                        event.replyEmbeds(b.build()).addComponents(ActionRow.of(StringSelectMenu.create("delete_automsg").setMaxValues(1)
                                        .addOptions(options)
                                .build())).setEphemeral(true).queue();
                        break;
                }
        }
    }
}

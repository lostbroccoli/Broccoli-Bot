package net.broccoli.modules.levelsystem.listener;

import net.broccoli.Broccoli;
import net.broccoli.modules.levelsystem.LevelSystem;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.selections.SelectOption;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

import java.awt.*;

public class StringSelect extends ListenerAdapter {


    private LevelSystem levelSystem = new LevelSystem();

    @Override
    public void onStringSelectInteraction(@NonNull StringSelectInteractionEvent event) {
        if(!event.getComponent().getCustomId().equals("buy_item")) {
            return;
        }

        for(SelectOption option : event.getSelectedOptions()) {
            switch (option.getValue()) {
                case "red": case "blue": case "green": case "purple": case "black": case "pink":
                    if(levelSystem.getCrumbs(event.getMember().getId()) == null) {
                        levelSystem.insertMemberCrumble(event.getMember().getId());
                        event.reply("Du hast leider nicht genügend Krümel, um dir was zu kaufen!").setEphemeral(true).queue();
                        return;
                    }
                    if(!(levelSystem.getCrumbs(event.getUser().getId()) >= 300L)) {
                        event.reply("Du hast leider nicht genügend Krümel, um dir was zu kaufen!").setEphemeral(true).queue();
                        return;
                    }
            }

            EmbedBuilder b = new EmbedBuilder();
            b.setColor(Color.decode(Broccoli.ColorCode));
            b.setTitle("Bist du sicher, das du dir dieses Item kaufen möchtest?");

            event.replyEmbeds(b.build()).addComponents(ActionRow.of(Button.primary("buy_" + option.getValue(), "Sicher!"), Button.danger("cancel", "Abbrechen!"))).setEphemeral(true).queue();
        }

    }
}

package net.broccoli.modules.levelsystem.listener;

import net.broccoli.Broccoli;
import net.broccoli.modules.levelsystem.LevelSystemManager;
import net.broccoli.modules.levelsystem.PurchasableRole;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.selections.SelectOption;
import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.modals.Modal;
import org.jspecify.annotations.NonNull;

import java.awt.*;

public class StringSelect extends ListenerAdapter {


    private LevelSystemManager levelSystemManager = new LevelSystemManager();

    @Override
    public void onStringSelectInteraction(@NonNull StringSelectInteractionEvent event) {

        if(!event.getCustomId().equals("crumble_store")) return;

        PurchasableRole purchasableRole = null;
        for(SelectOption option : event.getSelectedOptions()) {
            if(levelSystemManager.getPurchasableRole(event.getGuild().getId(), option.getValue()) != null || option.getValue().equalsIgnoreCase("show") || option.getValue().equalsIgnoreCase("own_role")) {


                switch (option.getValue()) {
                    case "show":
                        event.reply("Du hast **" + levelSystemManager.getCrumbledUser(event.getGuild().getId(), event.getMember().getId()).getCrumbles() + "** Krümel!").setEphemeral(true).queue();
                        break;

                    case "own_role":
                        if (!(levelSystemManager.getCrumbs(levelSystemManager.getCrumbledUser(event.getGuild().getId(), event.getMember().getId())) >= 50000L)) {
                            event.reply("Du hast leider nicht genügend Krümel, um dir was zu kaufen!").setEphemeral(true).queue();
                            return;
                        }
                        Modal modal = Modal.create("own_role", "Eigene Rolle erstellen und kaufen!")
                                .addComponents(net.dv8tion.jda.api.components.label.Label.of("Rollen-Name", TextInput.create("role_name", TextInputStyle.SHORT).setRequired(true).build()))
                                .addComponents(Label.of("Rollen-Farbe", TextInput.create("role_color", TextInputStyle.SHORT).setRequired(true).setPlaceholder("Nutze ein # Hex-Code! Beispiel: #ffb8c6").setMaxLength(7).build()))
                                .build();
                        event.replyModal(modal).queue();
                        break;

                    default:
                        purchasableRole = levelSystemManager.getPurchasableRole(event.getGuild().getId(), option.getValue());
                        if(!(levelSystemManager.getCrumbledUser(event.getGuild().getId(), event.getMember().getId()).getCrumbles() >= purchasableRole.getPrice())) {
                            event.reply("Du hast leider nicht genügend Krümel, um dir das zu kaufen!").setEphemeral(true).queue();
                            return;
                        }
                        EmbedBuilder b = new EmbedBuilder();
                        b.setColor(Color.decode(Broccoli.ColorCode));
                        b.setTitle("Bist du sicher, das du dir dieses Item kaufen möchtest?");

                        event.replyEmbeds(b.build()).addComponents(ActionRow.of(Button.primary(option.getValue(), "Sicher!"))).setEphemeral(true).queue();
                }
            }


        }

    }
}

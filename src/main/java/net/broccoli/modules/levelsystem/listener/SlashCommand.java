package net.broccoli.modules.levelsystem.listener;

import net.broccoli.Broccoli;
import net.broccoli.modules.levelsystem.LevelSystem;
import net.broccoli.modules.levelsystem.utils.CrumbData;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.selections.StringSelectMenu;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

import java.awt.*;
import java.util.List;


public class SlashCommand extends ListenerAdapter {

    private CrumbData crumbData = new CrumbData();
    private LevelSystem levelSystem = new LevelSystem();

    @Override
    public void onSlashCommandInteraction(@NonNull SlashCommandInteractionEvent event) {
        switch (event.getName()) {
            case "crumbs":
                switch (event.getSubcommandName()) {
                    case "buy":
                        if(hasRole(event.getMember(), event.getGuild().getRoleById("1473418335512432661"))) {
                            event.reply("Du bist ein Teammitglied*, daher kannst du aktuell diese Funktion des Botes nicht nutzen!").setEphemeral(true).queue();
                            return;
                        }

                        EmbedBuilder b = new EmbedBuilder();
                        b.setTitle("Kaufe dir mit deinen Krümeln interessante Extras!");
                        b.setColor(Color.decode(Broccoli.ColorCode));

                        event.replyEmbeds(b.build()).addComponents(ActionRow.of(StringSelectMenu.create("buy_item").setMaxValues(1)
                                .addOption("Rot", "red", "Kaufe dir rote Farbe für deinen Namen!")
                                .addOption("Blau", "blue", "Kaufe dir blaue Farbe für deinen Namen!")
                                .addOption("Grün", "green", "Kaufe dir grüne Farbe für deinen Namen!")
                                .addOption("Lila", "purple", "Kaufe dir lila Farbe für deinen Namen!")
                                .addOption("Schwarz", "black", "Kaufe dir schwarze Farbe für deinen Namen!")
                                .addOption("Pink", "pink", "Kaufe dir pinke Farbe für deinen Namen!").build())).setEphemeral(true).queue();
                        break;

                    case "set":
                        crumbData.updateCrumbles(event.getOption("user").getAsUser().getId(), event.getOption("count").getAsInt());
                        event.reply("Der User " + event.getOption("user").getAsUser().getName() + " hat jetzt " + crumbData.getCrumbs(event.getOption("user").getAsUser().getId()) + " Krümel!").setEphemeral(true).queue();
                        break;

                    case "show":
                        event.reply("Der User " + event.getOption("user").getAsUser().getName() + " hat " + crumbData.getCrumbs(event.getOption("user").getAsUser().getId()) + " Krümel!").setEphemeral(true).queue();
                        break;
                }
                break;
        }
    }

    private boolean hasRole(Member member, Role role) {
        List<Role> memberRoles = member.getRoles();
        return memberRoles.contains(role);
    }
}

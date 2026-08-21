package net.broccoli.modules.levelsystem.listener;

import net.broccoli.modules.levelsystem.LevelSystemManager;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

import java.awt.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ModalInteraction extends ListenerAdapter {

    private LevelSystemManager levelSystemManager = new LevelSystemManager();

    @Override
    public void onModalInteraction(@NonNull ModalInteractionEvent event) {
        switch (event.getModalId()) {
            case "own_role":
                String rolename = event.getValue("role_name").getAsString();
                String colorcode = event.getValue("role_color").getAsString();

                if(!isValidHexaCode(colorcode)) {
                    event.reply("Du musst einen gültigen Hex-Code angeben!").setEphemeral(true).queue();
                    return;
                }

                event.getGuild().createRole().setName(rolename).setMentionable(false).setHoisted(true).setColor(Color.decode(colorcode)).onSuccess( role -> {
                    event.getGuild().addRoleToMember(event.getMember(), role).queue();
                }).and(event.deferReply()).and(event.reply("Du hast nun deine eigene Rolle!").setEphemeral(true)).submit();

                levelSystemManager.updateCrumbles(levelSystemManager.getCrumbledUser(event.getGuild().getId(), event.getMember().getId()), levelSystemManager.getCrumbs(levelSystemManager.getCrumbledUser(event.getGuild().getId(), event.getMember().getId())) - 50000L);

        }
    }

    private boolean isValidHexaCode(String str)
    {
        // Regex to check valid hexadecimal color code.
        String regex = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$";

        // Compile the ReGex
        Pattern p = Pattern.compile(regex);

        // If the string is empty
        // return false
        if (str == null) {
            return false;
        }

        // Pattern class contains matcher() method
        // to find matching between given string
        // and regular expression.
        Matcher m = p.matcher(str);

        // Return if the string
        // matched the ReGex
        return m.matches();
    }
}

package net.broccoli.modules.levelsystem.listener;

import net.broccoli.modules.levelsystem.LevelSystem;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class ButtonInteraction extends ListenerAdapter {

    private String red = "1477361165339463762";
    private String blue = "1477361236445237528";
    private String green = "1477361329647124642";
    private String purple = "1477361429685338175";
    private String black = "1477361463814394079";
    private String pink = "1477361495011627048";

    private LevelSystem levelSystem = new LevelSystem();

    @Override
    public void onButtonInteraction(@NonNull ButtonInteractionEvent event) {
        if (!event.getComponentId().startsWith("buy_")) return;

        switch (event.getComponentId()) {
            case "buy_red":
                if(hasRole(event.getMember(), event.getGuild().getRoleById(red))) {
                    event.reply("Du hast dieses Item bereits!").setEphemeral(true).queue();
                    return;
                }
                event.getGuild().addRoleToMember(event.getUser(), event.getGuild().getRoleById(red)).
                        and(event.reply("Du hast dir erfolgreich das Item gekauft!").setEphemeral(true)).queue();
                levelSystem.updateCrumbles(event.getUser().getId(), levelSystem.getCrumbs(event.getUser().getId()) - 300);

                break;
            case "buy_blue":
                if(hasRole(event.getMember(), event.getGuild().getRoleById(blue))) {
                    event.reply("Du hast dieses Item bereits!").setEphemeral(true).queue();
                    return;
                }
                event.getGuild().addRoleToMember(event.getUser(), event.getGuild().getRoleById(blue)).
                        and(event.reply("Du hast dir erfolgreich das Item gekauft!").setEphemeral(true)).queue();
                levelSystem.updateCrumbles(event.getUser().getId(), levelSystem.getCrumbs(event.getUser().getId()) - 300);

                break;
            case "buy_green":
                if(hasRole(event.getMember(), event.getGuild().getRoleById(green))) {
                    event.reply("Du hast dieses Item bereits!").setEphemeral(true).queue();
                    return;
                }
                event.getGuild().addRoleToMember(event.getUser(), event.getGuild().getRoleById(green)).
                        and(event.reply("Du hast dir erfolgreich das Item gekauft!").setEphemeral(true)).queue();
                levelSystem.updateCrumbles(event.getUser().getId(), levelSystem.getCrumbs(event.getUser().getId()) - 300);

                break;
            case "buy_purple":
                if(hasRole(event.getMember(), event.getGuild().getRoleById(purple))) {
                    event.reply("Du hast dieses Item bereits!").setEphemeral(true).queue();
                    return;
                }
                event.getGuild().addRoleToMember(event.getUser(), event.getGuild().getRoleById(purple)).
                        and(event.reply("Du hast dir erfolgreich das Item gekauft!").setEphemeral(true)).queue();
                levelSystem.updateCrumbles(event.getUser().getId(), levelSystem.getCrumbs(event.getUser().getId()) - 300);

                break;
            case "buy_black":
                if(hasRole(event.getMember(), event.getGuild().getRoleById(black))) {
                    event.reply("Du hast dieses Item bereits!").setEphemeral(true).queue();
                    return;
                }
                event.getGuild().addRoleToMember(event.getUser(), event.getGuild().getRoleById(black)).
                        and(event.reply("Du hast dir erfolgreich das Item gekauft!").setEphemeral(true)).queue();
                levelSystem.updateCrumbles(event.getUser().getId(), levelSystem.getCrumbs(event.getUser().getId()) - 300);

                break;
            case "buy_pink":
                if(hasRole(event.getMember(), event.getGuild().getRoleById(pink))) {
                    event.reply("Du hast dieses Item bereits!").setEphemeral(true).queue();
                    return;
                }
                event.getGuild().addRoleToMember(event.getUser(), event.getGuild().getRoleById(pink)).
                        and(event.reply("Du hast dir erfolgreich das Item gekauft!").setEphemeral(true)).queue();
                levelSystem.updateCrumbles(event.getUser().getId(), levelSystem.getCrumbs(event.getUser().getId()) - 300);

                break;
        }

    }

    private boolean hasRole(Member member, Role role) {
        List<Role> memberRoles = member.getRoles();
        return memberRoles.contains(role);
    }
}

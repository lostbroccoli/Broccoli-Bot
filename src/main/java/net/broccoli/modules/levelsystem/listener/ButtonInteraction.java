package net.broccoli.modules.levelsystem.listener;

import net.broccoli.modules.levelsystem.CrumbledUser;
import net.broccoli.modules.levelsystem.LevelSystemManager;
import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.modals.Modal;
import org.jspecify.annotations.NonNull;

public class ButtonInteraction extends ListenerAdapter {

    private LevelSystemManager levelSystemManager = new LevelSystemManager();

    @Override
    public void onButtonInteraction(@NonNull ButtonInteractionEvent event) {

        if (levelSystemManager.getPurchasableRole(event.getGuild().getId(), event.getComponentId()) != null || event.getComponentId().equals("buy_own_role")) {
            switch (event.getComponentId()) {
                default:
                    CrumbledUser user = levelSystemManager.getCrumbledUser(event.getGuild().getId(), event.getMember().getId());

                    for (String id : levelSystemManager.getOwnedRoles(user)) {
                        if(id != null) {
                            if (id.equals(event.getComponentId())) {
                                event.reply("Du hast dieses Item bereits!").setEphemeral(true).queue();
                                return;
                            }
                        }
                    }

                    event.getGuild().addRoleToMember(event.getUser(), event.getGuild().getRoleById(levelSystemManager.getPurchasableRole(event.getGuild().getId(), event.getComponentId()).getRoleid())).
                            and(event.reply("Du hast dir erfolgreich das Item gekauft!").setEphemeral(true)).queue();
                    levelSystemManager.updateCrumbles(user, levelSystemManager.getCrumbs(user) - levelSystemManager.getPurchasableRole(event.getGuild().getId(), event.getComponentId()).getPrice());
                    levelSystemManager.updatePurchasedItems(user, event.getComponentId());
                    break;
            }
        }
    }
}

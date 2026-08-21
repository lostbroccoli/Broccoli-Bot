package net.broccoli.modules.letsapprove.listener;

import net.broccoli.modules.letsapprove.LetsApprove;
import net.broccoli.modules.letsapprove.LetsApproveManager;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ButtonInteract extends ListenerAdapter {

    private LetsApproveManager manager = new LetsApproveManager();

    @Override
    public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {

        if(manager.getLetsApproveSystem(event.getGuild().getId()) == null) return;

        LetsApprove letsApprove = manager.getLetsApproveSystem(event.getGuild().getId());

        String userid = event.getMessage().getEmbeds().get(0).getFooter().getText();

        switch (event.getComponentId()){
            case "letsapprove_accept":
                for(String teamroleid : letsApprove.getTeamroles()) {
                    if(hasRole(event.getMember(), event.getGuild().getRoleById(teamroleid))) {
                        if (!hasRole(event.getGuild().getMemberById(userid), event.getGuild().getRoleById(letsApprove.getVerifiedrole()))) {
                            event.getGuild().addRoleToMember(event.getGuild().getMemberById(userid), event.getGuild().getRoleById(letsApprove.getUnverifiedrole()))
                                    .and(event.getChannel().sendMessage("User:in " + event.getGuild().getMemberById(userid).getEffectiveName() + " wurde verifiziert!")).queue();
                        }
                    }
                }
                break;
            case "letsapprove_deny":
                if(event.getGuild().getMemberById(userid) != null) {
                    event.getGuild().getMemberById(userid).kick().and(event.getChannel().sendMessage("Die Vorstellung wurde abgelehnt!")).queue();
                }
                break;
        }
    }

    private static boolean hasRole(Member member, Role role) {
        List<Role> memberRoles = member.getRoles();
        return memberRoles.contains(role);
    }
}

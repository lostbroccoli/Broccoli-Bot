package net.broccoli.modules.ticketmodule;

import dev.omardiaa.transcript.jda.service.TranscriberClient;
import net.broccoli.Broccoli;
import net.broccoli.modules.mysql.BroccoliData;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class TicketModule extends ListenerAdapter {

    private String serverid;
    private String colorcode;
    private String paneltitle;
    private String paneldesc;
    private String panelchannel;
    private String ticketcategory;
    private String ticketlog;
    private List<String> roleids;

    public TicketModule(String serverid, String colorcode, String paneltitle, String paneldesc, String panelchannel, String ticketcategory, String ticketlog, List<String> roleids) {
        this.serverid = serverid;
        this.colorcode = colorcode;
        this.paneltitle = paneltitle;
        this.paneldesc = paneldesc;
        this.panelchannel = panelchannel;
        this.ticketcategory = ticketcategory;
        this.ticketlog = ticketlog;
        this.roleids = roleids;
    }

    public void setServerid(String serverid) {
        this.serverid = serverid;
    }

    public void setColorcode(String colorcode) {
        this.colorcode = colorcode;
    }

    public void setPaneltitle(String paneltitle) {
        this.paneltitle = paneltitle;
    }

    public void setPaneldesc(String paneldesc) {
        this.paneldesc = paneldesc;
    }

    public void setPanelchannel(String panelchannel) {
        this.panelchannel = panelchannel;
    }

    public void setTicketcategory(String ticketcategory) {
        this.ticketcategory = ticketcategory;
    }

    public void setTicketlog(String ticketlog) {
        this.ticketlog = ticketlog;
    }

    public void setRoleids(List<String> roleid) {
        this.roleids = roleid;
    }

    public String getServerid() {
        return serverid;
    }

    public String getColorcode() {
        return colorcode;
    }

    public String getPaneltitle() {
        return paneltitle;
    }

    public String getPaneldesc() {
        return paneldesc;
    }

    public String getPanelchannel() {
        return panelchannel;
    }

    public String getTicketcategory() {
        return ticketcategory;
    }

    public String getTicketlog() {
        return ticketlog;
    }

    public List<String> getRoleids() {
        return roleids;
    }
}

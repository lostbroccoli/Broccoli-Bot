package net.broccoli.modules.ticketmodule;

public enum TicketModuleConfig {

    TICKET_SUPPORT_PANEL_CHANNEL("1474848559839842495"),
    TICKET_CATEGORY("1474846006733574266"),
    TICKET_TEAMROLE("1473418335512432661"),
    TICKET_LOGGING_CHANNEL("1474887006558490675"),
    TICKET_FOOTER("Brokkoliversum ♥");

    private String id;

    private TicketModuleConfig(String id) {
        this.id = id;
    }

    public String getID() {
        return id;
    }
}

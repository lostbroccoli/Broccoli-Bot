package net.broccoli.modules.automatedmessages;

import net.broccoli.Broccoli;
import net.dv8tion.jda.api.EmbedBuilder;

import java.awt.*;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.*;

public class TImedMessages {


    private boolean firstStart = true;
    private AutoMessages autoMessages = new AutoMessages();
    ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();


    public void init() {
        startTimers();
    }

    private void startTimers() {
        TimeUnit unit = TimeUnit.HOURS;
        int delay = 1;

        for (AutoMessages message : autoMessages.getAllMessages()) {
            switch (message.getUnit()) {
                case "d":
                case "D":
                    unit = TimeUnit.DAYS;
                    break;
                case "h":
                case "H":
                    unit = TimeUnit.HOURS;
                    break;
                case "m":
                case "M":
                    unit = TimeUnit.MINUTES;
                    break;
            }
            delay = message.getDelay();

            scheduledExecutorService.scheduleAtFixedRate(new Runnable() {
                @Override
                public void run() {
                    if(message.getId() == null) {
                        return;
                    }
                    if(firstStart) return;
                    Broccoli.getJda().getGuildById("1473415120179695923").getTextChannelById("1473625375459377236")
                            .sendMessageEmbeds(new EmbedBuilder()
                                    .setTitle("Nützliche Infos: #" + message.getId())
                                    .setDescription(message.getText())
                                    .setColor(Color.decode(Broccoli.ColorCode)).build()).queue();
                }
            }, 0, delay, unit);
        }
        firstStart = false;
    }
}

package net.broccoli.modules.interactions;


import net.broccoli.Broccoli;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import okhttp3.*;
import org.jspecify.annotations.NonNull;

import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.Random;

public class Interactions extends ListenerAdapter {

    private InteractionData interactionData = new InteractionData();

    @Override
    public void onMessageReceived(@NonNull MessageReceivedEvent event) {
        if(!event.getMessage().getContentStripped().startsWith("bro") && !event.getMessage().getContentStripped().startsWith("Bro") && !event.getMessage().getContentStripped().startsWith("bRO") && !event.getMessage().getContentStripped().startsWith("BRO")) return;

        String[] args = event.getMessage().getContentStripped().split(" ");

        switch (args[1]) {
            case "hug": case "kiss": case "cuddle": case "love": case "punch":

                EmbedBuilder builder = new EmbedBuilder();
                List<String> gifs = interactionData.getGifs(args[1]);

                builder.setImage(gifs.get(new Random().nextInt(gifs.size())));
                builder.setColor(Color.decode(Broccoli.ColorCode));
                event.getChannel().asTextChannel().sendMessageEmbeds(builder.build()).queue();
                break;
            case "help":
                event.getChannel().asTextChannel().sendMessage("Du kannst gerne mit brok <ACTION> Aktionen ausführen! Folgende sind verfügbar: \n`hug, kiss, cuddle, love, punch`").queue();
                break;
        }
    }

    @Override
    public void onSlashCommandInteraction(@NonNull SlashCommandInteractionEvent event) {
        switch (event.getName()) {
            case "interactions":
                List<String> urls = List.of(event.getOption("url").getAsString().split(" "));
                String category = event.getOption("category").getAsString();

                for(String url : urls) {
                    if(!interactionData.gifExists(url)) {
                        interactionData.insertGif(url, category);
                    }
                }
                event.reply("Erfolgreich!").setEphemeral(true).queue();
        }
    }
}

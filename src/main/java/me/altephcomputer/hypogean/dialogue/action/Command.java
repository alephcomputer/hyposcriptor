package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;

public class Command implements Actionable {

    @Override
    public String baseCommand() {
        return "COMMAND";
    }

    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String actionableCommand = PlaceholderAPI.setPlaceholders(talkingContext.getTriggerContext().getPlayer(), arguments);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), actionableCommand);
    }
}

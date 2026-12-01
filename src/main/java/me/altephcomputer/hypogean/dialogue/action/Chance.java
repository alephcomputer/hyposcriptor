package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.clip.placeholderapi.PlaceholderAPI;

import java.util.concurrent.ThreadLocalRandom;

public class Chance implements Actionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    @Override
    public String baseCommand() {
        return "CHANCE";
    }

    // CHANCE::[chance] (0 -> 100)::ACTION... ->
    // [chance]::ACTION...
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::", 2);
        if (ThreadLocalRandom.current().nextInt(0, 100) <
                Integer.parseInt(PlaceholderAPI.setPlaceholders(talkingContext.getTriggerContext().getPlayer(), args[0]))) {
            dialogueManager.actionableUnparsedExecute(talkingContext, args[1]);
        }
    }
}

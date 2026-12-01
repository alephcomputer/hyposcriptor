package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.ParsedActionable;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import org.bukkit.Bukkit;

import java.util.List;

public class Wait implements SequencedActionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    @Override
    public String baseCommand() {
        return "WAIT";
    }

    // due to me being a dumbass, this action is forced to be WAIT::TICKS::ACTION... - not anymore
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        /*
        String[] args = arguments.split("::", 2);
        Bukkit.getScheduler().runTaskLater(Hyposcriptor.getInstance(), () -> {
            dialogueManager.actionableUnparsedExecute(talkingContext, args[1]);
        }, Long.parseLong(PlaceholderAPI.setPlaceholders(talkingContext.getTriggerContext().getPlayer(), args[0])));
         */
    }

    // batch method
    @Override
    public void trigger(TalkingContext talkingContext, String arguments, List<ParsedActionable> remaining) {
        int ticks = Integer.parseInt(arguments);
        Bukkit.getScheduler().runTaskLater(Hyposcriptor.getInstance(), () -> dialogueManager.executeActions(talkingContext, remaining), ticks);
    }
}

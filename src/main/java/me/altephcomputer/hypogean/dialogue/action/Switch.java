package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.clip.placeholderapi.PlaceholderAPI;

public class Switch implements Actionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    @Override
    public String baseCommand() {
        return "SWITCH";
    }

    // SWITCH::[argument]::ACTION1::[case1]::SWITCHLINK::ACTION2::[case2]::SWITCHLINK::ACTION3... ->
    // [argument]::ACTION1::[case1]::SWITCHLINK::ACTION2::[case2]::SWITCHLINK::ACTION3...
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::", 2);
        String compared = PlaceholderAPI.setPlaceholders(talkingContext.getTriggerContext().getPlayer(), args[0]);

        String[] actionAndCase = args[1].split("::SWITCHLINK::");
        for (String casedAction : actionAndCase) {
            int index = casedAction.lastIndexOf("::");
            if (casedAction.substring(index+2).equals(compared)) {
                dialogueManager.actionableUnparsedExecute(talkingContext, casedAction.substring(0, index));
            }
        }
    }
}

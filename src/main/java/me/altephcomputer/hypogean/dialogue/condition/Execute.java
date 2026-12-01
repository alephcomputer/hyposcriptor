package me.altephcomputer.hypogean.dialogue.condition;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.TriggerContext;

public class Execute implements Conditionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    @Override
    public String baseCondition() {
        return "EXECUTE";
    }

    // a Conditionable that works literally exactly like If -> Boolean. useful in some cases.

    // EXECUTE::BOOLEAN::CONDITIONABLE::EXECUTE::ACTIONABLE...
    // -> BOOLEAN::CONDITIONABLE::EXECUTE::ACTIONABLE...
    @Override
    public boolean check(TriggerContext triggerContext, String argument) {
        String[] splitBoolean = argument.split("::", 2);
        String[] args = splitBoolean[1].split("::EXECUTE::");
        if (splitBoolean[0].equalsIgnoreCase("true")) {
            if (dialogueManager.conditionableUnparsedCheck(triggerContext, args[0])) {
                dialogueManager.conditionableUnparsedCheck(triggerContext, args[1]);
            }
        } else if (splitBoolean[0].equalsIgnoreCase("false")) {
            if (!dialogueManager.conditionableUnparsedCheck(triggerContext, args[0])) {
                dialogueManager.conditionableUnparsedCheck(triggerContext, args[1]);
            }
        }
        return true;
    }
}

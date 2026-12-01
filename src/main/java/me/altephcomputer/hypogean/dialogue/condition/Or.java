package me.altephcomputer.hypogean.dialogue.condition;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.TriggerContext;

public class Or implements Conditionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    @Override
    public String baseCondition() {
        return "OR";
    }

    // OR::CONDITION::OR::CONDITION::OR::CONDITION...
    // -> CONDITION::OR::CONDITION::OR::CONDITION...
    @Override
    public boolean check(TriggerContext triggerContext, String argument) {
        String[] args = argument.split("::OR::");
        for (String condition : args) {
            if (dialogueManager.conditionableUnparsedCheck(triggerContext, condition)) {
                return true;
            }
        }
        return false;
    }
}

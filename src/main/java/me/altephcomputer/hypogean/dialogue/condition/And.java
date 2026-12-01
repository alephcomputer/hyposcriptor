package me.altephcomputer.hypogean.dialogue.condition;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.TriggerContext;

public class And implements Conditionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    @Override
    public String baseCondition() {
        return "AND";
    }

    // AND::CONDITION::AND::CONDITION::AND::CONDITION...
    // -> CONDITION::AND::CONDITION::AND::CONDITION...
    @Override
    public boolean check(TriggerContext triggerContext, String argument) {
        String[] args = argument.split("::AND::");
        for (String condition : args) {
            if (dialogueManager.conditionableUnparsedCheck(triggerContext, condition)) {
                continue;
            }
            return false;
        }
        return true;
    }
}

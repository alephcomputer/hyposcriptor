package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Prison;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.TalkingContext;

public class Connect implements Actionable {
    final DialogueManager dialogueManager = Prison.getInstance().getDialogueManager();
    @Override
    public String baseCommand() {
        return "CONNECT";
    }

    // CONNECT::ACTION::CONNECT::ACTION2...
    // -> ACTION::CONNECT::ACTION2::CONNECT::ACTION3...
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::CONNECT::");
        for (String executable : args) {
            dialogueManager.actionableUnparsedExecute(talkingContext, executable);
        }
    }
}

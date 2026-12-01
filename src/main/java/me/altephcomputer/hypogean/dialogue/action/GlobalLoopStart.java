package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.Dialogue;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.DialogueNode;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.dialogue.trigger.GlobalLoopTriggers;

public class GlobalLoopStart implements Actionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    final GlobalLoopTriggers globalLoopTriggers = Hyposcriptor.getInstance().getGlobalLoopTriggers();
    @Override
    public String baseCommand() {
        return "GLOBALLOOPSTART";
    }

    // GLOBALLOOPSTART::DIALOGUEID::NODEID::PERIOD
    // -> DIALOGUEID::NODEID::PERIOD
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::");
        Dialogue dialogue = dialogueManager.getDialogue(args[0]);
        if (dialogue != null) {
            DialogueNode dialogueNode = dialogue.getNode(args[1]);
            if (dialogueNode != null) {
                globalLoopTriggers.registerTaskFromActionable(dialogueNode, Integer.parseInt(args[2]));
            }
        }
    }
}

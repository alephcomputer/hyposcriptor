package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.*;

public class NodeExecute implements Actionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    @Override
    public String baseCommand() {
        return "NODEEXECUTE";
    }

    // NODEEXECUTE::node::[boolean if requirement is set] ->
    // node::[boolean if requirement is set]

    // whether or not the nodeID for the dialoguenode accessed will be forced on the player.
    // this is false by default.
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::");
        Dialogue dialogue = talkingContext.getDialogue();
        DialogueNode node = dialogue.getNodes().get(args[0]);

        // yes, this does mean that a NODE triggered through NODEEXECUTE inherit the data from
        // its parent node. the child node must specify that it is of that TriggerType
        TalkingContext newTalkingContext =
                new TalkingContext(talkingContext.getTriggerContext(), dialogue, node);

        if (args[1].equalsIgnoreCase("true")) {
            dialogueManager.lastAccessibleNode.put(talkingContext.getTriggerContext().getPlayer().getUniqueId(),
                   dialogue.getDialogueID() + "_" + node.getNodeID());
        }

        for (ParsedActionable action : node.getDialogueActions()) {
            dialogueManager.actionableExecute(action, newTalkingContext);
        }
    }
}

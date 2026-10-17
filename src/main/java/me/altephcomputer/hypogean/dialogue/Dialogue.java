package me.altephcomputer.hypogean.dialogue;

import lombok.Getter;

import java.util.Map;

public class Dialogue {
    @Getter
    private final String dialogueID;
    // name of the dialogue file.
    @Getter
    private final String npcName;
    // in some cases, if there are two npcs talking to each other, you may just have to use
    // MESSAGERAW::... im lazy as fuck

    @Getter
    private final Map<String, DialogueNode> nodes;

    public Dialogue(String dialogueID,
                    String npcName,
                    Map<String, DialogueNode> nodes) {

        this.dialogueID = dialogueID;
        this.npcName = npcName;
        this.nodes = nodes;
    }

    public DialogueNode getNode(String nodeID) {
        return nodes.get(nodeID);
    }
}

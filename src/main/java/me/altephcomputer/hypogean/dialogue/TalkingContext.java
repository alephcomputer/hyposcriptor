package me.altephcomputer.hypogean.dialogue;

import lombok.Getter;

public class TalkingContext {
    @Getter
    private final TriggerContext triggerContext;
    @Getter
    private final Dialogue dialogue;
    @Getter
    private final DialogueNode node;

    public TalkingContext(TriggerContext triggerContext, Dialogue dialogue, DialogueNode node) {
        this.triggerContext = triggerContext;
        this.dialogue = dialogue;
        this.node = node;
    }
}

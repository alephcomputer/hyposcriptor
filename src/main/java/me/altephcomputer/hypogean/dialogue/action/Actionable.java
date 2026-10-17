package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.dialogue.trigger.TriggerType;

public interface Actionable {
    String baseCommand();
    default TriggerType.Triggerable type() {
        return TriggerType.Triggerable.PLAYER;
    }
    void trigger(TalkingContext talkingContext, String arguments);
}

package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.ParsedActionable;
import me.altephcomputer.hypogean.dialogue.TalkingContext;

import java.util.List;

public interface SequencedActionable extends Actionable {
    // sequenced actionables are meta actionable, which can take in any List<ParsedActionable>,
    // is meta, and is often used to act upon the node that it resides in.
    void trigger(TalkingContext talkingContext, String arguments, List<ParsedActionable> remaining);
}

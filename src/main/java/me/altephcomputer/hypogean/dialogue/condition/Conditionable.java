package me.altephcomputer.hypogean.dialogue.condition;

import me.altephcomputer.hypogean.dialogue.TriggerContext;
import me.altephcomputer.hypogean.dialogue.trigger.TriggerType;

public interface Conditionable {
    String baseCondition();
    boolean check(TriggerContext triggerContext, String argument);
    // yo alright so uh conditionable work exactly like actionable but it return a boolean
    // i am fucking lazy so fault is on the yml editor ((me)):

    // general conditionable : use common sense to seperate. all dialoguenode get pass
    // a triggercontext with Player. if for example a KillEntity Conditionable get passed
    // to a NodeDialogue not with TriggerType of null, then return false, and then shit
    // on the console

    // also nodedialogue has List<ParsedCondition> and List<TriggerableType> seperate so
    // uh yeah fault on the yml editor

    // or, actually, make Conditionable inherit TriggerType so it know what to check.
    default TriggerType.Triggerable triggerable() {
        return TriggerType.Triggerable.PLAYER;
    }
    // PLAYER is essentially the general Trigger for all nodes, so any Conditionables of
    // type PLAYER can take in any TriggerContext, but for example of type KILL or something
    // else, they can't. All triggers, by default must implement PLAYER. if they are to implement
    // anything else, it must have PLAYER in it

    // all above comments are bs, triggertype will implement triggerable -> reverse check on
    // node when checked.
}

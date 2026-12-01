package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.dialogue.trigger.GlobalLoopTriggers;

public class GlobalLoopCancel implements Actionable {
    final GlobalLoopTriggers globalLoopTriggers = Hyposcriptor.getInstance().getGlobalLoopTriggers();
    @Override
    public String baseCommand() {
        return "GLOBALLOOPCANCEL";
    }

    // GLOBALLOOPCANCEL::nodeID

    // the only way to reactivate
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::");
        if (globalLoopTriggers.doTaskExist(args[0])) {
            globalLoopTriggers.cancelTimer(args[0]);
        }
    }
}

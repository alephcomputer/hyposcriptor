package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.instance.InstanceManager;

public class ReloadMine implements Actionable {
    @Override
    public String baseCommand() {
        return "RELOADMINE";
    }

    // RELOADMINE::dummy
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        InstanceManager.loadMines();
    }
}

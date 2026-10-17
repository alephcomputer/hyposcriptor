package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.instance.InstanceManager;
import me.altephcomputer.hypogean.instance.Mine;
import me.altephcomputer.hypogean.instance.MineUtils;

public class ResetMine implements Actionable {
    @Override
    public String baseCommand() {
        return "RESETMINE";
    }

    // RESETMINE::REGIONID
    // -> REGIONID
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        Mine mine = InstanceManager.getMineFromRegion(arguments);
        if (mine != null) {
            MineUtils.resetMine(mine);
        }
    }
}

package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.utils.DisplayUtils;
import me.clip.placeholderapi.PlaceholderAPI;

public class MessageRaw implements Actionable {
    @Override
    public String baseCommand() {
        return "MESSAGERAW";
    }

    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        DisplayUtils.sendColorMessage(talkingContext.getTriggerContext().getPlayer(),
                PlaceholderAPI.setPlaceholders(talkingContext.getTriggerContext().getPlayer(), arguments));
    }
}

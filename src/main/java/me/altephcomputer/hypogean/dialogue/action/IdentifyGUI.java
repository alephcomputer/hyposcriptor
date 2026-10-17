package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Prison;
import me.altephcomputer.hypogean.dialogue.TalkingContext;

public class IdentifyGUI implements Actionable {
    @Override
    public String baseCommand() {
        return "IDENTIFYGUI";
    }

    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        final me.altephcomputer.hypogean.items.IdentifierGUI identifierGUI = Prison.getInstance().getIdentifierGUI();
        identifierGUI.openIdentifierGUI(talkingContext.getTriggerContext().getPlayer());
    }
}

package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Prison;
import me.altephcomputer.hypogean.dialogue.TalkingContext;

public class EnchantGUI implements Actionable {
    @Override
    public String baseCommand() {
        return "ENCHANTGUI";
    }

    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        final me.altephcomputer.hypogean.items.EnchantGUI itemGUIs = Prison.getInstance().getItemGUIs();
        itemGUIs.openEnchantGUI(talkingContext.getTriggerContext().getPlayer());
    }
}

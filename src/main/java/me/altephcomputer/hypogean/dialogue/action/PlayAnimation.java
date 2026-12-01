package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import org.bukkit.entity.Player;

public class PlayAnimation implements Actionable {
    @Override
    public String baseCommand() {
        return "PLAYANIMATION";
    }

    @Override
    public void trigger(TalkingContext context, String arguments) {
        Player player = context.getTriggerContext().getPlayer();
        Hyposcriptor.getInstance().getAnimationManager().play(arguments.trim(), player);
    }
}

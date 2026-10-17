package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.utils.DisplayUtils;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class Message implements Actionable {
    @Override
    public String baseCommand() {
        return "MESSAGE";
    }

    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        Player player = talkingContext.getTriggerContext().getPlayer();
        DisplayUtils.sendColorMessage(player,
                "&e[NPC] &f" + talkingContext.getDialogue().getNpcName() + "&f: "
                + PlaceholderAPI.setPlaceholders(player, arguments));
        DisplayUtils.playSound(player.getWorld(), player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1);
    }
}

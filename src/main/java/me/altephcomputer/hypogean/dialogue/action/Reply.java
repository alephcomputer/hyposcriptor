package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.utils.DisplayUtils;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.StringBinaryTag;
import net.kyori.adventure.nbt.TagStringIO;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class Reply implements Actionable {
    @Override
    public String baseCommand() {
        return "REPLY";
    }

    /*
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::", 2);
        Player player = talkingContext.getTriggerContext().getPlayer();
        DisplayUtils.sendClickableTellraw(player, PlaceholderAPI.setPlaceholders(player, args[1]), talkingContext.getDialogue().getDialogueID() + "<>" + args[0]);
        DisplayUtils.playSound(player.getWorld(), player.getLocation(), Sound.BLOCK_LEVER_CLICK, 1, 1);
        // for args[2], remember this only return the nodeID for now. within dialoguemanager,
        // please remember to prepend the dialogueid in it as well
    }
     */

    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::", 2);
        Player player = talkingContext.getTriggerContext().getPlayer();
        CompoundBinaryTag tag = CompoundBinaryTag.builder()
                .put("uuid", StringBinaryTag.stringBinaryTag(player.getUniqueId().toString()))
                .put("dialogue", StringBinaryTag.stringBinaryTag(talkingContext.getDialogue().getDialogueID()))
                .put("node", StringBinaryTag.stringBinaryTag(args[0]))
                .build();
        BinaryTagHolder holder = createTagHolder(tag);
        if (holder == null) return;
        Component component = Component.text(PlaceholderAPI.setPlaceholders(player, "§e(" + args[1].replace('&', '§') + "§e)"))
                .clickEvent(ClickEvent.custom(Key.key("hypogean", "reply"), holder));
        player.sendMessage(component);
        DisplayUtils.playSound(player.getWorld(), player.getLocation(), Sound.BLOCK_LEVER_CLICK, 1, 1);
    }

    private BinaryTagHolder createTagHolder(CompoundBinaryTag tag) {
        try {
            return BinaryTagHolder.binaryTagHolder(TagStringIO.tagStringIO().asString(tag));
        } catch (Exception e) {
            return null;
        }
    }
}

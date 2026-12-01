package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import org.bukkit.Bukkit;

public class ConnectWait implements Actionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    @Override
    public String baseCommand() {
        return "CONNECTWAIT";
    }

    // CONNECTWAIT::TICKS::ACTION1::WAITLINK::TICKS::ACTION2::WAITLINK::TICKS::ACTION3... ->
    // TICKS::ACTION1::WAITLINK::TICKS::ACTION2::WAITLINK::TICKS::ACTION3...
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::WAITLINK::");
        int tick = 0;
        for (String waitedAction : args) {
            String[] split = waitedAction.split("::", 2);
            tick += Integer.parseInt(split[0]);
            final int delay = tick;
            Bukkit.getScheduler().runTaskLater(Hyposcriptor.getInstance(), () -> {
                dialogueManager.actionableUnparsedExecute(talkingContext, split[1]);
            }, delay);
        }
    }
}

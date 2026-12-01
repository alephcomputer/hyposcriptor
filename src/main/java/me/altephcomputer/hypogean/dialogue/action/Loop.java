package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.ParsedActionable;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Loop implements SequencedActionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();

    @Override
    public String baseCommand() {
        return "LOOP";
    }

    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
    }

    @Override
    public void trigger(TalkingContext talkingContext, String arguments, List<ParsedActionable> remaining) {
        List<ParsedActionable> blockActions = new ArrayList<>();
        int endIndex = -1;
        for (int i = 0; i < remaining.size(); i++) {
            ParsedActionable action = remaining.get(i);
            if (action.actionable() instanceof LoopEnd) {
                endIndex = i;
                break;
            }
            blockActions.add(action);
        }

        String[] args = arguments.split("::", 2);
        int times = Integer.parseInt(args[0]);
        long interval = args.length > 1 ? Long.parseLong(args[1]) : 0;
        List<ParsedActionable> afterLoop = endIndex != -1 && endIndex + 1 < remaining.size()
                ? remaining.subList(endIndex + 1, remaining.size())
                : List.of();

        AtomicInteger counter = new AtomicInteger(0);
        final org.bukkit.scheduler.BukkitTask[] taskWrapper = new org.bukkit.scheduler.BukkitTask[1];
        taskWrapper[0] = Bukkit.getScheduler().runTaskTimer(Hyposcriptor.getInstance(), () -> {
            if (counter.getAndIncrement() >= times) {
                taskWrapper[0].cancel();
                dialogueManager.executeActions(talkingContext, afterLoop);
                return;
            }
            dialogueManager.executeActions(talkingContext, blockActions);
        }, 0L, interval);
    }

    public static class LoopEnd implements Actionable {
        @Override
        public String baseCommand() {
            return "LOOPEND";
        }

        @Override
        public void trigger(TalkingContext talkingContext, String arguments) {
        }
    }
}

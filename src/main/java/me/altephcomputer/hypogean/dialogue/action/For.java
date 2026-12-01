package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.ParsedActionable;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.List;

public class For implements SequencedActionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();

    @Override
    public String baseCommand() {
        return "FOR";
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
            if (action.actionable() instanceof EndFor) {
                endIndex = i;
                break;
            }
            blockActions.add(action);
        }

        String[] args = arguments.split("::", 3);
        String varName = args[0];
        String[] collection = args[1].split(",");
        int interval = args.length > 2 ? Integer.parseInt(args[2]) : 0;
        List<ParsedActionable> afterFor = endIndex != -1 && endIndex + 1 < remaining.size()
                ? remaining.subList(endIndex + 1, remaining.size())
                : List.of();

        for (int i = 0; i < collection.length; i++) {
            String currentItem = collection[i].trim();
            int delay = i * interval;
            Bukkit.getScheduler().runTaskLater(Hyposcriptor.getInstance(), () -> {
                List<ParsedActionable> processed = new ArrayList<>();
                for (ParsedActionable action : blockActions) {
                    String newArgs = action.arguments().replace("%" + varName + "%", currentItem);
                    processed.add(new ParsedActionable(action.actionable(), newArgs));
                }
                dialogueManager.executeActions(talkingContext, processed);
            }, delay);
        }

        if (!afterFor.isEmpty()) {
            int delay = Math.max(0, collection.length * interval);
            Bukkit.getScheduler().runTaskLater(Hyposcriptor.getInstance(), () -> dialogueManager.executeActions(talkingContext, afterFor), delay);
        }
    }

    public static class EndFor implements Actionable {
        @Override
        public String baseCommand() {
            return "ENDFOR";
        }

        @Override
        public void trigger(TalkingContext talkingContext, String arguments) {
        }
    }
}

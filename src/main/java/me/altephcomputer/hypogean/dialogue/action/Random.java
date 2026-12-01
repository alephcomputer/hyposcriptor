package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.ParsedActionable;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.clip.placeholderapi.PlaceholderAPI;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Random implements SequencedActionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();

    @Override
    public String baseCommand() {
        return "RANDOM";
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
            if (action.actionable() instanceof RandomEnd) {
                endIndex = i;
                break;
            }
            blockActions.add(action);
        }
        int count = Integer.parseInt(PlaceholderAPI.setPlaceholders(talkingContext.getTriggerContext().getPlayer(), arguments));
        List<ParsedActionable> shuffled = new ArrayList<>(blockActions);
        Collections.shuffle(shuffled);
        List<ParsedActionable> chosen = shuffled.subList(0, Math.min(count, shuffled.size()));
        dialogueManager.executeActions(talkingContext, chosen);
        if (endIndex != -1 && endIndex + 1 < remaining.size()) {
            dialogueManager.executeActions(talkingContext, remaining.subList(endIndex + 1, remaining.size()));
        }
    }

    public static class RandomEnd implements Actionable {
        @Override
        public String baseCommand() {
            return "RANDOMEND";
        }

        @Override
        public void trigger(TalkingContext talkingContext, String arguments) {
        }
    }
}

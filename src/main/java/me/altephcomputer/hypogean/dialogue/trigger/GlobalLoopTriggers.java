package me.altephcomputer.hypogean.dialogue.trigger;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.DialogueNode;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.dialogue.TriggerContext;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class GlobalLoopTriggers {
    private final Map<String, BukkitTask> tasks = new HashMap<>();
    private DialogueManager dialogueManager() {
        return Hyposcriptor.getInstance().getDialogueManager();
    }
    public void register() {
        for (Map.Entry<DialogueNode, Integer> node : dialogueManager().nodeToGlobalTimer.entrySet()) {
            DialogueNode dialogueNode = node.getKey();
            registerTimer(dialogueNode.getNodeID(), node.getValue(), () -> {
                // lets pretend that Actionable doesnt exist for this trigger. why would you need it
                // static after all

                TriggerContext triggerContext = new TriggerContext(TriggerType.GLOBAL_LOOP, null, null, null, null);
                TalkingContext talkingContext = new TalkingContext(triggerContext, null, null);

                dialogueManager().executeActions(talkingContext, dialogueNode.getDialogueActions()
                );
            });
        }
    }

    public void registerTimer(String id, long period, Runnable runnable) {
        BukkitTask old = tasks.remove(id);
        if (old != null) { old.cancel(); }
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(Hyposcriptor.getInstance(), runnable, 0L, period);
        tasks.put(id, task);
    }

    public void cancelTimer(String id) {
        BukkitTask task = tasks.remove(id);
        if (task != null) {
            task.cancel();
        }
    }

    public boolean doTaskExist(String id) {
        return tasks.containsKey(id);
    }

    public void registerTaskFromActionable(DialogueNode node, int period) {
        if (!node.getTriggerTypes().contains(TriggerType.GLOBAL_LOOP)) {
            return;
        }
        if (!doTaskExist(node.getNodeID())) {
            registerTimer(node.getNodeID(), period, () -> {
                TriggerContext triggerContext = new TriggerContext(TriggerType.GLOBAL_LOOP, null, null, null, null);
                /*
                for (ParsedActionable action : node.getDialogueActions()) {
                    dialogueManager().actionableExecute(action, talkingContext);
                }
                 */

                dialogueManager().executeNode(null, null, triggerContext);
            });
        }
    }
}

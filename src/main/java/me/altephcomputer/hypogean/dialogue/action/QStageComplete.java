package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.dialogue.TriggerContext;
import me.altephcomputer.hypogean.dialogue.quest.Quest;
import me.altephcomputer.hypogean.dialogue.quest.QuestManager;
import me.altephcomputer.hypogean.dialogue.trigger.TriggerType;
import me.altephcomputer.hypogean.utils.DisplayUtils;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class QStageComplete implements Actionable {
    final QuestManager questManager = Hyposcriptor.getInstance().getQuestManager();
    @Override
    public String baseCommand() {
        return "QSTAGECOMPLETE";
    }

    // QSTAGECOMPLETE::QUESTID::STAGE
    // -> QUESTID::STAGE

    // the checking logic is in questmanager
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::");
        Quest quest = questManager.getQuest(args[0]);
        if (quest == null) return;
        Player player = talkingContext.getTriggerContext().getPlayer();
        if (questManager.getCurrentStage(player, args[0]).getStage() > Integer.parseInt(args[1])) return;
        questManager.completeStage(player,
                quest,
                quest.getQuestStage(Integer.parseInt(args[1])),
                new TriggerContext(TriggerType.ACTIONABLE,
                        player,
                        null,
                        null,
                        null)
        );
        Bukkit.getScheduler().runTaskLater(Hyposcriptor.getInstance(), () -> {
            if (quest.getStages().get(Integer.parseInt(args[1])).getInstruction() != null) {
                DisplayUtils.playSound(player.getWorld(), player.getLocation(), Sound.BLOCK_LEVER_CLICK, 1f, 1f);
                DisplayUtils.sendColorMessage(player, "&e&l" + quest.getDisplayName() + "&f: " + quest.getStages().get(Integer.parseInt(args[1])).getInstruction());
            }
        }, 2L);
    }
}

package me.altephcomputer.hypogean.dialogue;

import lombok.Getter;
import me.altephcomputer.hypogean.dialogue.trigger.TriggerType;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;

public class TriggerContext {
    @Getter
    private final TriggerType trigger;
    @Nullable
    @Getter
    private final Player player;
    @Nullable
    @Getter
    private final Entity affectedEntity;
    @Nullable
    @Getter
    private final Block affectedBlock;
    @Nullable
    @Getter
    private final ItemStack affectedItem;

    public TriggerContext(TriggerType trigger, @Nullable Player player, @Nullable Entity affectedEntity, @Nullable Block affectedBlock, @Nullable ItemStack affectedItem) {
        this.trigger = trigger;
        this.player = player;
        this.affectedEntity = affectedEntity;
        this.affectedBlock = affectedBlock;
        this.affectedItem = affectedItem;
    }
}

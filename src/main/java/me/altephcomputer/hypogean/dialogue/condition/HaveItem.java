package me.altephcomputer.hypogean.dialogue.condition;

import me.altephcomputer.hypogean.dialogue.TriggerContext;
import me.altephcomputer.hypogean.items.ItemManager;
import me.altephcomputer.hypogean.utils.InventoryUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class HaveItem implements Conditionable {
    private final String[] slots = {
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10",
            "11", "12", "13", "14", "15", "16", "17", "18", "19", "20",
            "21", "22", "23", "24", "25", "26", "27", "28", "29", "30",
            "31", "32", "33", "34", "35", "36", "37", "38", "39", "40"};

    @Override
    public String baseCondition() {
        return "HAVEITEM";
    }

    // HAVEITEM::SLOT::VANILLA/CUSTOM::ID
    // -> SLOT::VANILLA/CUSTOM::ID

    // pass "ALL" for slot to check all in inventory.
    // convention : 0-35 as normal, 36 as boots to 39 as helmet, 40 as offhand, -1 for mainhand
    // if there is a "," in the slot section, it'll be split to be checked individually.
    @Override
    public boolean check(TriggerContext triggerContext, String argument) {
        String[] args = argument.split("::");
        if (args[0].contains(",")) {
            String[] slots = args[0].split(",");
            for (String slot : slots) {
                if (slot.equals("-1")) {
                    if (slotCheck(triggerContext.getPlayer(), String.valueOf(triggerContext.getPlayer().getInventory().getHeldItemSlot()), args[1], args[2])) {
                        return true;
                    }
                    continue;
                }

                if (slotCheck(triggerContext.getPlayer(), slot, args[1], args[2])) {
                    return true;
                }
            }
            return false;

        } else if (args[0].equalsIgnoreCase("all")) {
            for (String slot : slots) {
                if (slotCheck(triggerContext.getPlayer(), slot, args[1], args[2])) {
                    return true;
                }
            }
            return false;
        } else if (args[0].equals("-1")) {
            return slotCheck(triggerContext.getPlayer(), String.valueOf(triggerContext.getPlayer().getInventory().getHeldItemSlot()), args[1], args[2]);
        } else {
            return slotCheck(triggerContext.getPlayer(), args[0], args[1], args[2]);
        }
    }

    public boolean slotCheck(Player player, String typedSlot, String typedMaterial, String id) {
        if (typedMaterial.equalsIgnoreCase("VANILLA")) {
            ItemStack item = player.getInventory().getItem(InventoryUtils.remapSlot(Integer.parseInt(typedSlot)));
            if (item == null || item.getType().isAir()) {
                return false;
            }
            return Material.valueOf(id).equals(item.getType());
        } else if (typedMaterial.equalsIgnoreCase("CUSTOM")) {
            ItemStack item = player.getInventory().getItem(InventoryUtils.remapSlot(Integer.parseInt(typedSlot)));
            if (item == null || item.getType().isAir()) {
                return false;
            }
            String internalID = ItemManager.getInternalIDFromItem(item);
            if (internalID != null) {
                return internalID.equalsIgnoreCase(id);
            }
            return false;
        }
        return false;
    }
}

package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Prison;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.misc.shops.ShopManager;

public class Shop implements Actionable {
    @Override
    public String baseCommand() {
        return "SHOP";
    }

    // SHOP::shopID
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        final ShopManager shopManager = Prison.getInstance().getShopManager();
        shopManager.openShop(ShopManager.getShop(arguments), talkingContext.getTriggerContext().getPlayer());
    }
}

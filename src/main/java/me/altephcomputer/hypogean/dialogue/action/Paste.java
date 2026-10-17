package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.utils.WorldEditUtils;

public class Paste implements Actionable {
    @Override
    public String baseCommand() {
        return "PASTE";
    }

    // PASTE::schemName::world::x::y::z (all int)
    // -> schemName::world::x::y::z (all int)
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::");
        int x = Integer.parseInt(args[2]);
        int y = Integer.parseInt(args[3]);
        int z = Integer.parseInt(args[4]);
        WorldEditUtils.paste(args[0], args[1], x, y, z);
    }
}

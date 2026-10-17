package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.particles.PExecutor;

public class Particle implements Actionable {
    @Override
    public String baseCommand() {
        return "PARTICLE";
    }

    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split(" ");
        int movementIndex = -1;

        for (int i = 0; i < args.length; i++) {
            if (args[i].equalsIgnoreCase("MOVESHAPE") ||
                    args[i].equalsIgnoreCase("MOVECENTER") ||
                    args[i].equalsIgnoreCase("MOVECENTERALL") ||
                    args[i].equalsIgnoreCase("MOVECENTERDIS")) {
                movementIndex = i;
                break;
            }
        }

        if (movementIndex >= 3) {
            int rotationIndex = movementIndex - 3;

            arguments = String.join(" ",
                    java.util.Arrays.copyOfRange(args, 0, rotationIndex)) +
                    " ROTX " + args[rotationIndex] +
                    " ROTY " + args[rotationIndex + 1] +
                    " ROTZ " + args[rotationIndex + 2] + " " +
                    String.join(" ", java.util.Arrays.copyOfRange(args, movementIndex, args.length));
        } else if (args.length >= 4) {
            int rotationIndex = args.length - 3;

            arguments = String.join(" ",
                    java.util.Arrays.copyOfRange(args, 0, rotationIndex)) +
                    " ROTX " + args[rotationIndex] +
                    " ROTY " + args[rotationIndex + 1] +
                    " ROTZ " + args[rotationIndex + 2];
        }

        PExecutor.execute(arguments);
    }
}

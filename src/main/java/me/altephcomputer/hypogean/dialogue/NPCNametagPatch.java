package me.altephcomputer.hypogean.dialogue;

import de.oliver.fancynpcs.api.FancyNpcsPlugin;
import de.oliver.fancynpcs.api.Npc;
import de.oliver.fancynpcs.api.events.NpcSpawnEvent;
import me.altephcomputer.hypogean.Prison;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class NPCNametagPatch implements Listener, Runnable {
    private final Map<UUID, Map<Integer, Boolean>> lastSent = new HashMap<>();
    private BukkitTask task;

    public void initialize() {
        task = Bukkit.getScheduler().runTaskTimer(Prison.getInstance(), this, 20L, 4L);
    }

    public void cleanup() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        lastSent.clear();
    }

    @EventHandler
    public void onSpawn(NpcSpawnEvent event) {
        Player player = event.getPlayer();
        Npc npc = event.getNpc();
        Bukkit.getScheduler().runTaskLater(Prison.getInstance(), () -> {
            if (!player.isOnline() || !npc.isShownFor(player)) return;
            apply(player, npc, false);
            lastSent.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>()).put(npc.getEntityId(), false);
        }, 2L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastSent.remove(event.getPlayer().getUniqueId());
    }

    @Override
    public void run() {
        for (Npc npc : FancyNpcsPlugin.get().getNpcManager().getAllNpcs()) {
            if ("<empty>".equalsIgnoreCase(npc.getData().getDisplayName())) continue;
            for (Player player : Bukkit.getOnlinePlayers()) {
                Map<Integer, Boolean> perPlayer = lastSent.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>());

                if (!npc.isShownFor(player)) {
                    perPlayer.remove(npc.getEntityId());
                    continue;
                }

                Boolean previous = perPlayer.get(npc.getEntityId());
                boolean looking = isLookingAt(player, npc, Boolean.TRUE.equals(previous));

                if (previous == null || previous != looking) {
                    if (!looking && Boolean.TRUE.equals(previous) && isOutOfRange(player, npc) && npc.getIsLookingAtPlayer().getOrDefault(player.getUniqueId(), false)) {
                        continue;
                    }
                    apply(player, npc, looking);
                    perPlayer.put(npc.getEntityId(), looking);
                }
            }
        }
    }

    private boolean isOutOfRange(Player player, Npc npc) {
        Location npcLoc = npc.getData().getLocation();
        if (npcLoc == null || npcLoc.getWorld() != player.getWorld()) return true;
        Location p = player.getLocation();
        double dx = npcLoc.getX() - p.getX();
        double dy = npcLoc.getY() - p.getY();
        double dz = npcLoc.getZ() - p.getZ();
        return dx * dx + dy * dy + dz * dz > 25 + 4;
    }

    private void apply(Player player, Npc npc, boolean show) {
        String original = npc.getData().getDisplayName();
        if ("<empty>".equalsIgnoreCase(original)) return;

        if (show) {
            npc.update(player, false);
            restoreRotation(player, npc);
            return;
        }

        boolean wasDirty = npc.isDirty();
        try {
            npc.getData().setDisplayName("<empty>");
            npc.update(player, false);
        } finally {
            npc.getData().setDisplayName(original);
            npc.setDirty(wasDirty);
        }
        restoreRotation(player, npc);
    }

    private void restoreRotation(Player player, Npc npc) {
        if (!npc.getData().isTurnToPlayer()) return;
        if (!npc.getIsLookingAtPlayer().getOrDefault(player.getUniqueId(), false)) return;

        Location npcLoc = npc.getData().getLocation().clone();
        Vector from = npcLoc.toVector().add(new Vector(0, npc.getEyeHeight(), 0));
        Vector to = player.getEyeLocation().toVector();
        npcLoc.setDirection(to.subtract(from));
        npc.lookAt(player, npcLoc);
    }

    private boolean isLookingAt(Player player, Npc npc, boolean wasLooking) {
        Location npcLoc = npc.getData().getLocation();
        if (npcLoc == null || npcLoc.getWorld() != player.getWorld()) return false;

        Location playerLoc = player.getLocation();
        double dx = npcLoc.getX() - playerLoc.getX();
        double dy = npcLoc.getY() - playerLoc.getY();
        double dz = npcLoc.getZ() - playerLoc.getZ();
        if (dx * dx + dy * dy + dz * dz > 24 + 4) return false; // max dist 25

        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        Vector target = new Vector(npcLoc.getX(), npcLoc.getY() + npc.getEyeHeight() * 0.6, npcLoc.getZ());
        Vector toNpc = target.subtract(eye.toVector());

        double t = toNpc.dot(dir);
        if (t < 0 || t > 4.5) return false;

        double perp = toNpc.clone().subtract(dir.clone().multiply(t)).length();
        double tolerance = 0.5 * Math.max(1.0, npc.getData().getScale());
        return perp <= (wasLooking ? tolerance * 1.4 : tolerance);
    }
}
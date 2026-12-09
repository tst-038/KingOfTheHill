package io.github.tst_038.koth.round;

import io.github.tst_038.minigami.api.presence.MiniGamiPlayers;
import io.github.tst_038.koth.api.combat.KothDeathEvent;
import io.github.tst_038.koth.stats.KothStats;
import io.github.tst_038.koth.stats.StatBuffer;
import java.util.Optional;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.PluginManager;

/** Counts kills and deaths in the KOTH world while KOTH is on, leaving out players who are in a match. */
public final class CombatListener implements Listener {

    private final KothRuntime runtime;
    private final StatBuffer stats;
    private final MiniGamiPlayers players;
    private final PluginManager events;

    public CombatListener(KothRuntime runtime, StatBuffer stats, MiniGamiPlayers players, PluginManager events) {
        this.runtime = runtime;
        this.stats = stats;
        this.players = players;
        this.events = events;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        var victim = event.getPlayer();
        runtime.activeRound().filter(active -> counts(victim, active.world())).ifPresent(active -> {
            stats.add(victim.getUniqueId(), KothStats.DEATHS, 1);
            var killer = victim.getKiller();
            var countedKiller = Optional.<Player>empty();
            if (killer != null && !killer.equals(victim) && counts(killer, active.world())) {
                stats.add(killer.getUniqueId(), KothStats.KILLS, 1);
                countedKiller = Optional.of(killer);
            }
            events.callEvent(new KothDeathEvent(active.id(), victim, countedKiller));
        });
    }

    private boolean counts(Player player, World world) {
        return player.getWorld().equals(world) && !players.isInMatch(player.getUniqueId());
    }
}

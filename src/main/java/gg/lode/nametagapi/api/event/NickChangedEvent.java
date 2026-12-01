package gg.lode.nametagapi.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Fired on the main thread after a player's nickname is applied, swapped or cleared.
 * <p>
 * Only the nickname text counts. A new skin on the same nick does not fire it, and neither does
 * a fake rank change. Cancelling is not possible: the change has already happened by the time
 * this runs, so read the new state here and do not try to veto it.
 * <p>
 * {@link #getActorUuid()} is null when the change came from the console or a command block, or
 * from another plugin through the API. Check {@link #getCause()} to tell those apart.
 *
 * @author John Aquino
 */
public class NickChangedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerUuid;
    private final @Nullable String playerName;
    private final @Nullable String oldNick;
    private final @Nullable String newNick;
    private final @Nullable UUID actorUuid;
    private final @Nullable String actorName;
    private final Cause cause;

    public NickChangedEvent(@NotNull UUID playerUuid,
                            @Nullable String playerName,
                            @Nullable String oldNick,
                            @Nullable String newNick,
                            @Nullable UUID actorUuid,
                            @Nullable String actorName,
                            @NotNull Cause cause) {
        this.playerUuid = playerUuid;
        this.playerName = playerName;
        this.oldNick = oldNick;
        this.newNick = newNick;
        this.actorUuid = actorUuid;
        this.actorName = actorName;
        this.cause = cause;
    }

    /** UUID of the player whose nick changed. Stable, even while they are nicked. */
    public @NotNull UUID getPlayerUuid() {
        return playerUuid;
    }

    /** The player's real name, or null if it has not been captured yet. */
    public @Nullable String getPlayerName() {
        return playerName;
    }

    /** Plain text of the nick the player wore before this change, or null if they had none. */
    public @Nullable String getOldNick() {
        return oldNick;
    }

    /** Plain text of the nick now in effect, or null if it was cleared. */
    public @Nullable String getNewNick() {
        return newNick;
    }

    /** UUID of the player who triggered the change, or null for the console, a command block or the API. */
    public @Nullable UUID getActorUuid() {
        return actorUuid;
    }

    /** Real name of the player who triggered the change, or null when {@link #getActorUuid()} is null. */
    public @Nullable String getActorName() {
        return actorName;
    }

    /** What kind of path made the change. */
    public @NotNull Cause getCause() {
        return cause;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }

    /** Why the nick changed. */
    public enum Cause {
        /** A Name Tag command (/nick, /randomnick, /unnick) ran. The actor says who, or null for the console. */
        COMMAND,
        /** Another plugin called the Name Tag API. */
        API,
        /** The player's random nick ran out of lease and they were given a new one. No actor. */
        LEASE_EXPIRED,
        /** Every nick on the server was cleared. The actor says who asked, or null for the console or the API. */
        RESET_ALL
    }
}

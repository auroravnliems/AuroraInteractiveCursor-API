package com.aurora.interactivecursor.api;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.TextDisplay;

/**
 * Public service API for <b>AuroraInteractiveCursor</b>.
 *
 * <p>The plugin registers a single implementation in the Bukkit {@code ServicesManager}. Obtain it
 * from another plugin with:
 *
 * <pre>{@code
 * RegisteredServiceProvider<AuroraCursorApi> rsp =
 *     Bukkit.getServicesManager().getRegistration(AuroraCursorApi.class);
 * AuroraCursorApi api = rsp != null ? rsp.getProvider() : null;
 * }</pre>
 *
 * <p>Mutating operations ({@link #startCursor}, {@link #stopCursor}, {@link #switchGroup},
 * {@link #clearGroup}) are marshalled onto the owning player's region thread, so they are safe to
 * call from any thread (including async tasks) and on Folia.
 *
 * <p>This interface was rewritten for the AuroraInteractiveCursor rebrand; it supersedes the legacy
 * {@code CursorCsApi}.
 */
public interface AuroraCursorApi {

    /** Semantic version of this API surface. */
    String API_VERSION = "1.1";

    // --- session queries -----------------------------------------------------------------

    /** @return a live snapshot of every player that currently has an interactive-cursor session. */
    Collection<SessionView> getActiveSessions();

    /**
     * @param playerId the player UUID
     * @return the player's active session, or {@code null} if they have none.
     */
    SessionView getSession(UUID playerId);

    /**
     * @param playerId the player UUID
     * @return {@code true} if the player currently has an active interactive-cursor session.
     */
    boolean hasActiveSession(UUID playerId);

    /**
     * @param playerId the player UUID
     * @return the canonical name of the group/menu the player is currently viewing, {@code "default"}
     *     when the base static menu is shown, or {@code null} if the player has no session.
     */
    String getActiveGroup(UUID playerId);

    /**
     * @param playerId the player UUID
     * @return the active class name for the player's session, or {@code null} if none / no session.
     */
    String getActiveClass(UUID playerId);

    // --- cursor control ------------------------------------------------------------------

    /**
     * Start a camera-locked interactive cursor for a player.
     *
     * @param playerId the player UUID (must be online)
     * @param fake whether to build fake (packet) holograms instead of real entities
     * @param group an optional group/menu to open immediately, or {@code null}/empty for the default
     * @return {@code true} if the cursor was started (and the optional group applied).
     */
    boolean startCursor(UUID playerId, boolean fake, String group);

    /**
     * Stop a player's interactive-cursor session and restore them.
     *
     * @return {@code true} if a session existed and was stopped.
     */
    boolean stopCursor(UUID playerId);

    /**
     * Switch the player's session to a hologram group/class (activable group or class group).
     *
     * @return {@code true} if the group existed and was applied.
     */
    boolean switchGroup(UUID playerId, String group);

    /**
     * Clear any active group and restore the default static menu.
     *
     * @return {@code true} if the player had a session and it was reset.
     */
    boolean clearGroup(UUID playerId);

    /**
     * Attempt to (re)build fake packet holograms for the player's current session.
     *
     * @return {@code true} on success.
     */
    boolean tryEnableFakeMode(UUID playerId);

    // --- hologram access -----------------------------------------------------------------

    /**
     * @return the original (pre-edit) text of a hologram for a player, or {@code null} if unknown.
     */
    String getOriginalText(UUID playerId, String hologramId);

    /**
     * Resolve a live view onto one of the player's holograms, honouring a backend preference.
     *
     * @return a {@link HologramView}, or {@code null} if no matching hologram exists.
     */
    HologramView resolveHologram(UUID playerId, String hologramId, BackendPreference preference);

    /**
     * Render a multi-line fake hologram by segmenting the lines across stacked packet displays.
     *
     * @param yStep vertical spacing between successive lines
     * @return {@code true} if the segmented text was applied.
     */
    boolean setSegmentedFakeText(UUID playerId, String hologramId, List<String> lines, double yStep);

    /** Remove any segmented fake text previously set for {@code hologramId}. */
    void clearSegmentedFakeText(UUID playerId, String hologramId);

    // --- global state --------------------------------------------------------------------

    /**
     * @return {@code true} if the static hologram system is enabled (the inverse of the
     *     {@code /hologramtoggle off} state).
     */
    boolean isHologramSystemEnabled();

    /** Enable or disable the static hologram system globally (mirrors {@code /hologramtoggle}). */
    void setHologramSystemEnabled(boolean enabled);

    // --- registry queries (since API 1.1) --------------------------------------------------

    /**
     * @return the canonical names of every registered menu (activable group), sorted;
     *     empty when the provider predates API 1.1.
     * @since 1.1
     */
    default Set<String> getMenuNames() {
        return Collections.emptySet();
    }

    /**
     * @return the canonical names of every registered class group, sorted;
     *     empty when the provider predates API 1.1.
     * @since 1.1
     */
    default Set<String> getClassGroupNames() {
        return Collections.emptySet();
    }

    /**
     * @param name a group name (case-insensitive)
     * @return {@code true} if {@code name} is a registered menu (activable group) — the kind
     *     {@link #switchGroup} opens as a full screen.
     * @since 1.1
     */
    default boolean isMenu(String name) {
        return false;
    }

    /**
     * @param name a group name (case-insensitive)
     * @return {@code true} if {@code name} is a registered class group.
     * @since 1.1
     */
    default boolean isClassGroup(String name) {
        return false;
    }

    /**
     * Resolve a menu alias (the {@code alias:} config key, e.g. {@code "shop"}) to its canonical
     * group name.
     *
     * @return the canonical group name, or {@code null} if the alias is unknown.
     * @since 1.1
     */
    default String resolveAlias(String alias) {
        return null;
    }

    // --- server info (since API 1.1) --------------------------------------------------------

    /**
     * @return the human-readable label of the NMS support module serving this server (e.g.
     *     {@code "1.21.11 (v1_21_R7)"} or {@code "26.2"}). Intended for diagnostics/logging —
     *     not a stable machine identifier.
     * @since 1.1
     */
    default String getServerVersionFamily() {
        return "unknown";
    }

    // --- views / enums -------------------------------------------------------------------

    /** A read-only view onto a player's active interactive-cursor session. */
    interface SessionView {
        UUID getPlayerId();

        Set<String> getStaticHologramIds();

        Set<String> getFakeHologramIds();

        /** @return the active group/menu name, or {@code null} for the default static menu. */
        String getActiveGroup();

        /** @return the active class name, or {@code null} if none. */
        String getActiveClass();

        /** @return {@code true} if this is a Bedrock (Geyser/Floodgate) session. */
        boolean isBedrock();
    }

    /** A live, mutable view onto a single hologram (real entity or fake packet display). */
    interface HologramView {
        UUID getPlayerId();

        String getHologramId();

        BackendType getBackend();

        boolean isValid();

        String getText();

        void setText(String text);

        TextDisplay getTextDisplay();

        default Double getScaleY() {
            return null;
        }
    }

    /** Which rendering backend a hologram is served by. */
    enum BackendType {
        REAL,
        FAKE
    }

    /** How {@link #resolveHologram} should choose between real and fake backends. */
    enum BackendPreference {
        REAL,
        FAKE,
        AUTO
    }
}

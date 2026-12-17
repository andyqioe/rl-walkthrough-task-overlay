package com.prifguide.quest;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.TileObject;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import static com.prifguide.quest.QuestHelperBridge.call;

/** The model Quest Helper is pointing at this tick. Never retain its step or candidate lists. */
public final class QuestEntity {
    public final NPC npc;
    public final TileObject object;
    public final WorldPoint tile;
    public final boolean helperHighlights, helperArrow;

    QuestEntity(NPC npc, TileObject object, WorldPoint tile, Object plugin) {
        this.npc = npc;
        this.object = object;
        this.tile = tile;
        boolean highlighted = false, arrow = false;
        try {
            Object config = call(plugin, "getConfig");
            Object style = call(config, npc != null ? "highlightStyleNpcs" : "highlightStyleObjects");
            if (style instanceof Enum<?>) {
                String name = ((Enum<?>) style).name();
                highlighted = name.equals("OUTLINE") || name.equals("CONVEX_HULL") || name.equals("CLICK_BOX");
            }
            arrow = Boolean.TRUE.equals(call(config, "showMiniMapArrow"));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // If the helper's style is unavailable, draw our own highlight.
        }
        helperHighlights = highlighted;
        helperArrow = arrow;
    }

    // Quest Helper 4.19 exposes the approach point publicly, but tracks the actual models
    // internally. Limit access to the two known declarations and release it with the Hub loader.
    private static final ClassValue<Access> ACCESS = new ClassValue<>() {
        @Override protected Access computeValue(Class<?> type) {
            Access access = new Access();
            for (Class<?> c = type; c != null; c = c.getSuperclass()) {
                try {
                    if (c.getName().equals("com.questhelper.steps.ObjectStep")) {
                        Field objects = c.getDeclaredField("objects");
                        if (objects.trySetAccessible()) access.objects = objects;
                    } else if (c.getName().equals("com.questhelper.steps.DetailedQuestStep")) {
                        Field npcs = c.getDeclaredField("npcs");
                        if (npcs.trySetAccessible()) access.npcs = npcs;
                        Method focus = c.getDeclaredMethod("passesFocusChecks", NPC.class);
                        if (focus.trySetAccessible()) access.focus = focus;
                    }
                } catch (ReflectiveOperationException | SecurityException ignored) {
                    // An incompatible version still supplies ordinary waypoint guidance.
                }
            }
            return access;
        }
    };

    private static final class Access {
        Field npcs, objects;
        Method focus;
    }

    static QuestEntity find(Client client, Object plugin, Object step) {
        if (client == null || step == null) return null;
        try {
            Access access = ACCESS.get(step.getClass());
            if (access.objects == null && access.npcs == null) return null;
            WorldView world = client.getTopLevelWorldView();
            Player player = client.getLocalPlayer();
            if (world == null || player == null || player.getWorldView() != world) return null;
            // ObjectStep chooses the closest match at render time. Its cached closestObject
            // can still refer to the previous frame, or be absent with highlights disabled.
            if (access.objects != null) {
                WorldPoint origin = player.getWorldLocation();
                TileObject closest = null;
                int distance = Integer.MAX_VALUE;
                for (Object candidate : (Iterable<?>) access.objects.get(step)) {
                    if (!(candidate instanceof TileObject)) continue;
                    TileObject object = (TileObject) candidate;
                    if (object.getWorldView() != world) continue;
                    int d = origin.distanceTo(object.getWorldLocation());
                    if (d < distance) {
                        distance = d;
                        closest = object;
                    }
                }
                if (closest != null) return new QuestEntity(null, closest, closest.getWorldLocation(), plugin);
            }
            // The helper's arrow follows list order. Re-matching by ID could pick a different
            // citizen, or ignore a quest's transformation, name or combat restrictions.
            if (access.npcs != null) {
                for (Object candidate : (Iterable<?>) access.npcs.get(step)) {
                    if (!(candidate instanceof NPC)) continue;
                    NPC npc = (NPC) candidate;
                    if (npc.getId() < 0 || npc.getWorldView() != world) continue;
                    WorldPoint tile = npc.getWorldLocation();
                    if (tile.getPlane() != world.getPlane()) continue;
                    if (access.focus != null && !Boolean.TRUE.equals(access.focus.invoke(step, npc))) continue;
                    return new QuestEntity(npc, null, tile, plugin);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // A missing live target must never discard the instruction, items or map pin.
        }
        return null;
    }
}

package com.prifguide;

import com.prifguide.route.Journey;
import net.runelite.client.config.ConfigManager;

/** Bind every read and write to the same character, even during a world or profile change. */
final class CharacterProgress {
    static final String GROUP = "prifguide";
    private static final String KEY = "journey";
    final String profile;
    final Journey journey;
    private final ConfigManager config;
    private String saved;

    CharacterProgress(ConfigManager config, String profile) {
        this.config = config;
        this.profile = profile;
        saved = config.getConfiguration(GROUP, profile, KEY);
        journey = Journey.load(saved);
        journey.beginQuestSync();
        // Preserve the original before migrating a legacy record or replacing unreadable data.
        if (saved != null && !saved.isBlank() && !saved.equals(journey.encode()))
            config.setConfiguration(GROUP, profile, "previousJourney", saved);
    }

    void save() {
        String value = journey.encode();
        if (value.equals(saved)) return;
        config.setConfiguration(GROUP, profile, KEY, value);
        saved = value;
    }
}

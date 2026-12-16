package com.prifguide;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public final class Launch {
    @SuppressWarnings("unchecked") // RuneLite accepts a generic varargs array of plugin classes.
    public static void main(String[] args) throws Exception {
        ExternalPluginManager.loadBuiltin(PrifGuidePlugin.class);
        RuneLite.main(args);
    }
}

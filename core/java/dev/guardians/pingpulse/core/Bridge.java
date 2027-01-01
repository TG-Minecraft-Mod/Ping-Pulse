package dev.guardians.pingpulse.core;

import java.io.File;

/** What shared Ping Pulse code asks from the version-specific Minecraft adapter. */
public interface Bridge {
    File gameDir();

    Object settings(Object parent);
}

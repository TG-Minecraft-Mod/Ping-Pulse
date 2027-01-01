package dev.guardians.pingpulse.fabric;

import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;

/** Chooses old (pre-1.16) vs modern Mod Menu entrypoint at runtime. */
public final class EntryChooser implements LanguageAdapter {
    @Override
    public <T> T create(ModContainer mod, String value, Class<T> type) throws LanguageAdapterException {
        boolean old = type.getName().startsWith("io.github.prospector.");
        try {
            return type.cast(Class.forName("dev.guardians.pingpulse.fabric." + (old ? "OldModMenuEntry" : "ModMenuEntry"))
                .getConstructor().newInstance());
        } catch (ReflectiveOperationException e) {
            throw new LanguageAdapterException(e);
        }
    }
}

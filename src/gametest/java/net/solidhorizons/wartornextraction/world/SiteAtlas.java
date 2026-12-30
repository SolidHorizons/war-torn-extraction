package net.solidhorizons.wartornextraction.world;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

final class SiteAtlas {
    static void export() {
        Map<String, SiteMap> plans = new LinkedHashMap<>();
        for (var site : Site.values()) plans.put(site.getSerializedName(), SiteMap.create(site));
        try {
            Files.writeString(Path.of("site-atlas.json"), new Gson().toJson(plans));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private SiteAtlas() {}
}

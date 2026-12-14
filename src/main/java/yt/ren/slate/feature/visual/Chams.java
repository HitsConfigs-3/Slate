package yt.ren.slate.feature.visual;

import yt.ren.slate.core.ClientRuntime;
import yt.ren.slate.module.Category;
import yt.ren.slate.module.Module;
import yt.ren.slate.module.ModuleId;
import yt.ren.slate.setting.BooleanSetting;
import yt.ren.slate.ui.SettingsWidgets;

public class Chams extends Module {
    private final BooleanSetting hideFriendlies = register("hide_friendlies", new BooleanSetting("Hide friendlies", 0, 0));

    public Chams(ClientRuntime runtime) {
        super(ModuleId.CHAMS, "Chams", "Renders players behind blocks.", Category.VISUAL);
    }

    public boolean hidesFriendlies() {
        return hideFriendlies.get();
    }

    @Override
    protected void onEnable() {
        applyArgentumCompat();
    }

    /**
     * Argentum culls/instances entities before they reach the renderer, which defeats chams. Disable those features
     * for compatibility (no-op when Argentum is not installed).
     */
    private static void applyArgentumCompat() {
        try {
            Class<?> argentum = Class.forName("dev.rdh.argentum.impl.Argentum");
            Object config = argentum.getField("CONFIG").get(null);
            if (config != null) {
                config.getClass().getField("entityCulling").setBoolean(config, false);
                config.getClass().getField("entityInstancing").setBoolean(config, false);
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void layout(SettingsWidgets w) {
        w.heading("Main");
        w.show(hideFriendlies);
    }
}

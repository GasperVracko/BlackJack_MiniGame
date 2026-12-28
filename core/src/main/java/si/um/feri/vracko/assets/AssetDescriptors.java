package si.um.feri.vracko.assets;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class AssetDescriptors {
    public static final AssetDescriptor<Skin> UI_SKIN =
        new AssetDescriptor<>(AssetPaths.UI_SKIN, Skin.class);
    public static final AssetDescriptor<TextureAtlas> GAMEPLAY =
        new AssetDescriptor<>(AssetPaths.GAMEPLAY, TextureAtlas.class);
    public static final AssetDescriptor<Sound> CHIP_SOUND =
        new AssetDescriptor<>(AssetPaths.CHIP_SOUND, Sound.class);
    public static final AssetDescriptor<Sound> DRAW_CARD_SOUND =
        new AssetDescriptor<>(AssetPaths.DRAW_CARD_SOUND, Sound.class);
    public static final AssetDescriptor<Music> MENU_MUSIC =
        new AssetDescriptor<>(AssetPaths.MENU_MUSIC, Music.class);
    public static final AssetDescriptor<Music> GAME_MUSIC =
        new AssetDescriptor<>(AssetPaths.GAME_MUSIC, Music.class);
    private AssetDescriptors() {
    }
}

package land.beezz.craft;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Loads the mod's GUI textures from the JAR itself; Fabric API's resource loader is not a dependency. */
final class ModResources {
    private static final Map<Identifier, TextureResources> TEXTURES = new HashMap<>();

    private ModResources() {}

    static void texture(Identifier id) {
        TextureManager manager = Minecraft.getInstance().getTextureManager();
        TextureResources ours = TEXTURES.get(id);
        if (ours != null && manager.getTexture(id) == ours) return;
        String path = "/assets/" + id.getNamespace() + "/" + id.getPath();
        try (InputStream in = ModResources.class.getResourceAsStream(path)) {
            if (in == null) {
                BeezzCraft.LOG.warn("BeezzCraft: texture not found in the JAR: {}", path);
                return;
            }
            NativeImage image = NativeImage.read(in);
            GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            TextureResources texture = TextureResources.from2dImage(() -> "beezzcraft:" + id, image, sampler);
            manager.registerProvider(id, new ExternalTextureProvider(texture));
            TEXTURES.put(id, texture);
        } catch (IOException e) {
            BeezzCraft.LOG.warn("BeezzCraft: cannot load texture {}: {}", path, e.toString());
        }
    }
}

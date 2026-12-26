package com.hp.compat.aether_ii_modern_compat.loader;

import com.mojang.logging.LogUtils;
import cpw.mods.jarhandling.JarContents;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.Map;
import net.neoforged.fml.ModLoadingIssue;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFileCandidateLocator;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;

public final class ArchiveLocator implements IModFileCandidateLocator {
    private static final String OWNER = "aether_ii_modern_compat";

    @Override
    public int getPriority() {
        return HIGHEST_SYSTEM_PRIORITY + 1;
    }

    @Override
    public void findCandidates(ILaunchContext context, IDiscoveryPipeline pipeline) {
        Path mods = FMLPaths.MODSDIR.get();
        try {
            OriginalArchive.verify(mods);
            Path legacy = mods.resolve(OriginalArchive.NAME);
            // 通过加载器的公开接口标记已校验的原包，避免模组目录重复扫描。
            if (!context.addLocated(legacy)) {
                throw new IOException("Original archive already claimed by another locator: " + legacy);
            }
            var game = pipeline.readModFile(JarContents.of(openGameModule()), ModFileDiscoveryAttributes.DEFAULT);
            if (game == null || game.getModInfos().stream().noneMatch(info -> OWNER.equals(info.getModId()))) {
                throw new IOException("Missing embedded " + OWNER + " compatibility module");
            }
            if (!pipeline.addModFile(game)) {
                throw new IOException("Rejected embedded " + OWNER + " compatibility module");
            }
            LogUtils.getLogger().info("aether_ii_modern_compat_LOCATOR verified and excluded {} from NeoForge mod discovery", OriginalArchive.NAME);
        } catch (IOException | URISyntaxException | RuntimeException failure) {
            String message = "aether_ii_modern_compat compatibility startup failed. Check mods/" + OriginalArchive.NAME
                    + " (CurseForge 9517609) and the NeoForge loader version. Reason: " + failure.getMessage();
            LogUtils.getLogger().error(message, failure);
            pipeline.addIssue(ModLoadingIssue.error("{0}", message));
        }
    }

    // 使用加载器内置的嵌套文件系统打开游戏模块，生命周期与游戏一致。
    private static Path openGameModule() throws IOException, URISyntaxException {
        var url = ArchiveLocator.class.getResource("/META-INF/aether_ii_modern_compat/game.jar");
        if (url == null) throw new IOException("Missing embedded aether_ii_modern_compat compatibility module");
        var file = Path.of(url.toURI());
        URI id = new URI("jij:" + file.toAbsolutePath().toUri().getRawSchemeSpecificPart()).normalize();
        return FileSystems.newFileSystem(id, Map.of("packagePath", file)).getPath("/");
    }
}

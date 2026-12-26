package com.aetherteam.aetherii.mixin;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class AetherIIMixinPlugin implements IMixinConfigPlugin {
    private boolean isOptiFineInstalled = false;
    private boolean isSodiumInstalled = false;

    @Override
    public void onLoad(String mixinPackage) {
        ClassLoader loader = getClass().getClassLoader();
        isOptiFineInstalled = loader.getResource("optifine/Installer.class") != null;
        // 以真实渲染接口为准，兼容保留相同接口的分支，旧版包名或签名不符时跳过。
        isSodiumInstalled = loader.getResource("net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer.class") != null
                && supportsSodium(loader);
    }

    // 直接读取可选模组的字节码，避免在加载配置时初始化渲染类。
    private static boolean supportsSodium(ClassLoader loader) {
        try {
            var renderer = readClass(loader, "net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/DefaultFluidRenderer");
            var task = readClass(loader, "net/caffeinemc/mods/sodium/client/render/chunk/compile/tasks/ChunkBuilderMeshingTask");
            var slice = readClass(loader, "net/caffeinemc/mods/sodium/client/world/biome/LevelBiomeSlice");
            var blocks = readClass(loader, "net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer");
            return (blocks.access & Opcodes.ACC_PUBLIC) != 0
                    && blocks.methods.stream().anyMatch(method ->
                        (method.access & (Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC)) == Opcodes.ACC_PUBLIC
                        && method.name.equals("renderModel")
                        && method.desc.equals("(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)V"))
                    && hasMethod(renderer, "updateQuad(Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadViewMutable;Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;Lnet/minecraft/core/BlockPos;Lnet/caffeinemc/mods/sodium/client/model/light/LightPipeline;Lnet/minecraft/core/Direction;Lnet/caffeinemc/mods/sodium/client/model/quad/properties/ModelQuadFacing;FLnet/caffeinemc/mods/sodium/client/model/color/ColorProvider;Lnet/minecraft/world/level/material/FluidState;)V")
                    && renderer.fields.stream().anyMatch(field -> field.name.equals("quadColors") && field.desc.equals("[I"))
                    && hasMethod(readClass(loader, "net/caffeinemc/mods/sodium/client/model/quad/ModelQuad"), "getY(I)F")
                    && hasMethod(readClass(loader, "net/caffeinemc/mods/sodium/client/world/cloned/ChunkRenderContext"), "getOrigin()Lnet/minecraft/core/SectionPos;")
                    && calls(task, "execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;",
                            "net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer", "renderModel(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)V")
                    && calls(slice, "copyBiomeData(Lnet/minecraft/world/level/Level;Lnet/caffeinemc/mods/sodium/client/world/cloned/ChunkRenderContext;)V",
                            slice.name, "copySectionBiomeData(Lnet/caffeinemc/mods/sodium/client/world/cloned/ChunkRenderContext;IIILnet/minecraft/core/Holder;)V");
        } catch (IOException | IllegalArgumentException missing) {
            return false;
        }
    }

    private static ClassNode readClass(ClassLoader loader, String name) throws IOException {
        try (var stream = loader.getResourceAsStream(name + ".class")) {
            if (stream == null) throw new IOException(name);
            ClassNode node = new ClassNode();
            new ClassReader(stream).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            return node;
        }
    }

    private static boolean hasMethod(ClassNode node, String signature) {
        return node.methods.stream().anyMatch(method -> (method.name + method.desc).equals(signature));
    }

    private static boolean calls(ClassNode node, String signature, String owner, String target) {
        for (var method : node.methods) {
            if (!(method.name + method.desc).equals(signature)) continue;
            for (var insn : method.instructions) {
                if (insn instanceof MethodInsnNode call && call.owner.equals(owner) && (call.name + call.desc).equals(target)) return true;
            }
        }
        return false;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains(".client.sodium.")) {
            return isSodiumInstalled && getClass().getClassLoader().getResource(targetClassName.replace('.', '/') + ".class") != null;
        }
        if (mixinClassName.contains(".client.optifine.")) {
            return isOptiFineInstalled && targetClassName.equals("net.minecraft.client.gui.components.BossHealthOverlay");
        }
        return !isOptiFineInstalled || !mixinClassName.endsWith(".client.BossHealthOverlayMixin");
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}

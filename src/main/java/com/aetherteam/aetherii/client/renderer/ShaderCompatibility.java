package com.aetherteam.aetherii.client.renderer;

import java.lang.reflect.Method;
import net.minecraftforge.fml.ModList;

public final class ShaderCompatibility {
    private static final Method ACTIVE = findApi();

    private static Method findApi() {
        if (ModList.get().isLoaded("iris")) {
            try {
                return Class.forName("net.irisshaders.iris.api.v0.IrisApi").getMethod("isShaderPackInUse");
            } catch (ReflectiveOperationException ignored) {
                return null;
            }
        }
        return null;
    }

    public static boolean areShadersActive() {
        if (ACTIVE == null) return false;
        try {
            return (boolean) ACTIVE.invoke(ACTIVE.getDeclaringClass().getMethod("getInstance").invoke(null));
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}

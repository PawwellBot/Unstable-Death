package io.github.unstabledeath.mixin;

import io.github.unstabledeath.client.DeathSound;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResourcesBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VanillaPackResourcesBuilder.class)
abstract class VanillaPackResourcesBuilderMixin {
    @Inject(method = "pushJarResources", at = @At("RETURN"))
    private void unstableDeath$addAssets(CallbackInfoReturnable<VanillaPackResourcesBuilder> callback) {
        // Fabric Loader alone does not add a mod's assets to Minecraft's resource packs.
        FabricLoader.getInstance().getModContainer(DeathSound.MOD_ID)
            .flatMap(mod -> mod.findPath("assets"))
            .ifPresent(assets -> callback.getReturnValue()
                .exposeNamespace(DeathSound.MOD_ID)
                .pushAssetPath(PackType.CLIENT_RESOURCES, assets));
    }
}

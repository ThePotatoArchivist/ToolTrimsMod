package archives.tater.tooltrims.client;

import archives.tater.modelwrapper.api.ModifyItemModel;
import archives.tater.tooltrims.ToolTrims;
import archives.tater.tooltrims.client.atlas.SingleTrimPermutationsSpriteSource;
import archives.tater.tooltrims.client.atlas.TrimPermutationsSpriteSource;
import archives.tater.tooltrims.client.item.TexturedTridentModelRenderer;
import archives.tater.tooltrims.client.item.TrimPatternProperty;
import archives.tater.tooltrims.client.item.UnbakedTrimsModel;
import archives.tater.tooltrims.client.resource.ClientTrimMaterial;
import archives.tater.tooltrims.client.resource.ClientTrimOverlay;
import archives.tater.tooltrims.client.resource.ClientTrimPattern;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.AtlasRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.equipment.trim.ArmorTrim;

import java.util.Optional;
import java.util.stream.Stream;

public class ToolTrimsClient implements ClientModInitializer {
    public static final Identifier TRIM_PATTERNS_ID = ToolTrims.id("trim_patterns");
    public static final ClientTrimPattern.Loader TRIM_PATTERNS = new ClientTrimPattern.Loader();
    public static final Identifier TRIM_MATERIALS_ID = ToolTrims.id("trim_materials");
    public static final ClientTrimMaterial.Loader TRIM_MATERIALS = new ClientTrimMaterial.Loader();
    public static final Identifier TRIM_OVERLAYS_ID = ToolTrims.id("trim_overlays");
    public static final ClientTrimOverlay.Loader TRIM_OVERLAYS = new ClientTrimOverlay.Loader();

    public static final Identifier TRIDENT_TRIMS_ATLAS = ToolTrims.id("trident_trims");
    public static final Identifier TRIDENT_TRIMS_SHEET = AtlasRegistry.generateTextureLocation(TRIDENT_TRIMS_ATLAS);
    public static final RenderType TRIDENT_TRIMS_RENDER_TYPE = RenderTypes.entityCutout(TRIDENT_TRIMS_SHEET);

    public static final RenderStateDataKey<Optional<ArmorTrim>> TRIDENT_TRIM = RenderStateDataKey.create(() -> "tooltrims:trident_trim");

    public static Stream<Pair<Identifier, CuboidModel>> getTrimModels() {
        var patterns = TRIM_PATTERNS.joinEntries().values();
        var materials = TRIM_MATERIALS.joinEntries().values();
        return TRIM_OVERLAYS.trimModels().join().stream().flatMap(model ->
                patterns.stream().flatMap(pattern ->
                        materials.stream().map(material -> {
                                var modelId = UnbakedTrimsModel.createModelId(model.basePath(), pattern, material);
                                var builder = new TextureSlots.Data.Builder();
                                model.otherTextures().forEach(builder::addTexture);
                                builder.addTexture(model.textureSlot(), new Material(modelId));

                                return Pair.of(modelId, new CuboidModel(
                                        null,
                                        null,
                                        null,
                                        null,
                                        builder.build(),
                                        model.parent()
                                ));
                            }
                        )
                )
        );
    }

    @Override
    public void onInitializeClient() {
        // This entrypoint is suitable for setting up client-specific logic, such as rendering.
        Registry.register(BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, ToolTrims.id("trim_pattern"), TrimPatternProperty.TYPE);
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, ToolTrims.id("trimmed_trident"), TexturedTridentModelRenderer.Unbaked.CODEC);
        Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE, ToolTrims.id("trims"), UnbakedTrimsModel.CODEC);
        Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE, ToolTrims.id("trident_trims"), TexturedTridentModelRenderer.UnbakedTrims.CODEC);
        Registry.register(BuiltInClientRegistries.SPRITE_SOURCE_TYPE, ToolTrims.id("trim_permutations"), TrimPermutationsSpriteSource.CODEC);
        Registry.register(BuiltInClientRegistries.SPRITE_SOURCE_TYPE, ToolTrims.id("single_trim_permutations"), SingleTrimPermutationsSpriteSource.CODEC);
        AtlasRegistry.register(new AtlasManager.AtlasConfig(TRIDENT_TRIMS_SHEET, TRIDENT_TRIMS_ATLAS, false));

        var clientResources = ResourceLoader.get(PackType.CLIENT_RESOURCES);
        clientResources.registerReloadListener(TRIM_PATTERNS_ID, TRIM_PATTERNS);
        clientResources.registerReloadListener(TRIM_MATERIALS_ID, TRIM_MATERIALS);
        clientResources.registerReloadListener(TRIM_OVERLAYS_ID, TRIM_OVERLAYS);
        clientResources.addListenerOrdering(TRIM_PATTERNS_ID, ResourceReloaderKeys.Client.MODELS);
        clientResources.addListenerOrdering(TRIM_MATERIALS_ID, ResourceReloaderKeys.Client.MODELS);
        clientResources.addListenerOrdering(TRIM_OVERLAYS_ID, ResourceReloaderKeys.Client.MODELS);
        clientResources.addListenerOrdering(TRIM_PATTERNS_ID, ResourceReloaderKeys.Client.TEXTURES);
        clientResources.addListenerOrdering(TRIM_MATERIALS_ID, ResourceReloaderKeys.Client.TEXTURES);
        clientResources.addListenerOrdering(TRIM_OVERLAYS_ID, ResourceReloaderKeys.Client.TEXTURES);

        ModifyItemModel.register((itemId, model) ->
                ClientTrimOverlay.Loader.modifyModel(TRIM_OVERLAYS.overlays().join(), model, itemId)
        );
    }
}

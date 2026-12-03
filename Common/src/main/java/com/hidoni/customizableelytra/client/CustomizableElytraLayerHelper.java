package com.hidoni.customizableelytra.client;

import com.hidoni.customizableelytra.Constants;
import com.hidoni.customizableelytra.customization.CustomizationUtils;
import com.hidoni.customizableelytra.item.components.ElytraCustomization;
import com.hidoni.customizableelytra.item.CustomizableElytraItem;
import com.hidoni.customizableelytra.mixin.ElytraModelAccessor;
import com.hidoni.customizableelytra.mixin.TextureAtlasAccessor;
import com.hidoni.customizableelytra.render.TextureUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.client.resources.palette.PalettedTextureManager;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

public class CustomizableElytraLayerHelper {
    private static final TextureAtlas bannerPatternAtlas = getAtlas(Constants.ELYTRA_BANNER_ATLAS);

    private static final Identifier TEXTURE_GRAYSCALE_ELYTRA = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/elytra.png");
    private static final Identifier VANILLA_WINGS_LOCATION = Identifier.withDefaultNamespace("textures/entity/equipment/wings/elytra.png");

    public static <S extends HumanoidRenderState> void render(EquipmentClientInfo.LayerType layerType, ResourceKey<EquipmentAsset> equipmentAsset, Model<? super S> elytraModel, S renderState, ItemStack elytraStack, PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight, Identifier playerTexture, int outlineColor, int key) {
        elytraModel.setupAnim(renderState);
        ElytraCustomization customization = CustomizationUtils.getElytraCustomization(elytraStack);
        renderWing(layerType, equipmentAsset, ((ElytraModelAccessor) elytraModel).getLeftWing(), renderState, customization.leftWing(), poseStack, nodeCollector, packedLight, elytraStack.hasFoil(), ((CustomizableElytraItem) customization.leftWing().getItem()).isCapeHidden(customization.leftWing()) ? null : playerTexture, outlineColor, key);
        renderWing(layerType, equipmentAsset, ((ElytraModelAccessor) elytraModel).getRightWing(), renderState, customization.rightWing(), poseStack, nodeCollector, packedLight, elytraStack.hasFoil(), ((CustomizableElytraItem) customization.rightWing().getItem()).isCapeHidden(customization.rightWing()) ? null : playerTexture, outlineColor, key);
    }

    private static <S extends HumanoidRenderState> void renderWing(EquipmentClientInfo.LayerType layerType, ResourceKey<EquipmentAsset> equipmentAsset, ModelPart wingModel, S renderState, ItemStack wingStack, PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight, boolean hasFoil, @Nullable Identifier playerTexture, int outlineColor, int key) {
        CustomizableElytraItem wingItem = (CustomizableElytraItem) wingStack.getItem();
        if (wingItem.isGlowing(wingStack)) {
            packedLight |= 0xFF;
        }
        Optional<ArmorTrim> armorTrim = wingItem.getArmorTrim(wingStack);
        boolean hasBanner = wingItem.hasBanner(wingStack);
        boolean needSeparateGlintPass = hasFoil && (armorTrim.isPresent() || hasBanner);
        boolean doBaseLayerGlintPass = hasFoil && !needSeparateGlintPass;

        if (wingItem.isDyed(wingStack)) {
            key = renderDyedWing(wingModel, wingStack, poseStack, nodeCollector, packedLight, wingItem, getGrayscaleTexture(playerTexture), doBaseLayerGlintPass, outlineColor, key);
        } else if (hasBanner) {
            key = renderWingBannerPatterns(wingModel, wingStack, poseStack, nodeCollector, packedLight, wingItem, getGrayscaleTexture(playerTexture), outlineColor, key);
        } else {
            key = renderBasicWing(wingModel, poseStack, nodeCollector, packedLight, playerTexture, doBaseLayerGlintPass, outlineColor, key);
        }
        if (armorTrim.isPresent()) {
            key = renderWingTrim(layerType, wingModel, armorTrim.get(), poseStack, nodeCollector, packedLight, outlineColor, key);
        }
        if (needSeparateGlintPass) {
            nodeCollector.order(key).submitModelPart(wingModel, poseStack, RenderTypes.trimmedArmorGlint(), packedLight, OverlayTexture.NO_OVERLAY, null, -1, 0);
        }
    }

    private static RenderType getBaseLayerRenderType(Identifier texture, boolean glint) {
        return glint ? RenderTypes.armorCutoutNoCullGlint(texture) : RenderTypes.armorCutoutNoCull(texture);
    }

    private static int renderDyedWing(ModelPart wingModel, ItemStack wingStack, PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight, CustomizableElytraItem wingItem, Identifier elytraTexture, boolean glint, int outlineColor, int key) {
        nodeCollector.order(key++).submitModelPart(wingModel, poseStack, getBaseLayerRenderType(elytraTexture, glint), packedLight, OverlayTexture.NO_OVERLAY, null, wingItem.getColor(wingStack), outlineColor);
        return key;
    }

    private static int renderWingBannerPatterns(ModelPart wingModel, ItemStack wingStack, PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight, CustomizableElytraItem wingItem, Identifier elytraTexture, int outlineColor, int key) {
        BannerPatternLayers bannerPatterns = wingItem.getBannerPatterns(wingStack);
        nodeCollector.order(key++).submitModelPart(wingModel, poseStack, RenderTypes.armorCutoutNoCull(elytraTexture), packedLight, OverlayTexture.NO_OVERLAY, null, wingItem.getBaseColor(wingStack).getTextureDiffuseColor(), outlineColor);
        for (int i = 0; i < bannerPatterns.layers().size(); i++) {
            BannerPatternLayers.Layer bannerAndColor = bannerPatterns.layers().get(i);
            Optional<ResourceKey<BannerPattern>> resourceKey = bannerAndColor.pattern().unwrapKey();
            if (resourceKey.isPresent()) {
                SpriteId bannerMaterial = new SpriteId(Constants.ELYTRA_BANNER_SHEET, getTextureIdentifier(resourceKey.get()));
                Map<Identifier, TextureAtlasSprite> texturesByName = ((TextureAtlasAccessor) bannerPatternAtlas).getTexturesByName();
                if (texturesByName.get(bannerMaterial.texture()) != null) // Don't render this banner pattern if it's missing, silently hide the pattern
                {
                    nodeCollector.order(key++).submitModelPart(wingModel, poseStack, bannerMaterial.renderType(RenderTypes::armorCutoutNoCull), packedLight, OverlayTexture.NO_OVERLAY, bannerPatternAtlas.getSprite(bannerMaterial.texture()), bannerAndColor.color().getTextureDiffuseColor(), outlineColor);
                }
            }
        }
        return key;
    }

    private static int renderBasicWing(ModelPart wingModel, PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight, @Nullable Identifier playerTexture, boolean glint, int outlineColor, int key) {
        Identifier elytraTexture = playerTexture == null ? VANILLA_WINGS_LOCATION : playerTexture;
        nodeCollector.order(key++).submitModelPart(wingModel, poseStack, getBaseLayerRenderType(elytraTexture, glint), packedLight, OverlayTexture.NO_OVERLAY, null, -1, outlineColor);
        return key;
    }

    @NotNull
    private static TextureAtlas getAtlas(Identifier identifier) {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(identifier);
    }

    private static int renderWingTrim(EquipmentClientInfo.LayerType layerType, ModelPart wingModel, ArmorTrim trim, PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight, int outlineColor, int key) {
        Identifier baseTexture = trim.pattern().value().assetId().withPath(path -> layerType.trimAssetPrefix() + "/" + path);
        PalettedTextureManager.Handle textureHandle = Minecraft.getInstance().getPalettedTextureManager().getOrPrepare(baseTexture, trim.material().value().paletteId());
        RenderType renderType = RenderTypes.armorTrim(textureHandle.textureLocation(), trim.pattern().value().decal());
        nodeCollector.order(key++).submitModelPart(wingModel, poseStack, renderType, packedLight, OverlayTexture.NO_OVERLAY, textureHandle, -1, outlineColor);
        return key;
    }


    private static Identifier getGrayscaleTexture(@Nullable Identifier playerTexture) {
        if (playerTexture != null) {
            return TextureUtils.getGrayscale(playerTexture);
        }
        return TEXTURE_GRAYSCALE_ELYTRA;
    }

    private static Identifier getTextureIdentifier(ResourceKey<BannerPattern> bannerIn) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, "entity/elytra_banner/" + bannerIn.identifier().getPath());
    }
}

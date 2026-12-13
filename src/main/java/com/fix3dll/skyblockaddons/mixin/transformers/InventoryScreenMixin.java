package com.fix3dll.skyblockaddons.mixin.transformers;

import com.fix3dll.skyblockaddons.SkyblockAddons;
import com.fix3dll.skyblockaddons.core.SkyblockEquipment;
import com.fix3dll.skyblockaddons.core.feature.Feature;
import com.fix3dll.skyblockaddons.core.feature.FeatureSetting;
import com.fix3dll.skyblockaddons.features.backpacks.ContainerPreviewManager;
import com.fix3dll.skyblockaddons.features.slots.EquipmentSlots;
import com.fix3dll.skyblockaddons.mixin.hooks.HudHook;
import com.fix3dll.skyblockaddons.utils.DrawUtils;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {

    @Unique
    private static final Identifier sba$equipmentPanel = SkyblockAddons.identifier("equipmentpanel.png");
    @Unique
    private static final Identifier sba$petPanel = SkyblockAddons.identifier("petpanel.png");

    public InventoryScreenMixin(InventoryMenu menu, RecipeBookComponent<?> recipeBookComponent, Inventory playerInventory, Component title) {
        super(menu, recipeBookComponent, playerInventory, title);
    }

    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/EffectsInInventory;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    public boolean sba$renderEffects(EffectsInInventory instance, GuiGraphicsExtractor graphics) {
        return HudHook.renderEffectsHud;
    }

    /**
     * {@link AbstractRecipeBookScreen} does not call {@code super.extractRenderState}, so the equivalent injection in
     * {@code AbstractContainerScreenMixin} never runs for this screen.
     */
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    public void sba$drawContainerPreviews(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ContainerPreviewManager.drawContainerPreviews(graphics, this);
    }

    @Inject(method = "extractBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V", shift = At.Shift.AFTER))
    public void sba$renderEqs(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (SkyblockEquipment.equipmentsInInventory()) {
            Feature feature = Feature.EQUIPMENTS_IN_INVENTORY;
            GuiPipeline pipeline = feature.isChroma() ? DrawUtils.CHROMA_TEXT : GuiPipeline.TEXTURED;
            int panelX = this.leftPos + EquipmentSlots.PANEL_X;
            graphics.blit(pipeline, sba$equipmentPanel, panelX, this.topPos, 0.0F, 0.0F, EquipmentSlots.PANEL_WIDTH, EquipmentSlots.PANEL_HEIGHT, 256, 256, feature.getColor());
            if (feature.isEnabled(FeatureSetting.PET_PANEL)) {
                graphics.blit(pipeline, sba$petPanel, panelX, this.topPos + EquipmentSlots.PET_PANEL_Y, 0.0F, 0.0F, EquipmentSlots.PANEL_WIDTH, EquipmentSlots.PET_PANEL_HEIGHT, 256, 256, feature.getColor());
            }
        }
    }

}
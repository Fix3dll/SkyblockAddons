package com.fix3dll.skyblockaddons.mixin.transformers;

import com.fix3dll.skyblockaddons.mixin.hooks.AbstractContainerScreenHook;
import com.fix3dll.skyblockaddons.mixin.hooks.ScreenHook;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {

    @Shadow @Final protected static Identifier SLOT_HIGHLIGHT_FRONT_SPRITE;
    @Shadow public abstract Slot slot();

    @WrapWithCondition(method = "extractSlotHighlight", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean sba$renderSlotHighlightFront(GuiGraphicsExtractor graphics, GuiPipeline guiPipeline, Identifier location, int x, int y, int width, int height) {
        return !SLOT_HIGHLIGHT_FRONT_SPRITE.equals(location)
                || AbstractContainerScreenHook.renderSlotHighlightFront(graphics, x, y, this.slot());
    }

    @Inject(method = "extractWidgetRenderState", at = @At("RETURN"))
    private void sba$renderSlot(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        AbstractContainerScreenHook.renderSlot(graphics, (SlotWidget) (Object) this);
    }

    @Inject(method = "extractTooltipForNextRenderPass", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;updateTooltip()V"), cancellable = true)
    private void sba$onRenderTooltip(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Slot slot = this.slot();
        if (!slot.hasItem()) return;

        // A keyboard focused slot is not under the mouse, so anchor to the slot's center instead
        SlotWidget slotWidget = (SlotWidget) (Object) this;
        boolean hovered = slotWidget.isHovered();
        int x = hovered ? graphics.mouseX() : slotWidget.getX() + slotWidget.getWidth() / 2;
        int y = hovered ? graphics.mouseY() : slotWidget.getY() + slotWidget.getHeight() / 2;
        if (ScreenHook.onRenderTooltip(slot.getItem(), x, y)) {
            ci.cancel();
        }
    }

}

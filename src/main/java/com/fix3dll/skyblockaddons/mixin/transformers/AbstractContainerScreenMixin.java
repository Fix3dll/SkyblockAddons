package com.fix3dll.skyblockaddons.mixin.transformers;

import com.fix3dll.skyblockaddons.SkyblockAddons;
import com.fix3dll.skyblockaddons.core.SkyblockEquipment;
import com.fix3dll.skyblockaddons.core.feature.Feature;
import com.fix3dll.skyblockaddons.core.feature.FeatureSetting;
import com.fix3dll.skyblockaddons.features.backpacks.BackpackColor;
import com.fix3dll.skyblockaddons.features.backpacks.BackpackInventoryManager;
import com.fix3dll.skyblockaddons.features.backpacks.ContainerPreviewManager;
import com.fix3dll.skyblockaddons.features.slots.EquipmentSlots;
import com.fix3dll.skyblockaddons.features.slots.EquipmentSlots.EquipmentSlot;
import com.fix3dll.skyblockaddons.features.slots.VirtualSlot;
import com.fix3dll.skyblockaddons.mixin.hooks.AbstractContainerScreenHook;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen implements MenuAccess<T> {

    @Shadow protected int titleLabelX;
    @Shadow protected int titleLabelY;
    @Shadow @Final protected Component playerInventoryTitle;
    @Shadow protected int inventoryLabelX;
    @Shadow protected int inventoryLabelY;
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected abstract @Nullable SlotWidget getSlotWidgetToMove();

    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "extractContents", at = @At("TAIL"))
    public void sba$renderContentsLast(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        AbstractContainerScreenHook.renderReforgeTooltip((AbstractContainerScreen<?>) (Object) this, graphics, this.leftPos, this.topPos);
    }

    @Inject(method = "extractSlots", at = @At("HEAD"))
    public void sba$setLastSlot(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        SkyblockAddons.getInstance().getUtils().setLastHoveredSlot(-1);
    }

    @Inject(method = "extractSlots", at = @At("TAIL"))
    public void sba$extractEquipmentSlots(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (SkyblockEquipment.equipmentsInInventory()) {
            //noinspection unchecked
            AbstractContainerScreen<T> instance = (AbstractContainerScreen<T>) (Object) this;
            EquipmentSlots.render(instance, graphics, this.leftPos, this.topPos);
        }
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    public void sba$drawBackpacks(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        //noinspection unchecked
        AbstractContainerScreen<T> instance = (AbstractContainerScreen<T>) (Object) this;
        ContainerPreviewManager.drawContainerPreviews(graphics, instance);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    public void sba$keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (AbstractContainerScreenHook.keyPressed_reforgeFilter(event)) {
            cir.cancel();
        } else {
            AbstractContainerScreenHook.keyPressed(this.getSlotWidgetToMove(), event.key(), cir);
        }
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    public void sba$slotClicked(@Nullable SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo ci) {
        Slot slot = slotWidget != null ? slotWidget.slot() : null;
        // Virtual slots are kept out of the screen's slot widgets, so they cannot get here. This is the packet boundary,
        // so it stays as a backstop against any future path that would hand one to the container input handler.
        if (slot instanceof VirtualSlot) {
            ci.cancel();
            return;
        }

        //noinspection unchecked
        if (AbstractContainerScreenHook.onHandleMouseClick((AbstractContainerScreen<T>) (Object) this, slot, slotId, buttonNum, containerInput)) {
            ci.cancel();
        }
    }

    @WrapMethod(method = "extractLabels")
    public void sba$renderLabels(GuiGraphicsExtractor graphics, Operation<Void> original) {
        SkyblockAddons main = SkyblockAddons.getInstance();

        if (main.getUtils().isOnSkyblock() && Feature.SHOW_BACKPACK_PREVIEW.isEnabled(FeatureSetting.MAKE_INVENTORY_COLORED)) {
            BackpackColor backpackColor = BackpackInventoryManager.getBackpackColor().get(
                    main.getInventoryUtils().getInventoryPageNum()
            );
            if (backpackColor != null) {
                int color = backpackColor.getInventoryTextColor();
                graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, color, false);
                graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, color, false);
                return;
            }
        }

        original.call(graphics);
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    public void sba$renderLast(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        AbstractContainerScreenHook.renderLast(graphics, this.leftPos, this.topPos);
    }

    @Inject(method = "init", at = @At("RETURN"))
    public void sba$initLast(CallbackInfo ci) {
        AbstractContainerScreenHook.initLast(this.leftPos, this.topPos);
    }

    @Inject(method = "mouseClicked", at= @At("HEAD"), cancellable = true)
    public void sba$mouseClicked(MouseButtonEvent event, boolean isDoubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (AbstractContainerScreenHook.mouseClicked(event, isDoubleClick)) {
            cir.cancel();
        }
        AbstractContainerScreenHook.keyPressed(this.getSlotWidgetToMove(), event.input() - 100, cir);

        if (SkyblockEquipment.equipmentsInInventory()) {
            EquipmentSlot equipmentSlot = EquipmentSlots.hoveredSlotAt(this.leftPos, this.topPos, event.x(), event.y());
            if (equipmentSlot != null) {
                equipmentSlot.getEquipment().onClick(event.button());
                cir.setReturnValue(true);
            } else if (EquipmentSlots.isOverPanel(this.leftPos, this.topPos, event.x(), event.y())) {
                // The panel sticks out of the GUI rect, so an unconsumed click there would drop the carried item
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    public void sba$mouseReleased(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (AbstractContainerScreenHook.mouseReleased()) {
            cir.cancel();
        }
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    public void sba$mouseDragged(MouseButtonEvent event, double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
        if (AbstractContainerScreenHook.mouseDragged()) {
            cir.cancel();
        }
    }

    @Override
    public boolean charTyped(@NonNull CharacterEvent event) {
        AbstractContainerScreenHook.charTyped_reforgeFilter(event);
        return super.charTyped(event);
    }

}
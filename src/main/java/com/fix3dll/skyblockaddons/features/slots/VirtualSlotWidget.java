package com.fix3dll.skyblockaddons.features.slots;

import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import org.jspecify.annotations.NonNull;

/**
 * Draws a {@link VirtualSlot} through vanilla's per-slot render path, with the bundle actions that send packets disabled.
 * Must never be added to a screen; positions are relative, so the caller translates the pose.
 */
public class VirtualSlotWidget extends SlotWidget {

    @Getter private final int containerWidth;

    VirtualSlotWidget(VirtualSlot slot, int containerWidth) {
        super(slot, Minecraft.getInstance(), containerWidth, 0, 0, SlotWidget.defaultTooltip(Minecraft.getInstance()));
        this.containerWidth = containerWidth;
    }

    /** Would unselect a bundle item through {@code ServerboundSelectBundleItemPacket}. */
    @Override
    public void onStopHovering() {}

    /** Would forward the click to {@code BundleMouseActions}, which can send {@code ServerboundSelectBundleItemPacket}. */
    @Override
    public void clickSlot(@NonNull ContainerInput containerInput) {}

    /** Would scroll the bundle selection through {@code ServerboundSelectBundleItemPacket}. */
    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return false;
    }

    /** Highlights are drawn by the callers. */
    @Override
    protected void extractSlotHighlight(@NonNull GuiGraphicsExtractor graphics, @NonNull Identifier highlightSprite) {}

    /** Tooltips are handled by the callers. */
    @Override
    protected void extractTooltipForNextRenderPass(@NonNull GuiGraphicsExtractor graphics) {}

    @Override
    public boolean isFocused() {
        return false;
    }

    /**
     * Hover is resolved by the callers. The widget's own check would compare the absolute mouse position with the
     * relative, pose-translated slot position.
     */
    @Override
    public boolean isHovered() {
        return false;
    }

}

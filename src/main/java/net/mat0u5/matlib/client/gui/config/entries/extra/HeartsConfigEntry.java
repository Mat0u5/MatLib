package net.mat0u5.matlib.client.gui.config.entries.extra;

import net.mat0u5.matlib.client.gui.config.entries.ConfigEntry;
import net.mat0u5.matlib.client.gui.config.entries.interfaces.IPopup;
import net.mat0u5.matlib.client.gui.config.entries.interfaces.ITextFieldAddonPopup;
import net.mat0u5.matlib.client.gui.config.entries.main.IntegerConfigEntry;
import net.mat0u5.matlib.client.utils.TextColors;
import net.mat0u5.matlib.config.entry.ConfigGuiEntry;
import net.mat0u5.matlib.config.type.ConfigType;
import net.mat0u5.matlib.config.type.ConfigTypes;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

public class HeartsConfigEntry extends IntegerConfigEntry implements ITextFieldAddonPopup {
    private static final String HEART_SYMBOL = "♥";
    private static final String HEART_ROW = "♥♥♥♥♥♥♥♥♥♥";
    private static final String HALF_HEART_SYMBOL = "♡";
    private final boolean isHealthNotHearts;

    public HeartsConfigEntry(ConfigGuiEntry guiEntry, int value, int defaultValue) {
        this(guiEntry, value, defaultValue, true);
    }

    public HeartsConfigEntry(ConfigGuiEntry guiEntry, int value, int defaultValue, Integer minValue, Integer maxValue) {
        this(guiEntry, value, defaultValue, minValue, maxValue, true);
    }

    public HeartsConfigEntry(ConfigGuiEntry guiEntry, int value, int defaultValue, boolean isHealthNotHearts) {
        super(guiEntry, value, defaultValue);
        this.isHealthNotHearts = isHealthNotHearts;
    }

    public HeartsConfigEntry(ConfigGuiEntry guiEntry, int value, int defaultValue, Integer minValue, Integer maxValue, boolean isHealthNotHearts) {
        super(guiEntry, value, defaultValue, minValue, maxValue);
        this.isHealthNotHearts = isHealthNotHearts;
    }

    @Override
    protected void renderEntry(GuiGraphicsExtractor context, int x, int y, int width, int height, int mouseX, int mouseY, boolean hovered, float tickDelta) {
        super.renderEntry(context, x, y, width, height, mouseX, mouseY, hovered, tickDelta);
        renderPopup(context, mouseX, mouseY, tickDelta);
    }

    @Override
    public Component getPopupText() {
        return Component.empty();
    }

    public List<MutableComponent> getHeartPopupText() {
        if (value == null) return List.of();

        int absValue = Math.abs(value);

        int hearts;
        boolean hasHalfHeart;

        if (isHealthNotHearts) {
            hearts = absValue / 2;
            hasHalfHeart = (absValue % 2) == 1;
        }
        else {
            hearts = absValue;
            hasHalfHeart = false;
        }


        if (hearts == 0 && !hasHalfHeart) {
            return List.of(Component.literal("§7No hearts"));
        }

        if (isHealthNotHearts && absValue > 100) {
            return List.of(TextUtils.formatLoosely( "§7{} HP", value));
        }
        else if (!isHealthNotHearts && absValue > 50) {
            return List.of(TextUtils.formatLoosely( "§7{} Hearts", value));
        }

        List<MutableComponent> heartsList = new ArrayList<>();

        StringBuilder topRow = new StringBuilder();
        for (int i = 0; i < hearts % 10; i++) {
            topRow.append(HEART_SYMBOL);
        }
        if (hasHalfHeart) {
            topRow.append(HALF_HEART_SYMBOL);
        }
        if (!topRow.isEmpty()) {
            heartsList.add(Component.literal(topRow.toString()).withStyle(ChatFormatting.RED));
        }

        if (hearts >= 500) hearts = 500;
        while (hearts >= 10) {
            hearts -= 10;
            heartsList.add(Component.literal(HEART_ROW).withStyle(ChatFormatting.RED));
        }

        if (isHealthNotHearts) {
            heartsList.set(heartsList.size()-1, heartsList.get(heartsList.size()-1).append(TextUtils.formatLoosely("§7 ({} HP)", value)));
        }
        else {
            heartsList.set(heartsList.size()-1, heartsList.get(heartsList.size()-1).append(TextUtils.formatLoosely("§7 ({} {})", value, TextUtils.pluralize("Heart", value))));
        }

        return heartsList;
    }

    @Override
    public boolean shouldShowPopup() {
        if (textField == null) return false;
        if (hasError()) return false;

        if (isFocused()) return true;

        if (isHovered) {
            ConfigEntry entry = screen.getFocusedEntry();
            if (!(entry instanceof IPopup popup)) return true;
            if (popup == this) return true;
            return !popup.shouldShowPopup();

        }
        return false;
    }

    @Override
    public Font getTextRenderer() {
        return textRenderer;
    }

    @Override
    public EditBox getTextField() {
        return textField;
    }

    @Override
    public int getPopupWidth() {
        int maxWidth = 0;
        for (MutableComponent text : getHeartPopupText()) {
            int width = getTextRenderer().width(text);
            if (width > maxWidth) {
                maxWidth = width;
            }
        }
        return maxWidth+2;
    }

    @Override
    public int getPopupHeight() {
        return (getTextRenderer().lineHeight-1) * getHeartPopupText().size()+2;
    }

    @Override
    public void renderContent(GuiGraphicsExtractor context, int x, int y, int width, int height, int mouseX, int mouseY, float tickDelta) {
        Font textRenderer = getTextRenderer();
        int currentX = x+1;
        int currentY = y+1;
        for (MutableComponent text : getHeartPopupText()) {
            //~ renames_26_1_volatile
            context.text(textRenderer, text, currentX, currentY, TextColors.WHITE, false);
            //~ !renames_26_1_volatile
            currentY += getTextRenderer().lineHeight-1;
        }
    }

    @Override
    public ConfigType<?> getValueType() {
        return isHealthNotHearts ? ConfigTypes.PLAYER_HEALTH : ConfigTypes.PLAYER_HEARTS;
    }
}
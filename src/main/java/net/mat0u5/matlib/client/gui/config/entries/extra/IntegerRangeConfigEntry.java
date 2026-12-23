package net.mat0u5.matlib.client.gui.config.entries.extra;

import net.mat0u5.matlib.client.gui.config.entries.TextFieldConfigEntry;
import net.mat0u5.matlib.config.entry.ConfigGuiEntry;
import net.mat0u5.matlib.config.type.ConfigType;
import net.mat0u5.matlib.config.type.ConfigTypes;
import net.mat0u5.matlib.utils.other.IntegerRange;
import net.mat0u5.matlib.utils.other.TextUtils;

public class IntegerRangeConfigEntry extends TextFieldConfigEntry {
    private static final int TEXT_FIELD_WIDTH = 60;

    protected final String defaultValue;
    protected final String startingValue;
    protected String value;
    protected Integer minValue;
    protected Integer maxValue;

    public IntegerRangeConfigEntry(ConfigGuiEntry guiEntry, String value, String defaultValue) {
        super(guiEntry, TEXT_FIELD_WIDTH);
        this.defaultValue = defaultValue;
        this.startingValue = value;
        this.value = value;
        if (guiEntry.isCustomBounded) {
            if (guiEntry.args.size() >= 2) this.minValue = parseIntOrNull(guiEntry.args.get(1));
            if (guiEntry.args.size() >= 3) this.maxValue = parseIntOrNull(guiEntry.args.get(2));
        }
        initializeTextField();
    }

    @Override
    protected void initializeTextField() {
        setText(value);
    }

    @Override
    protected void onTextChanged(String text) {
        super.onTextChanged(text);
        value = text;
        IntegerRange range;
        try {
            range = IntegerRange.parse(text);
        } catch (Exception e) {
            setError("Invalid range, use the format x-y or x..y");
            markChanged();
            return;
        }
        if ((minValue != null && range.min() < minValue) || (maxValue != null && range.max() > maxValue)) {
            if (minValue == null) {
                setError(TextUtils.formatString("Values must be <= {}", maxValue));
            }
            else if (maxValue == null) {
                setError(TextUtils.formatString("Values must be >= {}", minValue));
            }
            else {
                setError(TextUtils.formatString("Values must be between {} and {}", minValue, maxValue));
            }
        }
        else {
            value = range.toString();
            clearError();
        }
        markChanged();
    }

    private static Integer parseIntOrNull(String text) {
        try {
            return Integer.parseInt(text);
        } catch (Exception ignored) {}
        return null;
    }

    @Override
    public void setValue(Object value) {
        if (value instanceof IntegerRange range) {
            setText(range.toString());
        }
        else if (value instanceof String text) {
            setText(text);
        }
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public String getValueAsString() {
        return value;
    }

    @Override
    public String getDefaultValue() {
        return defaultValue;
    }

    @Override
    public String getDefaultValueAsString() {
        return defaultValue;
    }

    @Override
    public String getStartingValue() {
        return startingValue;
    }

    @Override
    public String getStartingValueAsString() {
        return startingValue;
    }

    @Override
    public ConfigType<?> getValueType() {
        return ConfigTypes.INTEGER_RANGE;
    }
}

package net.mat0u5.matlib.config.entry;

import net.mat0u5.matlib.config.type.ConfigType;
import net.mat0u5.matlib.config.type.ConfigTypes;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ConfigGuiEntry {
	public String configId;
	public String key;
	public ConfigType<?> type;
	public String name;
	public String description;
	public String group;
	public boolean isNew;
	public boolean groupHeader;
	public boolean groupShowSidebar;
	public boolean groupOpenByDefault;
	public boolean requiresReload;
	public boolean isCustomBounded;
	public String defaultValue;
	public List<String> args;

	public ConfigGuiEntry(
			String configId,
			String key,
			ConfigType<?> type,
			String name,
			String description,
			String group,
			boolean isNew,
			boolean groupHeader,
			boolean groupShowSidebar,
			boolean groupOpenByDefault,
			boolean requiresReload,
			String defaultValue,
			List<String> args
	) {
		this(configId, key, type, name, description, group, isNew, groupHeader, groupShowSidebar, groupOpenByDefault, requiresReload, false, defaultValue, args);
	}

	public ConfigGuiEntry(
			String configId,
			String key,
			ConfigType<?> type,
			String name,
			String description,
			String group,
			boolean isNew,
			boolean groupHeader,
			boolean groupShowSidebar,
			boolean groupOpenByDefault,
			boolean requiresReload,
			boolean isCustomBounded,
			String defaultValue,
			List<String> args
	) {
		this.configId = configId;
		this.key = key;
		this.type = type;
		this.name = name;
		this.description = description;
		this.group = group;
		this.isNew = isNew;
		this.groupHeader = groupHeader;
		this.groupShowSidebar = groupShowSidebar;
		this.groupOpenByDefault = groupOpenByDefault;
		this.requiresReload = requiresReload;
		this.isCustomBounded = isCustomBounded;
		this.defaultValue = defaultValue;
		this.args = args;
	}


	public String value() {
		return args.isEmpty() ? "" : args.get(0);
	}

	public List<String> options() {
		// args = [value, (min, max if custom bounded), additional args..., type options...]
		int start = isCustomBounded ? 3 : 1;
		return args.size() <= start ? List.of() : args.subList(start, args.size());
	}

	public static ConfigGuiEntry fromValue(String configId, ConfigurableValue<?> value) {
		List<String> args = new ArrayList<>();
		args.add(value.getAsString());
		args.addAll(value.getAdditionalArgs());
		args.addAll(value.getType().options());
		return new ConfigGuiEntry(
				configId,
				value.getKey(),
				value.getType(),
				displayName(value),
				value.getDescription(),
				value.getGroup(),
				value.isNew(),
				value.isGroupHeader(),
				value.groupShowSidebar(),
				value.groupOpenByDefault(),
				value.requiresReload(),
				value.isCustomBounded(),
				value.getDefaultAsString(),
				args
		);
	}

	public static ConfigGuiEntry fromHeader(String configId, ConfigEntry header) {
		return new ConfigGuiEntry(
				configId,
				header.getKey(),
				ConfigTypes.HEADER,
				displayName(header),
				header.getDescription(),
				header.getGroup(),
				header.isNew(),
				header.isGroupHeader(),
				header.groupShowSidebar(),
				header.groupOpenByDefault(),
				false,
				false,
				"",
				List.of()
		);
	}

	public static ConfigGuiEntry fromDynamic(String configId, DynamicEntry dynamic) {
		return new ConfigGuiEntry(
				configId,
				dynamic.key(),
				dynamic.type(),
				dynamic.name(),
				dynamic.description(),
				dynamic.group(),
				false,
				false,
				true,
				false,
				false,
				false,
				"",
				dynamic.args()
		);
	}

	private static String displayName(ConfigEntry e) {
		return e.getName().isEmpty() ? e.getKey() : e.getName();
	}

	public List<String> encode() {
		List<String> out = new ArrayList<>();
		out.add(configId);
		out.add(key);
		out.add(type.id());
		out.add(name);
		out.add(description);
		out.add(group);
		out.add(String.valueOf(isNew));
		out.add(String.valueOf(groupHeader));
		out.add(String.valueOf(groupShowSidebar));
		out.add(String.valueOf(groupOpenByDefault));
		out.add(String.valueOf(requiresReload));
		out.add(String.valueOf(isCustomBounded));
		out.add(defaultValue);
		out.addAll(args);
		return out;
	}

	public static ConfigGuiEntry decode(List<String> data) throws Exception {
		Iterator<String> in = data.iterator();
		String configId = in.next();
		String key = in.next();
		ConfigType<?> type = ConfigTypes.fromId(in.next());
		String name = in.next();
		String description = in.next();
		String group = in.next();
		boolean isNew = Boolean.parseBoolean(in.next());
		boolean groupHeader = Boolean.parseBoolean(in.next());
		boolean groupShowSidebar = Boolean.parseBoolean(in.next());
		boolean groupOpenByDefault = Boolean.parseBoolean(in.next());
		boolean requiresReload = Boolean.parseBoolean(in.next());
		boolean isCustomBounded = Boolean.parseBoolean(in.next());
		String defaultValue = in.next();
		List<String> args = new ArrayList<>();
		in.forEachRemaining(args::add);
		return new ConfigGuiEntry(
				configId,
				key,
				type,
				name,
				description,
				group,
				isNew,
				groupHeader,
				groupShowSidebar,
				groupOpenByDefault,
				requiresReload,
				isCustomBounded,
				defaultValue,
				args
		);
	}
}
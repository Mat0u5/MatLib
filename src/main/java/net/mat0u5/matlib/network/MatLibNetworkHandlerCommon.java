package net.mat0u5.matlib.network;

import net.mat0u5.matlib.network.packets.HandshakePayload;
import net.mat0u5.matlib.services.VersionTrackedMod;
import net.mat0u5.matlib.utils.interfaces.VersionTrackedModImpl;
import net.mat0u5.matlib.utils.other.VersionCompatibility;
import net.mat0u5.matlib.utils.other.VersionTrackedMods;

import java.util.ArrayList;
import java.util.List;

public class MatLibNetworkHandlerCommon {

	public static VersionCompatibility.Result getCompatibilityResult(HandshakePayload payload, boolean isServer) {
		List<String> modIds = payload.modIds();
		List<String> modVersions = payload.modVersions();
		List<String> modReadableNames = payload.modReadableNames();
		if (modIds == null || modVersions == null || modReadableNames == null) return VersionCompatibility.Result.PASS;
		if (modIds.size() != modVersions.size()) return VersionCompatibility.Result.PASS;
		if (modIds.size() != modReadableNames.size()) return VersionCompatibility.Result.PASS;
		int modsLength = modIds.size();

		List<VersionCompatibility.Result> results = new ArrayList<>();
		for (VersionTrackedMod localMod : VersionTrackedMods.CACHED_VERSION_TRACKED_MODS) {
			for (int i = 0; i < modsLength; i++) {
				VersionTrackedModImpl otherMod = new VersionTrackedModImpl(modIds.get(i), modVersions.get(i), modReadableNames.get(i));
				results.add(VersionCompatibility.passes(localMod, otherMod, isServer));
			}
		}
		return VersionCompatibility.Result.combine(results);
	}

	public static VersionCompatibility.Result getPreLoginCompatibilityResult(List<String> modIds, List<String> modVersions, List<String> modReadableNames) {
		if (modVersions != null && modReadableNames != null) {
			return getCompatibilityResult(new HandshakePayload(modIds, modVersions, modReadableNames), true);
		}

		// Older clients
		List<VersionCompatibility.Result> results = new ArrayList<>();
		for (VersionTrackedMod localMod : VersionTrackedMods.CACHED_VERSION_TRACKED_MODS) {
			if (localMod.serverCompatibility().equalVersion() == null || !modIds.contains(localMod.modId())) continue;
			VersionTrackedModImpl otherMod = new VersionTrackedModImpl(localMod.modId(), "unknown", localMod.modReadableName());
			results.add(VersionCompatibility.passes(localMod, otherMod, true));
		}
		return VersionCompatibility.Result.combine(results);
	}

	public static HandshakePayload getHandshakePayload() {
		List<String> modIds = new ArrayList<>();
		List<String> modVersions = new ArrayList<>();
		List<String> modReadableNames = new ArrayList<>();
		for (VersionTrackedMod localMod : VersionTrackedMods.CACHED_VERSION_TRACKED_MODS) {
			modIds.add(localMod.modId());
			modVersions.add(localMod.modVersion());
			modReadableNames.add(localMod.modReadableName());
		}
		return new HandshakePayload(modIds, modVersions, modReadableNames);
	}
}

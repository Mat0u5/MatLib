package net.mat0u5.matlib.mixin.compat.neoforge;

//? if neoforge {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import io.netty.buffer.Unpooled;
import net.mat0u5.matlib.utils.other.RegistrySyncUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.configuration.SyncRegistries;
import net.neoforged.neoforge.network.payload.FrozenRegistryPayload;
import net.neoforged.neoforge.registries.RegistrySnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mixin(value = SyncRegistries.class, priority = 1, remap = false)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class SyncRegistriesMixin {
    @WrapOperation(method = "run", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/registries/RegistryManager;generateRegistryPackets(Z)Ljava/util/List;"), require = 0)
    private List<FrozenRegistryPayload> ml$editRegistries(boolean isLocal, Operation<List<FrozenRegistryPayload>> original) {
        List<FrozenRegistryPayload> packets = original.call(isLocal);
        UUID playerUUID = RegistrySyncUtils.getConfiguringPlayer();
        if (playerUUID == null) return packets;

        Map<Identifier, Collection<Identifier>> registries = new LinkedHashMap<>();
        for (FrozenRegistryPayload packet : packets) {
            registries.put(packet.registryName(), ((RegistrySnapshotAccessor) packet.snapshot()).getMutableIds().values());
        }
        RegistrySyncUtils.editRegistries(registries, playerUUID);
        return packets;
    }

    //? if >= 26.4 {
    @WrapOperation(method = "run", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/registries/RegistryManager;getFrozenSnapshot()Ljava/util/Map;"), require = 0)
    private Map<Identifier, RegistrySnapshot> ml$editSnapshots(Operation<Map<Identifier, RegistrySnapshot>> original) {
        Map<Identifier, RegistrySnapshot> snapshots = original.call();
        UUID playerUUID = RegistrySyncUtils.getConfiguringPlayer();
        if (playerUUID == null) return snapshots;

        Map<Identifier, RegistrySnapshot> copies = new LinkedHashMap<>();
        Map<Identifier, Collection<Identifier>> registries = new LinkedHashMap<>();
        snapshots.forEach((registry, snapshot) -> {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            RegistrySnapshot.STREAM_CODEC.encode(buf, snapshot);
            RegistrySnapshot copy = RegistrySnapshot.STREAM_CODEC.decode(buf);
            copies.put(registry, copy);
            registries.put(registry, ((RegistrySnapshotAccessor) copy).getMutableIds().values());
        });
        RegistrySyncUtils.editRegistries(registries, playerUUID);
        return copies;
    }
    //?}
}
*///?} else {
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MinecraftServer.class)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public interface SyncRegistriesMixin {
}
//?}

package net.mat0u5.matlib.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.matlib.events.common.CommonPlayerEvents;
import net.mat0u5.matlib.events.server.ServerPlayerEvents;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 1.20.5 {
import net.mat0u5.matlib.network.NetworkHandlerServer;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
//?}
//? if >= 26.4 {
import net.mat0u5.matlib.MatLib;
//?}
//? if neoforge || >= 26.4 {
import net.mat0u5.matlib.network.NetworkHandlerCommon;
//?}
//? if neoforge && >= 26.4 {
/*import net.neoforged.neoforge.network.registration.NetworkRegistry;
*///?}
//? if <= 1.21.6 {
/*import net.mat0u5.matlib.entity.fakeplayer.FakeServerPlayer;
import net.mat0u5.matlib.utils.player.PlayerUtils;
import net.minecraft.server.level.ServerLevel;
import java.util.Set;
*///?}
//? if <= 1.21
//import net.minecraft.world.entity.RelativeMovement;
//? if >= 1.21.2 && <= 1.21.6 {
/*import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.PositionMoveRotation;
*///?}
//? if <= 1.20.5 {
/*import net.minecraft.network.chat.Component;
 *///?} else {
import net.minecraft.network.DisconnectionDetails;
//?}
//? if >= 26.1 {
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
//?}

@Mixin(value = ServerGamePacketListenerImpl.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class ServerGamePacketListenerImplMixin {
	@Shadow
	public ServerPlayer player;

	@Inject(method = "onDisconnect", at = @At("HEAD"))
	//? if <= 1.20.5 {
	/*private void onDisconnect(Component details, CallbackInfo ci) {
	*///?} else {
	private void onDisconnect(DisconnectionDetails details, CallbackInfo ci) {
	//?}
		ServerPlayerEvents.DISCONNECT.invoker().onDisconnect(details, this.player);
	}

	//? if >= 26.1 {
	@Inject(method = "handleInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"), cancellable = true)
	public void handleInteract(ServerboundInteractPacket packet, CallbackInfo info, @Local(name = "target") Entity target) {
		Level level = player.level();

		//~ !renames_1_21_11
		EntityHitResult hitResult = new EntityHitResult(target, packet.location().add(target.getX(), target.getY(), target.getZ()));
		//~ renames_1_21_11
		InteractionResult result = ServerPlayerEvents.CLICK_ENTITY.invoker().onClickEntity(player, level, packet.hand(), target, hitResult);

		if (result != InteractionResult.PASS) {
			info.cancel();
		}
	}
	//?}

	@Inject(method = "handlePlayerAction", at = @At("RETURN"))
	public void onPlayerAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
		ServerGamePacketListenerImpl handler = (ServerGamePacketListenerImpl) (Object) this;
		if (packet.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND) {
			CommonPlayerEvents.UPDATE_INVENTORY.invoker().onUpdateInventory(handler.player, handler.player.getInventory());
		}
	}

	//? if <= 1.21.6 {
	/*//? if <= 1.21 {
	/^@Inject(method = "teleport(DDDFFLjava/util/Set;)V", at = @At("TAIL"))
	private void requestTeleport(double x, double y, double z, float yaw, float pitch, Set<RelativeMovement> flags, CallbackInfo ci) {
	^///?} else {
	@Inject(method = "teleport(Lnet/minecraft/world/entity/PositionMoveRotation;Ljava/util/Set;)V", at = @At("TAIL"))
	private void requestTeleport(PositionMoveRotation pos, Set<Relative> flags, CallbackInfo ci) {
	//?}
		if (player instanceof FakeServerPlayer) {
			ServerLevel level = PlayerUtils.getPlayerServerLevel(player);
			if (level.getPlayerByUUID(player.getUUID()) != null) {
				((ServerGamePacketListenerImpl) (Object) this).resetPosition();
				level.getChunkSource().move(player);
			}
		}
	}
	*///?}

//? if >= 1.20.5 {
	@Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
	private void onHandlePayload(ServerboundCustomPayloadPacket packet, CallbackInfo ci) {
	//? if !neoforge && <= 26.3 {
		/*NetworkHandlerServer.onCustomPayload(packet.payload(), this.player);
	*///?} else {
		if (NetworkHandlerCommon.getPayload(packet.payload().type().id()) != null) {
			NetworkHandlerServer.onCustomPayload(packet.payload(), this.player);
			ci.cancel();
		}
		//? if neoforge && <= 26.3 {
		/*else {
			NetworkHandlerServer.onCustomPayload(packet.payload(), this.player);
		}
		*///?} else if neoforge {
		/*else if (NetworkRegistry.isModdedPayload(packet.payload()) || (MatLib.server != null && MatLib.server.isSameThread())) {
			NetworkHandlerServer.onCustomPayload(packet.payload(), this.player);
		}
		*///?} else {
		else if (MatLib.server != null && MatLib.server.isSameThread()) {
			NetworkHandlerServer.onCustomPayload(packet.payload(), this.player);
		}
		//?}
	//?}
	}
//?}
}

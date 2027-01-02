package net.darktree.stylishoccult.mixin;

import net.darktree.stylishoccult.overlay.SubmersionExtension;
import net.darktree.stylishoccult.tag.ModTags;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.Iterator;
import java.util.List;

@Mixin(Camera.class)
public abstract class CameraMixin {

	@Inject(method="getSubmersionType", at=@At(value="HEAD"))
	private void resetSubmersionType(CallbackInfoReturnable<CameraSubmersionType> info) {
		SubmersionExtension.drawBloodOverlay = false;
	}

	@Inject(
			method = "getSubmersionType",
			at = @At(
					value = "RETURN",
					ordinal = 1
			),
			cancellable = true,
			locals = LocalCapture.CAPTURE_FAILHARD
	)
	private void getFluidSubmersionType(CallbackInfoReturnable<CameraSubmersionType> info, FluidState state) {
		if (state.isIn(ModTags.BLOOD)) {
			SubmersionExtension.drawBloodOverlay = true;
			info.setReturnValue(CameraSubmersionType.LAVA);
		}
	}

	@Inject(
			method = "getSubmersionType",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"
			),
			cancellable = true,
			locals = LocalCapture.CAPTURE_FAILHARD
	)
	private void getBlockSubmersionType(CallbackInfoReturnable<CameraSubmersionType> cir, Camera.Projection projection, List list, Iterator var4, Vec3d vec3d, Vec3d vec3d2, BlockPos blockPos, BlockState blockState) {
		if (blockState.isIn(ModTags.BLOODY)) {
			SubmersionExtension.drawBloodOverlay = true;
			cir.setReturnValue(CameraSubmersionType.LAVA);
		}
	}

}

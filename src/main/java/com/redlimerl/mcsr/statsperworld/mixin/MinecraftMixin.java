package com.redlimerl.mcsr.statsperworld.mixin;

import net.minecraft.client.*;
import net.minecraft.stat.PlayerStats;
import net.minecraft.world.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.*;
import java.nio.file.*;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    //? if 1.6.1-1.6.4
    @Final public File gameDir;
    //? else
    //private static File workingDirectory;

    @Unique
    private static PlayerStats STATS_PER_WORLD_STAT_HANDLER = null;

    @Shadow
    public PlayerStats stats;

    @Shadow
    //? if 1.6.1-1.6.4
    @Final private
    //? else
    //public
    Session session;

    @Inject(method = "init", at = @At("TAIL"))
    public void onInit(CallbackInfo ci) {
        STATS_PER_WORLD_STAT_HANDLER = this.stats;
    }

    //~ if 1.0.0-1.2.5 'net/minecraft/client/world/ClientWorld' -> 'net/minecraft/world/World' {
    @Inject(
            method = "startGame",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Minecraft;setWorld(Lnet/minecraft/client/world/ClientWorld;)V",
                    shift = At.Shift.AFTER
            )
    )
    public void onStartedServer(String saveName, String name, WorldSettings settings, CallbackInfo ci) throws IOException {
        Path stats =
                //? if 1.6.1-1.6.4
                gameDir
                //? else
                //workingDirectory
                .toPath().resolve("saves").resolve(saveName);
        Files.createDirectories(stats);
        this.stats = new PlayerStats(this.session, stats.toFile());
    }

    @Inject(
            method = "setWorld(Lnet/minecraft/client/world/ClientWorld;Ljava/lang/String;)V",
            at = @At("HEAD")
    )
    public void onConnect(@Coerce World world, String message, CallbackInfo ci) {
        if (world == null && this.stats != STATS_PER_WORLD_STAT_HANDLER) {
            this.stats.save();
            this.stats = STATS_PER_WORLD_STAT_HANDLER;
        }
    }
    //~ }
}

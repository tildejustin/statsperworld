package com.redlimerl.mcsr.statsperworld.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.stat.PlayerStats;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    private static File runDirectory;

    @Unique
    private static PlayerStats STATS_PER_WORLD_STAT_HANDLER = null;

    @Shadow
    public PlayerStats statHandler;

    @Shadow
    public Session session;

    @Inject(method = "init", at = @At("TAIL"))
    public void onInit(CallbackInfo ci) {
        STATS_PER_WORLD_STAT_HANDLER = this.statHandler;
    }

    @Inject(method = "startGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setWorld(Lnet/minecraft/world/World;)V", shift = At.Shift.AFTER))
    public void onStartedServer(String saveName, String name, WorldSettings settings, CallbackInfo ci) throws IOException {
        Path stats = runDirectory.toPath().resolve("saves").resolve(saveName);
        Files.createDirectories(stats);
        this.statHandler = new PlayerStats(this.session, stats.toFile());
    }

    @Inject(method = "m_2926523", at = @At("HEAD"))
    public void onConnect(World world, String loadingMessage, CallbackInfo ci) {
        if (world == null && this.statHandler != STATS_PER_WORLD_STAT_HANDLER) {
            this.statHandler.save();
            this.statHandler = STATS_PER_WORLD_STAT_HANDLER;
        }
    }
}

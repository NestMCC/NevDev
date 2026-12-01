package com.nestmc.optiflow;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.HashMap;
import java.util.Map;

/** Saringan tetap (selalu aktif bila dinyalakan di config / panel Optimasi Nev Launcher). */
public final class StaticFilter {
    private static final Map<Class<?>, Boolean> HEAVY = new HashMap<>();

    private static float bucket;

    private StaticFilter() {}

    /** Dipanggil tiap frame: cuaca dihilangkan bila diminta. */
    public static void tick(Minecraft mc) {
        Config c = Config.get();
        if (!c.enabled || !c.hideWeather) {
            return;
        }
        ClientLevel level = mc.level;
        if (level != null) {
            level.setRainLevel(0f);
            level.setThunderLevel(0f);
        }
    }

    /** Selalu buang sekitar 40% partikel baru. */
    public static boolean limitParticle() {
        Config c = Config.get();
        if (!c.enabled || !c.particleLimit) {
            return false;
        }
        bucket += 0.4f;
        if (bucket >= 1f) {
            bucket -= 1f;
            return true;
        }
        return false;
    }

    public static boolean hides(Entity entity) {
        Config c = Config.get();
        if (!c.enabled) {
            return false;
        }
        if (c.hideArmorStands && entity instanceof ArmorStand) {
            return true;
        }
        if (c.hideItemFrames && entity instanceof ItemFrame) {
            return true;
        }
        if (c.hideXpOrbs && entity instanceof ExperienceOrb) {
            return true;
        }
        if (c.hideProjectiles && entity instanceof Projectile) {
            return true;
        }
        if (c.entityCulling && (entity instanceof Mob || entity instanceof ItemEntity) && !entity.hasCustomName()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && entity.getVehicle() != mc.player.getVehicle()) {
                double max = c.cullDistance;
                if (entity.distanceToSqr(mc.player) > max * max) {
                    return true;
                }
            }
        }
        if (c.hideFarPlayers && entity instanceof Player) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && entity != mc.player) {
                double max = c.farPlayerDistance;
                return entity.distanceToSqr(mc.player) > max * max;
            }
        }
        return false;
    }

    /** Partikel asap dan ledakan (nama kelasnya memuat Smoke / Explo). */
    public static boolean isHeavyParticle(Particle particle) {
        if (!Config.get().enabled || !Config.get().dropHeavyParticles) {
            return false;
        }
        return HEAVY.computeIfAbsent(particle.getClass(), k -> {
            String n = k.getSimpleName();
            return n.contains("Smoke") || n.contains("Explo");
        });
    }
}

package com.nestmc.nevtimasion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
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

/** Saringan tetap (selalu aktif bila dinyalakan di config / menu Nevtimasion). */
public final class StaticFilter {
    private static final Map<Class<?>, Boolean> HEAVY = new HashMap<>();

    private static float bucket;
    private static final Map<Object, Integer> BE_KIND = new HashMap<>();

    /** Nilai 0 = biasa, 1 = beacon, 2 = papan tulisan. */
    private static int kindOf(BlockEntityRenderState state) {
        Object type = state.blockEntityType;
        if (type == null) {
            return 0;
        }
        return BE_KIND.computeIfAbsent(type, t -> {
            try {
                String path = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(state.blockEntityType).getPath();
                if (path.contains("beacon")) {
                    return 1;
                }
                if (path.contains("sign")) {
                    return 2;
                }
            } catch (Exception ignored) {
            }
            return 0;
        });
    }

    public static boolean hidesBlockEntity(BlockEntityRenderState state) {
        Config c = Config.get();
        if (!c.enabled || (!c.hideBlockEntities && !c.hideBeaconsSigns)) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || state.blockPos == null) {
            return false;
        }
        double distSq = mc.player.distanceToSqr(
                state.blockPos.getX() + 0.5, state.blockPos.getY() + 0.5, state.blockPos.getZ() + 0.5);
        int kind = kindOf(state);
        if (c.hideBeaconsSigns) {
            if (kind == 1) {
                return true;
            }
            if (kind == 2 && distSq > 16.0 * 16.0) {
                return true;
            }
        }
        double max = c.blockEntityDistance;
        return c.hideBlockEntities && distSq > max * max;
    }

    private StaticFilter() {}

    /** Dipanggil tiap frame: cuaca dihilangkan bila diminta. */
    public static void tick(Minecraft mc) {
        Config c = Config.get();
        if (!c.enabled || (!c.hideWeather && !c.weatherLight)) {
            return;
        }
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        if (c.hideWeather) {
            level.setRainLevel(0f);
            level.setThunderLevel(0f);
        } else if (level.getRainLevel(1f) > 0.3f) {
            level.setRainLevel(0.3f);
        }
    }

    /** Selalu buang sekitar 40% partikel baru. */
    public static boolean limitParticle() {
        Config c = Config.get();
        if (!c.enabled || (!c.particleLimit && !c.minimalParticles)) {
            return false;
        }
        bucket += c.minimalParticles ? 0.9f : 0.4f;
        if (bucket >= 1f) {
            bucket -= 1f;
            return true;
        }
        return false;
    }

    /** True bila tick mob jauh ini dilewati (Mob Updates). */
    public static boolean skipMobTick(Entity entity) {
        Config c = Config.get();
        if (!c.enabled || !c.mobUpdates || !(entity instanceof Mob) || entity.hasCustomName()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || entity.getVehicle() != null || entity.isVehicle()) {
            return false;
        }
        double max = c.mobUpdateDistance;
        if (entity.distanceToSqr(mc.player) <= max * max) {
            return false;
        }
        return ((mc.level.getGameTime() + entity.getId()) & 1L) == 1L;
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
                double max = entity instanceof ItemEntity ? c.itemCullDistance : c.cullDistance;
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

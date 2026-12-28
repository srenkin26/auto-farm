package com.example.farmbot;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

/** Вся логика фарма. Работает только в клиентском потоке, без sleep и новых потоков. */
public final class FarmController {
    /** Шкала голода 0–20 (одна «ножка» = 2). */
    private static final int HUNGER_THRESHOLD = 6;
    private static final int EAT_PAUSE_TICKS = 10;

    private final AttackTimer timer = new AttackTimer();
    private boolean enabled;
    private boolean eating;
    private int eatPause;
    private ClientPlayerEntity farmPlayer;
    private ClientWorld farmWorld;

    public void toggle(MinecraftClient client) {
        if (enabled) {
            stop(client);
            message(client, "[Farm] Фарм выключен");
            return;
        }
        if (client.player == null || client.world == null) {
            return;
        }
        if (food(client.player) == null) {
            message(client, "[Farm] Еда закончилась! Фарм остановлен");
            return;
        }
        enabled = true;
        eatPause = 0;
        farmPlayer = client.player;
        farmWorld = client.world;
        timer.restart(System.nanoTime());
        message(client, "[Farm] Фарм включён");
    }

    public void stop(MinecraftClient client) {
        if (eating) {
            client.options.useKey.setPressed(false);
            if (client.player != null && client.interactionManager != null && client.player.isUsingItem()) {
                client.interactionManager.stopUsingItem(client.player);
            }
        }
        enabled = false;
        eating = false;
        eatPause = 0;
        farmPlayer = null;
        farmWorld = null;
    }

    public void tick(MinecraftClient client) {
        if (!enabled) {
            return;
        }
        ClientPlayerEntity player = client.player;
        // Смерть, возрождение, смена измерения или сервера
        if (player != farmPlayer || client.world != farmWorld || !player.isAlive()
                || client.interactionManager == null) {
            stop(client);
            message(client, "[Farm] Фарм остановлен: персонаж умер или мир изменился");
            return;
        }
        if (client.isPaused()) {
            return;
        }
        if (food(player) == null) {
            stop(client);
            message(client, "[Farm] Еда закончилась! Фарм остановлен");
            return;
        }

        if (eating) {
            if (player.isUsingItem() && player.getActiveHand() == Hand.OFF_HAND) {
                client.options.useKey.setPressed(true); // удерживаем, пока едим
            } else {
                client.options.useKey.setPressed(false);
                eating = false;
                eatPause = EAT_PAUSE_TICKS; // ждём обновления голода от сервера
                timer.restart(System.nanoTime());
            }
            return;
        }
        if (eatPause > 0) {
            eatPause--;
            return;
        }
        if (client.currentScreen != null || client.getOverlay() != null) {
            return;
        }
        if (player.getHungerManager().getFoodLevel() < HUNGER_THRESHOLD) {
            startEating(client, player);
            return;
        }
        attack(client, player);
    }

    private void startEating(MinecraftClient client, ClientPlayerEntity player) {
        FoodComponent food = food(player);
        if (food == null || !player.canConsume(food.canAlwaysEat())) {
            return;
        }
        if (player.isUsingItem()) {
            client.interactionManager.stopUsingItem(player); // например, поднятый щит
        }
        // Напрямую левая рука: правая не затрагивается
        client.interactionManager.interactItem(player, Hand.OFF_HAND);
        if (player.isUsingItem() && player.getActiveHand() == Hand.OFF_HAND) {
            eating = true;
            client.options.useKey.setPressed(true);
        } else {
            eatPause = EAT_PAUSE_TICKS;
        }
    }

    private void attack(MinecraftClient client, ClientPlayerEntity player) {
        long now = System.nanoTime();
        if (!timer.isReady(now) || player.isUsingItem()) {
            return;
        }
        if (!(client.crosshairTarget instanceof EntityHitResult hit) || !isTarget(hit.getEntity())) {
            return; // ждём цель
        }
        client.interactionManager.attackEntity(player, hit.getEntity());
        player.swingHand(Hand.MAIN_HAND);
        timer.restart(now);
    }

    /** Игроков, жителей, питомцев и стойки для брони не бьём. */
    private static boolean isTarget(Entity entity) {
        return entity instanceof LivingEntity living
                && living.isAlive()
                && !(living instanceof PlayerEntity)
                && !(living instanceof ArmorStandEntity)
                && !(living instanceof MerchantEntity)
                && !(living instanceof TameableEntity pet && pet.isTamed());
    }

    private static FoodComponent food(ClientPlayerEntity player) {
        return player.getOffHandStack().get(DataComponentTypes.FOOD);
    }

    private static void message(MinecraftClient client, String text) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal(text), false);
        }
    }
}

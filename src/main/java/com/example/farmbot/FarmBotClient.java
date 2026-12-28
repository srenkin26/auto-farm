package com.example.farmbot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

/** Точка входа. Вызывается один раз, поэтому обработчики не дублируются. */
public final class FarmBotClient implements ClientModInitializer {
    private final FarmController controller = new FarmController();

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("farm").executes(context -> {
                    controller.toggle(context.getSource().getClient());
                    return 1;
                })));

        // START: до обработки клавиш игрой, это важно для еды
        ClientTickEvents.START_CLIENT_TICK.register(controller::tick);

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                client.execute(() -> controller.stop(client)));
        ClientLifecycleEvents.CLIENT_STOPPING.register(controller::stop);
    }
}

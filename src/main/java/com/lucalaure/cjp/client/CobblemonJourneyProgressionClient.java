package com.lucalaure.cjp.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.lucalaure.cjp.client.card.TrainerCardScreen;
import com.lucalaure.cjp.client.gym.GymChoiceScreen;
import com.lucalaure.cjp.client.gym.RematchScreen;
import com.lucalaure.cjp.common.card.TrainerCardPayload;
import com.lucalaure.cjp.common.gym.GymChoice;
import com.lucalaure.cjp.common.gym.RematchPayloads;
import net.fabricmc.loader.api.FabricLoader;

public class CobblemonJourneyProgressionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // The server works out the Trainer Card; show it in its own screen.
        ClientPlayNetworking.registerGlobalReceiver(TrainerCardPayload.TYPE, (payload, context) ->
                context.client().setScreen(new TrainerCardScreen(payload.data())));
        // A Gym Challenge block's rematch menu.
        ClientPlayNetworking.registerGlobalReceiver(RematchPayloads.Open.TYPE, (payload, context) ->
                context.client().setScreen(new RematchScreen(payload.gym(), payload.entries())));
        // A Gym Challenge block's menu for picking which league's leader to battle.
        ClientPlayNetworking.registerGlobalReceiver(GymChoice.Open.TYPE, (payload, context) ->
                context.client().setScreen(new GymChoiceScreen(payload.gym(), payload.options())));

        boolean isLoaded = FabricLoader.getInstance().isModLoaded("rad-gyms");
        /*
        if(FabricLoader.getInstance().isModLoaded("rad-gyms")){
            RadGymsClientCompat.register();
        }
         */
    }
}

package com.example.examplemod;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

@Mod(value = "examplemod", dist = Dist.CLIENT)
@EventBusSubscriber(modid = "examplemod", value = Dist.CLIENT)
public class MenuMusicMute {
    public MenuMusicMute() {
    }

    // Cancel every track the game's own sound system tries to play as music.
    // Music discs (RECORDS) and ambient sounds are unaffected.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlaySound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (sound != null && sound.getSource() == SoundSource.MUSIC) {
            event.setSound(null);
        }
    }
}

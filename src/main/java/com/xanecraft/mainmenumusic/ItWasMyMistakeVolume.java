
package com.xanecraft.mainmenumusic;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

@EventBusSubscriber(
        modid = "mainmenumusic",
        value = Dist.CLIENT
)
public class ItWasMyMistakeVolume {

    // Regular voices: 25%
    private static final float NORMAL_VOLUME = 0.25f;

    // Death scream: 2%
    private static final float DEATH_VOLUME = 0.02f;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlaySound(PlaySoundEvent event) {

        SoundInstance original = event.getSound();

        if (original == null) {
            return;
        }

        Identifier id = original.getIdentifier();

        if (!id.getNamespace().equals("itwasmymistake")) {
            return;
        }

        float multiplier = NORMAL_VOLUME;

        // Specifically reduce the death scream
        if (id.getPath().equals("kill_scream")
                || id.getPath().equals("audiomass-output")) {
            multiplier = DEATH_VOLUME;
        }

        event.setSound(
                new QuietSoundInstance(original, multiplier)
        );
    }

    private static class QuietSoundInstance
            implements SoundInstance {

        private final SoundInstance original;
        private final float multiplier;

        private QuietSoundInstance(
                SoundInstance original,
                float multiplier
        ) {
            this.original = original;
            this.multiplier = multiplier;
        }

        @Override
        public Identifier getIdentifier() {
            return original.getIdentifier();
        }

        @Override
        public WeighedSoundEvents resolve(
                SoundManager soundManager
        ) {
            return original.resolve(soundManager);
        }

        @Override
        public Sound getSound() {
            return original.getSound();
        }

        @Override
        public net.minecraft.sounds.SoundSource getSource() {
            return original.getSource();
        }

        @Override
        public boolean isLooping() {
            return original.isLooping();
        }

        @Override
        public boolean isRelative() {
            return original.isRelative();
        }

        @Override
        public int getDelay() {
            return original.getDelay();
        }

        @Override
        public float getVolume() {
            return original.getVolume() * multiplier;
        }

        @Override
        public float getPitch() {
            return original.getPitch();
        }

        @Override
        public double getX() {
            return original.getX();
        }

        @Override
        public double getY() {
            return original.getY();
        }

        @Override
        public double getZ() {
            return original.getZ();
        }

        @Override
        public SoundInstance.Attenuation getAttenuation() {
            return original.getAttenuation();
        }
    }
}

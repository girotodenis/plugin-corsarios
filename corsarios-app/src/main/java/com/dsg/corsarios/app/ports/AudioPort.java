package com.dsg.corsarios.app.ports;

/**
 * Porta de audio (arquitetura 04 §2). A F1 nao tem audio de producao; a porta existe para a
 * apresentacao Java2D/GDX e o fallback javax.sound.sampled da F2/F3.
 */
public interface AudioPort {

    enum SoundId { CANNON, MORTAR, HULL_HIT, SINK, MISSION_COLLECT, UI_CLICK }

    enum MusicId { SEA_LOOP }

    void play(SoundId id, float volume);

    void playMusic(MusicId id);

    /** Porta muda (default headless). */
    AudioPort SILENT = new AudioPort() {
        @Override
        public void play(SoundId id, float volume) {
        }

        @Override
        public void playMusic(MusicId id) {
        }
    };
}

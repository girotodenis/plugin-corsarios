package com.dsg.corsarios.app.ports;

import java.util.Optional;

/**
 * Porta de persistencia local (arquitetura 04 §2). Na F1 e usada apenas pelo log de replay
 * (opcional); o host fornece a implementacao real na F2 (save/opcoes).
 */
public interface StoragePort {

    Optional<String> loadSnapshot();

    void saveSnapshot(String json);

    void appendMatchLog(String jsonLine);

    /** Armazenamento em memoria (testes/headless). */
    final class InMemory implements StoragePort {
        private String snapshot;
        private final java.util.List<String> log = new java.util.ArrayList<>();

        @Override
        public Optional<String> loadSnapshot() {
            return Optional.ofNullable(snapshot);
        }

        @Override
        public void saveSnapshot(String json) {
            this.snapshot = json;
        }

        @Override
        public void appendMatchLog(String jsonLine) {
            log.add(jsonLine);
        }

        public java.util.List<String> log() {
            return java.util.List.copyOf(log);
        }
    }
}

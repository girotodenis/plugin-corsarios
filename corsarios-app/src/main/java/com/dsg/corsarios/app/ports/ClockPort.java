package com.dsg.corsarios.app.ports;

/**
 * Relogio exclusivo para animacao/VFX na apresentacao. Nunca e usado por regras do nucleo
 * (determinismo por seed): o estado de dominio nao conhece tempo real.
 */
public interface ClockPort {

    long nowNanos();

    ClockPort SYSTEM = System::nanoTime;
}

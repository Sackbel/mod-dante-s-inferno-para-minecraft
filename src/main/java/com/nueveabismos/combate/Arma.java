package com.nueveabismos.combate;

import com.nueveabismos.Registros;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Qué movimientos hace cada arma con los mismos botones. */
public enum Arma {
    SEGADORA(Movimiento.CORRIENDO, Movimiento.CONTRAATAQUE, Movimiento.CARGADO, Movimiento.LANZAR) {
        @Override public Item objeto() { return Registros.SEGADORA.get(); }

        @Override
        Movimiento ligero(Movimiento previo) {
            return switch (previo) {
                case LIGERO1, CORRIENDO, CONTRAATAQUE -> Movimiento.LIGERO2;
                case LIGERO2 -> Movimiento.LIGERO3;
                case LIGERO3 -> Movimiento.LIGERO4;
                default -> Movimiento.LIGERO1;
            };
        }

        @Override
        Movimiento pesado(Movimiento previo) {
            return switch (previo) {
                case LIGERO2 -> Movimiento.BARRIDO;
                case LIGERO3 -> Movimiento.ASCENDENTE;
                default -> Movimiento.PESADO;
            };
        }

        @Override
        Movimiento trasPausa(Movimiento previo) {
            return previo == Movimiento.LIGERO2 || previo == Movimiento.LIGERO3 ? Movimiento.FINAL_LENTO : null;
        }
    },
    BADAJO(Movimiento.BADAJO_CORRIENDO, Movimiento.BADAJO_CONTRA, Movimiento.BADAJO_CARGADO, Movimiento.CAMPANADA) {
        @Override public Item objeto() { return Registros.BADAJO.get(); }

        @Override
        Movimiento ligero(Movimiento previo) {
            return switch (previo) {
                case BADAJO1, BADAJO_CORRIENDO, BADAJO_CONTRA -> Movimiento.BADAJO2;
                case BADAJO2 -> Movimiento.BADAJO3;
                default -> Movimiento.BADAJO1;
            };
        }

        @Override Movimiento pesado(Movimiento previo) { return previo == Movimiento.BADAJO2 ? Movimiento.BATAZO : Movimiento.ONDA; }
        @Override public int espera() { return Combate.ESPERA_CAMPANADA; }
    },
    FAROL(Movimiento.FAROL1, Movimiento.FAROL3, Movimiento.FAROL_CARGADO, Movimiento.FAROL_DEJAR) {
        @Override public Item objeto() { return Registros.FAROL.get(); }
        @Override Movimiento ligero(Movimiento previo) { return previo == Movimiento.FAROL1 ? Movimiento.FAROL2 : previo == Movimiento.FAROL2 ? Movimiento.FAROL3 : Movimiento.FAROL1; }
        @Override Movimiento pesado(Movimiento previo) { return Movimiento.FAROL_PESADO; }
        @Override Movimiento cerca() { return Movimiento.FAROL_CERCA; }
        @Override public int espera() { return 600; }
    },
    ARCO(Movimiento.ARCO1, Movimiento.ARCO3, Movimiento.ARCO_CARGADO, Movimiento.LLUVIA) {
        @Override public Item objeto() { return Registros.ARCO.get(); }
        @Override Movimiento ligero(Movimiento previo) { return previo == Movimiento.ARCO1 ? Movimiento.ARCO2 : previo == Movimiento.ARCO2 ? Movimiento.ARCO3 : Movimiento.ARCO1; }
        @Override Movimiento pesado(Movimiento previo) { return Movimiento.ARCO_PESADO; }
        @Override Movimiento cerca() { return Movimiento.ARCO_CERCA; }
        @Override public int espera() { return 400; }
    };

    private static final Arma[] TODAS = values();

    final Movimiento corriendo, contraataque, cargado, especial;

    Arma(Movimiento corriendo, Movimiento contraataque, Movimiento cargado, Movimiento especial) {
        this.corriendo = corriendo;
        this.contraataque = contraataque;
        this.cargado = cargado;
        this.especial = especial;
    }

    public abstract Item objeto();
    abstract Movimiento ligero(Movimiento previo);
    /** Pesado que corresponde según el golpe del combo tras el que se pide. */
    abstract Movimiento pesado(Movimiento previo);
    /** Final alternativo tras una pausa breve, o null si no hay. */
    Movimiento trasPausa(Movimiento previo) { return null; }
    /** Golpe para apartar a quien está pegado, o null en las armas que ya pelean de cerca. */
    Movimiento cerca() { return null; }
    /** Ticks entre un especial y el siguiente. */
    public int espera() { return 0; }
    /** Hay que apuntar: el ángulo de cada disparo lo decide la cámara. */
    public boolean aDistancia() { return cerca() != null; }

    public static Arma de(int orden) { return TODAS[Math.floorMod(orden, TODAS.length)]; }

    public static Arma de(ItemStack objeto) {
        for (Arma a : TODAS) if (objeto.is(a.objeto())) return a;
        return null;
    }

    public static Arma de(Player j) { return de(j.getMainHandItem()); }
}

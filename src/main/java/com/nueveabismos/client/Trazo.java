package com.nueveabismos.client;

import com.nueveabismos.combate.Efecto;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Parte de un efecto con forma propia: un aro, una mancha en el suelo, un hechizo que dura... */
abstract class Trazo {
    double x, y, z;
    /** Empieza en negativo si debe esperar. */
    int edad, vida;
    /** Solo en los que duran: de qué clase es y de quién. */
    Efecto.Clase clase;
    int dueno = -1;

    Trazo(double x, double y, double z, int vida) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.vida = vida;
    }

    void tick(ClientLevel mundo) {}
    /** @param t edad con la parte de tick transcurrida; {@code px, py, pz}: posición relativa a la cámara */
    abstract void pintar(Pincel p, float t, float px, float py, float pz);

    /** Se apaga enseguida en vez de esperar a su final. */
    final void cesar() { vida = Math.min(vida, edad + 6); }

    /** Aparece y desaparece poco a poco. */
    final float presencia(float t) { return Mth.clamp(Math.min(t / 5, (vida - t) / 6), 0, 1); }

    /** Aro que se abre: {@code alto} 0 es un anillo en el suelo; con altura, un muro de luz. */
    static final class Aro extends Trazo {
        final int banda, repite, color;
        final float desde, hasta, grueso, alto, alfa;
        final boolean luz;
        float giro, arco = Mth.TWO_PI;

        Aro(Vec3 c, int vida, int banda, int repite, float desde, float hasta, float grueso, float alto, int color, float alfa, boolean luz) {
            super(c.x, c.y, c.z, vida);
            this.banda = banda;
            this.repite = repite;
            this.desde = desde;
            this.hasta = hasta;
            this.grueso = grueso;
            this.alto = alto;
            this.color = color;
            this.alfa = alfa;
            this.luz = luz;
        }

        Aro tras(int ticks) {
            edad = -ticks;
            return this;
        }

        Aro hacia(float grados, float arco) {
            giro = grados * Mth.DEG_TO_RAD;
            this.arco = arco * Mth.DEG_TO_RAD;
            return this;
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float f = t / vida, abre = 1 - (1 - f) * (1 - f);
            float r = Mth.lerp(abre, desde, hasta), a = alfa * (1 - f * f);
            if (alto == 0) p.aro(banda, px, py, pz, Math.max(0, r - grueso * (0.5F + f)), 0, r, 0, giro, arco, repite, color, a, luz);
            else p.aro(banda, px, py, pz, r, alto * (1 - 0.6F * f), r + grueso, 0, giro, arco, repite, color, a, luz);
        }
    }

    /** Dibujo tumbado en el suelo. */
    static final class Mancha extends Trazo {
        final int dibujo;
        final boolean grande, luz;
        final float radio, giro, alfa, brota;
        final float r, g, b;

        Mancha(double x, double y, double z, int vida, int dibujo, boolean grande, float radio, float giro, int color, float claro, float alfa, float brota, boolean luz) {
            super(x, y, z, vida);
            this.dibujo = dibujo;
            this.grande = grande;
            this.radio = radio;
            this.giro = giro;
            r = (color >> 16 & 255) / 255F * claro;
            g = (color >> 8 & 255) / 255F * claro;
            b = (color & 255) / 255F * claro;
            this.alfa = alfa;
            this.brota = brota;
            this.luz = luz;
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float crece = brota <= 0 ? 1 : 0.35F + 0.65F * Mth.sqrt(Math.min(1, t / brota));
            float a = alfa * Mth.clamp((vida - t) / Math.min(vida * 0.5F, 60), 0, 1) * p.visible(px, py, pz, radio);
            if (a < 0.02F) return;
            p.color(r, g, b, a, luz);
            if (grande) p.mancha(dibujo);
            else p.casilla(dibujo);
            p.suelo(px, py, pz, radio * crece, giro);
        }
    }

    /** Destello mirando a la cámara. */
    static final class Fogonazo extends Trazo {
        final int color;
        final float radio;

        Fogonazo(Vec3 c, int vida, float radio, int color) {
            super(c.x, c.y, c.z, vida);
            this.radio = radio;
            this.color = color;
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float f = t / vida, a = (1 - f) * p.visible(px, py, pz, radio);
            p.color(color, a * 0.8F, true);
            p.casilla(Pincel.BRILLO);
            p.cara(px, py, pz, radio * (0.7F + 0.5F * f), radio * (0.7F + 0.5F * f), 0);
            p.color(0xFFFFFF, a, true);
            p.casilla(Pincel.DESTELLO);
            p.cara(px, py, pz, radio * (1 - 0.6F * f), radio * (1 - 0.6F * f), 0.4F + f * 0.5F);
        }
    }

    /** Lo que acompaña a alguien. */
    abstract static class Pegado extends Trazo {
        Entity quien;

        Pegado(Entity quien, int vida) {
            super(quien.getX(), quien.getY(), quien.getZ(), vida);
            this.quien = quien;
            dueno = quien.getId();
        }

        @Override
        void tick(ClientLevel mundo) {
            if (quien.isRemoved()) vida = 0;
            x = quien.getX();
            y = quien.getY();
            z = quien.getZ();
        }
    }
}

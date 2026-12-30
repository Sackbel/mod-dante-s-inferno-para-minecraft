package com.nueveabismos.combate;

import com.nueveabismos.NueveAbismos;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Servidor a clientes: un efecto visual completo. Cada cliente lo dibuja por su cuenta, así que basta un mensaje por hechizo o golpe.
 * @param entidad quien lo lleva o lo ha creado, o -1
 * @param giro hacia dónde apunta, en grados
 * @param fuerza tamaño, alcance o cantidad, según la clase
 * @param ticks lo que dura, en los que duran; 0 lo hace cesar
 */
public record Efecto(Clase clase, int entidad, float x, float y, float z, float giro, float fuerza, int ticks) implements CustomPacketPayload {
    public enum Clase {
        // De un instante
        SANGRE, CHOQUE, ANIMAS, ESTALLIDO, LUZ, CURA, FUEGO, INCENDIO, ANIMA_ROTA, FLECHA_ROTA, EXPLOSION, EXPLOSION_MARCADA,
        /** Agua que salta; un golpe de tambor que se oye hasta ahí; y lo que hierve un Furioso ({@code fuerza}: cuánta ira; 0, se le pasa). */
        SALPICADURA, REDOBLE, IRA,
        CAMPANADA, TANIDO, PISOTON, TIERRA, RAICES, PLEGARIA, HALO_ROTO, LAMENTO, PIEDRA_ROTA, NOMBRE_ROTO, HIELO_ROTO,
        /** {@code ticks}: arco del golpe, en grados. */
        MAZAZO,
        // Acompañan a quien los lleva
        HALO(true), ANILLO(true), FURIA(true),
        /** Lo que escribe el Escribano y el nombre ya escrito sobre su aliado. {@code giro}: 1 si lleva doble firma, 2 si ya solo falta una. */
        ESCRITURA(true), NOMBRE(true),
        // Se quedan en su sitio
        FOSA(true), LLUVIA(true), RESCOLDO(true), BRASERO(true), SALIDA(true),
        /** Donde va a caer una piedra. */
        SOMBRA(true),
        /** A quien le ha tocado el turno. */
        LLAMADO(true),
        /** A un hermano se le va el nombre hacia quien se lo arranca ({@code fuerza}: su entidad), y después hacia la lápida donde está escrito. */
        ARRANCAR(true), SIN_NOMBRE(true),
        /** Unos ojos que no se apartan de un hermano ({@code fuerza}: su entidad; {@code giro}: 1 mientras no puede hacer daño a quien lo mira). */
        MIRADA(true),
        /** Quien carga con el peso de una balanza; la sentencia que le va a caer ({@code fuerza}: hasta dónde lo puede cubrir su hermano). */
        PESO(true), SENTENCIA(true),
        /** Un plato en el suelo, esperando a un hermano ({@code giro}: cuánto llevan los dos a la par, de 0 a 1). Se repite. */
        PLATO(true),
        /** Lo que une a dos Amantes ({@code fuerza}: la entidad del otro), y la rabia de quien se ha quedado solo. */
        LAZO(true), DUELO(true),
        /** El hilo que cose a dos hermanos ({@code fuerza}: la entidad del otro; {@code giro}: 1 si está tirante, 2 si aún lo están enhebrando, 3 si es de oro, 4 si es una cadena y 5 si está tensa). */
        HILO(true),
        /** Un anillo por el suelo, esperando a que lo aplasten. */
        SORTIJA(true),
        /** Cuánto le queda de paciencia ({@code giro}, de 0 a 1), y el ramo que lleva un hermano ({@code giro}: lo que falta; {@code fuerza}: cuántas veces ha cambiado de manos, de 0 a 1). Se repiten. */
        DESPECHO(true), RAMO(true),
        /** La cadena de un garfio ({@code fuerza}: la entidad del enganchado, o -1 si solo llega hasta ese punto y vuelve). */
        CADENA(true),
        /** Quien se hincha hasta reventar ({@code fuerza}: hasta dónde llegará), lo que deja al hacerlo y una arcada hacia donde mira. */
        HINCHADO(true), REVENTON, VOMITO,
        /** Algo huele a podrido: se le manda solo a quien lo huele. */
        HEDOR(true),
        /** Un charco que quema mientras dura. */
        CHARCO(true),
        /** Lo que vale un hermano ({@code giro}: 1 mientras lo tasan, 2 con el precio puesto; se repite), y un chorro de monedas hacia donde mira. */
        PRECIO(true), ESCUPIDO,
        /** El suelo se vence hacia un lado del mundo ({@code giro}: 1 hacia +x, -1 hacia -x). No se dibuja: se inclina la cámara. */
        LADEO(true),
        /** La pantalla se va a negro y vuelve en esos ticks: para llevarlos a otra parte sin que se note. */
        NEGRO(true),
        /** Una bandada de flechas que cruza el cielo y cae alrededor ({@code giro}: de qué lado viene, 1 desde +x; {@code fuerza}: hasta dónde se reparte; {@code ticks}: lo que tarda en llegar). */
        SAETAS(true),
        /** Un anillo de monedas que crece a ras de suelo ({@code fuerza}: lo que avanza por tick; {@code giro}: 1 si hiere). */
        OLA(true),
        /** Un foco que sigue a quien actúa ({@code entidad}: cuál, 1 o 2, que decide el color; {@code fuerza}: lo que abarca; {@code giro}: 1 si lo tiene dentro). Se repite, y va solo de un sitio a otro. */
        FOCO(true),
        /** Los nombres que suben por la pantalla ({@code giro}: por dónde van; {@code fuerza}: lo que avanzan por tick; {@code ticks}: lo que duran enteros). Se repite. */
        CREDITOS(true);

        private static final Clase[] TODAS = values();
        public final boolean dura;

        Clase() { this(false); }
        Clase(boolean dura) { this.dura = dura; }
    }

    public static final Type<Efecto> TIPO = new Type<>(NueveAbismos.id("efecto"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Efecto> CODEC = StreamCodec.of((b, e) -> {
        b.writeVarInt(e.clase.ordinal());
        ByteBufCodecs.INT.encode(b, e.entidad);
        b.writeFloat(e.x).writeFloat(e.y).writeFloat(e.z).writeFloat(e.giro).writeFloat(e.fuerza);
        b.writeVarInt(e.ticks);
    }, b -> new Efecto(Clase.TODAS[Math.floorMod(b.readVarInt(), Clase.TODAS.length)], ByteBufCodecs.INT.decode(b),
            b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readVarInt()));

    /** Lo asigna el cliente al arrancar. */
    public static Consumer<Efecto> alRecibir = e -> {};
    /** Lo usan las pruebas para ver lo que se envía. */
    public static Consumer<Efecto> alEnviar = e -> {};
    private static final double VISIBLE = 64;

    @Override public Type<Efecto> type() { return TIPO; }

    public static void en(ServerLevel mundo, Clase c, Vec3 p, float giro, float fuerza, int ticks) { enviar(mundo, new Efecto(c, -1, (float) p.x, (float) p.y, (float) p.z, giro, fuerza, ticks)); }

    public static void en(ServerLevel mundo, Clase c, Vec3 p, float fuerza) { en(mundo, c, p, 0, fuerza, 0); }

    /** En un sitio, pero de alguien: cesa con los demás suyos de la misma clase. */
    public static void de(ServerPlayer j, Clase c, Vec3 p, float giro, float fuerza, int ticks) { enviar(j.serverLevel(), new Efecto(c, j.getId(), (float) p.x, (float) p.y, (float) p.z, giro, fuerza, ticks)); }

    /** Sobre alguien, a la altura de sus pies. */
    public static void sobre(Entity e, Clase c, float giro, float fuerza, int ticks) {
        if (e.level() instanceof ServerLevel mundo) enviar(mundo, new Efecto(c, e.getId(), (float) e.getX(), (float) e.getY(), (float) e.getZ(), giro, fuerza, ticks));
    }

    public static void sobre(Entity e, Clase c, float fuerza) { sobre(e, c, 0, fuerza, 0); }

    /** De alguien hasta un punto. */
    public static void hasta(Entity e, Clase c, Vec3 p, float fuerza, int ticks) {
        if (e.level() instanceof ServerLevel mundo) enviar(mundo, new Efecto(c, e.getId(), (float) p.x, (float) p.y, (float) p.z, 0, fuerza, ticks));
    }

    static void cesar(ServerPlayer j, Clase c) { sobre(j, c, 0, 0, 0); }

    /** Sangre de quien recibe un golpe, en la dirección en la que se lo dan. */
    static void sangre(Entity herido, Entity autor, float fuerza) { sobre(herido, Clase.SANGRE, autor == null ? 0 : hacia(autor.position(), herido.position()), fuerza, 0); }

    public static float hacia(Vec3 a, Vec3 b) { return (float) Math.toDegrees(Math.atan2(b.z - a.z, b.x - a.x)) - 90; }

    private static void enviar(ServerLevel mundo, Efecto e) {
        alEnviar.accept(e);
        for (ServerPlayer j : mundo.players()) if (j.distanceToSqr(e.x, e.y, e.z) < VISIBLE * VISIBLE) Paquetes.enviar(j, e);
    }
}

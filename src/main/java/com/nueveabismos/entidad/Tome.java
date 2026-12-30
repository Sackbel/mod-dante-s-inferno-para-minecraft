package com.nueveabismos.entidad;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * ALTO: destripa. El jefe del séptimo círculo, ya sin el yelmo. Se bate con uno, se esconde detrás de once y, al final, pega sin cubrirse hasta que no puede
 * más; a quién reta, quién lo tapa y qué lo calma lo lleva {@code circulo/TomeSeptimo}.
 */
public class Tome extends Yelmo {
    /** Lo que hace en una escena: sentado en el borde, hablando con la espada baja, dando puñetazos a quien lo abraza, o ya no. */
    public enum Papel { SENTADO, HABLA, FORCEJEA, QUIETO, ANTE_ELLA; private static final Papel[] TODOS = values(); }

    private static final EntityDataAccessor<Byte> PAPEL = SynchedEntityData.defineId(Tome.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> SIN_YELMO = SynchedEntityData.defineId(Tome.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SIN_ESCUDO = SynchedEntityData.defineId(Tome.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SIN_ESPADA = SynchedEntityData.defineId(Tome.class, EntityDataSerializers.BOOLEAN);
    /** Nadie le abre la guardia a golpes: está en un duelo, o lo tapan otros. */
    private static final EntityDataAccessor<Boolean> GUARDADO = SynchedEntityData.defineId(Tome.class, EntityDataSerializers.BOOLEAN);
    /** Cuándo se le ve la cara al quitárselo; golpes que da antes de caer de rodillas, y lo que se queda así. */
    public static final int DESCUBRE = 26, GOLPES = 4, DE_RODILLAS = 150;
    /** Lo que le hacen los golpes de otros cuando ya no se cubre; y la parte de su vida que le cuestan los suyos, y que se los paren. */
    public static final float RESIGNADO = 0.2F, LE_CUESTA = 0.008F, PARADO = 0.02F;

    private int golpes, respondidos;
    private UUID respondio;
    private boolean azotado, cualquiera;

    public Tome(EntityType<? extends Tome> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Yelmo.crearAtributos().add(Attributes.MAX_HEALTH, 2300).add(Attributes.ATTACK_DAMAGE, 7.8).add(Attributes.MOVEMENT_SPEED, 0.26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(PAPEL, (byte) 0);
        datos.define(SIN_YELMO, false);
        datos.define(SIN_ESCUDO, false);
        datos.define(SIN_ESPADA, false);
        datos.define(GUARDADO, false);
    }

    @Override protected float aguanteMaximo() { return 230; }
    @Override public int almas() { return 190; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(3, 2, 3); }

    public boolean sinYelmo() { return entityData.get(SIN_YELMO); }
    public void sinYelmo(boolean si) { if (sinYelmo() != si) entityData.set(SIN_YELMO, si); }
    public boolean sinEscudo() { return entityData.get(SIN_ESCUDO); }
    public void sinEscudo(boolean si) { if (sinEscudo() != si) entityData.set(SIN_ESCUDO, si); }
    public boolean sinEspada() { return entityData.get(SIN_ESPADA); }
    public void sinEspada(boolean si) { if (sinEspada() != si) entityData.set(SIN_ESPADA, si); }
    public Papel papel() { return Papel.TODOS[Math.floorMod(entityData.get(PAPEL), Papel.TODOS.length)]; }
    public void papel(Papel p) {
        entityData.set(PAPEL, (byte) p.ordinal());
        posar(Accion.AGARRAR);
    }
    /** Ya no se cubre, ni quiere. */
    public boolean rendidoDelTodo() { return fase() > 2; }
    public boolean deRodillas() { return accion() == Accion.DISPUTAR; }

    // --- La guardia -------------------------------------------------------------------------------------

    public void guardar(boolean si) { if (entityData.get(GUARDADO) != si) entityData.set(GUARDADO, si); }
    /** Detrás de los suyos, cuando ya son pocos, cualquiera de los dos se la abre. */
    public void cualquiera(boolean si) { cualquiera = si; }

    @Override protected boolean seAbreCon(Player j) { return !entityData.get(GUARDADO) && !rendidoDelTodo() && (cualquiera || super.seAbreCon(j)); }

    @Override
    public boolean cubierto(Player j) {
        if (rendidoDelTodo() || abierto() || indefenso()) return false;
        return entityData.get(GUARDADO) || super.cubierto(j);
    }

    @Override public float factorDano(Movimiento golpe, Player j) { return rendidoDelTodo() || entityData.get(GUARDADO) ? 1 : super.factorDano(golpe, j); }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (rendidoDelTodo() && !indefenso() && fuente.getEntity() instanceof Player && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (deRodillas()) {
                azotado = true;
                return false;
            }
            dano *= RESIGNADO;
        }
        return super.hurt(fuente, dano);
    }

    /** De rodillas o sin escudo no hay guardia que romper: solo se cansa él. */
    @Override public void perderAguante(float cantidad, boolean fuerte) { if (!rendidoDelTodo() && !entityData.get(GUARDADO)) super.perderAguante(cantidad, fuerte); }

    /** Quien le para un golpe, en un duelo, se lo ha respondido; al final, además le duele. */
    @Override
    public void sufrirParry(Player j) {
        if (rendidoDelTodo()) costar(PARADO);
        responde(j);
        super.sufrirParry(j);
    }

    @Override
    protected boolean golpear(float alcance, float arco, float multiplicador) {
        // esquivarlo de cerca vale lo mismo que pararlo
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(alcance + 1), j -> j.isAlive() && !j.isSpectator() && Combate.alAlcance(this, j, alcance, 360)))
            if (j instanceof ServerPlayer p && Combate.esquivando(p)) responde(j);
        return super.golpear(alcance, arco, multiplicador);
    }

    private void responde(Player j) {
        if (!j.getUUID().equals(respondio)) respondidos = 0;
        respondio = j.getUUID();
        respondidos++;
    }

    /** Los golpes que ese hermano le ha parado o esquivado desde la última vez que se preguntó. */
    public int gastarRespuestas(Player j) {
        int n = j.getUUID().equals(respondio) ? respondidos : 0;
        respondidos = 0;
        return n;
    }

    // --- Lo que le cuesta pegar ---------------------------------------------------------------------------

    public void costar(float parte) {
        if (!isAlive()) return;
        setHealth(getHealth() - getMaxHealth() * parte);
        Efecto.sobre(this, Efecto.Clase.SANGRE, getYRot(), 0.8F, 0);
        playSound(SoundEvents.PLAYER_HURT, 1.4F, 0.6F);
    }

    /** Si le han pegado estando de rodillas. */
    public boolean gastarAzote() {
        boolean si = azotado;
        azotado = false;
        return si;
    }

    @Override
    public void iniciar(Accion a) {
        boolean acaba = a == Accion.NINGUNA && estaAtacando() && accion() != Accion.CARGA;
        super.iniciar(a);
        if (level().isClientSide || !rendidoDelTodo() || !acaba) return;
        costar(LE_CUESTA);
        esperaAtaque = Math.round(esperaAtaque * 0.4F);
        if (++golpes < GOLPES) return;
        golpes = 0;
        azotado = false;
        super.iniciar(Accion.DISPUTAR);
        playSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 2, 0.5F);
    }

    /** Se levanta de golpe y con prisa. */
    public void enfurecer() {
        if (!deRodillas()) return;
        iniciar(Accion.NINGUNA);
        esperaAtaque = 4;
        golpes = 0;
        Efecto.sobre(this, Efecto.Clase.PISOTON, 1.2F);
        playSound(SoundEvents.PLAYER_HURT_ON_FIRE, 1.6F, 0.5F);
    }

    @Override public boolean libre() { return super.libre() && accion() != Accion.CONJURAR && !deRodillas(); }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a == Accion.DISPUTAR && t >= DE_RODILLAS && !isNoAi()) iniciar(Accion.NINGUNA);
    }

    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.PLAYER_HURT; }
    @Override public float getVoicePitch() { return 0.65F; }
}

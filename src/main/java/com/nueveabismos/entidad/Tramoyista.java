package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Élite: desde lejos tira de su cabo y cambia la escena. Se va la luz, cada hermano aparece donde estaba el otro y les caen encima los contrapesos.
 * Si lo interrumpen mientras tira, el saco le cae a él. De cerca barre con el bichero y descarga el contrapeso.
 */
public class Tramoyista extends EnemigoAbismo {
    public static final int TIRA = 64;
    /** Lo que se le perdona mientras tira. */
    public static final float ROCE = 8;
    private static final int BARRE = 20, DESCARGA = 30, OSCURO = 7, ESPERA = 230, CAE = 34;
    private static final float RADIO = 2.1F, DANO_SACO = 5, SACO_A_LOS_SUYOS = 14, SE_LE_CAE = 0.55F;
    private static final double[] RONDA = {5, 7}, RONDA_LARGA = {6.5, 8.5};

    private float herido;
    private int proximo = 90;

    public Tramoyista(EntityType<? extends Tramoyista> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 92)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
                .add(Attributes.FOLLOW_RANGE, 30);
    }

    @Override protected float aguanteMaximo() { return 50; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? BARRE : DESCARGA; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 38 : 52; }
    @Override public int ticksMuerte() { return 36; }
    @Override public int almas() { return 12; }
    @Override public float danoRemate() { return getMaxHealth() * 0.7F; }
    @Override protected double seDetieneA() { return 2.4; }
    @Override protected double[] corro(boolean delante) { return delante ? RONDA : RONDA_LARGA; }
    @Override protected boolean dejaCuerpo() { return false; }

    public boolean tirando() { return accion() == Accion.CONJURAR; }

    @Override
    public Accion elegirAtaque(double distancia) { return distancia > 3.4 ? null : random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE; }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(a == Accion.ATAQUE ? SoundEvents.ARMOR_EQUIP_LEATHER.value() : SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
        if (a == Accion.ATAQUE && t == BARRE - 3) avanzar(0.35);
        if (t != ticksAviso(a)) return;
        if (a == Accion.ATAQUE) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
            golpear(3.6F, 140, 1);
            return;
        }
        golpear(3.6F, 360, 1.5F);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.5F, 0.8F);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, position(), 1.2F);
    }

    // --- El cambio de escena ----------------------------------------------------------------------

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        if (a == Accion.CONJURAR) herido = 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || surgiendo()) return;
        if (proximo > 0) proximo--;
        else if (accion() == Accion.NINGUNA && getTarget() != null && onGround() && distanceTo(getTarget()) < 18 && otroTirando()) {
            proximo = 30;
        } else if (accion() == Accion.NINGUNA && getTarget() != null && onGround() && distanceTo(getTarget()) < 18) {
            proximo = Math.round(ESPERA * dificultad().espera) + TIRA;
            iniciar(Accion.CONJURAR);
        }
    }

    /** De uno en uno: dos cambios seguidos no se entenderían. */
    private boolean otroTirando() { return level().getEntitiesOfClass(Tramoyista.class, getBoundingBox().inflate(30), t -> t != this && t.tirando()).size() > 0; }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR || !(level() instanceof ServerLevel n)) return;
        if (getTarget() != null) mirar(getTarget(), 12);
        if (t % 9 == 2) playSound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F + 0.6F * t / TIRA);
        if (t % 20 == 1) avisar("");
        if (t % 16 == 8) Efecto.sobre(this, Efecto.Clase.REDOBLE, 6);
        List<ServerPlayer> dos = presentes(n);
        if (t == TIRA - OSCURO) for (ServerPlayer j : dos) if (dos.size() > 1) Efecto.de(j, Efecto.Clase.NEGRO, j.position(), 0, 0, OSCURO * 2 + 4);
        if (t < TIRA) return;
        mudar(n, dos);
        iniciar(Accion.NINGUNA);
        esperaAtaque = Math.max(esperaAtaque, 40);
    }

    /** Los que están en la misma sala que él: a quien no ve no lo mueve. */
    private List<ServerPlayer> presentes(ServerLevel n) {
        List<ServerPlayer> l = new ArrayList<>();
        for (ServerPlayer j : n.players()) if (!j.isSpectator() && j.isAlive() && !Caidos.caido(j) && j.distanceToSqr(this) < 30 * 30 && hasLineOfSight(j)) l.add(j);
        return l;
    }

    private void mudar(ServerLevel n, List<ServerPlayer> dos) {
        playSound(SoundEvents.WOOL_PLACE, 2, 0.5F);
        playSound(SoundEvents.PISTON_CONTRACT, 1.6F, 0.6F);
        if (sePuedenCambiar(dos)) {
            ServerPlayer a = dos.get(0), b = dos.get(1);
            Vec3 pa = a.position(), pb = b.position();
            for (ServerPlayer j : dos) {
                Combate.detener(j);
                Combate.proteger(j, 14);
                j.setDeltaMovement(Vec3.ZERO);
            }
            a.connection.teleport(pb.x, pb.y, pb.z, a.getYRot(), a.getXRot());
            b.connection.teleport(pa.x, pa.y, pa.z, b.getYRot(), b.getXRot());
            avisar("cambio");
        }
        for (ServerPlayer j : dos) soltarSaco(n, j.position());
    }

    /** Los dos en el suelo, a la misma altura y sin nada a medias que se rompa por el camino. */
    private boolean sePuedenCambiar(List<ServerPlayer> dos) {
        if (dos.size() != 2) return false;
        ServerPlayer a = dos.get(0), b = dos.get(1);
        double d = a.distanceTo(b);
        if (d < 2.5 || Math.abs(a.getY() - b.getY()) > 2.5) return false;
        for (ServerPlayer j : dos) if (!j.onGround() || j.isPassenger() || Rastrero.sujeto(j)) return false;
        return level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(30), e -> e.accion() == Accion.REMATADO || e.accion() == Accion.AGARRAR).isEmpty();
    }

    private void soltarSaco(ServerLevel n, Vec3 p) {
        var s = n.clip(new ClipContext(p.add(0, 0.6, 0), p.add(0, -3, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (s.getType() == HitResult.Type.MISS) return;
        Vec3 suelo = s.getLocation();
        // bajo un techo cae desde el techo
        var techo = n.clip(new ClipContext(suelo.add(0, 1.9, 0), suelo.add(0, 15, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        double alto = techo.getType() == HitResult.Type.MISS ? 14 : Math.max(2.5, techo.getLocation().y - suelo.y - 0.6);
        Efecto.en(n, Efecto.Clase.SOMBRA, suelo, 0, RADIO, CAE);
        Piedra.soltar(n, suelo, alto, CAE, q -> aplastar(n, q));
    }

    private void aplastar(ServerLevel n, Vec3 p) {
        Efecto.en(n, Efecto.Clase.PISOTON, p, 1);
        n.playSound(null, p.x, p.y, p.z, SoundEvents.WOOL_FALL, getSoundSource(), 2, 0.5F);
        n.playSound(null, p.x, p.y, p.z, SoundEvents.GENERIC_EXPLODE.value(), getSoundSource(), 0.5F, 0.9F);
        for (ServerPlayer j : n.players()) if (!j.isSpectator() && cerca(j.position(), p) && !Caidos.caido(j) && !Combate.esquivando(j)) j.hurt(j.damageSources().generic(), DANO_SACO * dificultad().dano);
        Player autor = n.getNearestPlayer(p.x, p.y, p.z, 40, false);
        for (EnemigoAbismo e : n.getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(30), e -> e != this && e.isAlive() && cerca(e.position(), p))) {
            e.invulnerableTime = 0;
            if (autor == null || !e.hurt(e.damageSources().playerAttack(autor), SACO_A_LOS_SUYOS) || !e.isAlive()) continue;
            e.derribar();
        }
    }

    private static boolean cerca(Vec3 a, Vec3 p) { return a.subtract(p).horizontalDistance() < RADIO && Math.abs(a.y - p.y) < 2.5; }

    private void avisar(String que) {
        if (level() instanceof ServerLevel n) for (ServerPlayer j : n.players()) if (!j.isSpectator() && j.distanceToSqr(this) < 30 * 30)
            j.displayClientMessage(Component.translatable("pista.nueveabismos.regla.tramoya" + (que.isEmpty() ? "" : "." + que)), true);
    }

    // --- Interrumpirlo ------------------------------------------------------------------------------

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean tiraba = tirando();
        if (!super.hurt(fuente, dano)) return false;
        if (!level().isClientSide && isAlive() && tiraba && tirando() && fuente.getEntity() instanceof Player && (herido += dano) >= ROCE) soltarse();
        return true;
    }

    @Override
    public void perderAguante(float cantidad, boolean fuerte) {
        if (fuerte && tirando()) soltarse();
        else super.perderAguante(cantidad, fuerte);
    }

    /** Se le escapa el cabo, y el contrapeso le cae a él. */
    private void soltarse() {
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.9F);
        playSound(SoundEvents.PILLAGER_HURT, 1.4F, 0.6F);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, position(), 1);
        iniciar(Accion.NINGUNA);
        super.perderAguante(aguanteMaximo() * SE_LE_CAE, true);
        if (accion() != Accion.ATURDIDO) iniciar(Accion.DERRIBADO);
        avisar("bien");
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.LEASH_KNOT_PLACE; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.PILLAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PILLAGER_DEATH; }
    @Override public float getVoicePitch() { return 0.6F; }
}

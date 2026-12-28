package com.nueveabismos.juego;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.storage.LevelStorageSource;

/** Partidas del mod en la carpeta de mundos. Los demás mundos no se muestran ni se tocan. */
public final class Guardadas {
    private static final String PREFIJO = "nueveabismos_";

    public record Partida(String carpeta, int numero, long fecha, Progreso progreso) {}

    private Guardadas() {}

    public static boolean es(String carpeta) { return carpeta.matches(PREFIJO + "[1-9]\\d{0,8}"); }

    /** De la más reciente a la más antigua. */
    public static List<Partida> listar(Path base) {
        List<Partida> r = new ArrayList<>();
        if (!Files.isDirectory(base)) return r;
        try (Stream<Path> carpetas = Files.list(base)) {
            for (Path p : (Iterable<Path>) carpetas::iterator) {
                String n = p.getFileName().toString();
                Path datos = p.resolve("level.dat");
                if (!es(n) || !Files.isRegularFile(datos)) continue;
                r.add(new Partida(n, Integer.parseInt(n.substring(PREFIJO.length())), Files.getLastModifiedTime(datos).toMillis(), progreso(p)));
            }
        } catch (IOException ex) {
            LogUtils.getLogger().warn("No se pudieron leer las partidas", ex);
        }
        r.sort(Comparator.comparingLong(Partida::fecha).reversed());
        return r;
    }

    /** Si el archivo falta o está dañado, la partida se muestra igualmente, como recién empezada. */
    private static Progreso progreso(Path carpeta) {
        Path p = carpeta.resolve("data").resolve(Progreso.ARCHIVO + ".dat");
        try {
            if (Files.isRegularFile(p)) return Progreso.leer(NbtIo.readCompressed(p, NbtAccounter.unlimitedHeap()).getCompound("data"));
        } catch (IOException | RuntimeException ex) {
            LogUtils.getLogger().warn("No se pudo leer el progreso de {}", carpeta, ex);
        }
        return Progreso.leer(new CompoundTag());
    }

    public static String libre(Path base) {
        int n = 1;
        while (Files.exists(base.resolve(PREFIJO + n))) n++;
        return PREFIJO + n;
    }

    public static int numero(String carpeta) { return Integer.parseInt(carpeta.substring(PREFIJO.length())); }

    /** Borra una partida del mod para siempre. Falla si no es del mod o si está abierta. */
    public static void borrar(LevelStorageSource mundos, String carpeta) throws IOException {
        if (!es(carpeta)) throw new IOException("No es una partida de Nueve Abismos: " + carpeta);
        try (var acceso = mundos.createAccess(carpeta)) {
            acceso.deleteLevel();
        } catch (OverlappingFileLockException ex) {
            throw new IOException("Partida abierta: " + carpeta, ex);
        }
    }
}

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class MainTest {
    @TempDir Path carpeta;

    @Test
    void ejecutaSinArgumentosYGuardaLosResultados() throws Exception {
        Path clases = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Process proceso = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", clases.toString(), "Main")
                .directory(carpeta.toFile()).redirectErrorStream(true)
                .redirectOutput(carpeta.resolve("consola.txt").toFile()).start();
        try {
            assertTrue(proceso.waitFor(20, TimeUnit.SECONDS));
            assertEquals(0, proceso.exitValue());
            String resultado = Files.readString(carpeta.resolve("resultado.txt"));
            assertAll(
                () -> assertTrue(resultado.contains("yk: 644.429383764")),
                () -> assertTrue(resultado.contains("yk: 60.858005280")),
                () -> assertTrue(resultado.contains("Test 3 adaptado:")),
                () -> assertTrue(resultado.contains("Test 4 adaptado:")),
                () -> assertTrue(resultado.contains("valor de EJEMPLO")),
                () -> assertTrue(Files.readString(carpeta.resolve("consola.txt")).contains(resultado)));
        } finally {
            if (proceso.isAlive()) proceso.destroyForcibly();
        }
    }
}

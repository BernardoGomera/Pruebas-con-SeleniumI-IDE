package com.tiendabego.automatizacion.base;

import com.tiendabego.automatizacion.utilidades.ReporteHTMLListener;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Properties;

@Listeners(ReporteHTMLListener.class)
public class ClaseBase {
    protected WebDriver driver;
    protected Properties propiedades;
    private Process servidorProceso;
    private final Path directorioEvidencias = Path.of("target", "capturas");
    private final Path directorioReportes = Path.of("target", "reportes");

    @BeforeSuite
    public void iniciarServidorHTTP() throws IOException, InterruptedException {
        prepararDirectorios();
        String sistema = System.getProperty("os.name", "").toLowerCase();
        String interprete = sistema.contains("win") ? "python" : "python3";
        Path proyecto = Path.of("").toAbsolutePath();
        Path script = proyecto.resolve(Path.of("scripts", "levantar_servidor.py"));
        ProcessBuilder processBuilder = new ProcessBuilder(interprete, script.toString());
        processBuilder.directory(proyecto.toFile());
        processBuilder.redirectErrorStream(true);
        servidorProceso = processBuilder.start();
        Thread.sleep(4000);
        if (!servidorProceso.isAlive()) {
            try (InputStream salida = servidorProceso.getInputStream()) {
                String mensaje = new String(salida.readAllBytes(), StandardCharsets.UTF_8);
                throw new IOException("No se pudo iniciar el servidor HTTP: " + mensaje);
            }
        }
    }

    @AfterSuite
    public void detenerServidorHTTP() {
        if (servidorProceso != null) {
            servidorProceso.destroy();
        }
    }

    public void cargarPropiedades() throws IOException {
        propiedades = new Properties();
        propiedades.load(new FileInputStream("src/test/resources/config.properties"));
    }

    public void iniciarNavegador(String url) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions opciones = new ChromeOptions();
        String chromeBin = System.getenv("CHROME_BIN");
        String[] candidatos = new String[] {
            chromeBin,
            "/usr/bin/google-chrome",
            "/usr/bin/google-chrome-stable",
            "/usr/bin/chromium-browser"
        };
        for (String candidato : candidatos) {
            if (candidato != null && !candidato.isEmpty() && Files.exists(Path.of(candidato))) {
                opciones.setBinary(candidato);
                break;
            }
        }
        opciones.addArguments(
            "--headless=new",
            "--no-sandbox",
            "--disable-dev-shm-usage",
            "--disable-gpu",
            "--window-size=1280,720",
            "--remote-allow-origins=*"
        );
        driver = new ChromeDriver(opciones);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
        driver.get(url);
    }

    public void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }

    @AfterMethod(alwaysRun = true)
    public void registrarEvidencia(ITestResult resultado) {
        if (driver != null) {
            try {
                Path captura = capturarPantalla(resultado.getMethod().getMethodName(), resultado.getStatus());
                if (captura != null) {
                    resultado.setAttribute("captura", captura.toString());
                }
            } catch (IOException e) {
                resultado.setAttribute("captura_error", e.getMessage());
            } finally {
                cerrarNavegador();
            }
        }
    }

    private Path capturarPantalla(String nombreMetodo, int estadoPrueba) throws IOException {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        Files.createDirectories(directorioEvidencias);
        String estado;
        if (estadoPrueba == ITestResult.SUCCESS) {
            estado = "OK";
        } else if (estadoPrueba == ITestResult.FAILURE) {
            estado = "FAIL";
        } else if (estadoPrueba == ITestResult.SKIP) {
            estado = "SKIP";
        } else {
            estado = "UNKNOWN";
        }
        String limpio = nombreMetodo.replaceAll("[^a-zA-Z0-9_-]", "_");
        String nombreArchivo = limpio + "_" + estado + "_" + System.currentTimeMillis() + ".png";
        Path destino = directorioEvidencias.resolve(nombreArchivo);
        File origen = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Files.copy(origen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }

    private void prepararDirectorios() throws IOException {
        Files.createDirectories(directorioEvidencias);
        Files.createDirectories(directorioReportes);
    }
}

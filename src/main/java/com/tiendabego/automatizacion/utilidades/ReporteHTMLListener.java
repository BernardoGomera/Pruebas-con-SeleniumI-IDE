package com.tiendabego.automatizacion.utilidades;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

public class ReporteHTMLListener implements ITestListener, ISuiteListener {

    private static final DateTimeFormatter FECHA_FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        .withLocale(new Locale.Builder().setLanguage("es").setRegion("ES").build())
        .withZone(ZoneId.systemDefault());

    private final Path rutaReporte = Path.of("target", "reportes", "ReporteEjecucion.html");
    private final List<RegistroPrueba> registros = new CopyOnWriteArrayList<>();
    private Instant suiteInicio;

    @Override
    public void onStart(ISuite suite) {
        suiteInicio = Instant.now();
        registros.clear();
    }

    @Override
    public void onFinish(ISuite suite) {
        try {
            generarReporte(suite.getName());
        } catch (IOException e) {
            System.err.println("No fue posible generar el reporte HTML: " + e.getMessage());
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        registros.add(crearRegistro(result, EstadoPrueba.EXITO));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        registros.add(crearRegistro(result, EstadoPrueba.FALLA));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        registros.add(crearRegistro(result, EstadoPrueba.OMITIDA));
    }

    @Override
    public void onTestStart(ITestResult result) {
        // No action required
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // No action required
    }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
        registros.add(crearRegistro(result, EstadoPrueba.FALLA));
    }

    @Override
    public void onStart(ITestContext context) {
        // No action required
    }

    @Override
    public void onFinish(ITestContext context) {
        // No action required
    }

    private RegistroPrueba crearRegistro(ITestResult resultado, EstadoPrueba estado) {
        RegistroPrueba registro = new RegistroPrueba();
        registro.metodo = resultado.getMethod().getMethodName();
        registro.clase = resultado.getTestClass().getName();
        registro.estado = estado;
        registro.duracionMs = resultado.getEndMillis() - resultado.getStartMillis();
        registro.mensajeError = resultado.getThrowable() != null ? resultado.getThrowable().getMessage() : "";
        Object captura = resultado.getAttribute("captura");
        if (captura != null) {
            registro.rutaCaptura = captura.toString();
        }
        Object errorCaptura = resultado.getAttribute("captura_error");
        if (errorCaptura != null) {
            registro.errorCaptura = errorCaptura.toString();
        }
        return registro;
    }

    private void generarReporte(String nombreSuite) throws IOException {
        Files.createDirectories(rutaReporte.getParent());
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"UTF-8\">");
        html.append("<title>Reporte de ejecución - ").append(escaparHtml(nombreSuite)).append("</title>");
        html.append("<style>");
        html.append("body{font-family:Arial,Helvetica,sans-serif;margin:32px;color:#102027;background:#f7f9fb;}");
        html.append("h1{color:#004d40;}");
        html.append("table{border-collapse:collapse;width:100%;margin-top:24px;background:#fff;box-shadow:0 10px 30px rgba(0,0,0,0.08);}");
        html.append("th,td{padding:12px 14px;border-bottom:1px solid #e0e0e0;text-align:left;font-size:0.94rem;}");
        html.append("th{background:#004d40;color:#fff;text-transform:uppercase;font-size:0.85rem;letter-spacing:0.03em;}");
        html.append("tr:last-child td{border-bottom:none;}");
        html.append(".estado-EXITO{color:#0b6630;font-weight:bold;}");
        html.append(".estado-FALLA{color:#c62828;font-weight:bold;}");
        html.append(".estado-OMITIDA{color:#ad6800;font-weight:bold;}");
        html.append(".duracion{white-space:nowrap;}");
        html.append(".resumen{margin-top:12px;font-size:0.95rem;}");
        html.append(".mensaje-error{color:#c62828;white-space:pre-wrap;}");
        html.append("a{color:#1976d2;text-decoration:none;}a:hover{text-decoration:underline;}");
        html.append("</style></head><body>");
        html.append("<h1>Reporte de ejecución: ").append(escaparHtml(nombreSuite)).append("</h1>");
        html.append("<p class=\"resumen\">Generado: ")
            .append(FECHA_FORMATO.format(Instant.now()))
            .append("<br>Duración total: ")
            .append(formatearDuracionTotal())
            .append("</p>");

        html.append("<table><thead><tr>");
        html.append("<th>Caso de prueba</th><th>Clase</th><th>Estado</th><th>Duración (ms)</th><th>Mensaje</th><th>Evidencia</th>");
        html.append("</tr></thead><tbody>");

        if (registros.isEmpty()) {
            html.append("<tr><td colspan='6'>No se registraron resultados.</td></tr>");
        } else {
            for (RegistroPrueba registro : registros) {
                html.append("<tr>");
                html.append("<td>").append(escaparHtml(registro.metodo)).append("</td>");
                html.append("<td>").append(escaparHtml(registro.clase)).append("</td>");
                html.append("<td class='estado-").append(registro.estado.name()).append("'>")
                    .append(registro.estado.descripcion)
                    .append("</td>");
                html.append("<td class='duracion'>").append(String.valueOf(registro.duracionMs)).append("</td>");
                if (registro.mensajeError != null && !registro.mensajeError.isBlank()) {
                    html.append("<td class='mensaje-error'>").append(escaparHtml(registro.mensajeError)).append("</td>");
                } else {
                    html.append("<td>—</td>");
                }
                html.append("<td>");
                if (registro.rutaCaptura != null) {
                    html.append("<a href='")
                        .append(escaparHtml(obtenerRutaRelativa(registro.rutaCaptura)))
                        .append("' target='_blank'>Ver captura</a>");
                } else if (registro.errorCaptura != null) {
                    html.append(escaparHtml(registro.errorCaptura));
                } else {
                    html.append("—");
                }
                html.append("</td></tr>");
            }
        }

        html.append("</tbody></table></body></html>");
        Files.writeString(rutaReporte, html.toString(), StandardCharsets.UTF_8);
    }

    private String formatearDuracionTotal() {
        if (suiteInicio == null || registros.isEmpty()) {
            return "0 ms";
        }
        long total = registros.stream()
            .mapToLong(registro -> Math.max(registro.duracionMs, 0L))
            .sum();
        Duration duracion = Duration.ofMillis(total);
        long minutos = duracion.toMinutes();
        long segundos = duracion.minusMinutes(minutos).getSeconds();
        long milisegundos = duracion.minusMinutes(minutos).minusSeconds(segundos).toMillis();
        StringBuilder sb = new StringBuilder();
        if (minutos > 0) {
            sb.append(minutos).append(" min ");
        }
        if (segundos > 0) {
            sb.append(segundos).append(" s ");
        }
        sb.append(milisegundos).append(" ms");
        return sb.toString();
    }

    private String obtenerRutaRelativa(String rutaCaptura) {
        try {
            Path captura = Path.of(rutaCaptura);
            return rutaReporte.getParent().relativize(captura).toString().replace("\\", "/");
        } catch (Exception e) {
            return rutaCaptura;
        }
    }

    private String escaparHtml(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    private enum EstadoPrueba {
        EXITO("Éxito"),
        FALLA("Fallo"),
        OMITIDA("Omitida");

        private final String descripcion;

        EstadoPrueba(String descripcion) {
            this.descripcion = descripcion;
        }
    }

    private static class RegistroPrueba {
        private String metodo;
        private String clase;
        private EstadoPrueba estado;
        private long duracionMs;
        private String mensajeError;
        private String rutaCaptura;
        private String errorCaptura;
    }
}

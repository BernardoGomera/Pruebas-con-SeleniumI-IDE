package com.tiendabego.automatizacion.paginas;

import com.tiendabego.automatizacion.utilidades.Esperas;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class PaginaInicioSesion {
    private WebDriver driver;
    private Esperas esperas;

    private By campoUsuario = By.id("usuarioInput");
    private By campoClave = By.id("claveInput");
    private By botonEntrar = By.id("btnEntrar");
    private By mensajeLogin = By.id("mensajeLogin");
    private By seccionProductos = By.id("catalogoBego");
    private By botonMostrarRegistro = By.id("btnMostrarRegistro");
    private By panelRegistro = By.id("registroUsuarioPanel");
    private By campoRegistroUsuario = By.id("registroUsuarioInput");
    private By campoRegistroClave = By.id("registroClaveInput");
    private By campoRegistroConfirmacion = By.id("registroConfirmacionInput");
    private By botonRegistrar = By.id("btnRegistrarUsuario");
    private By mensajeRegistro = By.id("mensajeRegistro");

    public PaginaInicioSesion(WebDriver driver) {
        this.driver = driver;
        this.esperas = new Esperas(driver, 10);
    }

    public void iniciarSesion(String usuario, String contrasena) {
        esperas.esperarVisibilidad(campoUsuario);
        WebElement campoUsr = driver.findElement(campoUsuario);
        campoUsr.clear();
        campoUsr.sendKeys(usuario != null ? usuario : "");
        esperas.esperarVisibilidad(campoClave);
        WebElement campoPass = driver.findElement(campoClave);
        campoPass.clear();
        campoPass.sendKeys(contrasena != null ? contrasena : "");
        esperas.esperarClickHabilitado(botonEntrar);
        driver.findElement(botonEntrar).click();
    }

    public void mostrarFormularioRegistro() {
        esperas.esperarClickHabilitado(botonMostrarRegistro);
        driver.findElement(botonMostrarRegistro).click();
        esperas.esperarVisibilidad(panelRegistro);
    }

    public void registrarNuevoUsuario(String usuario, String clave, String confirmacion) {
        mostrarFormularioRegistro();
        escribir(campoRegistroUsuario, usuario);
        escribir(campoRegistroClave, clave);
        escribir(campoRegistroConfirmacion, confirmacion);
        esperas.esperarClickHabilitado(botonRegistrar);
        driver.findElement(botonRegistrar).click();
    }

    public String obtenerMensajeLogin() {
        return driver.findElement(mensajeLogin).getText().trim();
    }

    public String obtenerMensajeRegistro() {
        esperas.esperarVisibilidad(mensajeRegistro);
        return driver.findElement(mensajeRegistro).getText().trim();
    }

    public boolean mensajeLoginVisible() {
        WebElement mensaje = driver.findElement(mensajeLogin);
        return mensaje.isDisplayed();
    }

    public void esperarMensajeLoginVisible() {
        esperas.esperarVisibilidad(mensajeLogin);
    }

    public boolean seccionProductosVisible() {
        return driver.findElement(seccionProductos).isDisplayed();
    }

    private void escribir(By localizador, String valor) {
        WebElement elemento = driver.findElement(localizador);
        elemento.clear();
        if (valor != null) {
            elemento.sendKeys(valor);
        }
    }
}

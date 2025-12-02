package com.tiendabego.automatizacion.test;

import com.tiendabego.automatizacion.base.ClaseBase;
import com.tiendabego.automatizacion.paginas.PaginaInicioSesion;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

public class InicioSesionTest extends ClaseBase {

    private PaginaInicioSesion paginaInicioSesion;
    @BeforeMethod
    public void configurar() throws IOException {
        cargarPropiedades();
        iniciarNavegador(propiedades.getProperty("url"));
        paginaInicioSesion = new PaginaInicioSesion(driver);
    }

    @Test(description = "Camino feliz: el usuario válido accede y visualiza la gestión de productos")
    public void debeAutenticarUsuarioValido() {
        paginaInicioSesion.iniciarSesion(propiedades.getProperty("usuario"), propiedades.getProperty("contrasena"));
        Assert.assertTrue(paginaInicioSesion.seccionProductosVisible(), "La sección de productos no se mostró tras un inicio de sesión correcto.");
    }

    @Test(description = "Prueba negativa: credenciales incorrectas deben mostrar mensaje de error")
    public void debeMostrarErrorCuandoCredencialesInvalidas() {
        paginaInicioSesion.iniciarSesion("correo@invalido.com", "claveErronea");
        paginaInicioSesion.esperarMensajeLoginVisible();
        Assert.assertTrue(paginaInicioSesion.mensajeLoginVisible(), "No se mostró el mensaje de error en el login.");
        Assert.assertEquals(paginaInicioSesion.obtenerMensajeLogin(), "Credenciales inválidas, por favor intente nuevamente.");
    }

    @Test(description = "Prueba de límites: campos obligatorios sin completar deben bloquear el acceso")
    public void debeValidarCamposObligatoriosEnLogin() {
        paginaInicioSesion.iniciarSesion("", "");
        paginaInicioSesion.esperarMensajeLoginVisible();
        Assert.assertEquals(paginaInicioSesion.obtenerMensajeLogin(), "Usuario y clave son obligatorios.");
    }
}

package com.tiendabego.automatizacion.test;

import com.tiendabego.automatizacion.base.ClaseBase;
import com.tiendabego.automatizacion.paginas.PaginaInicioSesion;
import com.tiendabego.automatizacion.paginas.PaginaProductos;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.List;

public class GestionProductosTest extends ClaseBase {

    private PaginaInicioSesion paginaInicioSesion;
    private PaginaProductos paginaProductos;

    @BeforeMethod
    public void prepararEscenario() throws IOException {
        cargarPropiedades();
        iniciarNavegador(propiedades.getProperty("url"));
        paginaInicioSesion = new PaginaInicioSesion(driver);
        paginaProductos = new PaginaProductos(driver);
        paginaInicioSesion.iniciarSesion(propiedades.getProperty("usuario"), propiedades.getProperty("contrasena"));
        Assert.assertTrue(paginaInicioSesion.seccionProductosVisible(), "No se visualiza la sección de gestión tras iniciar sesión.");
    }

    // -------- Historia 2: Registrar productos --------

    @Test(description = "Camino feliz: registrar un producto válido")
    public void debeRegistrarProductoConDatosValidos() {
        paginaProductos.crearProducto("Kit Creativo", "120.50", "5");
        Assert.assertEquals(paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente."), "Producto registrado exitosamente.");
        Assert.assertTrue(paginaProductos.existeProductoEnTabla("Kit Creativo"), "El producto no quedó listado tras el registro.");
        Assert.assertEquals(paginaProductos.contarProductosVisibles(), 1, "La tabla debería contener exactamente un producto.");
    }

    @Test(description = "Prueba negativa: evitar registro con campos incompletos")
    public void noDebeRegistrarProductoConCamposIncompletos() {
        paginaProductos.crearProducto("", "150", "3");
        Assert.assertEquals(paginaProductos.obtenerMensajeCrud("Todos los campos del formulario son obligatorios."), "Todos los campos del formulario son obligatorios.");
        Assert.assertTrue(paginaProductos.filaVaciaVisible(), "La tabla no debe crear filas cuando el alta falla.");
    }

    @Test(description = "Prueba de límites: permitir cantidad máxima establecida al registrar")
    public void debePermitirCantidadMaximaAlRegistrar() {
        paginaProductos.crearProducto("Combo Escolar", "89.99", "50");
        Assert.assertEquals(paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente."), "Producto registrado exitosamente.");
        Assert.assertEquals(paginaProductos.obtenerCantidadDeProducto("Combo Escolar"), "50");
    }

    // -------- Historia 3: Consultar productos --------

    @Test(description = "Camino feliz: filtrar productos por nombre parcial")
    public void debeFiltrarProductoPorNombre() {
        paginaProductos.crearProducto("Kit Creativo", "120", "4");
        paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente.");
        paginaProductos.crearProducto("Combo Escolar", "90", "7");
        paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente.");

        paginaProductos.buscarProducto("Kit");
        Assert.assertEquals(paginaProductos.obtenerMensajeBusqueda(), "Se encontraron 1 producto(s) que coinciden con la búsqueda.");
        List<String> nombres = paginaProductos.obtenerNombresProductosVisibles();
        Assert.assertEquals(nombres.size(), 1);
        Assert.assertEquals(nombres.get(0), "Kit Creativo");
    }

    @Test(description = "Prueba negativa: informar cuando no hay coincidencias")
    public void debeNotificarBusquedaSinResultados() {
        paginaProductos.crearProducto("Kit Creativo", "120", "4");
        paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente.");

        paginaProductos.buscarProducto("Gadget");
        Assert.assertEquals(paginaProductos.obtenerMensajeBusqueda(), "No se encontraron productos con los criterios indicados.");
    }

    @Test(description = "Prueba de límites: validar longitud mínima en el filtro")
    public void debeValidarLongitudMinimaEnBusqueda() {
        paginaProductos.crearProducto("Set Gourmet", "65", "3");
        paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente.");

        paginaProductos.buscarProducto("S");
        Assert.assertEquals(paginaProductos.obtenerMensajeBusqueda(), "Para buscar, ingrese al menos 2 caracteres.");
    }

    // -------- Historia 4: Actualizar productos --------

    @Test(description = "Camino feliz: actualizar un producto existente")
    public void debeActualizarProductoExistente() {
        paginaProductos.crearProducto("Kit Creativo", "120", "4");
        paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente.");

        paginaProductos.prepararEdicion("Kit Creativo");
        paginaProductos.actualizarProducto("Kit Premium", "150", "8");
        Assert.assertEquals(paginaProductos.obtenerMensajeCrud("Producto actualizado correctamente."), "Producto actualizado correctamente.");
        Assert.assertTrue(paginaProductos.existeProductoEnTabla("Kit Premium"));
        Assert.assertFalse(paginaProductos.existeProductoEnTabla("Kit Creativo"));
    }

    @Test(description = "Prueba negativa: impedir actualización con precio fuera de rango")
    public void noDebeActualizarConPrecioInvalido() {
        paginaProductos.crearProducto("Kit Creativo", "120", "4");
        paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente.");

        paginaProductos.prepararEdicion("Kit Creativo");
        paginaProductos.obtenerMensajeCrud("Modo edición activado. Realiza los cambios y guarda para actualizar.");
        paginaProductos.actualizarProducto("Kit Creativo", "0", "4");
        Assert.assertEquals(paginaProductos.obtenerMensajeCrud("El precio debe estar entre 1 y 1000 USD."), "El precio debe estar entre 1 y 1000 USD.");
        paginaProductos.cancelarEdicion();
        Assert.assertEquals(paginaProductos.obtenerPrecioDeProducto("Kit Creativo"), "120.00");
    }

    @Test(description = "Prueba de límites: aceptar nombre con 40 caracteres")
    public void debeAceptarNombreConLongitudMaxima() {
        paginaProductos.crearProducto("Kit Creativo", "120", "4");
        paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente.");
        String nombreMaximo = "1234567890123456789012345678901234567890"; // 40 caracteres

        paginaProductos.prepararEdicion("Kit Creativo");
        paginaProductos.obtenerMensajeCrud("Modo edición activado. Realiza los cambios y guarda para actualizar.");
        paginaProductos.actualizarProducto(nombreMaximo, "220", "6");
        Assert.assertEquals(paginaProductos.obtenerMensajeCrud("Producto actualizado correctamente."), "Producto actualizado correctamente.");
        Assert.assertTrue(paginaProductos.existeProductoEnTabla(nombreMaximo));
    }

    // -------- Historia 5: Eliminar productos --------

    @Test(description = "Camino feliz: eliminar desde la tabla de acciones")
    public void debeEliminarProductoDesdeTabla() {
        paginaProductos.crearProducto("Kit Creativo", "120", "4");
        paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente.");

        paginaProductos.eliminarDesdeTabla("Kit Creativo");
        Assert.assertEquals(paginaProductos.obtenerMensajeCrud("Producto eliminado correctamente."), "Producto eliminado correctamente.");
        Assert.assertTrue(paginaProductos.filaVaciaVisible());
    }

    @Test(description = "Prueba negativa: aviso al intentar eliminar un producto inexistente")
    public void noDebeEliminarProductoInexistente() {
        paginaProductos.eliminarPorNombre("Fantasma");
        Assert.assertEquals(paginaProductos.obtenerMensajeCrud("No se encontró un producto con el nombre indicado."), "No se encontró un producto con el nombre indicado.");
    }

    @Test(description = "Prueba de límites: eliminar por nombre tolerando espacios externos")
    public void debeEliminarProductoPorNombreConEspaciosExtremos() {
        paginaProductos.crearProducto("Paquete Escolar", "75", "9");
        paginaProductos.obtenerMensajeCrud("Producto registrado exitosamente.");

        paginaProductos.eliminarPorNombre("   Paquete Escolar   ");
        Assert.assertEquals(paginaProductos.obtenerMensajeCrud("Producto \"Paquete Escolar\" eliminado exitosamente."), "Producto \"Paquete Escolar\" eliminado exitosamente.");
        Assert.assertTrue(paginaProductos.filaVaciaVisible());
    }
}

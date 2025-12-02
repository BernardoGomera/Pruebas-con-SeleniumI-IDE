package com.tiendabego.automatizacion.paginas;

import com.tiendabego.automatizacion.utilidades.Esperas;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

public class PaginaProductos {
    private final WebDriver driver;
    private final Esperas esperas;

    private final By campoNombre = By.id("productoNombre");
    private final By campoPrecio = By.id("productoPrecio");
    private final By campoCantidad = By.id("productoCantidad");
    private final By botonGuardar = By.id("btnGuardarProducto");
    private final By botonCancelar = By.id("btnCancelarEdicion");
    private final By mensajeCrud = By.id("alertaCRUD");
    private final By mensajeBusqueda = By.id("resultadoBusqueda");
    private final By tablaProductos = By.cssSelector("#tablaProductos tbody");
    private final By filaVacia = By.cssSelector("#tablaProductos [data-testid='fila-vacia']");
    private final By campoBusqueda = By.id("busquedaProducto");
    private final By botonBuscar = By.id("btnBuscarProducto");
    private final By botonLimpiarBusqueda = By.id("btnLimpiarBusqueda");
    private final By campoEliminarPorNombre = By.id("nombreEliminar");
    private final By botonEliminarPorNombre = By.id("btnEliminarPorNombre");

    public PaginaProductos(WebDriver driver) {
        this.driver = driver;
        this.esperas = new Esperas(driver, 10);
    }

    public void crearProducto(String nombre, String precio, String cantidad) {
        esperas.esperarVisibilidad(campoNombre);
        escribir(campoNombre, nombre);
        escribir(campoPrecio, precio);
        escribir(campoCantidad, cantidad);
        driver.findElement(botonGuardar).click();
    }

    public void prepararEdicion(String nombreProducto) {
        By botonEditar = By.xpath("//tr[td[normalize-space()='" + nombreProducto + "']]//button[@data-accion='editar']");
        esperas.esperarClickHabilitado(botonEditar);
        driver.findElement(botonEditar).click();
    }

    public void actualizarProducto(String nombre, String precio, String cantidad) {
        esperas.esperarVisibilidad(botonCancelar);
        escribir(campoNombre, nombre);
        escribir(campoPrecio, precio);
        escribir(campoCantidad, cantidad);
        driver.findElement(botonGuardar).click();
    }

    public void cancelarEdicion() {
        esperas.esperarClickHabilitado(botonCancelar);
        driver.findElement(botonCancelar).click();
    }

    public void eliminarDesdeTabla(String nombreProducto) {
        By botonEliminar = By.xpath("//tr[td[normalize-space()='" + nombreProducto + "']]//button[@data-accion='eliminar']");
        esperas.esperarClickHabilitado(botonEliminar);
        driver.findElement(botonEliminar).click();
    }

    public void eliminarPorNombre(String nombreProducto) {
        esperas.esperarVisibilidad(campoEliminarPorNombre);
        escribir(campoEliminarPorNombre, nombreProducto);
        driver.findElement(botonEliminarPorNombre).click();
    }

    public boolean existeProductoEnTabla(String nombreProducto) {
        List<WebElement> coincidencias = driver.findElements(By.xpath("//tr[td[normalize-space()='" + nombreProducto + "']]"));
        return !coincidencias.isEmpty();
    }

    public String obtenerPrecioDeProducto(String nombreProducto) {
        By celdaPrecio = By.xpath("//tr[td[normalize-space()='" + nombreProducto + "']]//td[@data-testid='columna-precio']");
        esperas.esperarVisibilidad(celdaPrecio);
        return driver.findElement(celdaPrecio).getText().trim();
    }

    public String obtenerCantidadDeProducto(String nombreProducto) {
        By celdaCantidad = By.xpath("//tr[td[normalize-space()='" + nombreProducto + "']]//td[@data-testid='columna-cantidad']");
        esperas.esperarVisibilidad(celdaCantidad);
        return driver.findElement(celdaCantidad).getText().trim();
    }

    public int contarProductosVisibles() {
        List<WebElement> filas = driver.findElements(By.cssSelector("#tbodyProductos tr"));
        return (int) filas.stream()
            .filter(f -> !"tabla-vacia".equals(f.getAttribute("class")))
            .count();
    }

    public boolean filaVaciaVisible() {
        return !driver.findElements(filaVacia).isEmpty() && driver.findElement(filaVacia).isDisplayed();
    }

    public void buscarProducto(String criterio) {
        esperas.esperarVisibilidad(campoBusqueda);
        escribir(campoBusqueda, criterio);
        driver.findElement(botonBuscar).click();
    }

    public void limpiarBusqueda() {
        esperas.esperarClickHabilitado(botonLimpiarBusqueda);
        driver.findElement(botonLimpiarBusqueda).click();
    }

    public String obtenerMensajeCrud() {
        esperas.esperarVisibilidad(mensajeCrud);
        esperas.esperarTextoNoVacio(mensajeCrud);
        return driver.findElement(mensajeCrud).getText().trim();
    }

    public String obtenerMensajeCrud(String textoEsperado) {
        esperas.esperarVisibilidad(mensajeCrud);
        esperas.esperarTextoIgual(mensajeCrud, textoEsperado);
        return driver.findElement(mensajeCrud).getText().trim();
    }

    public String obtenerMensajeBusqueda() {
        esperas.esperarVisibilidad(mensajeBusqueda);
        esperas.esperarTextoNoVacio(mensajeBusqueda);
        return driver.findElement(mensajeBusqueda).getText().trim();
    }

    public List<String> obtenerNombresProductosVisibles() {
        return driver.findElements(By.cssSelector("#tbodyProductos tr td[data-testid='columna-nombre']"))
            .stream()
            .map(WebElement::getText)
            .collect(Collectors.toList());
    }

    private void escribir(By localizador, String valor) {
        WebElement elemento = driver.findElement(localizador);
        elemento.clear();
        if (valor != null) {
            elemento.sendKeys(valor);
        }
    }
}

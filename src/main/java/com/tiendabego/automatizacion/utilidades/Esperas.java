package com.tiendabego.automatizacion.utilidades;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class Esperas {
    private WebDriver driver;
    private WebDriverWait wait;

    public Esperas(WebDriver driver, int segundos) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(segundos));
    }

    public void esperarVisibilidad(By localizador) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(localizador));
    }

    public void esperarClickHabilitado(By localizador) {
        wait.until(ExpectedConditions.elementToBeClickable(localizador));
    }

    public void esperarTextoNoVacio(By localizador) {
        wait.until(driver -> {
            WebElement elemento = driver.findElement(localizador);
            return elemento.isDisplayed() && !elemento.getText().trim().isEmpty();
        });
    }

    public void esperarTextoIgual(By localizador, String textoEsperado) {
        wait.until(ExpectedConditions.textToBe(localizador, textoEsperado));
    }
}

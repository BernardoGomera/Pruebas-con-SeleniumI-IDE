# Automatización Tienda de BeGo – Selenium WebDriver

Proyecto individual de automatización end-to-end para la interfaz **Tienda de BeGo**, desarrollado únicamente con **Selenium WebDriver + TestNG en Java 11**. La solución ejecuta los flujos de autenticación y CRUD (crear, consultar, actualizar y eliminar productos) y genera evidencia automática en forma de capturas y reporte HTML.

> ⚠️ **Selenium IDE no se utiliza en este proyecto.** Todos los escenarios fueron codificados manualmente en Java siguiendo el patrón Page Object Model.

---

## 📁 Estructura principal
```
recursos/
└── pagina-prueba.html        # Interfaz con login + CRUD y validaciones cliente
scripts/
└── levantar_servidor.py      # Servidor HTTP simple (puerto 8000)
src/
├── main/java/com/tiendabego/automatizacion
│   ├── base/ClaseBase.java                # Fixtures: servidor, WebDriver, evidencias
│   ├── paginas/PaginaInicioSesion.java    # Page Object del login
│   ├── paginas/PaginaProductos.java       # Page Object CRUD + búsquedas
│   └── utilidades/ReporteHTMLListener.java# Generador de reporte HTML TestNG
└── test/java/com/tiendabego/automatizacion/test
    ├── InicioSesionTest.java              # 3 pruebas de autenticación
    └── GestionProductosTest.java          # 12 pruebas para CRUD y consultas
```

Los resultados de ejecución se almacenan en:
- `target/evidencias/` → capturas PNG por cada caso (éxito/fracaso/skip).
- `target/reportes/ReporteEjecucion.html` → reporte consolidado generado por `ReporteHTMLListener`.
- `target/surefire-reports/` → informes nativos de TestNG/Surefire.

---

## ⚙️ Stack y dependencias clave
- Java 11
- Maven 3.9+
- Selenium WebDriver 4.23.0
- TestNG 7.10.2
- WebDriverManager 5.9.2
- Google Chrome estable (modo headless por defecto)

Todas las dependencias están declaradas en `pom.xml`.

---

## ▶️ Ejecución local paso a paso
1. **Instalar Google Chrome** (si no está disponible).
2. **Clonar** este repositorio.
3. Desde la raíz del proyecto ejecutar:
   ```bash
   mvn test
   ```
   El ciclo de pruebas se encarga de:
   - Levantar `scripts/levantar_servidor.py` en el puerto 8000 (antes del primer test).
   - Ejecutar 15 pruebas automatizadas (login + 4 historias CRUD con tres variantes cada una).
   - Capturar evidencia y generar el reporte HTML personalizado.
   - Cerrar el servidor HTTP al finalizar la suite.

### ¿Quieres grabar un video con el navegador visible?
1. Edita `ClaseBase.iniciarNavegador` y comenta el argumento `--headless=new`.
2. En una terminal, inicia el servidor manualmente: `python3 scripts/levantar_servidor.py`.
3. En otra terminal, ejecuta `mvn test` mientras grabas la sesión.
4. Restablece el modo headless al terminar para mantener la ejecución desatendida.

---

## ✅ Lista de historias de usuario (copiar en Jira/Azure DevOps)
Cada historia cuenta con un caso feliz, uno negativo y uno de límites automatizados.

### US01 – Autenticar operarios de Tienda de BeGo
- **Criterios de aceptación**
  1. Dado un operario con credenciales válidas, cuando ingresa usuario *usuarioPrueba* y clave *contrasenaPrueba*, entonces debe acceder al panel de gestión en menos de 3 segundos.
  2. Debe ocultarse el formulario de login y mostrarse la sección `Gestión de Productos`.
  3. Debe registrarse una captura de pantalla de la sesión iniciada.
- **Criterios de rechazo**
  1. Si se ingresan credenciales inválidas, debe aparecer el mensaje `Credenciales inválidas, por favor intente nuevamente.` sin mostrar la sección de productos.
  2. Si uno o ambos campos llegan vacíos, el sistema debe impedir el acceso y mostrar `Usuario y clave son obligatorios.`

### US02 – Registrar productos en inventario
- **Criterios de aceptación**
  1. Dado un operario autenticado, cuando completa nombre, precio y cantidad válidos, el sistema debe registrar el producto y mostrar `Producto registrado exitosamente.`
  2. El producto debe aparecer en la tabla con precio formateado a dos decimales y cantidad mostrada como entero.
  3. Debe existir evidencia (captura + reporte) del registro exitoso.
- **Criterios de rechazo**
  1. Si falta cualquiera de los campos obligatorios, debe mostrarse `Todos los campos del formulario son obligatorios.` sin crear filas en la tabla.
  2. Si la cantidad excede 50 unidades o es menor a 1, debe bloquearse el registro y avisar `La cantidad debe estar entre 1 y 50 unidades.`
  3. Si el precio es inferior a 1 USD o supera 1000 USD, debe impedirse el registro con el mensaje correspondiente.

### US03 – Consultar productos registrados
- **Criterios de aceptación**
  1. Dado que existen productos, cuando el operario busca por un texto parcial (mínimo 2 caracteres), el sistema debe filtrar la tabla y mostrar `Se encontraron X producto(s) que coinciden con la búsqueda.`
  2. Debe permitir limpiar el filtro y volver a mostrar el listado completo.
  3. El reporte HTML debe indicar el resultado de la consulta.
- **Criterios de rechazo**
  1. Si no existen coincidencias, debe presentarse `No se encontraron productos con los criterios indicados.`
  2. Si la búsqueda se realiza con menos de 2 caracteres, debe mostrarse `Para buscar, ingrese al menos 2 caracteres.` y no deben alterarse los datos.

### US04 – Actualizar productos existentes
- **Criterios de aceptación**
  1. Al seleccionar “Editar” en una fila, el formulario debe cargar los datos del producto y activar el botón `Cancelar edición`.
  2. Al guardar cambios válidos, debe mostrarse `Producto actualizado correctamente.` y persistir los nuevos valores en la tabla.
  3. El histórico de evidencias debe registrar el resultado del caso.
- **Criterios de rechazo**
  1. Si se pretende actualizar con un precio fuera del rango permitido, el sistema debe impedirlo y conservar los valores originales.
  2. Si el nombre supera los 40 caracteres o es menor de 3, debe presentarse el mensaje de validación respectivo.

### US05 – Eliminar productos del inventario
- **Criterios de aceptación**
  1. Al presionar “Eliminar” desde la tabla, el producto debe desaparecer y mostrarse `Producto eliminado correctamente.`
  2. Debe existir la opción de eliminar por nombre exacto, mostrando `Producto "NOMBRE" eliminado exitosamente.`
  3. Cuando no queden productos, la tabla debe mostrar `No hay productos registrados.`
- **Criterios de rechazo**
  1. Si se intenta eliminar un producto inexistente, debe mostrarse `No se encontró un producto con el nombre indicado.`
  2. Si el campo de eliminación por nombre se envía vacío, el sistema debe solicitar completar el valor.

---

## 🔗 Evidencias requeridas para la entrega
- **Repositorio:** este repositorio (acceso abierto a `ktejada@itla.edu.do` y `20186927@itla.edu.do`).
- **Historias de usuario:** crear tablero en Jira o Azure DevOps copiando las historias anteriores.
- **Video demostrativo:** ejecutar las pruebas (con navegador visible si se desea) y subir el video público a YouTube/OneDrive.
- **Reportes:** adjuntar `target/reportes/ReporteEjecucion.html` y capturas `target/evidencias/*.png` como parte de la documentación.

---

## 📌 Mapeo de pruebas automatizadas
| Historia | Prueba feliz | Prueba negativa | Prueba de límites |
|----------|--------------|-----------------|-------------------|
| US01 | `debeAutenticarUsuarioValido` | `debeMostrarErrorCuandoCredencialesInvalidas` | `debeValidarCamposObligatoriosEnLogin` |
| US02 | `debeRegistrarProductoConDatosValidos` | `noDebeRegistrarProductoConCamposIncompletos` | `debePermitirCantidadMaximaAlRegistrar` |
| US03 | `debeFiltrarProductoPorNombre` | `debeNotificarBusquedaSinResultados` | `debeValidarLongitudMinimaEnBusqueda` |
| US04 | `debeActualizarProductoExistente` | `noDebeActualizarConPrecioInvalido` | `debeAceptarNombreConLongitudMaxima` |
| US05 | `debeEliminarProductoDesdeTabla` | `noDebeEliminarProductoInexistente` | `debeEliminarProductoPorNombreConEspaciosExtremos` |

---

## 👤 Autor
**Roberto Rivas López**  
Automatización de Pruebas – ITLA

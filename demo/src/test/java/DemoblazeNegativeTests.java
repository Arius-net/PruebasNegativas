import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DemoblazeNegativeTests {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp(TestInfo testInfo) {
        System.out.println("\n=====================================================");
        System.out.println("▶ INICIANDO PRUEBA: " + testInfo.getDisplayName());
        System.out.println("=====================================================");
        
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10)); 
        
        System.out.println("✓ PASO PREVIO: Navegador Chrome inicializado correctamente.");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("✓ PASO FINAL: Navegador cerrado. Prueba finalizada.\n");
        }
    }

    @Test
    @DisplayName("Prueba Negativa: Intentar agregar producto inexistente")
    public void testAddNonExistentProductAlert() {
        String testUrl = "https://www.demoblaze.com/prod.html?idp_=99999";
        
        System.out.println(" PASO 1: Navegando a la URL con ID de producto invalido (99999).");
        driver.get(testUrl);

        try {
            System.out.println(" PASO 2: Buscando el boton 'Add to cart' y haciendo clic.");
            WebElement addToCartBtn = wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Add to cart")));
            addToCartBtn.click();

            System.out.println(" PASO 3: Esperando a que el sistema muestre una alerta de error.");
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            String alertText = alert.getText();
            System.out.println("   [ALERTA DETECTADA] Mensaje recibido: '" + alertText + "'");
            alert.accept();

            System.out.println(" PASO 4: Validando que el mensaje no sea de exito.");
            assertNotEquals("Product added.", alertText, "El sistema permitio agregar un producto inexistente.");
            
            System.out.println(" RESULTADO: La prueba paso. El sistema no mostro el mensaje de exito habitual.");
            
        } catch (TimeoutException e) {
            System.out.println(" ERROR: La pagina no manejo el producto inexistente (tiempo de espera agotado).");
            fail("La pagina no manejo correctamente el producto inexistente.");
        }
    }

    @Test
    @DisplayName("Prueba Negativa: Enviar formulario de contacto vacio")
    public void testSendEmptyContactForm() {
        System.out.println(" PASO 1: Navegando a la pagina principal de Demoblaze.");
        driver.get("https://www.demoblaze.com/");

        System.out.println(" PASO 2: Abriendo el modal de 'Contact'.");
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Contact"))).click();

        System.out.println(" PASO 3: Buscando el boton 'Send message' y haciendo clic sin llenar datos.");
        WebElement sendMessageBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Send message']")));
        sendMessageBtn.click();

        System.out.println(" PASO 4: Capturando la alerta resultante.");
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();
        System.out.println("   [ALERTA DETECTADA] Mensaje recibido: '" + alertText + "'");
        alert.accept();

        System.out.println(" PASO 5: Validando si el sistema arrojo error o acepto el formulario en blanco.");
        
        // Esta afirmacion fallara a proposito porque Demoblaze tiene un bug y acepta formularios vacios.
        assertTrue(alertText.toLowerCase().contains("please fill") || alertText.toLowerCase().contains("error"),
                "Bug detectado: El sistema acepto un formulario de contacto vacio. Mensaje de alerta: " + alertText);
        
        System.out.println(" RESULTADO: El formulario valido correctamente (Esta linea no se imprimira debido al bug de Demoblaze).");
    }

    @Test
    @DisplayName("Prueba Negativa: Intentar eliminar producto que no esta en carrito")
    public void testDeleteProductNotInCart() {
        System.out.println(" PASO 1: Navegando directamente al carrito sin agregar productos.");
        driver.get("https://www.demoblaze.com/cart.html");

        System.out.println(" PASO 2: Esperando a que cargue la interfaz del carrito.");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("page-wrapper")));

        System.out.println(" PASO 3: Buscando si existen botones con el texto 'Delete'.");
        List<WebElement> deleteButtons = driver.findElements(By.linkText("Delete"));
        
        System.out.println("   [ESTADO] Se encontraron " + deleteButtons.size() + " botones de eliminar.");

        System.out.println(" PASO 4: Validando la ausencia total de botones de eliminacion.");
        assertTrue(deleteButtons.isEmpty(), "Se encontro un boton 'Delete' en un carrito que deberia estar vacio.");
        
        System.out.println(" RESULTADO: La prueba paso. No hay botones de eliminar huerfanos.");
    }

    @Test
    @DisplayName("Prueba Negativa: Confirmar que alerta no aparece sin accion")
    public void testNoAlertWithoutAction() {
        System.out.println(" PASO 1: Navegando a un producto valido (ID = 1).");
        driver.get("https://www.demoblaze.com/prod.html?idp_=1");

        System.out.println(" PASO 2: Esperando a que cargue la informacion del producto.");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("name")));

        System.out.println(" PASO 3: Intentando cambiar el foco a una alerta sin haber interactuado.");
        
        assertThrows(NoAlertPresentException.class, () -> {
            driver.switchTo().alert();
        }, "Se detecto una alerta inesperada en la pagina sin haber realizado ninguna accion.");
        
        System.out.println(" RESULTADO: La prueba paso. Se lanzo correctamente la excepcion NoAlertPresentException (no hay alertas fantasma).");
    }
}
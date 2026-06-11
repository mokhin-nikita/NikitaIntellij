import org.example.util.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.*;
public class ProductTest {
    Person person;

    @BeforeEach
    void setup() {
        person =new Person("Nikita", "Mokhin");
    }
    @Test
    public void addingTest() {
        person.addProduct("Milk", 45, "Food");
        assertEquals(1, person.getShop().getProducts().size());
        person.addProduct("Milk", 45, "Food");
        assertEquals(1, person.getShop().getProducts().size());
    }
    @TestFactory
    Stream<DynamicTest> addingTestFactory() {
        record TestData(String title, double prize, String type, int size){}
        var data = Stream.of(
                new TestData("Milk", 45, "Food", 1),
                new TestData("Nezhniy", 45, "Food", 2)
        );
        return data.map(testData -> DynamicTest.dynamicTest(String.format("Equaling of %s", testData.title), () -> {
            person.addProduct(testData.title, testData.prize, testData.type);
            assertEquals(testData.size, person.getShop().getProducts().size());
        }));
    }
}
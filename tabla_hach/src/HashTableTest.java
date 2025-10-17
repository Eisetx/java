import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HashTableTest {

    private HashTable<String, Integer> ht;

    @BeforeEach
    void setUp() {
        ht = new HashTable<>();
    }

    @Test
    void testPutAndGet() {
        assertNull(ht.put("uno", 1), "La inserción de un nuevo elemento debe retornar null.");
        assertEquals(1, ht.get("uno"));
        assertEquals(1, ht.size());
    }

    @Test
    void testUpdate() {
        ht.put("dos", 2);
        assertEquals(2, ht.put("dos", 22), "La actualización debe retornar el valor antiguo.");
        assertEquals(22, ht.get("dos"));
        assertEquals(1, ht.size());
    }

    @Test
    void testRemove() {
        ht.put("tres", 3);
        assertEquals(3, ht.remove("tres"));
        assertNull(ht.get("tres"));
        assertEquals(0, ht.size());
        assertNull(ht.remove("clave_inexistente"), "Remover una clave inexistente debe retornar null.");
    }

    @Test
    void testContainsKey() {
        ht.put("cuatro", 4);
        assertTrue(ht.containsKey("cuatro"));
        assertFalse(ht.containsKey("cinco"));
    }

    @Test
    void testRehashing() {
        // Usamos una capacidad inicial pequeña y un factor de carga estándar (0.75)
        // para forzar el rehash fácilmente. Capacidad inicial = 4. Rehash a los 4*0.75=3 elementos.
        HashTable<String, Integer> smallHt = new HashTable<>(4);

        smallHt.put("k1", 1);
        smallHt.put("k2", 2);
        smallHt.put("k3", 3); // Debería disparar el rehash aquí o en la siguiente inserción

        // Insertamos más elementos
        smallHt.put("k4", 4);
        smallHt.put("k5", 5);

        // Verificamos que todo sigue funcionando
        assertEquals(5, smallHt.size());
        assertEquals(1, smallHt.get("k1"));
        assertEquals(2, smallHt.get("k2"));
        assertEquals(3, smallHt.get("k3"));
        assertEquals(4, smallHt.get("k4"));
        assertEquals(5, smallHt.get("k5"));
    }
}
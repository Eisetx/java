import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * HashTable genérica usando MD5 sobre bytes de key.toString(), reducción por módulo,
 * colisiones por encadenamiento (listas enlazadas) y rehashing automático.
 *
 * @param <K> clave
 * @param <V> valor
 */
public class HashTable<K, V> {

    private static final int DEFAULT_INITIAL_CAPACITY = 16;
    private static final double DEFAULT_LOAD_FACTOR = 0.75;

    private Entry<K, V>[] table;
    private int size;
    private final double loadFactor;

    @SuppressWarnings("unchecked")
    public HashTable(int initialCapacity, double loadFactor) {
        if (initialCapacity <= 0) throw new IllegalArgumentException("initialCapacity must be > 0");
        if (loadFactor <= 0 || Double.isNaN(loadFactor)) throw new IllegalArgumentException("loadFactor must be > 0");
        this.table = (Entry<K, V>[]) new Entry[initialCapacity];
        this.size = 0;
        this.loadFactor = loadFactor;
    }

    public HashTable(int initialCapacity) {
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
    }

    public HashTable() {
        this(DEFAULT_INITIAL_CAPACITY, DEFAULT_LOAD_FACTOR);
    }

    // Nodo para la lista enlazada en cada bucket
    private static class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    /**
     * Convierte clave a bytes (UTF-8 de key.toString()), aplica MD5 y reduce a índice dentro de table.length.
     */
    private int hashIndex(K key) {
        try {
            byte[] keyBytes = key.toString().getBytes(StandardCharsets.UTF_8);
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(keyBytes); // 16 bytes = 128 bits
            BigInteger big = new BigInteger(1, digest); // positivo
            return big.mod(BigInteger.valueOf(table.length)).intValue();
        } catch (NoSuchAlgorithmException e) {
            // MD5 debería estar siempre disponible en la mayoría de JREs; si no, lanzamos runtime.
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }

    /**
     * Inserta o actualiza la entrada para la clave dada.
     * Si ya existe la clave, reemplaza el valor y retorna el valor anterior; si no existía, retorna null.
     */
    public V put(K key, V value) {
        Objects.requireNonNull(key, "key no puede ser null");
        int idx = hashIndex(key);
        Entry<K, V> current = table[idx];

        // buscar si existe -> actualizar
        for (Entry<K, V> e = current; e != null; e = e.next) {
            if (e.key.equals(key)) {
                V old = e.value;
                e.value = value;
                return old;
            }
        }

        // insertar al inicio (más rápido)
        Entry<K, V> newEntry = new Entry<>(key, value, current);
        table[idx] = newEntry;
        size++;

        // rehash si excede carga
        if (size > table.length * loadFactor) {
            rehash();
        }
        return null;
    }

    /**
     * Retorna el valor asociado a la clave, o null si no existe.
     * (Si guardaste valores null explícitamente, considera usar containsKey para distinguir)
     */
    public V get(K key) {
        Objects.requireNonNull(key, "key no puede ser null");
        int idx = hashIndex(key);
        for (Entry<K, V> e = table[idx]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                return e.value;
            }
        }
        return null;
    }

    /**
     * Elimina la entrada asociada a la clave. Retorna el valor eliminado o null si no existía.
     */
    public V remove(K key) {
        Objects.requireNonNull(key, "key no puede ser null");
        int idx = hashIndex(key);
        Entry<K, V> prev = null;
        for (Entry<K, V> e = table[idx]; e != null; prev = e, e = e.next) {
            if (e.key.equals(key)) {
                if (prev == null) {
                    // es el primero del bucket
                    table[idx] = e.next;
                } else {
                    prev.next = e.next;
                }
                size--;
                return e.value;
            }
        }
        return null;
    }

    /**
     * Retorna true si la clave está presente (aunque su valor sea null).
     */
    public boolean containsKey(K key) {
        Objects.requireNonNull(key, "key no puede ser null");
        int idx = hashIndex(key);
        for (Entry<K, V> e = table[idx]; e != null; e = e.next) {
            if (e.key.equals(key)) return true;
        }
        return false;
    }

    /**
     * Número de entradas actuales.
     */
    public int size() {
        return size;
    }

    /**
     * Limpia la tabla (quita todas las entradas).
     */
    @SuppressWarnings("unchecked")
    public void clear() {
        table = (Entry<K, V>[]) new Entry[DEFAULT_INITIAL_CAPACITY];
        size = 0;
    }

    /**
     * Rehash: duplica la capacidad (x2) y reinsertar todas las entradas en la nueva tabla.
     */
    @SuppressWarnings("unchecked")
    private void rehash() {
        Entry<K, V>[] oldTable = table;
        int newCapacity = Math.max(1, oldTable.length * 2);
        Entry<K, V>[] newTable = (Entry<K, V>[]) new Entry[newCapacity];

        // Reinsertar cada entrada en newTable (usamos el mismo método de hashing pero con nueva longitud)
        Entry<K, V>[] backup = table; // para no confundir hashIndex con el campo table
        this.table = newTable; // temporalmente apuntamos table a newTable para que hashIndex use newCapacity
        int oldSize = size;
        size = 0;

        for (Entry<K, V> bucket : oldTable) {
            for (Entry<K, V> e = bucket; e != null; e = e.next) {
                // usamos put para insertar (que incrementa size)
                put(e.key, e.value);
            }
        }
        // size ya debería ser oldSize
        if (size != oldSize) {
            // no debería pasar, pero por seguridad:
            size = oldSize;
        }
    }

    // Opcional: representación simple
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Entry<K, V> bucket : table) {
            for (Entry<K, V> e = bucket; e != null; e = e.next) {
                if (!first) sb.append(", ");
                sb.append(e.key).append("=").append(e.value);
                first = false;
            }
        }
        sb.append("}");
        return sb.toString();
    }

    // --- Ejemplo rápido de uso / prueba ---
    public static void main(String[] args) {
        HashTable<String, Integer> ht = new HashTable<>();
        ht.put("uno", 1);
        ht.put("dos", 2);
        ht.put("tres", 3);
        System.out.println("size = " + ht.size());            // 3
        System.out.println("get(dos) = " + ht.get("dos"));    // 2
        System.out.println("containsKey(tres) = " + ht.containsKey("tres")); // true
        System.out.println(ht);

        ht.put("dos", 22); // actualizar
        System.out.println("get(dos) = " + ht.get("dos"));    // 22

        ht.remove("uno");
        System.out.println("Tamaño despues de remover = " + ht.size()); // 2

        // insertar muchas claves para forzar rehash
        for (int i = 0; i < 100; i++) {
            ht.put("k" + i, i);
        }
        System.out.println("Tamaño despues de inserciones = " + ht.size());
    }
}

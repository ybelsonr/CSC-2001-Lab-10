public record HashNode<K, V>(K key, V value, HashNode<K, V> rest) {
}

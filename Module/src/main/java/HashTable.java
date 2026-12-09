public class HashTable<K, V> implements MyMap<K, V> {
  private HashNode<K, V>[] table;
  private int size;

  public HashTable(HashNode<K, V>[] table, int size) {
    this.table = table;
    this.size = size;
  }

  @SuppressWarnings("unchecked")
  public static <K, V> HashTable<K, V> emptyTable() {
    return new HashTable<K, V>(new HashNode[8], 0);
  }

  static <K, V> boolean chainContains(HashNode<K, V> chain, K key) {
    return switch (chain) {
      case null -> false;
      case HashNode<K, V>(K k, V v, HashNode<K, V> rest) -> k.equals(key) || chainContains(rest, key);
    };
  }

  static <K, V> V chainGet(HashNode<K, V> chain, K key) {
    return switch (chain) {
      case null -> throw new IllegalArgumentException("key not found: " + key);
      case HashNode<K, V>(K k, V v, HashNode<K, V> rest) -> {
        if (k.equals(key)) {
          yield v;
        } else {
          yield chainGet(rest, key);
        }
      }
    };
  }

  static <K, V> HashNode<K, V> chainReplace(HashNode<K, V> chain, K key, V newValue) {
    return switch (chain) {
      case null -> null;
      case HashNode<K, V>(K k, V v, HashNode<K, V> rest) -> {
        if (k.equals(key)) {
          yield new HashNode<>(k, newValue, rest);
        } else {
          yield new HashNode<>(k, v, chainReplace(rest, key, newValue));
        }
      }
    };
  }

  static <K, V> HashNode<K, V> chainRemove(HashNode<K, V> chain, K key) {
    return switch (chain) {
      case null -> null;
      case HashNode<K, V>(K k, V v, HashNode<K, V> rest) -> {
        if (k.equals(key)) {
          yield rest;
        } else {
          yield new HashNode<>(k, v, chainRemove(rest, key));
        }
      }
    };
  }


  private int indexFor(K key) {
    return Math.floorMod(key.hashCode(), table.length);
  }

  @Override
  public V getItem(K key) {
    return chainGet(table[indexFor(key)], key);
  }

 @Override
  public void setItem(K key, V value) {
    if (chainContains(table[indexFor(key)], key)) {
      int i = indexFor(key);
      table[i] = chainReplace(table[i], key, value);
    } else {
      if (size + 1 > table.length) {
        doubleCapacity();
      }
      int i = indexFor(key);      // recomputed: the table length may have changed
      table[i] = new HashNode<>(key, value, table[i]);
      size++;
    }
  }

  @SuppressWarnings("unchecked")
  private void doubleCapacity() {
    HashNode<K, V>[] bigger = new HashNode[table.length * 2];
    for (HashNode<K, V> chain : table) {
      HashNode<K, V> current = chain;
      while (current != null) {
        int i = Math.floorMod(current.key().hashCode(), bigger.length);
        bigger[i] = new HashNode<>(current.key(), current.value(), bigger[i]);
        current = current.rest();
      }
    }
    table = bigger;
  }

  @Override
  public void removeItem(K key) {
    if (!contains(key)) {
      throw new IllegalArgumentException("key not found: " + key);
    }
    int i = indexFor(key);
    table[i] = chainRemove(table[i], key);
    size--;
  }

  @Override
  public boolean contains(K key) {
    return chainContains(table[indexFor(key)], key);
  }

  @Override
  public int size() {
    return size;
  }

  @Override
  public HashNode<K, V> entries() {
    HashNode<K, V> result = null;
    for (HashNode<K, V> chain : table) {
      HashNode<K, V> current = chain;
      while (current != null) {
        result = new HashNode<>(current.key(), current.value(), result);
        current = current.rest();
      }
    }
    return result;
  }
}
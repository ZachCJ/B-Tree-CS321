package cs321.common;

/**
 * This interface outlies the structure of interacting with cache.
 * @author CS321 Instructors
 * @author Zachary Johnston
 */

public interface CacheInterface<K, V extends KeyInterface<K>> {

     /**
     * This method will return the V object corresponding to the key, unless if the key has no corresponding value
     * then the method will return the value nulll. 
     * 
     * @param key the location of a possible value in the cache
     * @return the V object that corresponds to the key
     */
    V get(K key);

    /**
     * This method will add the V object "value" to the cache, store a corresponding key, and return null. If the cache is
     * capacity the last entry in the cache will be removed as per a LRU scheme, then add the V object "value" to the cache, 
     * store a corresponding key, and then the method will return the V object that was removed from the cache.
     * 
     * @param value the data in the form of a V object that will be stored in the cache.
     * @return null, or a V object that is not "value" in the event of a full cache (See method desc for full detail).
     */
    V add(V value);

    /**
     * This method will remove and return the V object that corresponds to the inputed K object "key". In the
     * event the object is not in the cache the returned value will be null.
     * 
     * @param key a K object that the cache will be searched for in order to find a corresponding V object. 
     * @return a V object corresponding to K object "key", if there is no corresponding V object then null will be returned.
     */
    V remove(K key);

    /**
     * This method removes all objects from the cache and returns nothing. 
     */
    void clear();

    /**
     * {@inheritDoc} 
     */
    String toString();
}

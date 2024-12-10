package cs321.common;

import java.util.LinkedList;
import java.text.DecimalFormat;

public class Cache<K, V extends KeyInterface<K>> implements CacheInterface<K, V> {

    private LinkedList<V> cache;
    private final int limit;
    //Data for the get method
    private int references;
    private int hits;

    private static final DecimalFormat format = new DecimalFormat("0.00");

    //Constructor
    /**
     * This is the constructor to create a new cache. 
     * @param size sets the size limit of the cache
     */
    public Cache(int size){
        limit = size;
        cache = new LinkedList<>();
        references = 0;
        hits = 0;
    }

    //Methods

    @Override
    public V get(K key) {
        V temp = null;
        // Linear search
        for(int i = 0;i < cache.size();i++){
            if(cache.get(i).getKey().equals(key)){
                temp = cache.get(i);
                //Target Data is removed, so that the data can be requeued per MRU
                cache.remove(i);
                break;
            }
        }
        //Requeues the target data
        if(temp != null){
            cache.addFirst(temp);
            hits++;
        }
        references++;
        //If the target data wasn't found temp will be "null", and otherwise it will contain the target data.
        return temp;
    }

    @Override
    public V add(V value) {
        cache.addFirst(value);

        V removedData = null;
        if (cache.size() > limit){
            removedData = cache.removeLast();
        }
        return removedData;
    }

     @Override
     public V remove(K key) {
        // Linear Search
        for(int i = 0;i < cache.size();i++){
            if(cache.get(i).getKey() == key){
                V temp = cache.get(i); 
                cache.remove(i);
                return temp;
            }
        }
         return null;
     }

     @Override
     public void clear() {
         while(!cache.isEmpty()){
            cache.removeFirst();
         }
     }

     @Override
     public String toString(){
        //Todo Create the output
        return "~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~\n" +
               "Cache with " + limit +" entries has been created\n" +
               "~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~\n" + 
               "Total number of references:\t" + references +
               "\nTotal number of cache hits:\t" + hits +
               "\nCache hit percent:\t\t" + format.format(((double) hits / references) * 100) + "%\n";
     }

}

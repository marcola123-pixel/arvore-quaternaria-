package lpoo.geom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author Marcos Cairo, Jennyfer Sousa
 * @param
 */
public class KNN<P extends Point2> 
{
    public static class Entry<P extends Point2> implements Comparable<Entry<P>>
    {
        private final P point;
        private final float distance;
        public Entry(P point, float distance)
        {
            this.point = point;
            this.distance = distance;
        }

        public P getPoint()
        {
            return point;
        }

        public float getDistance()
        {
            return distance;
        }

        @Override
        public int compareTo(Entry<P> other)
        {
            return Float.compare(this.distance, other.distance);
        }
    }

    private final int k;
    private final List<Entry<P>> entries;

    /**
     * 
     * @param k 
     */
    public KNN(int k)
    {
        if (k <= 0)
        {
            throw new IllegalArgumentException("K deve ser maior que zero.");

        }
        this.k = k;
        this.entries = new ArrayList<>(k);
    }

    public void add(P point, float distance)
    {
        if(entries.size() == k && distance >= getFurthestDistance())
        {
            return;
        }

        entries.add(new Entry<>(point, distance));

        Collections.sort(entries);

        if(entries.size() > k)
        {
            entries.remove(entries.size() -1);
        }
    }

    public int getCount() 
    {
        return entries.size();
    }

    public float getFurthestDistance()
    {
        if(entries.isEmpty())
        {
            return Float.MAX_VALUE;
        }
        return entries.get(entries.size() - 1).getDistance();
    }

    public List<Entry<P>> getEntries()
    {
        return Collections.unmodifiableList(entries);
    }
}

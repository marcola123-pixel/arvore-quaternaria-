package lpoo.geom;

/**
 *
 * @author Marcos Cairo, Jennyfer Sousa
 * @param
 */

@FunctionalInterface
public interface PointFunc<P extends Point2>
{
    public boolean run(P p);
}
    

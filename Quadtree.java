package lpoo.geom;

import java.util.*;


/**
 *
 * @author Marcos Cairo, Jennyfer Sousa
 * @param
 */
public class Quadtree<P extends Point2>
  implements Iterable<Quadtree.NodeData<P>>
{
  public static class NodeData<P extends Point2> 
    implements Iterable<P>
  {
    public final Bounds2 bounds()
    {
      return new Bounds2(bounds);
    }
  
    public final boolean contains(P p)
    {
      return bounds.contains(p);
    }

    public final boolean isEmpty()
    {
      return points.isEmpty();
    }

    @Override
    public final Iterator<P> iterator()
    {
      return points.iterator();
    }
  
    public final int pointCount()
    {
      return points.size();
    }
    
    public final int depth()
    {
      return depth;
    }
  
    protected final Bounds2 bounds;
    protected final LinkedList<P> points = new LinkedList<>();
    protected final int depth;
  
    protected NodeData(final Bounds2 bounds)
    {
      this.bounds = bounds;
      depth = 0;
    }
  
    protected NodeData(Point2 p, Point2 size, int depth)
    {
      bounds = new Bounds2(p, size);
      this.depth = depth;
    }
  
  } // NodeData
  
  private final class Node extends NodeData<P>
  {
    private Node[] children;

    private Node(Point2 p, Point2 size, int depth)
    {
      super(p, size, depth);
    }

    private Node(final Bounds2 bounds)
    {
      super(bounds);
    }

    private boolean isLeaf()
    {
      return children == null;
    }

    private void clear()
    {
      points.clear();
    }

    private void add(P p)
    {
      points.add(p);
    }

  }
  public final int pointsPerNode;
  private Node root;
  private int nodeCount;
  private int leafCount;

  public Quadtree(final P[] points, int pointsPerNode)
  {
    if(pointsPerNode < 1)
      throw new IllegalArgumentException("Invalid poins per node");
    this.pointsPerNode = pointsPerNode;
    root = new Node(bounds(points));
    nodeCount = leafCount = 1;
    for (P p : points)
      root.add(p);
    split(root);
  }

  private float distanciaMinima(Point2 p, Bounds2 box)
  {
    Point2 p1 = box.p1();
    Point2 p2 = box.p2();

    float dx = Math.max(0.0f, Math.max(p1.x - p.x, p.x - p2.x));
    float dy = Math.max(0.0f, Math.max(p1.y - p.y, p.y - p2.y));

    return (float) Math.sqrt(dx * dx + dy * dy);
  }

  private class NodeEntry implements Comparable<NodeEntry>
  {
    Node node;
    float distance;

    NodeEntry(Node node, float distance)
    {
      this.node = node;
      this.distance = distance;
    }

    @Override
    public int compareTo(NodeEntry other)
    {
      return Float.compare(this.distance, other.distance);
    }
  }
  /**
 **@param
 * @param
 * @param
 * @return
 */
  public KNN<P> findNeighbors(P target, int k, PointFunc<P> filter)
  {
    KNN<P> result = new KNN<>(k);

    if(this.root == null || k <= 0)
      return result;

      PriorityQueue<NodeEntry> queue = new PriorityQueue<>();

      float distRaiz = distanciaMinima(target, this.root.bounds);
      queue.add(new NodeEntry(this.root, distRaiz));

      while(!queue.isEmpty())
      {
        NodeEntry currentEntry = queue.poll();
        Node currentNode = currentEntry.node;
        float distNoAtual = currentEntry.distance;

        if(result.getCount() == k && distNoAtual > result.getFurthestDistance())
        {
          break;
        }

        if(currentNode.isLeaf())
        {
          for(P p : currentNode.points)
          {
            if(filter == null || filter.run(p))
            {
              float distReal = Point2.distance(target, p);
              result.add(p, distReal);
            }
          }
        }
        else
        {
          for(Node child : currentNode.children)
          {
            if(child != null)
            {
              float distFilho = distanciaMinima(target, child.bounds);
              queue.add(new NodeEntry(child, distFilho));
            }
          }
        }
      }
      
      return result;
  }

  public long forEachNeighbor(P target, float radius, PointFunc<P> f, PointFunc<P> filter)
  {
    if (this.root == null || f == null) return 0;
    long[] count = new long[1];
    boolean[] keepRunning = new boolean[]{true};
    
    buscarNoRaio(root, target, radius, f, filter, count, keepRunning);
    return count[0];
  }

  private void buscarNoRaio(Node node, P target, float radius, PointFunc<P> f, PointFunc<P> filter, long[] count, boolean[] keepRunning)
  {
    if (!keepRunning[0] || node == null) return;

    float distNo = distanciaMinima(target, node.bounds);
    if (distNo > radius) return;

    if (node.isLeaf())
    {
      for (P p : node.points)
      {
        if (!keepRunning[0]) return;
        
        if (filter == null || filter.run(p))
        {
          if (Point2.distance(target, p) <= radius)
          {
            count[0]++;
            if (!f.run(p))
            {
              keepRunning[0] = false;
              return;
            }
          }
        }
      }
    }
    else
    {
      for (Node child : node.children)
      {
        buscarNoRaio(child, target, radius, f, filter, count, keepRunning);
      }
    }
  }

  
  @SuppressWarnings("unchecked")
  private void split(Node node)
  {
    if(node.pointCount() <= pointsPerNode)
      return;
    if(node.children == null)
    {
      Point2 s = node.bounds.p2().sub(node.bounds.p1()).mul(0.5f);
      Point2 p = node.bounds.p1();
      int d = node.depth + 1;

      node.children = (Node[]) new Quadtree.Node[4]; 
      node.children[0] = new Node(p, s,d);
      node.children[1] = new Node(new Point2(p.x + s.x, p.y), s, d);
      node.children[2] = new Node(new Point2(p.x + s.x, p.y + s.y), s, d);
      node.children[3] = new Node(new Point2(p.x,p.y + s.y), s, d);
      leafCount += 3;
      nodeCount += 4;
    }
    for (P p : node.points)
    {
      for(int i = 0; i < 4; i++)
      {
        if(node.children[i].contains(p))
        {
          node.children[i].add(p);
          break;
        }
      }
    }
    node.clear();
    for(int i = 0; i < 4; i++)
      split(node.children[i]);
  }

  private static Bounds2 bounds(final Point2[] points)
  {
    Bounds2 bounds = new Bounds2();
    for(Point2 p : points)
      bounds.inflate(p);
    return bounds;
  }

  
  public final int size()
  {
    return nodeCount;
  }

  
  public final int leafCount()
  {
    return leafCount;
  }

  @Override
  public Iterator<NodeData<P>> iterator()
  {
    return new QuadtreeLeafIterator(root);
  }

  private final class QuadtreeLeafIterator
   implements Iterator<NodeData<P>>
   {
    private final Stack<Node> stack = new Stack<>();

    private QuadtreeLeafIterator(Node root)
      {
        if(root != null)
          stack.push(root);
      }

      @Override
      public boolean hasNext()
      {
        return !stack.isEmpty();
      }

      @Override
      public NodeData<P> next()
      {
        while (!stack.isEmpty())
        {
          Node node = stack.pop();
          if(node.isLeaf())
          {
            return node;
          }
          for(int i = 3; i >= 0; i--)
          {
            if(node.children[i] != null)
              stack.push(node.children[i]);
          }
        }
        throw new NoSuchElementException();
      }
   }

} // QuadtreeLeafIterator

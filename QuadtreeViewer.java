import java.awt.geom.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import lpoo.geom.*;

/**
 *
 * @author Marcos Cairo, Jennyfer Sousa
 */
public class QuadtreeViewer extends JFrame
{
  public QuadtreeViewer(Quadtree<?> qt, PointFunc<?> filter)
  {
    super("Quadtree Viewer");
    getContentPane().setLayout(new BorderLayout());
    initViewer(qt, filter);
    setSize(640, 480);
    addWindowListener(new WindowAdapter()
    {
      @Override
      public void windowClosing(WindowEvent evt)
      {
        System.exit(0);
      }
    });
    setVisible(true);
    toFront();
  }

  private void initViewer(Quadtree<?> qt, PointFunc<?> filter)
  {
    getContentPane().add(new QuadtreeControl(qt, filter), BorderLayout.CENTER);
  }

  private final static class QuadtreeControl extends Canvas
  {
    private Quadtree<?> qt;
    private PointFunc<Point2> filter;
    private float scale;

    // Constructor
    @SuppressWarnings("unchecked")
    public QuadtreeControl(Quadtree<?> qt, PointFunc<?> filter)
    {
      this.qt = qt;
      this.filter = (PointFunc<Point2>) filter;
      this.scale = 1f;
      setBackground(Color.WHITE);
      addKeyListener(new KeyAdapter()
      {
        @Override
        public void keyTyped(KeyEvent evt)
        {
          switch (evt.getKeyChar())
          {
            case '+':
              scale *= 1.1;
              repaint();
              break;

            case '-':
              scale /= 1.1;
              repaint();
              break;
          }
        }
      });
    }

    private Shape shape(Bounds2 bounds)
    {
      Point2 p = bounds.p1().mul(scale);
      Point2 s = bounds.size().mul(scale);

      return new Rectangle2D.Float(p.x, p.y, s.x, s.y);
    }

    private Shape shape(Point2 p)
    {
      float scaledX = p.x * scale;
      float scaledY = p.y * scale;
      return new Ellipse2D.Float(scaledX - 2, scaledY - 2, 4, 4);
    }

    @Override
    public void paint(Graphics g)
    {
      Graphics2D g2 = (Graphics2D) g;

      for (Quadtree.NodeData<?> node : qt)
      {
        Shape r = shape(node.bounds());

        g2.setColor(node.isEmpty() ? Color.GREEN : Color.ORANGE);
        g2.fill(r);
        g2.setColor(Color.BLACK);
        g2.draw(r);
    
      }
      // 2. Desenha as partículas aplicando dinamicamente o filtro do menu
      for (Quadtree.NodeData<?> node : qt)
      {
        for (Object obj : node)
        {
          Point2 p = (Point2) obj;

          if (filter != null && !filter.run(p))
          {
            continue; // Se não for da cor escolhida, salta e NÃO desenha na tela!
          }

          // Define a cor de desenho polimorficamente
          if (p instanceof lpoo.geom.Particle2)
          {
            g2.setColor(((lpoo.geom.Particle2) p).getColor());
          }
          else
          {
            g2.setColor(Color.BLACK); // Para Point2 padrão
          }

          g2.fill(shape(p));
        }
      }
    }
  }

} // QuadtreeViewer

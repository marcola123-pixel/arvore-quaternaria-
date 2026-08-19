package lpoo.geom;

import java.awt.Color;
/**
 *
 * @author Marcos Cairo, Jennyfer Sousa
 */
public final class Particle2 extends Point2
{
  public float vx;
  public float vy;
  private Color color;

  public Particle2()
  {
    super();
    this.color = Color.BLACK;
    this.vx = 0.0f;
    this.vy = 0.0f;
  }

  public Particle2(float x, float y, Color color)
  {
    super(x, y);
    this.vx = 0.0f;
    this.vy = 0.0f;
    this.color = color;
  }


  public Particle2(float x, float y, float vx, float vy, Color color)
  {
    super(x, y); 
    this.vx = vx;
    this.vy = vy;
    this.color = color;
  }

  public Particle2(Point2 p)
  {
    super(p);
    this.color = Color.BLACK;
    this.vx = 0.0f;
    this.vy = 0.0f;
  }

  public Particle2(Particle2 p)
  {
    super(p.x, p.y);
    vx = p.vx;
    vy = p.vy;
    this.color = p.color;
  }

  // Método (Getter) para obter a cor RGB do objeto
  public Color getColor()
  { 
    return this.color;
  }

  // Método (Setter) para alterar a cor RGB do objeto
  public void setColor(Color color)
  {
    this.color = color;
  }

  @Override
  public String toString()
  {
    return String.format("%s Velocidade: <%.2f,%.2f> Cor: [R:%d, G:%d, B:%d]",
     super.toString(), vx, vy, color.getRed(), color.getGreen(), color.getBlue());
  }

} // Particle2

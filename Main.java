import java.io.*;
import java.util.*;
import java.awt.Color;
import lpoo.geom.*;

/**
 *
 * @author Marcos Cairo, Jennyfer Sousa
 */
public class Main
{
  static Integer toInteger(String s)
  {
    return Integer.parseInt(s);
  }

  static float toFloat(String s)
  {
    return Float.parseFloat(s);
  }

  static Point2[] generatePointsFromFile(String filename)
    throws IOException
  {
    try (BufferedReader is = new BufferedReader(new FileReader(filename)))
    {
      StringTokenizer t = new StringTokenizer(is.readLine());
      Point2 s = new Point2(toFloat(t.nextToken()), toFloat(t.nextToken()));

      s.print("Domain size: ");

      int n = toInteger(is.readLine());
      Point2[] points = new Point2[n];

      for (int i = 0; i < n; i++)
      {
        t = new StringTokenizer(is.readLine());
        points[i] = new Point2(toFloat(t.nextToken()), toFloat(t.nextToken()));
      }
      Console.printf("%d points lidos com sucesso do arquivo\n", n);
      return points;
    }
  }

  static Particle2[] readParticlesFromFile(String filename)
    throws IOException
  {
    try(BufferedReader is = new BufferedReader(new FileReader(filename)))
    {
      StringTokenizer t = new StringTokenizer(is.readLine());
      Point2 domainSize = new Point2(toFloat(t.nextToken()), toFloat(t.nextToken()));
      domainSize.print("Domain size (Particles): ");

      int n = toInteger(is.readLine());
      Particle2[] particles = new Particle2[n];

      Random rand = new Random();
      Color[] coresDisponiveis = {Color.RED, Color.BLUE, Color.GREEN};

      for(int i = 0; i < n; i++)
      {
        t = new StringTokenizer(is.readLine());
        float x = toFloat(t.nextToken());
        float y = toFloat(t.nextToken());

        Color corSorteada = coresDisponiveis[rand.nextInt(coresDisponiveis.length)];

      particles[i] = new Particle2(x, y , corSorteada);
      }
      Console.printf("%d particulas lidas e coloridas com sucesso.\n", n);
      return particles;
    }
  }

  public static void main(String[] args)
  {
    try
    {
      Console.println(" SISTEMA DE BUSCA ESPACIAL QUADTREE ");

      String nomeArquivo = args.length == 0 ? Console.readString("Digite o nome do arquivo!") : args[0];
      
      char tipoDado = Console.readOption("Deseja carregar um ponto = 1 ou particula = 2?", "12");
      int limCadaNo = Console.readInt("Digite o limite máximo de pontos por nó da Quadtree");

      if(tipoDado == '1')
      {
        Point2[] points = generatePointsFromFile(nomeArquivo);
        Quadtree<Point2> qtree = new Quadtree<>(points, limCadaNo);
        Console.printf("Quadtree criada. Nós totais: %d, Nós folhas: %d\n", qtree.size(), qtree.leafCount());

        Point2 alvo = new Point2(200,200);
        int k = Console.readInt("Digite o valor de K para a busca no KNN");

        Console.println("\n Executando Busca KNN ");
        KNN<Point2> vizinhos = qtree.findNeighbors(alvo, k, null);
        for(KNN.Entry<Point2> entry : vizinhos.getEntries())
        {
          Console.printf("Pronto: %s | Distancia: %.2f\n", entry.getPoint(), entry.getDistance());
        }

        float raio = Console.readFloat("Digite o raio para a busca por raio");
        Console.println("\n Executando Busca por Raio ");
        long processados = qtree.forEachNeighbor(alvo, raio, (p) -> {Console.println("Dentro do raio: " + p); return true;}, null);
        Console.printf("Total de pontos encontrados no raio: %d\n", processados);

        new QuadtreeViewer(qtree, null);
      }
      else
      {
        Particle2[] particles = readParticlesFromFile(nomeArquivo);
        Quadtree<Particle2> qtree = new Quadtree<>(particles, limCadaNo);
        Console.printf("Quadtree de Particulas criada. Nos totais: %d, Nos folha: %d\n", qtree.size(), qtree.leafCount());

        Particle2 alvo = new Particle2(200, 200, 0.0f, 0.0f, Color.RED);
        

        Console.println("\n Escolha o filtro de cor para a busca:");
        Console.println("1 - Apenas VERMELHAS (RED)");
        Console.println("2 - Apenas AZUIS (BLUE)");
        Console.println("3 - Apenas VERDES (GREEN)");
        Console.println("4 - TODAS as cores (Sem filtro)");
        char opcaoCor = Console.readOption("Digite a opcao desejada", "1234");

        PointFunc<Particle2> filtroCor = null;

        if (opcaoCor == '1') {
          Console.println("\nConfigurando filtro Lambda para buscar APENAS particulas VERMELHAS...");
          filtroCor = (p) -> p.getColor().equals(Color.RED);
        } else if (opcaoCor == '2') {
          Console.println("\nConfigurando filtro Lambda para buscar APENAS particulas AZUIS...");
          filtroCor = (p) -> p.getColor().equals(Color.BLUE);
        } else if (opcaoCor == '3') {
          Console.println("\nConfigurando filtro Lambda para buscar APENAS particulas VERDES...");
          filtroCor = (p) -> p.getColor().equals(Color.GREEN);
        } else {
          Console.println("\nNenhum filtro aplicado. Buscando TODAS as particulas...");
        }

        int k = Console.readInt("Digite o valor de K para a busca KNN");
        KNN<Particle2> vizinhos = qtree.findNeighbors(alvo, k, filtroCor);
        
        Console.println("\n--- Resultado KNN ---");
        for (KNN.Entry<Particle2> entry : vizinhos.getEntries())
        {
          Console.printf("Particula: %s | Distancia: %.2f\n", entry.getPoint(), entry.getDistance());
        }

        float raio = Console.readFloat("Digite o raio de busca");
        Console.println("\n--- Resultado Busca por Raio ---");

        long processados = qtree.forEachNeighbor(alvo, raio, 
            (p) -> { Console.println("  Particula encontrada no raio: " + p); return true; }, filtroCor);
        Console.printf("Total de particulas processadas no raio: %d\n", processados);

        new QuadtreeViewer(qtree, filtroCor);
      }
    }
    catch (FileNotFoundException e)
    {
      Console.error("Arquivo não encontrado! Certifique-se de digitar o nome correto e que ele esteja na raiz do projeto.");
    }
    catch (Exception e)
    {
      Console.error(e.getMessage());
      e.printStackTrace();
    }
  }   
} // Main

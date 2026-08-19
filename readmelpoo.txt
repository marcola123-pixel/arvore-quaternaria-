UNIVERSIDADE FEDERAL DE MATO GROSSO DO SUL 
FACULDADE DE COMPUTAÇÃO 
LINGUAGEM DE PROGRAMAÇÃO ORIENTADA A OBJETOS (2026) 
PROFESSOR: PAULO A. PAGLIOSA  TRABALHO 2   
 
AUTORES:  
1. Jennyfer Sousa Magalhães - RGA: 202419040373 - Email: jennyfer.sousa@ufms.br 
2. Marcos Vinicius Moreira Cairo - RGA: 202419040675 - Email: marcos.cairo@ufms.br  
------------------------------------------------------------------------ 

Link para o vídeo: 
https://youtu.be/zmn4yhAp8J0?si=wKt4omEkbsbOivIs  


------------------------------------------------------------------------ 

Comando para executar o trabalho:
javac Main.java QuadtreeViewer.java lpoo/geom/*.java


java Main points.txt

------------------------------------------------------------------------ 

Atividades de programação:  

A1: Alterar o código em Quadtree.java para torná-la genérica     
Status: Completamente concluído.     
Descrição: A classe Quadtree foi adaptada para aceitar qualquer tipo genérico <P> que estenda a classe base Point2.  

A2: Escrever a classe KNN e os métodos de busca por raio e KNN     
Status: Completamente concluído.     
Descrição: Implementação completa da classe auxiliar KNN e dos métodos findNeighbors() e forEachNeighbor() na classe Quadtree conforme as especificações de projeto.  

A3: Estender Particle2 para conter atributo de cor RGB     
Status: Completamente concluído.     
Descrição: A classe Particle2 foi estendida para incorporar a propriedade de cor utilizando a classe java.awt.Color.  

A4: Estender a aplicação de teste em quadtree/Main.java     
Status: Completamente concluído.     
Descrição: A classe Main foi reestruturada utilizando a classe Console. O sistema permite ao usuário escolher entre processar Point2 ou Particle2. 
No caso de partículas, foram implementados filtros via  expressões Lambda para restringir as buscas por cores específicas (Vermelho, Azul, Verde) ou sem filtros, realizando tanto buscas KNN quanto buscas por raio de forma dinâmica.  

A5: Estender a classe QuadtreeViewer     
Status: Completamente concluído.     
Descrição: Integração básica realizada via chamada na interface visual
Projeto desenvolvido em Java com foco em algoritmos de caminhos mínimos aplicados a redes viárias reais da cidade de Fortaleza.O sistema realiza o carregamento de uma malha urbana em formato GraphML, representa o grafo em memória e executa algoritmos de roteamento para determinar a melhor rota entre pontos da cidade.


O objetivo deste projeto é estudar e comparar algoritmos de caminhos mínimos aplicados em redes reais de estradas, utilizando dados geográficos da cidade de Fortaleza.

O sistema permite:

carregar uma rede viária real;
representar ruas e cruzamentos como grafos;
calcular rotas entre dois pontos;
visualizar trajetos em mapa interativo;
comparar desempenho e comportamento de algoritmos de menor caminho.

Este projeto foi inspirado no artigo: Shortest Path Algorithms: An Evaluation using Real Road Networks
F. Benjamin Zhan e Charles E. Noon
Transportation Science, 1998.

O artigo realiza uma análise comparativa de diversos algoritmos de caminhos mínimos em redes reais de estradas, avaliando desempenho, estabilidade e eficiência computacional.

Tecnologias Utilizadas:
Java 17
JavaFX
Maven
GraphML
HTML + JavaScript
Estruturas de Dados
Grafos

Como Executar
Requisitos
Java JDK 17+
Maven

1: clonar o repositório
2: compilar com "mvn clean compile"
3: executar "mvn javafx:run"

Referência

ZHAN, F. Benjamin; NOON, Charles E.
Shortest Path Algorithms: An Evaluation using Real Road Networks.
Transportation Science, v. 32, n. 1, p. 65–73, 1998.

package org.example;

import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import java.io.File;

import java.util.*;

public class GraphMLParser {


    public static void parseGraphML(
            String arquivo,
            Map<Integer, List<Borda>> adjList,
            Set<Integer> nodes,
            Map<Integer, Coordenadas> coordenadas) {

        try {


            File inputFile = new File(arquivo);

            DocumentBuilderFactory dbFactory =
                    DocumentBuilderFactory.newInstance();

            DocumentBuilder dBuilder =
                    dbFactory.newDocumentBuilder();

            Document doc =
                    dBuilder.parse(inputFile);

            doc.getDocumentElement().normalize();

            System.out.println(
                    "Lendo GraphML..."
            );


            NodeList nodeList =
                    doc.getElementsByTagName("node");

            for (int i = 0;
                 i < nodeList.getLength();
                 i++) {

                org.w3c.dom.Node nodeXML =
                        nodeList.item(i);

                if (nodeXML.getNodeType()
                        == org.w3c.dom.Node.ELEMENT_NODE) {

                    Element element =
                            (Element) nodeXML;

                    String idStr =
                            element.getAttribute("id");


                    int id =
                            Integer.parseInt(
                                    idStr.replaceAll("[^0-9]", "")
                            );
                    nodes.add(id);

                    double lat = 0;
                    double lon = 0;

                    NodeList dataList =
                            element.getElementsByTagName("data");

                    for (int j = 0;
                         j < dataList.getLength();
                         j++) {

                        Element data =
                                (Element) dataList.item(j);

                        String key =
                                data.getAttribute("key");

                        String valor =
                                data.getTextContent();

                        if (key.equalsIgnoreCase("y")
                                || key.equalsIgnoreCase("lat")
                                || key.equalsIgnoreCase("d1")) {

                            lat = Double.parseDouble(valor);
                        }

                        if (key.equalsIgnoreCase("x")
                                || key.equalsIgnoreCase("lon")
                                || key.equalsIgnoreCase("d0")) {

                            lon = Double.parseDouble(valor);
                        }
                    }

                    coordenadas.put(
                            id,
                            new Coordenadas(lat, lon)
                    );

                    adjList.putIfAbsent(
                            id,
                            new ArrayList<>()
                    );
                }
            }

            System.out.println(
                    "Nós carregados: "
                            + nodes.size()
            );


            NodeList edgeList =
                    doc.getElementsByTagName("edge");

            int quantidadeArestas = 0;

            for (int i = 0;
                 i < edgeList.getLength();
                 i++) {

                org.w3c.dom.Node edgeXML =
                        edgeList.item(i);

                if (edgeXML.getNodeType()
                        == org.w3c.dom.Node.ELEMENT_NODE) {

                    Element edge =
                            (Element) edgeXML;

                    String sourceStr =
                            edge.getAttribute("source");

                    String targetStr =
                            edge.getAttribute("target");

                    int source =
                            Integer.parseInt(
                                    sourceStr.replaceAll("[^0-9]", "")
                            );

                    int target =
                            Integer.parseInt(
                                    targetStr.replaceAll("[^0-9]", "")
                            );

                    double peso = 1.0;


                    NodeList dataList =
                            edge.getElementsByTagName("data");

                    for (int j = 0;
                         j < dataList.getLength();
                         j++) {

                        Element data =
                                (Element) dataList.item(j);

                        String key =
                                data.getAttribute("key");

                        String valor =
                                data.getTextContent();

                        if (key.equalsIgnoreCase("length")
                                || key.equalsIgnoreCase("weight")
                                || key.equalsIgnoreCase("d2")) {

                            try {

                                peso =
                                        Double.parseDouble(valor);

                            } catch (Exception e) {

                                peso = 1.0;
                            }
                        }
                    }

                    adjList.putIfAbsent(
                            source,
                            new ArrayList<>()
                    );

                    adjList.get(source)
                            .add(new Borda(target, peso));

                    quantidadeArestas++;
                }
            }

            System.out.println(
                    "Arestas carregadas: "
                            + quantidadeArestas
            );

            System.out.println(
                    "GraphML carregado com sucesso!"
            );

        } catch (Exception e) {

            System.out.println(
                    "Erro ao ler GraphML!"
            );

            e.printStackTrace();
        }
    }
}
package org.example;

import javafx.application.Application;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import netscape.javascript.JSObject;

import java.io.InputStream;
import java.util.*;

public class Main extends Application {

    private final Map<Integer, List<Borda>> adjList =
            new HashMap<>();

    private final Map<Integer, Coordenadas> coordenadas =
            new HashMap<>();

    private final Set<Integer> nodes =
            new HashSet<>();


    public static void main(String[] args) {

        launch(args);
    }


    @Override
    public void start(Stage stage) {

        InputStream graphStream =
                getClass().getResourceAsStream(
                        "/fortaleza.graphml"
                );

        if (graphStream == null) {

            System.out.println(
                    "Erro ao carregar fortaleza.graphml"
            );

            return;
        }


        GraphMLParser.parseGraphML(
                graphStream,
                adjList,
                nodes,
                coordenadas
        );

        int n = nodes.size();

        System.out.println();

        System.out.println(
                "Quantidade de nós: "
                        + n
        );

        System.out.println(
                "Lista de adjacência: "
                        + adjList.size()
        );


        WebView webView =
                new WebView();

        WebEngine engine =
                webView.getEngine();



        String mapaURL =
                Objects.requireNonNull(
                        getClass().getResource(
                                "/Mapa.html"
                        )
                ).toExternalForm();

        engine.load(mapaURL);


        engine.getLoadWorker()
                .stateProperty()
                .addListener((obs,
                              oldState,
                              newState) -> {

                    if (newState ==
                            Worker.State.SUCCEEDED) {

                        System.out.println();

                        System.out.println(
                                "Mapa carregado!"
                        );

                        JSObject window =
                                (JSObject)
                                        engine.executeScript(
                                                "window"
                                        );

                        window.setMember(
                                "javaConnector",

                                new JavaConnector(
                                        adjList,
                                        coordenadas,
                                        n,
                                        engine
                                )
                        );

                        System.out.println(
                                "Java conectado ao JavaScript!"
                        );
                    }
                });


        BorderPane root =
                new BorderPane(webView);

        Scene scene =
                new Scene(
                        root,
                        1400,
                        900
                );


        stage.setTitle(
                "Sistema de Rotas - Fortaleza"
        );

        stage.setScene(scene);

        stage.setMaximized(true);

        stage.show();

        System.out.println();

        System.out.println(
                "Sistema iniciado com sucesso!"
        );
    }
}
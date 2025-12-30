package de.tub.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;

public class Aufgabe2 {
    public static void main(String[] args) throws Exception {
        homepage();
    }
    public static void homepage(){

        System.out.println("Wilkommen! Hier kannst du ein ein englisches Wort angeben und es wird dir automatisch eine " +
                "Übersetzung der Definition in der Sprache deiner Wahl ausgegeben.\n" +
                "Was möchtest du nachschlagen?\n" +
                "1. University\n" +
                "2. Dog\n" +
                "3, College\n" +
                "4. Eigenes Wort nachschlagen");
        int in = new Scanner(System.in).nextInt();

        switch (in){
            case 1 -> dictionaryAPI("University");
            case 2 -> dictionaryAPI("Dog");
            case 3 -> dictionaryAPI("College");
            default -> {
                System.out.println("Welches englische Wort möchtest du nachschlagen?");
                String word = new Scanner(System.in).next();
                dictionaryAPI(word);
            }
        }
    }




    public static void translateWord(String word, ArrayList<String> list){
        System.out.println("Auf welcher Sprache möchtest du dir die Definitionen von "+word+" ausgeben lassen?\n" +
                "1. Deutsch\n" +
                "2. Türkisch\n" +
                "3. Spanisch\n" +
                "4. Französisch\n" +
                "5. Italienisch");

        int in = new Scanner(System.in).nextInt();

        switch (in){
            case 1-> translationAPI(word,"de",list);
            case 2 -> translationAPI(word,"tr",list);
            case 3-> translationAPI(word,"es",list);
            case 4 -> translationAPI(word,"fr",list);
            case 5-> translationAPI(word,"it",list);
            default -> translationAPI(word,"de",list);
        }


    }


    @SneakyThrows
    public static void dictionaryAPI(String input){
        URI uri = new URI("https://api.dictionaryapi.dev/api/v2/entries/en/" + input);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        String jsonResponse = response.body();
//        System.out.println("Response: "+ jsonResponse);
        ArrayList<String> nomenDefinitionen = new ArrayList<>();
        ArrayList<String> verbenDefinitionen = new ArrayList<>();
        ArrayList<String> adjektivDefinitionen = new ArrayList<>();


        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonResponse);

        if (jsonNode.isArray() && jsonNode.size() > 0) {
            JsonNode meanings = jsonNode.get(0).path("meanings");

//            System.out.println(meanings);
            for (JsonNode meaning : meanings) {

                String wortart = meaning.path("partOfSpeech").asText();
                JsonNode definitionen = meaning.path("definitions");

                for (JsonNode definition : definitionen) {
                    if (wortart.equals("noun")){
                        nomenDefinitionen.add(definition.path("definition").asText());
                    } else if (wortart.equals("verb")) {
                        verbenDefinitionen.add(definition.path("definition").asText());
                    } else if (wortart.equals("adjective")) {
                        adjektivDefinitionen.add(definition.path("definition").asText());
                    }
                }
            }
        } else {
            System.out.println("No definitions found for the word: " + input);
            homepage();
        }

        System.out.println("Definitionen nach Nomen:");
        printArray(nomenDefinitionen);
        System.out.println();

        System.out.println("Definitionen nach Verb:");
        printArray(verbenDefinitionen);
        System.out.println();

        System.out.println("Definitionen nach Adjektiv:");
        printArray(adjektivDefinitionen);
        System.out.println();

        System.out.println("Welche Wortart möchtest du übersetzen lassen?\n" +
                "1. Nomen\n" +
                "2. Verben\n" +
                "3. Adjektive");

        int in = new Scanner(System.in).nextInt();
        switch (in){
            case 1-> translateWord(input,nomenDefinitionen);
            case 2-> translateWord(input,verbenDefinitionen);
            case 3-> translateWord(input,adjektivDefinitionen);
        }

    }

    public static void printArray(ArrayList<String> list){
        for (String current:list){
            System.out.println(current);
        }
    }


    @SneakyThrows
    public static void translationAPI(String input ,String uebersetzteSprache, ArrayList<String> definitionen){

        String originalSprache = "en";

        System.out.println("Übersetzte Definitionen von \""+ input+ "\":");
        int counter = 1;
        for (String current : definitionen){

            String definition = URLEncoder.encode(current, StandardCharsets.UTF_8);

            String url = "https://translate.googleapis.com/translate_a/single"
                    + "?client=gtx"
                    + "&sl=" + originalSprache
                    + "&tl=" + uebersetzteSprache
                    + "&dt=t"
                    + "&q=" + definition;
            URI uri2 = new URI(url);

            HttpClient client2 = HttpClient.newHttpClient();
            HttpRequest request2 = HttpRequest.newBuilder()
                    .uri(uri2)
                    .GET()
                    .build();

            HttpResponse<String> response2 = client2.send(request2, HttpResponse.BodyHandlers.ofString());

            String jsonResponse = response2.body();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonArray = mapper.readTree(jsonResponse);

            String translatedSentence = jsonArray.get(0).get(0).get(0).asText();

            System.out.println(counter++ + ". "+translatedSentence);
        }



    }
}

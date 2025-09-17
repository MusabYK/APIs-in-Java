package com.musappyk;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws IOException, InterruptedException, URISyntaxException {
        // creating request body
        Transcript transcript = new Transcript();
        transcript.setAudio_url("https://assembly.ai/wildfires.mp3");
        Gson gson = new Gson();
        String jsonRequest = gson.toJson(transcript);
        System.out.println(jsonRequest);
        // Create Post httpRequest
        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://api.assemblyai.com/v2/transcript"))
                .header("Authorization", Constants.API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(jsonRequest))
                .build();

        // Create http client
        HttpClient httpClient = HttpClient.newHttpClient();

        // sending http request from httpClient
        HttpResponse<String> postResponse = httpClient.send(postRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println(postResponse.body());
        // converting the body response to object
        transcript = gson.fromJson(postResponse.body(), Transcript.class);
        System.out.println("id: "+transcript.getId());

        // getting transcript
        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://api.assemblyai.com/v2/transcript/"+transcript.getId()))
                .header("Authorization", Constants.API_KEY)
                .GET()
                .build();
        // sending http request from httpClient
        while (true){
            HttpResponse<String> getResponse = httpClient.send(getRequest, HttpResponse.BodyHandlers.ofString());
            transcript = gson.fromJson(getResponse.body(), Transcript.class);
            System.out.println(transcript.getStatus());
            if ("completed".equals(transcript.getStatus()) || "eror".equals(transcript.getStatus())){
                break;
            }
            Thread.sleep(1000);
        }
        System.out.println("Transcription Completed!");
        System.out.println(transcript.getText());
    }
}
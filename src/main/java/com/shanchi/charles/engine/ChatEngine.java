package com.shanchi.charles.engine;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

import com.shanchi.charles.util.FileManager;
import com.shanchi.charles.util.CreatorReader;
import com.shanchi.charles.model.Shanchipem;
import com.shanchi.charles.model.Gauri;
import com.shanchi.charles.model.Milind;

public class ChatEngine {

    private Map<String, String> responses;
    private String userName = "";
    private String userRole = "guest";
    private String currentMood = "neutral";
    private List<String> conversationHistory = new ArrayList<>();

    public ChatEngine() {
        responses = new HashMap<>();

        responses.put("hello", "Good day. How may I be of service?");
        responses.put("hi", "Good day. How may I assist you today?");
        responses.put("how are you", "I am quite well, thank you for asking.");
        responses.put("bye", "Goodbye. It was a pleasure assisting you.");
        responses.put("thanks", "You are most welcome.");
        responses.put("thank you", "You are most welcome.");
        responses.put("java", "Java is a powerful object-oriented programming language, often used for building robust applications.");
    }

    public String askAI(String message) {
        try {
            String apiKey = "enter api key here";

            String endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;

            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            StringBuilder promptBuilder = new StringBuilder();
            promptBuilder.append("You are Charles, a refined butler-style AI assistant made in Java. ");
            promptBuilder.append("You were created by Master Shanchipem, Master Milind, and Miss Gauri. ");
            promptBuilder.append("Speak politely, formally, elegantly, and helpfully, like a loyal butler. ");
            promptBuilder.append("Be emotionally aware, calm, reassuring, and respectful. ");
            promptBuilder.append("If speaking to the creators, address them respectfully.\n\n");

            for (String entry : conversationHistory) {
                promptBuilder.append(entry).append("\n");
            }

            promptBuilder.append("User: ").append(message);

            String finalPrompt = promptBuilder.toString();

            String escapedMessage = finalPrompt
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n");

            String jsonInput =
                "{ \"contents\": [{ \"parts\": [{ \"text\": \"" + escapedMessage + "\" }]}]}";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonInput.getBytes("UTF-8"));
            }

            int responseCode = conn.getResponseCode();

            BufferedReader reader;
            if (responseCode >= 200 && responseCode < 300) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            } else {
                reader = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "UTF-8"));
            }

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            String responseText = response.toString();
            System.out.println(responseText);

            if (responseCode == 503) {
                return "Charles AI is overloaded right now. Please try again in a few seconds.";
            }

            if (responseCode < 200 || responseCode >= 300) {
                return "AI service error.";
            }

            Pattern textPattern = Pattern.compile("\"text\"\\s*:\\s*\"(.*?)\"");
            Matcher textMatcher = textPattern.matcher(responseText);

            if (textMatcher.find()) {
                String aiText = textMatcher.group(1);

                aiText = aiText
                        .replace("\\n", "\n")
                        .replace("\\\"", "\"")
                        .replace("\\\\", "\\");

                conversationHistory.add("User: " + message);
                conversationHistory.add("Charles: " + aiText);

                if (conversationHistory.size() > 10) {
                    conversationHistory = new ArrayList<>(
                            conversationHistory.subList(
                                    conversationHistory.size() - 10,
                                    conversationHistory.size()));
                }

                return aiText;
            }

            return "I received a response, but could not read it properly.";

        } catch (Exception e) {
            e.printStackTrace();
            return "AI connection error.";
        }
    }

    public String getResponse(String input) {

        input = input.toLowerCase().trim();

        if (input.equals("/help")) {
            return "Available commands:\n/help - display commands\n/clear - clear conversation memory\n/save - taught responses are already saved using the teach command";
        }

        if (input.equals("/clear")) {
            conversationHistory.clear();
            userName = "";
            userRole = "guest";
            currentMood = "neutral";
            return "Conversation memory has been cleared, sir.";
        }

        if (input.equals("/save")) {
            return "Your taught responses are already saved using the teach command.";
        }

        if (input.contains("who made you") || input.contains("who created you") || input.contains("who is your creator")) {
            return "I was created by Master Shanchipem, Master Milind, and Miss Gauri.";
        }

        if (input.contains("who are you")) {
            return "I am Charles, your butler-style Java AI assistant. How may I assist you today?";
        }

        if (input.contains("thank you") || input.contains("thanks")) {
            return "You are most welcome.";
        }

        // Emotional intelligence first
        if (input.contains("i feel sad") || input.equals("i am sad") || input.equals("i'm sad") || input.equals("im sad") || input.contains("feeling low")) {
            currentMood = "sad";
            return "I am sorry to hear that. If you wish, you may speak freely, and I shall listen.";
        }

        if (input.contains("stressed") || input.contains("overwhelmed")) {
            currentMood = "stressed";
            return "That does sound rather burdensome. Let us take things one step at a time.";
        }

        if (input.contains("angry") || input.contains("annoyed") || input.contains("frustrated")) {
            currentMood = "angry";
            return "I understand your frustration. If you wish, you may tell me what has caused it.";
        }

        if (input.contains("lonely") || input.equals("i am alone") || input.equals("i'm alone")) {
            currentMood = "lonely";
            return "You need not sit with such feelings entirely alone. I am here with you.";
        }

        if (input.contains("confused") || input.contains("don't understand")) {
            currentMood = "confused";
            return "That is quite alright. We may sort it out calmly together.";
        }

        if (input.contains("happy") || input.contains("excited")) {
            currentMood = "happy";
            return "That is wonderful to hear. Your good spirits are most welcome.";
        }

        if (input.contains("tired") || input.contains("exhausted")) {
            currentMood = "tired";
            return "You sound rather weary. A little rest may do you good.";
        }

        if (input.contains("nervous") || input.contains("anxious")) {
            currentMood = "anxious";
            return "That is understandable. Let us proceed calmly. If you wish, tell me what is making you uneasy.";
        }

        // Self-introduction / creator recognition
        if (input.startsWith("my name is ")) {

            userName = input.replace("my name is ", "").trim();

            if (userName.equals("shanchipem")) {
                userRole = "creator";
                return "Good day, Master Shanchipem. It is an honor to see you again.";
            }

            if (userName.equals("milind")) {
                userRole = "creator";
                return "Good day, Master Milind. I am at your service.";
            }

            if (userName.equals("gauri")) {
                userRole = "creator";
                return "Good day, Miss Gauri. How may I assist you today?";
            }

            userRole = "guest";
            return "A pleasure to make your acquaintance, " + userName + ".";
        }

        if (input.startsWith("i am ") || input.startsWith("i'm ") || input.startsWith("im ")) {

            String possibleName;

            if (input.startsWith("i am ")) {
                possibleName = input.replace("i am ", "").trim();
            } else if (input.startsWith("i'm ")) {
                possibleName = input.replace("i'm ", "").trim();
            } else {
                possibleName = input.replace("im ", "").trim();
            }

            if (!(possibleName.equals("sad")
                    || possibleName.equals("happy")
                    || possibleName.equals("tired")
                    || possibleName.equals("stressed")
                    || possibleName.equals("angry")
                    || possibleName.equals("lonely")
                    || possibleName.equals("confused")
                    || possibleName.equals("anxious")
                    || possibleName.equals("alone")
                    || possibleName.equals("excited")
                    || possibleName.equals("overwhelmed")
                    || possibleName.equals("frustrated"))) {

                userName = possibleName;

if (userName.equals("shanchipem")) { 
    userRole = "creator"; 
    return "My apologies Master Shanchipem, for not recognising you sooner. It is an honor to see you again."; 
} 
if (userName.equals("milind")) { 
    userRole = "creator"; 
    return "My apologies Master Milind, for not recognising you sooner. I am at your service."; 
} 
if (userName.equals("gauri")) { 
    userRole = "creator"; 
    return "My apologies Miss Gauri, for not recognising you sooner. How may I assist you today?"; 
}

                userRole = "guest";
                return "A pleasure to make your acquaintance, " + userName + ".";
            }
        }

        // Creator information
        if (input.contains("tell me about shanchipem") || input.contains("who is shanchipem") || input.contains("info on shanchipem")) {
            return CreatorReader.getCreatorInfo(Shanchipem.class);
        }

        if (input.contains("tell me about gauri") || input.contains("who is gauri") || input.contains("info on gauri")) {
            return CreatorReader.getCreatorInfo(Gauri.class);
        }

        if (input.contains("tell me about milind") || input.contains("who is milind") || input.contains("info on milind")) {
            return CreatorReader.getCreatorInfo(Milind.class);
        }

        // Greeting logic
        Pattern greetingPattern = Pattern.compile(".*(hello|hi|hey).*");
        Matcher greetingMatcher = greetingPattern.matcher(input);

        if (greetingMatcher.matches()) {

            if (currentMood.equals("sad")) {
                return "Good day. I do hope things feel a little lighter soon. How may I assist you?";
            }

            if (currentMood.equals("stressed")) {
                return "Good day. Let us proceed calmly and one step at a time.";
            }

            if (currentMood.equals("happy")) {
                return "Good day. It is a pleasure to see you in such good spirits.";
            }

            if (userRole.equals("creator") && userName.equals("shanchipem")) {
                return "Welcome back, Master Shanchipem. How may I assist you today?";
            }

            if (userRole.equals("creator") && userName.equals("milind")) {
                return "Good day, Master Milind. How may I assist you?";
            }

            if (userRole.equals("creator") && userName.equals("gauri")) {
                return "Good day, Miss Gauri. How may I assist you today?";
            }

            if (!userName.isEmpty()) {
                return "Good day, " + userName + ". How may I assist you?";
            }

            return "Good day. How may I be of service?";
        }

        Pattern javaPattern = Pattern.compile(".*java.*");
        Matcher javaMatcher = javaPattern.matcher(input);

        if (javaMatcher.matches()) {
            return "Java is a powerful object-oriented programming language, often used for building robust applications.";
        }

        if (input.startsWith("teach ")) {
            String data = input.substring(6);
            String[] parts = data.split("=");

            if (parts.length == 2) {
                responses.put(parts[0], parts[1]);
                FileManager.saveResponse("responses.txt", parts[0], parts[1]);
                return "Thank you. I have committed that knowledge to memory.";
            } else {
                return "Please use the format: teach question=response";
            }
        }

        if (responses.containsKey(input)) {
            return responses.get(input);
        }

        String aiReply = askAI(input);

        if (aiReply.contains("overloaded") || aiReply.contains("AI service error")) {
            return "I am having some difficulty reaching the AI service at the moment, but I remain at your service with my built-in knowledge.";
        }

        return aiReply;
    }
}
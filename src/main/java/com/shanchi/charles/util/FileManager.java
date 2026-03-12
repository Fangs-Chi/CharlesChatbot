package com.shanchi.charles.util;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class FileManager {

    public static Map<String,String> loadResponses(String filename){

        Map<String,String> responses = new HashMap<>();

        try{

            BufferedReader reader = new BufferedReader(new FileReader(filename));

            String line;

            while((line = reader.readLine()) != null){

                String[] parts = line.split("=");

                if(parts.length == 2){
                    responses.put(parts[0].toLowerCase(), parts[1]);
                }

            }

            reader.close();

        }catch(IOException e){

            System.out.println("Error reading file");

        }

        return responses;

    }
public static void saveResponse(String filename, String key, String value){

    try{

        FileWriter writer = new FileWriter(filename, true);

        writer.write(key + "=" + value + "\n");

        writer.close();

    }catch(IOException e){

        System.out.println("Error writing to file");

    }

}
}
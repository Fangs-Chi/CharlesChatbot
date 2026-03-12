package com.shanchi.charles.util;

import java.io.FileWriter;
import java.io.IOException;

public class ChatLogger {

    public static void log(String message){

        try{

            FileWriter writer = new FileWriter("chatlog.txt", true);

            writer.write(message + "\n");

            writer.close();

        }catch(IOException e){

            System.out.println("Logging error");

        }

    }

}
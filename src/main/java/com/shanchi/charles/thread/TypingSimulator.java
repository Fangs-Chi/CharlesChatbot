package com.shanchi.charles.thread;

public class TypingSimulator extends Thread {

    public void run() {

        try {

            Thread.sleep(1000);

        } catch (InterruptedException e) {

            e.printStackTrace();

        }

    }

}
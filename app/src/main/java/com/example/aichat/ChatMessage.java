package com.example.aichat;

public class ChatMessage {
    private String text;
    public Boolean isUser;
    public ChatMessage(String text, Boolean isUser){
        this.text=text;
        this.isUser=isUser;
    }

    public String getText() {return text;}
    public boolean getIsUser() {return isUser;}
}

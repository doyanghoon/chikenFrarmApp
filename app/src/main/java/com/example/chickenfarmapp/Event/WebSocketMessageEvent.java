package com.example.chickenfarmapp.Event;


public class WebSocketMessageEvent {
    private String message;
    private String type; // "properties" 或 "events"

    public WebSocketMessageEvent(String message, String type) {
        this.message = message;
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }
}

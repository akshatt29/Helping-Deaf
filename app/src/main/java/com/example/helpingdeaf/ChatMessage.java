package com.example.helpingdeaf;

public class ChatMessage {
    public static final int TYPE_USER = 0;
    public static final int TYPE_BOT  = 1;

    private final String message;
    private final int    type;
    private String       imageUrl;     // URL to load image from
    private String       imageLink;    // URL to open when image is tapped

    public ChatMessage(String message, int type) {
        this.message   = message;
        this.type      = type;
        this.imageUrl  = null;
        this.imageLink = null;
    }

    public ChatMessage(String message, int type, String imageUrl, String imageLink) {
        this.message   = message;
        this.type      = type;
        this.imageUrl  = imageUrl;
        this.imageLink = imageLink;
    }

    public String  getMessage()   { return message;   }
    public int     getType()      { return type;       }
    public String  getImageUrl()  { return imageUrl;   }
    public String  getImageLink() { return imageLink;  }
    public boolean hasImage()     { return imageUrl != null && !imageUrl.isEmpty(); }
}
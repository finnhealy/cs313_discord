package src;

public class ColorRequest { // simple class uses to store color changes for the colourchangehandler class
    public int  chatroom;
    public String color;
    public ColorRequest(int chatroom, String color) { // chatroom, color
        this.chatroom = chatroom;
        this.color = color;
    }

    public int getChatroom(){
        return chatroom;
    }

    public String getColor(){
        return color;
    }
}
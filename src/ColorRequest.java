package src;

public class ColorRequest {
    public int  x;
    public String y;
    public ColorRequest(int x, String y) {
        this.x = x;
        this.y = y;
    }

    public int getChatroom(){
        return x;
    }

    public String getColor(){
        return y;
    }
}
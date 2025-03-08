package src;

import java.io.PrintWriter;
import java.util.Arrays;

public class Poll {
    private String[] options;
    private int[] votes;
    private String text;
    private String pollID;
    public Poll(String text, String[] options, int[] votes){
        this.text = text;
        this.options = options;
        this.votes = votes;
    }
    public Poll(String textRepresentation){
        ReadPoll(textRepresentation);
    }

    public static void ReadPoll(String textRepresentation){
        textRepresentation = textRepresentation.substring(5);
        String[] parts = textRepresentation.split("}");
        parts[0] = parts[0].substring(1);
        parts[1] = parts[1].substring(1);
        parts[2] = parts[2].substring(1);
        parts[3] = parts[3].substring(1);

        System.out.println(Arrays.toString(parts));
    }

    public void WritePoll(){
        String message = "//P->{%s}{%s}{%s}{%s}";
        // {ID}{Text}{Options}{Votes}
    }

    public static void main(String[] args){
        ReadPoll( "//P->{ID}{text}{Options}{Votes}");
    }

}

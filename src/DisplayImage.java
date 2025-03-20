package src;
import java.awt.FlowLayout;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;



public class DisplayImage {

    public static void main(String args[]) throws IOException{
        DisplayImage image = new DisplayImage(args[0]); // simple class to display an image main method here can be used to test in isolation
    }

    public DisplayImage(String filename) {
        try{
            BufferedImage image = ImageIO.read(new File(filename)); // take in a filepath and display it in a jframe
            JFrame frame = new JFrame();
            ImageIcon icon = new ImageIcon(image);
            frame.setSize(image.getWidth(),image.getHeight());
            frame.setLayout(new FlowLayout());
            JLabel label = new JLabel();

            label.setIcon(icon);
            frame.add(label);
            frame.setVisible(true);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // dispose on close means the thread exits but not the overall program.
        }catch(Exception e){
            System.out.println(e.getMessage());
        }

    }
}
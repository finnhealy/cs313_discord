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
        DisplayImage image = new DisplayImage(args[0]);
    }

    public DisplayImage(String filename) {
        try{
            BufferedImage image = ImageIO.read(new File(filename));
            JFrame frame = new JFrame();
            ImageIcon icon = new ImageIcon(image);
            frame.setSize(image.getWidth(),image.getHeight());
            frame.setLayout(new FlowLayout());
            JLabel label = new JLabel();

            label.setIcon(icon);
            frame.add(label);
            frame.setVisible(true);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }

    }
}
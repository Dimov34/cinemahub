package app;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;

public class Images {

    public static ImageIcon load(String path, int w, int h) {
        URL url = Images.class.getResource("/images/" + path);
        if (url == null) {
            return null;
        }
        Image img = new ImageIcon(url).getImage();
        return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }

    public static ImageIcon poster(String fileName, int w, int h) {
        ImageIcon icon = null;
        if (fileName != null && !fileName.isBlank()) {
            icon = load("posters/" + fileName, w, h);
        }
        if (icon == null) {
            icon = load("no_poster.jpg", w, h);
        }
        return icon;
    }

    public static Image appIcon() {
        URL url = Images.class.getResource("/images/logo.png");
        if (url == null) {
            return null;
        }
        return new ImageIcon(url).getImage();
    }
}
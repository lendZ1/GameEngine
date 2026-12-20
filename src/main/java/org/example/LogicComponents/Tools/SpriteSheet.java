package org.example.LogicComponents.Tools;

import org.example.Enums.State;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL12;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import javax.imageio.ImageIO;

import static org.lwjgl.opengl.GL11C.*;

public class SpriteSheet {

    private static final int BYTES_PER_PIXEL = 4;//3 for RGB, 4 for RGBA
    private BufferedImage spriteSheet;
    private SpriteSheetMetaData metaData;

    //used to check if the state cahnges and imageindex need to be reset
    private State currentState;

    //key is the state, value is a list of texture IDs for the images corresponding to that state
    private HashMap<State, ArrayList<Integer>> images;

    int currentImageIndex=0;

    //number of ticks between each sprite change, can be adjusted to make the animation faster or slower
    int ticksBetweenSpriteChange=15;
    int tickCounter=0;

    public SpriteSheet(String path) throws IOException {
        metaData=Tools.parseSpriteMetadata(path);

        this.spriteSheet = loadImage(metaData.path);
        images = new HashMap<>();
        for (State state : State.values()) {
            images.put(state, new ArrayList<>());
        }

        defineImages();
    }

    public BufferedImage getSprite(int x, int y, int width, int height) {
        if (spriteSheet == null) {
            throw new IllegalStateException("Sprite sheet not loaded.");
        }
        return spriteSheet.getSubimage(x, y, width, height);
    }

    //uses metadata to define the different prites in the image
    private void defineImages() {
        for (SpriteMetaData spriteData : metaData.sprites) {
            int x = spriteData.startX;
            int y = spriteData.startY;
            int width =spriteData.width;
            int height = spriteData.height;
            BufferedImage sprite = getSprite(x, y, width, height);
            int textureID = loadTexture(sprite);

            if (images.containsKey(spriteData.state)){
                images.get(spriteData.state).add(textureID);
            } else {
                images.put(spriteData.state, new ArrayList<>());
                images.get(spriteData.state).add(textureID);
            }

        }
    }

    //returns the textureID of the image that is to be drawn for each update
    public Integer getCurrentImage(State state){
        if (tickCounter>=ticksBetweenSpriteChange){
            tickCounter=0;
            currentImageIndex++;
        } else {
            tickCounter++;
        }
        if (currentState != state){
            currentState = state;
            currentImageIndex=0;
        }
        if (currentImageIndex>=images.get(state).size()){
            currentImageIndex=0;
        }
        int image=images.get(state).get(currentImageIndex);
        //System.out.println("TickCounter" + tickCounter + "currentImageIndex: " + currentImageIndex + " state: " + state + " image: " + image);
        return image;
    }

    public boolean notEmpty(State state){
        boolean notEmpty = images.containsKey(state) && !images.get(state).isEmpty();
        //System.out.println(notEmpty + " " + images.get(state)+ "state: " + state);
        return notEmpty;
    }


    private static BufferedImage loadImage(String loc)
    {
        try {
            return ImageIO.read(new File(loc));
        } catch (IOException e) {
            //Error Handling Here
        }
        return null;
    }


    public static int loadTexture(BufferedImage image){

        int[] pixels = new int[image.getWidth() * image.getHeight()];
        image.getRGB(0, 0, image.getWidth(), image.getHeight(), pixels, 0, image.getWidth());

        ByteBuffer buffer = BufferUtils.createByteBuffer(image.getWidth() * image.getHeight() * BYTES_PER_PIXEL); //4 for RGBA, 3 for RGB

        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int pixel = pixels[y * image.getWidth() + x];
                buffer.put((byte) ((pixel >> 16) & 0xFF));     // Red component
                buffer.put((byte) ((pixel >> 8) & 0xFF));      // Green component
                buffer.put((byte) (pixel & 0xFF));               // Blue component
                buffer.put((byte) ((pixel >> 24) & 0xFF));    // Alpha component. Only for RGBA
            }
        }

        buffer.flip(); //FOR THE LOVE OF GOD DO NOT FORGET THIS

        // You now have a ByteBuffer filled with the color data of each pixel.
        // Now just create a texture ID and bind it. Then you can load it using
        // whatever OpenGL method you want, for example:

        int textureID = glGenTextures(); //Generate texture ID
        glBindTexture(GL_TEXTURE_2D, textureID); //Bind texture ID

        //Setup wrap mode
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);

        //Setup texture scaling filtering
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);

        //Send texel data to OpenGL
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, image.getWidth(), image.getHeight(), 0, GL_RGBA, GL_UNSIGNED_BYTE, buffer);

        //Return the texture ID so we can bind it later again
        return textureID;
    }

}



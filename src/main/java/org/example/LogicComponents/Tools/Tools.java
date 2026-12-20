package org.example.LogicComponents.Tools;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

import org.example.Enums.State;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Tools {
    public static HashMap<String, Object> jsonReader(String path) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        return mapper.readValue(new File(path), new TypeReference<HashMap<String, Object>>() {});
    }

    public static SpriteSheetMetaData parseSpriteMetadata(String path) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(new File(path), SpriteSheetMetaData.class);
    }
}

class SpriteSheetMetaData{
    public String name;
    public String path;
    public ArrayList<SpriteMetaData> sprites;
}

class SpriteMetaData{
    public State state;
    public int startX;
    public int startY;
    public int width;
    public int height;

    @JsonSetter("state")
    public void setState(String state) {
        this.state = State.valueOf(state.toUpperCase().replace('-', '_'));
    }

    @JsonSetter("top_left")
    public void setTopLeft(int[] topLeft) {
        this.startX = topLeft[0];
        this.startY = topLeft[1];
    }

    @JsonSetter("bottom_right")
    public void setDimensions(int[] bottomRight) {
        this.width=bottomRight[0]-startX;
        this.height=bottomRight[1]-startY;
    }
}
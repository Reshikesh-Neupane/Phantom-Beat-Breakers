package edu.cornell.cis3152.phantom_beat_breakers;

import com.badlogic.gdx.files.FileHandle;

import java.util.HashMap;
import java.util.Map;


public class SaveHandler {

    FileHandle file;

    private static final String defaults =
        "FirstLaunch , 1 \nLatency , 0 \nFirstLevelClear , 0 \nMusicVolume , 1.0 \nSfxVolume , 1.0 \nUp , 19 \nDown , 20 \nLeft , 21 \nRight , 22 \nDash , 54 \nCounter , 52";

    HashMap<String, String> map;
    public SaveHandler(FileHandle file) {
        this.file = file;

    }

    public void read(){
        map = new HashMap<>();
        if (!file.exists()) {
            writeDefaults();
        }
        String str = file.readString();
        for (String cur : str.split("\n")) {
            String[] current = cur.split(",");
            map.put(current[0].strip(), current[1].strip());
        }
    }

    public void writeToKey(String key, String element){
        map.put(key, element);
    }

    public String get(String key) {
        String result = map.get(key);
        if (result == null) {
            writeDefaults();
            read();
        }
        return map.get(key);
    }

    public void finish(){
        StringBuilder temp = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry: map.entrySet()) {
            if (first) {
                temp.append(entry.getKey()).append(" , ").append(entry.getValue());
                first = false;
            } else {
                temp.append("\n").append(entry.getKey()).append(" , ").append(entry.getValue());
            }
        }
        file.writeString(temp.toString(), false);
    }

    public Map<String, String> getMap() {
        return map;
    }

    public void writeDefaults(){
        file.writeString(defaults, false);
    }

    public void clear(){
        file.delete();
    }

}

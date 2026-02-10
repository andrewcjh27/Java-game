package core;

import javax.sound.sampled.*;
import java.io.File;

public class Audio {
    private Clip clip;

    public Audio(String currFile) {
        try {
            AudioInputStream curr = AudioSystem.getAudioInputStream(new File(currFile));
            clip = AudioSystem.getClip();
            clip.open(curr);
        }
        catch (Exception e) {
            System.out.println("Error loading audio: " + currFile);
        }
    }

    public void play() {
        if (clip == null) {
            return;
        }
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    public void loop() {
        if (clip == null) {
            return;
        }
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void stop() {
        if (clip != null) {
            clip.stop();
        }
    }
}

package net.eseption.unlimited_blade_works.data.chant;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ChantSession {

    private String[] chants;

    private int currentLine;
    private int lineTimer;
    private final int maxLineTime;

    private int inactivityTimer;
    private final int maxPauseTime;

    private boolean holdingKey = false;
    private boolean chanting = true;
    private boolean completed = false;


    public ChantSession(String[] chant, int maxLineTime, int maxPauseTime) {
        this.chants = chant;
        this.maxLineTime = maxLineTime;
        this.maxPauseTime = maxPauseTime;

        this.lineTimer = 5;
    }

    public void updateTick(ServerPlayer caster) {

        if (holdingKey) {

            //decrements timer and resets inactivity tracker
            lineTimer--;
            inactivityTimer = 0;

            //logic for chant completion
            if (lineTimer <= 0) {

                //chats to nearby, current chant line
                caster.level().players().forEach(p ->
                        p.displayClientMessage(Component.literal(chants[currentLine]), true));

                currentLine++;

                //safety over check for chant completion
                if (currentLine >= chants.length) {
                    completed = true;
                    chanting = false;
                }

                lineTimer = maxLineTime;
            }


        //logic for chant pausing
        } else {
           inactivityTimer++;

           //safety over check
           if (inactivityTimer >= maxPauseTime) {
               chanting = false;
           }
        }
    }

    public void setHoldingKey(boolean holdingKey) {
        this.holdingKey = holdingKey;
    }

    public boolean isChanting() {
        return chanting;
    }

    public boolean isCompleted() {
        return completed;
    }
}


/* holding key?
    yes
        inactivity = 0

        line timer--

        if line timer == 0
            say next line
            particles
            reset line timer

    no
        inactivity++

        if inactivity > MAX_PAUSE
            cancel chant

 */
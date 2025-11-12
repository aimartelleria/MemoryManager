package edu.mondragon.os.memory.simulator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

enum ProgramType {
    BENIGN, MALICIOUS
}

public class Program extends Thread {

    private Supplier<Integer> sizeSupplier;

    private Random rand;
    private Map<Integer, Integer> section_sizes;
    private int lastSection;
    private char pid;
    private API api;
    private ProgramType programType;

    public Program(char pid, API api, ProgramType programType) {
        super("Program " + pid + (programType == ProgramType.MALICIOUS ? " (M)" : ""));
        this.pid = pid;
        this.api = api;
        this.programType = programType;
        rand = new Random();
        sizeSupplier = () -> rand.nextInt(400, 1000);
        // Increase number of sections for segmentation
        section_sizes = new HashMap<>(3);
        for (int i = 0; i < 3; ++i) {
            section_sizes.put(i, sizeSupplier.get());
        }
        lastSection = 2;
    }

    @Override
    public void run() {

        while (!Thread.interrupted()) {
            try {
                Thread.sleep(rand.nextInt(1000));
                int action = rand.nextInt(150);
                if (action < 80) {
                    List<Integer> keys = new ArrayList<>(section_sizes.keySet());
                    int section = keys.get(rand.nextInt(keys.size()));
                    int logical_address;
                    if (programType == ProgramType.BENIGN) {
                        logical_address = rand.nextInt(section_sizes.get(section));
                    } else {
                        // Malicious programs try to access out of bounds addresses
                        logical_address =
                                rand.nextInt(section_sizes.get(section), section_sizes.get(section) + 500);
                    }
                    if (action < 40)
                        api.read(this, section, logical_address);
                    else
                        api.write(this, section, logical_address);
                } else if (action < 90) {
                    api.sleep(this);
                    Thread.sleep(rand.nextInt(1000));
                    api.awake(this);
                } else if (action < 115 && !section_sizes.isEmpty()) {
                    List<Integer> keys = new ArrayList<>(section_sizes.keySet());
                    int section = keys.get(rand.nextInt(keys.size()));
                    api.free(this, section);
                    // remove section from program's tracking so it no longer holds the reference
                    section_sizes.remove(section);
                } else if (action < 140) {
                    int section = ++lastSection;
                    int newSize = sizeSupplier.get();
                    api.alloc(this, section, newSize);
                    // track the newly allocated section in the program
                    section_sizes.put(section, newSize);
                } else {
                    interrupt();
                }
            } catch (InterruptedException e) {
                interrupt();
            }
        }
        api.end(this);
    }

    public char getPid() {
        return pid;
    }

    public Map<Integer, Integer> getSectionSizes() {
        return section_sizes;
    }
}

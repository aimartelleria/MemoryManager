package edu.mondragon.os.memory.simulator;

<<<<<<< HEAD
import java.util.Random;
=======
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;
>>>>>>> 09e635e (add dynamic memory)

enum ProgramType {
    BENIGN, MALICIOUS
}

<<<<<<< HEAD

public class Program extends Thread {

    private Random rand;
    private int section_sizes[];
=======
public class Program extends Thread {

    private Supplier<Integer> sizeSupplier;

    private Random rand;
    private Map<Integer, Integer> section_sizes;
    private int lastSection;
>>>>>>> 09e635e (add dynamic memory)
    private char pid;
    private API api;
    private ProgramType programType;

    public Program(char pid, API api, ProgramType programType) {
        super("Program " + pid + (programType == ProgramType.MALICIOUS ? " (M)" : ""));
        this.pid = pid;
        this.api = api;
        this.programType = programType;
        rand = new Random();
<<<<<<< HEAD
        // Increase number of sections for segmentation
        section_sizes = new int[1];
        section_sizes[0] = rand.nextInt(400, 1000);
=======
        sizeSupplier = () -> rand.nextInt(400, 1000);
        // Increase number of sections for segmentation
        section_sizes = new HashMap<>(3);
        for (int i = 0; i < 3; ++i) {
            section_sizes.put(i, sizeSupplier.get());
        }
        lastSection = 2;
>>>>>>> 09e635e (add dynamic memory)
    }

    @Override
    public void run() {

        while (!Thread.interrupted()) {
            try {
                Thread.sleep(rand.nextInt(1000));
<<<<<<< HEAD
                int action = rand.nextInt(100);
                if (action < 80) {
                    int section = rand.nextInt(section_sizes.length);
                    int logical_address;
                    if (programType == ProgramType.BENIGN) {
                        logical_address = rand.nextInt(section_sizes[section]);
                    } else {
                        // Malicious programs try to access out of bounds addresses
                        logical_address =
                                rand.nextInt(section_sizes[section], section_sizes[section] + 500);
=======
                int action = rand.nextInt(150);
                if (action < 80) {
                    int section = rand.nextInt(section_sizes.size());
                    int logical_address;
                    if (programType == ProgramType.BENIGN) {
                        logical_address = rand.nextInt(section_sizes.get(section));
                    } else {
                        // Malicious programs try to access out of bounds addresses
                        logical_address =
                                rand.nextInt(section_sizes.get(section), section_sizes.get(section) + 500);
>>>>>>> 09e635e (add dynamic memory)
                    }
                    if (action < 40)
                        api.read(this, section, logical_address);
                    else
                        api.write(this, section, logical_address);
                } else if (action < 90) {
                    api.sleep(this);
                    Thread.sleep(rand.nextInt(1000));
                    api.awake(this);
<<<<<<< HEAD
=======
                } else if (action < 115 && !section_sizes.isEmpty()) {
                    List<Integer> keys = new ArrayList<>(section_sizes.keySet());
                    int section = keys.get(rand.nextInt(keys.size()));
                    api.free(this, section);
                } else if (action < 140) {
                    int section = ++lastSection;
                    api.alloc(this, section, sizeSupplier.get());
>>>>>>> 09e635e (add dynamic memory)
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

<<<<<<< HEAD
    public int[] getSectionSizes() {
=======
    public Map<Integer, Integer> getSectionSizes() {
>>>>>>> 09e635e (add dynamic memory)
        return section_sizes;
    }
}

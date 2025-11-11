package edu.mondragon.os.memory.simulator;

public class MemoryManager {

    private Memory mainMemory;
    private Memory secondaryMemory;
    // TODO: Your code goes here.

    public MemoryManager(Memory mainMemory, Memory secondaryMemory) {

        this.mainMemory = mainMemory;
        this.secondaryMemory = secondaryMemory;

        // TODO: Your code goes here.
    }

    public synchronized void start(Program program) throws MemoryException, MemoryManagerException {

        // TODO: Your code goes here.
    }

    public synchronized void write(Program program, int section, int logical_address)
            throws MemoryException, MemoryManagerException {

        // TODO: Your code goes here.
    }

    public synchronized void read(Program program, int section, int logical_address)
            throws MemoryException, MemoryManagerException {

        // TODO: Your code goes here.
    }

    public void free(Program program, int section) throws MemoryException, MemoryManagerException {
        // TODO Auto-generated method stub
    }

    public void alloc(Program program, int section, int size) throws MemoryException, MemoryManagerException {
        // TODO Auto-generated method stub
    }

    public synchronized void sleep(Program program) throws MemoryException, MemoryManagerException {

        // TODO: Your code goes here.
    }

    public synchronized void awake(Program program) throws MemoryException, MemoryManagerException {

        // TODO: Your code goes here.
    }

    public synchronized void end(Program program) throws MemoryException, MemoryManagerException {

        // TODO: Your code goes here.
    }
}

package edu.mondragon.os.memory.simulator;

public class MemoryManager {

    private Memory mainMemory;
<<<<<<< HEAD
    // private Memory secondaryMemory;
=======
    private Memory secondaryMemory;
>>>>>>> 09e635e (add dynamic memory)
    // TODO: Your code goes here.

    public MemoryManager(Memory mainMemory, Memory secondaryMemory) {

        this.mainMemory = mainMemory;
<<<<<<< HEAD
        // secondaryMemory = secondaryMemory;
=======
        this.secondaryMemory = secondaryMemory;
>>>>>>> 09e635e (add dynamic memory)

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

<<<<<<< HEAD
=======
    public void free(Program program, int section) throws MemoryException, MemoryManagerException {
        // TODO Auto-generated method stub
    }

    public void alloc(Program program, int section, int size) throws MemoryException, MemoryManagerException {
        // TODO Auto-generated method stub
    }

>>>>>>> 09e635e (add dynamic memory)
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

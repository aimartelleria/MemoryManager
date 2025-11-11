package edu.mondragon.os.memory.simulator;

public interface API {

    public void write(Program program, int section, int logical_address);

    public void read(Program program, int section, int logical_address);

<<<<<<< HEAD
=======
    public void alloc(Program program, int section, int size);

    public void free(Program program, int section);

>>>>>>> 09e635e (add dynamic memory)
    public void sleep(Program program);

    public void awake(Program program);

    public void end(Program program);

}

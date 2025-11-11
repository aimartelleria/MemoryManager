# Homework 3: Memory management

Form teams of 5 or 6 students to implement the memory manager (`MemoryManager.java`) for the simulator.

## Deliverables

- Upload the implemented `MemoryManager.java` (and any additional classes) to MUdle.
- Perform a final presentation demonstrating your algorithm's strengths and weaknesses

## Constraints

- If you want to modify any of the provided classes (apart from `MemoryManager.java`), inform the instructor.
- Only one version of the solution may be submitted.
- Programs (threads) are not allowed to enter the WAITING state. This implies that the use of acquire/wait/await (or similar blocking synchronization operations) is not permitted.
- You cannot catch MemoryExceptions; you must prevent them from occurring.

## Grade

You will be graded according to the complexity level achieved by your memory manager:

- Level 1: Implement a basic algorithm to allocate memory for programs. Memory access must be protected so that each program cannot access memory allocated for others. You will need a logical-to-physical address mapping.
- Level 2: Use segmentation or paging techniques.
- Level 3: Use at least one advanced memory-management technique, for example:
  - segmentation + paging
  - virtual memory
  - advanced paging or segmentation algorithms
  - ...

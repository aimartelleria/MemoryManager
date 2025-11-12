package edu.mondragon.os.memory.simulator;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Map.Entry;

public class MemoryManager {

    private Memory mainMemory;
    private Memory secondaryMemory;
    private static final int PAGE_SIZE = 256;

    // Program -> section -> pageIndex -> PageEntry
    private Map<Program, Map<Integer, Map<Integer, PageEntry>>> pageTables = new HashMap<>();
    // FIFO queue of pages resident in main memory
    private LinkedList<PageEntry> fifo = new LinkedList<>();

    private static class PageEntry {
        final Program owner;
        final int section;
        final int pageIndex;
        boolean present;
        Block frame; // block in main memory when present
        Block swap; // block in secondary when swapped out (or null)

        PageEntry(Program owner, int section, int pageIndex) {
            this.owner = owner;
            this.section = section;
            this.pageIndex = pageIndex;
            this.present = false;
            this.frame = null;
            this.swap = null;
        }


        @Override
        public String toString() {
            return owner.getName() + " s" + section + " p" + pageIndex + (present ? " [M@" + frame.start() + "]" : " [S]");
        }
    }

    public MemoryManager(Memory mainMemory, Memory secondaryMemory) {

        this.mainMemory = mainMemory;
        this.secondaryMemory = secondaryMemory;
    }

    public synchronized void start(Program program) throws MemoryException, MemoryManagerException {

        Map<Integer, Integer> sections = program.getSectionSizes();
        Map<Integer, Map<Integer, PageEntry>> table = new HashMap<>();
        for (Entry<Integer, Integer> entry : sections.entrySet()) {
            int section = entry.getKey();
            int size = entry.getValue();
            int npages = (size + PAGE_SIZE - 1) / PAGE_SIZE;
            Map<Integer, PageEntry> pages = new HashMap<>();
            for (int p = 0; p < npages; ++p) {
                pages.put(p, new PageEntry(program, section, p));
            }
            table.put(section, pages);
        }
        pageTables.put(program, table);
    }

    public synchronized void write(Program program, int section, int logical_address)
            throws MemoryException, MemoryManagerException {

        PageAccess pa = resolve(program, section, logical_address);
        PageEntry entry = pa.entry;
        int phys = entry.frame.start() + pa.offset;
        mainMemory.write(program, phys);
    }

    public synchronized void read(Program program, int section, int logical_address)
            throws MemoryException, MemoryManagerException {

        PageAccess pa = resolve(program, section, logical_address);
        PageEntry entry = pa.entry;
        int phys = entry.frame.start() + pa.offset;
        mainMemory.read(program, phys);
    }

    public void free(Program program, int section) throws MemoryException, MemoryManagerException {
        Map<Integer, Map<Integer, PageEntry>> table = pageTables.get(program);
        if (table == null || !table.containsKey(section))
            throw new MemoryManagerException("Section not found for free: " + section);
        Map<Integer, PageEntry> pages = table.get(section);
        for (PageEntry pe : pages.values()) {
            // only free blocks we track: prevents MemoryException in underlying Memory.free
            if (pe.present && pe.frame != null) {
                mainMemory.free(program, pe.frame);
                fifo.remove(pe);
            }
            if (pe.swap != null) {
                secondaryMemory.free(program, pe.swap);
            }
        }
        table.remove(section);
    }

    public void alloc(Program program, int section, int size) throws MemoryException, MemoryManagerException {
        Map<Integer, Map<Integer, PageEntry>> table = pageTables.get(program);
        if (table == null) {
            table = new HashMap<>();
            pageTables.put(program, table);
        }
        int npages = (size + PAGE_SIZE - 1) / PAGE_SIZE;
        Map<Integer, PageEntry> pages = new HashMap<>();
        // find next page index for section if exists
        int startIndex = 0;
        if (table.containsKey(section)) {
            startIndex = table.get(section).keySet().stream().mapToInt(i -> i).max().orElse(-1) + 1;
        }
        for (int p = 0; p < npages; ++p) {
            pages.put(startIndex + p, new PageEntry(program, section, startIndex + p));
        }
        if (table.containsKey(section)) {
            table.get(section).putAll(pages);
        } else {
            table.put(section, pages);
        }
    }

    public synchronized void sleep(Program program) throws MemoryException, MemoryManagerException {

        Map<Integer, Map<Integer, PageEntry>> table = pageTables.get(program);
        if (table == null)
            return;
        for (Map<Integer, PageEntry> pages : table.values()) {
            for (PageEntry pe : pages.values()) {
                if (pe.present && pe.frame != null) {
                    // allocate swap space and free main frame
                    Block swapBlock = allocateBlock(secondaryMemory, program);
                    pe.swap = swapBlock;
                    mainMemory.free(program, pe.frame);
                    pe.frame = null;
                    pe.present = false;
                    fifo.remove(pe);
                }
            }
        }
    }

    public synchronized void awake(Program program) throws MemoryException, MemoryManagerException {

        // No eager loading: pages will be loaded on demand.
    }

    public synchronized void end(Program program) throws MemoryException, MemoryManagerException {

        Map<Integer, Map<Integer, PageEntry>> table = pageTables.remove(program);
        if (table == null)
            return;
        for (Map<Integer, PageEntry> pages : table.values()) {
            for (PageEntry pe : pages.values()) {
                if (pe.present && pe.frame != null) {
                    mainMemory.free(program, pe.frame);
                    fifo.remove(pe);
                }
                if (pe.swap != null) {
                    secondaryMemory.free(program, pe.swap);
                }
            }
        }
    }

    // Helper: resolve logical address -> page entry, load on demand if necessary
    private PageAccess resolve(Program program, int section, int logical_address)
            throws MemoryException, MemoryManagerException {
        Map<Integer, Map<Integer, PageEntry>> table = pageTables.get(program);
        if (table == null)
            throw new MemoryManagerException("Program not started in MemoryManager");
        Map<Integer, PageEntry> pages = table.get(section);
        if (pages == null)
            throw new MemoryManagerException("Section not found: " + section);
        int sectionSize = program.getSectionSizes().get(section);
        if (logical_address < 0 || logical_address >= sectionSize)
            throw new MemoryManagerException(program.getName() + " illegal memory access at " + logical_address);
        int pageIndex = logical_address / PAGE_SIZE;
        int offset = logical_address % PAGE_SIZE;
        PageEntry entry = pages.get(pageIndex);
        if (entry == null)
            throw new MemoryManagerException("Page not found (index): " + pageIndex);
        if (!entry.present) {
            pageFault(entry);
        }
        return new PageAccess(entry, offset);
    }

    private static class PageAccess {
        final PageEntry entry;
        final int offset;

        PageAccess(PageEntry entry, int offset) {
            this.entry = entry;
            this.offset = offset;
        }
    }

    // Handle page fault: load page into main memory, evict FIFO if needed
    private void pageFault(PageEntry entry) throws MemoryException, MemoryManagerException {
        // try to allocate a frame in main
        Block frame = tryAllocateMainFrame(entry.owner);
        if (frame == null) {
            // need to evict FIFO head
            if (fifo.isEmpty()) {
                throw new MemoryManagerException("No frames and nothing to evict");
            }
            PageEntry victim = fifo.removeFirst();
            evict(victim);
            // after eviction try again
            frame = tryAllocateMainFrame(entry.owner);
            if (frame == null)
                throw new MemoryManagerException("Unable to allocate frame after eviction");
        }
        // occupy frame
        entry.frame = frame;
        entry.present = true;
        // if page had a swap slot, free it (we simulate bringing content)
        if (entry.swap != null) {
            // no try/catch: ensure we only free slots that we track as allocated
            secondaryMemory.free(entry.owner, entry.swap);
            entry.swap = null;
        }
        fifo.addLast(entry);
    }

    private void evict(PageEntry victim) throws MemoryException, MemoryManagerException {
        // allocate swap space in secondary
        Block swap = tryAllocateSecondaryBlock(victim.owner);
        if (swap == null) {
            // cannot swap out
            throw new MemoryManagerException("No swap space available to evict page " + victim);
        }
        // write to secondary (conceptual): mark swap, free main frame
        victim.swap = swap;
        if (victim.frame != null) {
            mainMemory.free(victim.owner, victim.frame);
            victim.frame = null;
        }
        victim.present = false;
    }

    // Try allocate a PAGE_SIZE block aligned at multiples of PAGE_SIZE in main memory
    private Block tryAllocateMainFrame(Program owner) {
        int maxStart = mainMemory.getSize() - PAGE_SIZE;
        for (int s = 0; s <= maxStart; s += PAGE_SIZE) {
            Block candidate = new Block(s, s + PAGE_SIZE - 1);
            // prevent MemoryException by skipping overlapping candidates we already track
            if (overlapsWithAllocated(candidate, mainMemory))
                continue;
            // no try/catch: allocation should succeed because we avoid overlaps
            try {
                mainMemory.allocate(owner, candidate);
                return candidate;
            } catch (MemoryException e) {
                // If allocation still fails for an unexpected reason, propagate by returning null
                return null;
            }
        }
        return null;
    }

    private Block tryAllocateSecondaryBlock(Program owner) throws MemoryException {
        int maxStart = secondaryMemory.getSize() - PAGE_SIZE;
        for (int s = 0; s <= maxStart; s += PAGE_SIZE) {
            Block candidate = new Block(s, s + PAGE_SIZE - 1);
            if (overlapsWithAllocated(candidate, secondaryMemory))
                continue;
            secondaryMemory.allocate(owner, candidate);
            return candidate;
        }
        return null;
    }

    // utility to allocate in secondary (used by sleep) - will throw on failure
    private Block allocateBlock(Memory mem, Program owner) throws MemoryException {
        int maxStart = mem.getSize() - PAGE_SIZE;
        for (int s = 0; s <= maxStart; s += PAGE_SIZE) {
            Block candidate = new Block(s, s + PAGE_SIZE - 1);
            // prevent calling allocate when it would conflict
            if (overlapsWithAllocated(candidate, mem))
                continue;
            mem.allocate(owner, candidate);
            return candidate;
        }
        throw new MemoryException("No space to allocate page in " + (mem == mainMemory ? "main" : "secondary"));
    }

    // New helper: detect overlap of candidate with any block we track in the given memory
    private boolean overlapsWithAllocated(Block candidate, Memory mem) {
        for (Map<Integer, Map<Integer, PageEntry>> table : pageTables.values()) {
            for (Map<Integer, PageEntry> pages : table.values()) {
                for (PageEntry pe : pages.values()) {
                    Block b = null;
                    if (mem == mainMemory && pe.frame != null) {
                        b = pe.frame;
                    } else if (mem == secondaryMemory && pe.swap != null) {
                        b = pe.swap;
                    }
                    if (b != null && blocksOverlap(candidate, b))
                        return true;
                }
            }
        }
        return false;
    }

    private boolean blocksOverlap(Block a, Block b) {
        return a.start() <= b.end() && b.start() <= a.end();
    }
}
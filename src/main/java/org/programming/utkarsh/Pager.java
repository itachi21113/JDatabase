package org.programming.utkarsh;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.io.File;

public class Pager {
    // 1. The Standard Page Size (4KB)
    public static final int PAGE_SIZE = 4096;

    private RandomAccessFile file;
    private String fileName;

    //Constructor
    public Pager(String fileName) {
        this.fileName = fileName;
        try {
            // "rw" mode means we can Read and Write to the file
            this.file = new RandomAccessFile(new File(fileName), "rw");
        } catch (Exception e) {
            throw new RuntimeException("Could not open file: " + fileName, e);
        }
    }

    //Read a page from the file
    public ByteBuffer getPage(int pageNumber) {
        // 1. Allocate a container for the data
        ByteBuffer pageBuffer = ByteBuffer.allocate(PAGE_SIZE);

        try {
            // 2. Calculate the offset: PageNum * 4096
            long offset = (long) pageNumber * PAGE_SIZE;

            // 3. Check if the page actually exists in the file
            long fileLength = file.length();
            if (offset >= fileLength) {
                // If we ask for Page 10 but file is empty, return an empty blank page
                return pageBuffer;
            }

            // 4. Move the file pointer (The "Head") to the right spot
            file.seek(offset);

            // 5. Read from disk into the buffer
            // We use the Channel because it's more modern/efficient than standard IO
            FileChannel channel = file.getChannel();
            channel.read(pageBuffer);

        } catch (Exception e) {
            throw new RuntimeException("Error reading page: " + pageNumber, e);
        }

        return pageBuffer;
    }

    //Write a page to the file
    public void flush(int pageNumber, ByteBuffer data) {
        try {
            long offset = (long) pageNumber * PAGE_SIZE;

            // 1. Move pointer to the start of the page
            file.seek(offset);

            // 2. Prepare the buffer for writing (reset position to 0)
            data.rewind();

            // 3. Write data to disk
            FileChannel channel = file.getChannel();
            channel.write(data);

        } catch (Exception e) {
            throw new RuntimeException("Error writing page: " + pageNumber, e);
        }
    }

    public void close() {
        try {
            file.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Add this to Pager.java
    public long fileLength() {
        try {
            return file.length();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
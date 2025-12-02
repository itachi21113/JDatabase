package org.programming.utkarsh;

import java.nio.ByteBuffer;

public class Table {
    private Pager pager;
    private int numRows; // Keeps track of how many rows we have total

    // Constants derived from our Math
    public static final int ROWS_PER_PAGE = Pager.PAGE_SIZE / Row.ROW_SIZE; // 14

    public Table(String filename) {
        this.pager = new Pager(filename);
        // In a real DB, we would save numRows in a header page.
        // For now, to keep it simple, we calculate it based on file size.
        this.numRows = (int) (pager.fileLength() / Row.ROW_SIZE);
        // Note: You might need to add a public long fileLength() method to Pager!
    }

    public void insert(Row row) {
        // 1. Calculate where this new row goes
        int rowNum = numRows;

        // 2. Which Page?
        int pageNum = rowNum / ROWS_PER_PAGE;

        // 3. Offset inside that page?
        int pageOffset = (rowNum % ROWS_PER_PAGE) * Row.ROW_SIZE;

        // 4. Get the page data
        ByteBuffer page = pager.getPage(pageNum);

        // 5. Serialize the row
        byte[] rowBytes = row.serialize();

        // 6. Write to the specific spot in the buffer
        page.position(pageOffset);
        page.put(rowBytes);

        // 7. Save to disk
        pager.flush(pageNum, page);

        // 8. Increment count
        numRows++;
    }

    public Row select(int rowNum) {
        if (rowNum >= numRows) return null;

        // Same Math
        int pageNum = rowNum / ROWS_PER_PAGE;
        int pageOffset = (rowNum % ROWS_PER_PAGE) * Row.ROW_SIZE;

        ByteBuffer page = pager.getPage(pageNum);

        // Read just the bytes for this row
        byte[] rowBytes = new byte[Row.ROW_SIZE];
        page.position(pageOffset);
        page.get(rowBytes);

        return Row.deserialize(ByteBuffer.wrap(rowBytes));
    }

    public int getRowCount() {
        return numRows;
    }

    public void close() {
        pager.close();
    }
}

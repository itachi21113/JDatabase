package org.programming.utkarsh;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class Row {
    public int id;
    public String username;
    public String email;

    // --- CONSTANTS (The "Shape" of our data) ---
    private static final int COLUMN_ID_SIZE = 4;
    private static final int COLUMN_USERNAME_SIZE = 32;
    private static final int COLUMN_EMAIL_SIZE = 255;

    // Total size of one row on disk
    public static final int ROW_SIZE = COLUMN_ID_SIZE + COLUMN_USERNAME_SIZE + COLUMN_EMAIL_SIZE;

    public Row(int id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    /**
     * SERIALIZE: Convert this Java Object -> Byte Array
     */
    public byte[] serialize() {
        ByteBuffer buffer = ByteBuffer.allocate(ROW_SIZE);

        // 1. Write ID (4 bytes)
        buffer.putInt(id);

        // 2. Write Username (Max 32 bytes)
        byte[] userBytes = username.getBytes(StandardCharsets.UTF_8);
        // We must loop to ensure we fill exactly 32 bytes.
        // If string is short, the rest remains 0 (padding).
        for (int i = 0; i < COLUMN_USERNAME_SIZE; i++) {
            if (i < userBytes.length) {
                buffer.put(userBytes[i]);
            } else {
                buffer.put((byte) 0); // Padding
            }
        }

        // 3. Write Email (Max 255 bytes)
        byte[] emailBytes = email.getBytes(StandardCharsets.UTF_8);
        for (int i = 0; i < COLUMN_EMAIL_SIZE; i++) {
            if (i < emailBytes.length) {
                buffer.put(emailBytes[i]);
            } else {
                buffer.put((byte) 0); // Padding
            }
        }

        return buffer.array();
    }

    /**
     * DESERIALIZE: Convert Byte Array -> Java Object
     */
    public static Row deserialize(ByteBuffer buffer) {
        // 1. Read ID
        int id = buffer.getInt();

        // 2. Read Username
        byte[] userBytes = new byte[COLUMN_USERNAME_SIZE];
        buffer.get(userBytes);
        String username = new String(userBytes, StandardCharsets.UTF_8).trim(); // trim() removes the 0 padding

        // 3. Read Email
        byte[] emailBytes = new byte[COLUMN_EMAIL_SIZE];
        buffer.get(emailBytes);
        String email = new String(emailBytes, StandardCharsets.UTF_8).trim();

        return new Row(id, username, email);
    }

    @Override
    public String toString() {
        return "Row { id=" + id + ", username='" + username + "', email='" + email + "' }";
    }
}
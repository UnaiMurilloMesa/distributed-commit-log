package com.sys.storage;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class LogSegment implements AutoCloseable {
    private final FileChannel fileChannel;
    private final Path filePath;

    private long currentSize; // Tamaño actual para no preguntar al SO constantemente

    public LogSegment(Path filePath) throws IOException {
        this.filePath = filePath;
        this.fileChannel = FileChannel.open(filePath,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.READ);
        this.currentSize = fileChannel.size();
        this.fileChannel.position(currentSize);
    }

    // Escribe un buffer el el log con buffer de datos a escribir en modo lectura y el offset (posicion) donde comenzó el mensaje
    public synchronized long append(ByteBuffer buffer) throws IOException {
        long startOffset = this.currentSize;
        int writtenBytes = fileChannel.write(buffer);
        this.currentSize += writtenBytes;
        fileChannel.force(false); // Fuerzo la persistencia a disco (fsync) para durabilidad, pero en false para solo forzar el contenido, nada de metadatos si no cambian
        // Esto se suele hacer en batch (periodicamente para ganar velocidad pero ahora no me hace falta), no por cada mensaje, para mejorar el rendimiento

        return startOffset;
    }

    // Lee datos del log desde una posición específica
    public synchronized ByteBuffer read(long offset, int size) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(size);
        fileChannel.read(buffer, offset); // Leemos desde el canal en la posición offset sin mover el cursos global del canal.
        // fileChannel.read(dst, position) es thread-safe para la posición
        buffer.flip(); // Para que el cliente lo lea

        return buffer;
    }

    public long getSize() {
        return currentSize;
    }

    public String getFileName() {
        return filePath.getFileName().toString();
    }

    @Override
    public void close() throws IOException {
        if (fileChannel != null && fileChannel.isOpen()) {
            fileChannel.close();
        }
    }
}

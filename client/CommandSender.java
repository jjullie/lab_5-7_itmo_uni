package client;

import server.Response;

import java.io.*;
import java.net.SocketException;
import java.nio.*;
import java.nio.channels.*;
import java.sql.Connection;
import java.sql.Statement;
import java.util.logging.*;


///отправка команды и получение ответов
public class CommandSender {
    private static final Logger logger = Logger.getLogger(CommandSender.class.getName());
    private final SocketChannel channel;
    private final ByteBuffer sizeBuffer = ByteBuffer.allocate(4);

    public CommandSender(SocketChannel channel) {
        this.channel = channel;
    }

    public void sendCommand(CommandWrapper command) throws IOException {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(command);
            oos.flush();
            byte[] data = baos.toByteArray();

            /// Сначала отправляем размер данных
            ByteBuffer sizeBuf = ByteBuffer.allocate(4).putInt(data.length);
            sizeBuf.flip();
            while (sizeBuf.hasRemaining()) {
                channel.write(sizeBuf);
            }

            /// Затем отправляем сами данные
            ByteBuffer dataBuf = ByteBuffer.wrap(data);
            while (dataBuf.hasRemaining()) {
                channel.write(dataBuf);
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Ошибка отправки команды", e);
            throw e;
        }
    }

    public Response receiveResponse() throws IOException {
        try {
            // Читаем размер ответа
            sizeBuffer.clear();
            while (sizeBuffer.hasRemaining()) {
                if (channel.read(sizeBuffer) == -1) {
                    throw new SocketException("Соединение закрыто");
                }
            }
            sizeBuffer.flip();
            int size = sizeBuffer.getInt();

            /// Читаем сам ответ
            ByteBuffer dataBuffer = ByteBuffer.allocate(size);
            while (dataBuffer.hasRemaining()) {
                if (channel.read(dataBuffer) == -1) {
                    throw new SocketException("Соединение закрыто");
                }
            }
            dataBuffer.flip();

            ObjectInputStream ois = new ObjectInputStream(
                    new ByteArrayInputStream(dataBuffer.array(), 0, dataBuffer.limit()));
            return (Response) ois.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("Ошибка десериализации ответа", e);
        }
    }
}